import sys
import ntcore
import time

print("Python: Hello Java")

def triggerShutdown():
    sys.exit(0)

def  main():
    inst = ntcore.NetworkTableInstance.getDefault()
    table = inst.getTable("datatable")
    mod1Sub = table.getDoubleTopic("mod1").subscribe(0)
    mod1Pub = table.getDoubleTopic("mod1Py").publish()
    inst.startClient4("Python")
    inst.setServer("localhost")

    connectionCounter = 0

    while True:
        if(inst.isConnected() == False):
            connectionCounter += 1
        else:
            connectionCounter = 0
        if(connectionCounter > 10):
            triggerShutdown()
        mod1 = mod1Sub.get()
        print(f"Python: {mod1}")
        mod1Pub.set(mod1 + 1)
        time.sleep(0.02)

if __name__ == "__main__":
    main()
