# Compares the old compiled model (the one the sim ran on before today) with the new one, and prints every physics
# difference: fuel, field, robot joints and robot geoms. Read only, changes nothing.
# Usage (in the sim folder):  py compare_models.py compiled_model.mjb compiled_drivetrain1188_12x10.mjb
import sys
import numpy as np
import mujoco

oldPath, newPath = sys.argv[1], sys.argv[2]
print(f"Loading {oldPath} and {newPath} (big files, takes a moment)...")
old = mujoco.MjModel.from_binary_path(oldPath)  # type: ignore
new = mujoco.MjModel.from_binary_path(newPath)  # type: ignore


def same(a, b):
    a, b = np.asarray(a, float), np.asarray(b, float)
    return a.shape == b.shape and np.allclose(a, b, rtol=1e-4, atol=1e-7)


def show(label, a, b):
    if not same(a, b):
        print(f"  {label}: old {np.round(np.asarray(a, float), 5).tolist()}  new {np.round(np.asarray(b, float), 5).tolist()}")


print("\n== Sizes")
for key in ["nbody", "ngeom", "njnt", "nu", "nmesh", "neq"]:
    show(key, getattr(old, key), getattr(new, key))

print("\n== Options")
for key in ["timestep", "integrator", "cone", "impratio", "noslip_iterations", "iterations", "tolerance", "o_margin"]:
    show(key, getattr(old.opt, key), getattr(new.opt, key))

GEOM_FIELDS = ["geom_friction", "geom_solref", "geom_solimp", "geom_priority", "geom_condim", "geom_contype",
               "geom_conaffinity", "geom_size", "geom_margin", "geom_gap", "geom_type"]


def geomsByBody(model, test):
    out = {}
    for g in range(model.ngeom):
        name = model.body(model.geom_bodyid[g]).name
        if test(name):
            out.setdefault(name, []).append(g)
    return out


print("\n== Fuel (first ball)")
ob = geomsByBody(old, lambda n: n.startswith("ball"))
nb = geomsByBody(new, lambda n: n.startswith("ball"))
print(f"  balls: old {len(ob)}  new {len(nb)}")
if ob and nb:
    g1, g2 = next(iter(ob.values()))[0], next(iter(nb.values()))[0]
    for key in GEOM_FIELDS + ["geom_rgba"]:
        show(key, getattr(old, key)[g1], getattr(new, key)[g2])
    show("mass", old.body_mass[old.geom_bodyid[g1]], new.body_mass[new.geom_bodyid[g2]])

print("\n== Bodies (mass), joints (damping, frictionloss, armature, range) and geoms (contact settings)")
chassisOld, chassisNew = old.body("chassis").id, new.body("chassis").id
show("robot mass kg", sum(old.body_mass[b] for b in range(old.nbody) if old.body_rootid[b] == chassisOld),
     sum(new.body_mass[b] for b in range(new.nbody) if new.body_rootid[b] == chassisNew))
for j in range(old.njnt):
    name = old.joint(j).name
    if not name:
        continue   # the balls' joints have no names
    if mujoco.mj_name2id(new, mujoco.mjtObj.mjOBJ_JOINT, name) < 0:  # type: ignore
        print(f"  joint {name}: missing from the new model")
        continue
    k = new.joint(name).id
    d1, d2 = old.jnt_dofadr[j], new.jnt_dofadr[k]
    for key in ["dof_damping", "dof_frictionloss", "dof_armature"]:
        show(f"{name} {key[4:]}", getattr(old, key)[d1], getattr(new, key)[d2])
    show(f"{name} limited", old.jnt_limited[j], new.jnt_limited[k])
    show(f"{name} range", old.jnt_range[j], new.jnt_range[k])

oldGeoms = geomsByBody(old, lambda n: not n.startswith("ball"))
newGeoms = geomsByBody(new, lambda n: not n.startswith("ball"))
for body, gs in oldGeoms.items():
    if body not in newGeoms:
        print(f"  body {body}: missing from the new model")
        continue
    hs = newGeoms[body]
    # compare only the colliding geoms, in order
    gs = [g for g in gs if old.geom_contype[g] or old.geom_conaffinity[g]]
    hs = [h for h in hs if new.geom_contype[h] or new.geom_conaffinity[h]]
    if len(gs) != len(hs):
        print(f"  {body}: {len(gs)} colliding geoms in old, {len(hs)} in new")
        continue
    for i, (g, h) in enumerate(zip(gs, hs)):
        for key in GEOM_FIELDS:
            if not same(getattr(old, key)[g], getattr(new, key)[h]):
                show(f"{body} geom {i} {key[5:]}", getattr(old, key)[g], getattr(new, key)[h])
print("\nDone. Anything not listed is the same.")
