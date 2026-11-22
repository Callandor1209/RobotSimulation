'use client'

import Image from "next/image";
import { ThemeProvider } from '@mui/material';
import NavColumn from './components/NavColumn';
import React, { useEffect, useState } from 'react';
import { Connection } from "./Types";
import { darkTheme } from './components/Shared';
import { Grid, ListItemButton, ListItemIcon, ListItemText, Divider } from "@mui/material";
import { NetworkTables, NetworkTablesTopic, NetworkTablesTypeInfo, NetworkTablesTypeInfos, NetworkTablesTypes } from 'ntcore-ts-client';
import AutonomousTab from "./components/AutonomousTab";
import StatusBar from "./components/StatusBar";
import TeleoperatedTab from "./components/TeleoperatedTab";
import ManualTab from "./components/ManualTab";
import OverrideTab from "./components/OverrideTab";

let hasLoadedNTCore = false;


function useSub<T extends NetworkTablesTypes>(ntCore: NetworkTables | undefined, subPath: string, typeInfo: NetworkTablesTypeInfo, defaultValue: T): T {
  const [valueFromRobot, setValueFromRobot] = useState<T>(defaultValue);

  useEffect(() => {
    if (ntCore !== undefined) {
      ntCore.createTopic<T>(subPath, typeInfo)
        .subscribe((value: T | null) => {
          let val = value ?? defaultValue;
          setValueFromRobot(val);
        });
    }
  }, [ntCore]);

  return valueFromRobot;
}

