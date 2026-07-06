import time
import subprocess
import sys

try:
    import ntcore
except ImportError:
    print("ntcore failed to import, please install RobotPy dependency before continuing (pip install robotpy)")
    sys.exit(1)
try: 
    import mujoco
except ImportError:
    print("Mujoco failed to import")
    sys.exit(1)
subprocess.Popen(["py","main.py"])
print("returning")