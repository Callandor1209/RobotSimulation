# Builds the MuJoCo model: the field, the fuel, and one robot file from the Subsystem Merger. Used by main.py (the live
# sim). Nothing here is robot-specific: each robot's fixes (rollers, wheels, bumpers, weight,
# start pose, flywheel...) are baked into its robot file by the merger's Sim tuning tab.
import os
import mujoco

# Paths are relative to this file, so the project works wherever RobotSim is (sim\ and xml\ side by side)
SIM_DIR = os.path.dirname(os.path.abspath(__file__))
XML_DIR = os.path.join(os.path.dirname(SIM_DIR), "xml", "Block CAD")
FIELD_XML = os.path.join(XML_DIR, "field.xml")
DEFAULT_ROBOT_XML = os.path.join(XML_DIR, "drivetrain1188.xml")

# Fuel: slippery (0.5) so the pile spreads and the robot isn't held back by balls rubbing on it. Yellow like the real fuel.
# Collision bits 3/7 so it also touches robot parts that are kept off the carpet (those are 4/0).
XML_TEMPLATE = """
<mujoco>
<visual>
    <global offwidth="1280" offheight="720"/>
</visual>
<include file="{robotXml}"/>
<include file="{fieldXml}"/>
    <default>
        <default class="fuel">
            <geom type="sphere" size="0.0751" mass="0.215" friction="0.5 0.005 0.002" priority="2"
             solref="0.01524 1.0"
             solimp="0.7 0.7 0.001 0.5 2"
             condim="6" contype="3" conaffinity="7" rgba="1 0.85 0 1"/>
        </default>
    </default>
        <worldbody>
{fuelGrid}
        <body name="ball" pos="8 4 6" euler="0 0 0">
            <joint type="free"/>
            <geom class="fuel"></geom>
        </body>
    </worldbody>
<option timestep="0.004" integrator="implicitfast"/>
</mujoco>
"""

# The fuel pile: a grid of balls 0.16 m apart, starting at (7.3, 1.75) and growing in +x (columns) and +y (rows).
# Set with main.py --fuel <columns>x<rows>; 12x10 is the usual pile, 0x0 is no pile.
DEFAULT_FUEL = "12x10"
FUEL_GRID_TEMPLATE = """        <replicate count="{columns}" offset="0.16 0 0">
        <replicate count="{rows}" offset="0 0.16 0">
        <body name="ball" pos="7.3 1.75 0" euler="0 0 0">
            <joint type="free"/>
            <geom class="fuel"></geom>
        </body>
        </replicate>
        </replicate>"""


def parseFuel(fuel):
    # "12x20" -> (12, 20)
    try:
        columns, rows = (int(n) for n in fuel.lower().split("x"))
    except ValueError:
        raise ValueError(f"--fuel should look like 12x10 (columns x rows), not {fuel!r}")
    if columns < 0 or rows < 0:
        raise ValueError(f"--fuel can't be negative: {fuel!r}")
    return columns, rows


def compileModel(robotXml, rebuild=False, fuel=DEFAULT_FUEL):
    # The compiled field + robot + fuel is cached as sim/compiled_<robot file>_<fuel>.mjb (compiling takes a while). It is
    # rebuilt automatically when the robot or field XML is newer than the cache, so there's no need to delete it by hand.
    columns, rows = parseFuel(fuel)
    name = os.path.splitext(os.path.basename(robotXml))[0]
    mjbPath = os.path.join(SIM_DIR, f"compiled_{name}_{columns}x{rows}.mjb")
    newest = max(os.path.getmtime(robotXml), os.path.getmtime(FIELD_XML))
    if not rebuild and os.path.exists(mjbPath) and os.path.getmtime(mjbPath) > newest:
        return mujoco.MjModel.from_binary_path(mjbPath)  # type: ignore
    print(f"Compiling {robotXml} with {columns}x{rows} fuel ({'asked to rebuild' if rebuild else 'first run for this robot and fuel, or the XML changed'})...")
    fuelGrid = FUEL_GRID_TEMPLATE.format(columns=columns, rows=rows) if columns > 0 and rows > 0 else ""
    model = mujoco.MjModel.from_xml_string(XML_TEMPLATE.format(robotXml=robotXml, fieldXml=FIELD_XML, fuelGrid=fuelGrid))  # type: ignore
    mujoco.mj_saveModel(model, mjbPath, None)  # type: ignore
    return model


def customText(model, name, default=None):
    # a <text> value the merger's Sim tuning wrote into the robot file
    i = mujoco.mj_name2id(model, mujoco.mjtObj.mjOBJ_TEXT, name)  # type: ignore
    if i < 0:
        return default
    start = model.text_adr[i]
    return bytes(model.text_data[start:start + model.text_size[i] - 1]).decode()


def customNumber(model, name, default):
    # a <numeric> value the merger's Sim tuning wrote into the robot file
    i = mujoco.mj_name2id(model, mujoco.mjtObj.mjOBJ_NUMERIC, name)  # type: ignore
    return float(model.numeric_data[model.numeric_adr[i]]) if i >= 0 else default


def buildModel(robotXml=DEFAULT_ROBOT_XML, rebuild=False, fuel=DEFAULT_FUEL):
    model = compileModel(robotXml, rebuild, fuel)
    print(f"Robot: {robotXml}")
    chassisBody = model.body("chassis").id
    # Robot parts kept off the carpet have collision bits 4/0. Every field part except the carpet also accepts 4, so
    # those parts still hit the bump, walls and hubs, but not the carpet or the rest of the robot. (Balls accept 4 from
    # the fuel class.) MuJoCo also filters by each body's combined bits, so those are updated too: changing only the
    # geoms after compiling does nothing.
    for g in range(model.ngeom):
        if model.geom_contype[g] == 0 and model.geom_conaffinity[g] == 0:
            continue   # visual only
        body = model.geom_bodyid[g]
        bodyName = model.body(body).name
        if model.body_rootid[body] != chassisBody and not bodyName.startswith("ball") and "carpet" not in bodyName:
            model.geom_conaffinity[g] |= 4
            model.body_conaffinity[body] |= 4
    settings = {
        "shotEfficiency": customNumber(model, "sim_shot_efficiency", 1.0),
        "flywheelJoint": customText(model, "sim_flywheel_joint"),
        "recOverlayJoints": (customText(model, "sim_rec_overlay_joints", "") or "").split(),
    }
    return model, settings