import time
import subprocess
import sys

try:
    import ntcore
except ImportError:
    print("ntcore failed to import, please install RobotPy dependency before continuing (pip install pyntcore)")
    sys.exit(1)

subprocess.Popen(["py","main.py"])
print("returning")