export default function Home() {

  const [selectedTab, setSelectedTab] = useState("Autonomous");
  const [NT_CORE, setNT_CORE] = useState<NetworkTables | undefined>();
  const [connection, setConnection] = useState<Connection>();
  const [connected, setConnected] = useState(false);

  // publishers
  const [selectedAutoPub, setSelectedAutoPub] = useState<NetworkTablesTopic<string> | undefined>(undefined);
  const [autoDelayPub, setAutoDelayPub] = useState<NetworkTablesTopic<number> | undefined>(undefined);

  // dashboard published data echoed back to dashboard by robot
  const [selectedAutoFromRobot, setSelectedAutoFromRobot] = useState("NONE");
  const [autoDelayFromRobot, setAutoDelayFromRobot] = useState(0);

  // subscribers
  const driverStation = useSub<number>(NT_CORE, "/ReactDash/Main/rpub/driverStation", NetworkTablesTypeInfos.kDouble, 0);
  const joystick0 = useSub<boolean>(NT_CORE, "/ReactDash/Main/rpub/joystick0", NetworkTablesTypeInfos.kBoolean, false);
  const joystick1 = useSub<boolean>(NT_CORE, "/ReactDash/Main/rpub/joystick2", NetworkTablesTypeInfos.kBoolean, false);
  const joystick2 = useSub<boolean>(NT_CORE, "/ReactDash/Main/rpub/joystick3", NetworkTablesTypeInfos.kBoolean, false);
  const matchTime = useSub<number>(NT_CORE, "/ReactDash/Autonomous/rpub/matchTime", NetworkTablesTypeInfos.kDouble, -1);
  const alliance = useSub<string>(NT_CORE, "/ReactDash/Autonomous/rpub/alliance", NetworkTablesTypeInfos.kString, "NONE");
  const transition = useSub<boolean>(NT_CORE, "/ReactDash/Autonomous/rpub/transition", NetworkTablesTypeInfos.kBoolean, false);
  const cameraFL = useSub<boolean>(NT_CORE, "/ReactDash/Main/rpub/cameraFL", NetworkTablesTypeInfos.kBoolean, false);
  const cameraFR = useSub<boolean>(NT_CORE, "/ReactDash/Main/rpub/cameraFR", NetworkTablesTypeInfos.kBoolean, false);
  const cameraBL = useSub<boolean>(NT_CORE, "/ReactDash/Main/rpub/cameraBL", NetworkTablesTypeInfos.kBoolean, false);
  const cameraBR = useSub<boolean>(NT_CORE, "/ReactDash/Main/rpub/cameraBR", NetworkTablesTypeInfos.kBoolean, false);
  const cameraTrack = useSub<boolean>(NT_CORE, "/ReactDash/Main/rpub/cameraTracking", NetworkTablesTypeInfos.kBoolean, false);
  const firstShift = useSub<string>(NT_CORE, "/ReactDash/Main/rpub/firstShift", NetworkTablesTypeInfos.kString, "U");
  const intake = useSub<boolean>(NT_CORE, "/ReactDash/Main/rpub/intake", NetworkTablesTypeInfos.kBoolean, false);
  const zone = useSub<string>(NT_CORE, "/ReactDash/Main/rpub/zone", NetworkTablesTypeInfos.kString, "");

  const currentHood = useSub<string>(NT_CORE, "/ReactDash/Main/rpub/currentHood", NetworkTablesTypeInfos.kString, "0");
  const currentSpeed = useSub<string>(NT_CORE, "/ReactDash/Main/rpub/currentShoot", NetworkTablesTypeInfos.kString, "0");

  const [selectedAuto, setSelectedAuto] = useState("NONE");
  const [autoOptions, setAutoOptions] = useState([""]);
  const [autoDelay, setAutoDelay] = useState(0);
  const simLedData = useSub<string[]>(NT_CORE, "/SmartDashboard/LEDSubsystem/ledData", NetworkTablesTypeInfos.kStringArray, []);

  const timeLeft = useSub<number>(NT_CORE, "/ReactDash/Main/rpub/timeLeft", NetworkTablesTypeInfos.kDouble, -25);
  const currentShift = useSub<string>(NT_CORE, "/ReactDash/Main/rpub/currentShift", NetworkTablesTypeInfos.kString, "UNKNOWN");

  const shootOffset = useSub<number>(NT_CORE, "/ReactDash/Main/rpub/shootOffset", NetworkTablesTypeInfos.kDouble, 0);
  const hoodOffset = useSub<number>(NT_CORE, "/ReactDash/Main/rpub/hoodOffset", NetworkTablesTypeInfos.kDouble, 0);
  const turretOffset = useSub<number>(NT_CORE, "/ReactDash/Main/rpub/turretOffset", NetworkTablesTypeInfos.kDouble, 0);


  useEffect(() => {
    if (hasLoadedNTCore || connection === undefined) {
      return;
    }

    const NT_CORE = getNetworkTableConnection();
    hasLoadedNTCore = true;

    // publishers
    const localSelectedAutoPub = NT_CORE.createTopic<string>('/ReactDash/Autonomous/dpub/selectedAuto', NetworkTablesTypeInfos.kString, "No Auto");
    localSelectedAutoPub.publish();
    setSelectedAutoPub(localSelectedAutoPub);
    const localAutoDelayPub = NT_CORE.createTopic<number>('/ReactDash/Autonomous/dpub/autoDelay', NetworkTablesTypeInfos.kDouble, 0);
    localAutoDelayPub.publish();
    setAutoDelayPub(localAutoDelayPub);

    // dashboard published data echoed back to dashboard by robot
    NT_CORE.createTopic<number>('/ReactDash/Autonomous/rpub/autoDelayFromRobot', NetworkTablesTypeInfos.kInteger)
      .subscribe((value: number | null) => { setAutoDelayFromRobot(value ?? autoDelayFromRobot) });
    NT_CORE.createTopic<string>('/ReactDash/Autonomous/rpub/selectedAuto', NetworkTablesTypeInfos.kString)
      .subscribe((value: string | null) => { setSelectedAutoFromRobot(value ?? "") });

    // robot publisher data
    NT_CORE.addRobotConnectionListener(setConnected, true);
    NT_CORE.createTopic<string>('/ReactDash/Main/rpub/goTotab', NetworkTablesTypeInfos.kString)
      .subscribe((value: string | null) => { setSelectedTab(value ?? "Autonomous"); });
    NT_CORE.createTopic<string[]>('/ReactDash/Autonomous/rpub/options', NetworkTablesTypeInfos.kString)
      .subscribe((value: string[] | null) => { setAutoOptions(value ?? [""]) });

    setNT_CORE(NT_CORE);
  }, [connection])

  const detectConnection = () => {
    const urlParams = new URLSearchParams(window.location.search);
    const connectionParam = urlParams.get('connection');
    if (connectionParam == "Simulation") {
      setConnection("Simulation");
    } else {
      setConnection("Robot");
    }
  }

  const getNetworkTableConnection = () => {
    if (connection == "Robot") {
      return NetworkTables.getInstanceByTeam(1188);
    }

    return NetworkTables.getInstanceByURI("localhost", 5810);
  }

  const changeConnection = () => {
    if (connection == "Robot") {
      window.location.href = "?connection=Simulation"
    } else {
      window.location.href = "?connection=Robot"
    }
  };

  const resetDashboard = () => {
    window.location.reload();
  };

  const handleTabClick = (tab: string) => {
    setSelectedTab(tab);
  };

  useEffect(() => {
    detectConnection();

  });

  const handleRadioChange = (event: React.ChangeEvent<HTMLInputElement>) => {
    let value = (event.target as HTMLInputElement).value;
    console.log("handleRadioChange: " + value);
    setSelectedAuto(value);
    selectedAutoPub?.setValue(value);
  };

  const handleAutoDelayChange = (delay: number) => {
    autoDelayPub?.setValue(delay);
    setAutoDelay(delay);
  };

  return (
    <>
      <ThemeProvider theme={darkTheme}>
        <Grid container component="main" sx={{ height: '100vh', paddingRight: darkTheme.spacing(2), paddingTop: darkTheme.spacing(2) }} columns={{ xs: 12, sm: 12, md: 12 }} spacing={2}>
          <NavColumn
            selectedTab={selectedTab}
            handleTabClick={handleTabClick}
            resetDashboard={resetDashboard}
            connection={connection}
            changeConnection={changeConnection}
          />
          <Grid size={{ xs: 10, sm: 10, md: 10 }}>
            <Grid container columns={{ xs: 9, sm: 9, md: 9 }} spacing={2}>
              <StatusBar
                transition={transition}
                connected={connected}
                alliance={alliance}
                driverStation={driverStation}
                joystick0={joystick0}
                joystick1={joystick1}
                joystick2={joystick2}
                matchTime={matchTime}
                cameraFL={cameraFL}
                cameraFR={cameraFR}
                cameraBL={cameraBL}
                cameraBR={cameraBR}
                cameraTrack={cameraTrack}
              />
              {selectedTab == "Autonomous" &&
                <AutonomousTab
                  selectedAuto={selectedAuto}
                  autoOptions={autoOptions}
                  autoDelay={autoDelay}
                  selectedAutoFromRobot={selectedAutoFromRobot}
                  autoDelayFromRobot={autoDelayFromRobot}
                  handleRadioChange={handleRadioChange}
                  handleAutoDelayChange={handleAutoDelayChange}
                />
              }
              {selectedTab == "Teleop" &&
                <TeleoperatedTab
                  visible={selectedTab == "Teleop"}
                  NT_CORE={NT_CORE}
                  connected={connected} 
                  intake={intake} 
                  currentZone={zone} 
                  currentShift={currentShift} 
                  timeLeft={timeLeft}
                  firstShift={firstShift}
                  hoodPosition={0}
                  hoodOffset={hoodOffset}
                  shootOffset={shootOffset}
                  turretOffset={turretOffset} />
              }
              {selectedTab == "Override" &&
                <OverrideTab
                  visible={selectedTab == "Override"}
                  NT_CORE={NT_CORE}
                  connected={connected}
                  intake={false}
                ></OverrideTab>}

                              {selectedTab == "Manual" &&
                <ManualTab
                  visible={selectedTab == "Manual"}
                  NT_CORE={NT_CORE}
                  connected={connected}
                  intake={false}
                  currentShoot={currentSpeed}
                  currentHood={currentHood}
                ></ManualTab>}
            </Grid>
          </Grid>
        </Grid>
      </ThemeProvider>
    </>
  );
}
