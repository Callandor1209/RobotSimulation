import { Box, Stack } from "@mui/system";
import DashboardButton from "./DashboardButton";
import DisplayBox from "./DisplayBox";
import { Slider } from "@mui/material";
import { useEffect, useState } from "react";
import { usePubSub } from "./Shared";
import { NetworkTables, NetworkTablesTypeInfo, NetworkTablesTypeInfos, NetworkTablesTypes } from "ntcore-ts-client";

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

interface ManualSegmentPIDTabs {
    NT_CORE: NetworkTables | undefined,
    connected: boolean
    name: string
    type: string
    link: string
    min: number
    max: number
    displayMin: number
    displayMax: number
}



export default function ManualSegmentDRIVE(props: ManualSegmentPIDTabs) {
  const { NT_CORE, connected, name, type, link, min, max, displayMin, displayMax} = props;
  const [value, setValue] = usePubSub<number>(NT_CORE, connected, `/Teleop/${link}`, NetworkTablesTypeInfos.kDouble, 0);
  const [direction, setDir] = usePubSub<string>(NT_CORE, connected, `/Teleop/directionDrive`, NetworkTablesTypeInfos.kString, "F");
  const realValue = useSub<number>(NT_CORE, `/ReactDash/Main/rpub/${link}`, NetworkTablesTypeInfos.kDouble, 0);
  const [override, setOverride] = usePubSub<boolean>(NT_CORE, connected, `/Teleop/override${link}`, NetworkTablesTypeInfos.kBoolean, false);
  const [buttonStatus, setButtonStatus] = useState(false);
  const [savedValue, setSavedValue] = useState(0);

  const handleChange = (event: Event, newValue: number) => {
    setValue(newValue);
  };

  function reset() {
    setValue(0);
  }

  function overrideSwap() {
    if (override) setValue(0);
    setOverride(!override);
  }

  function reverse() {
    setValue(value * -1);
  }

  function setSliderState() {
    if (!override) return;
    if (buttonStatus) {
      setSavedValue(value);
      setValue(0);
    } else {
      setValue(savedValue);
    }
    setButtonStatus(!buttonStatus)
  }

  return (
    <>
      <Stack width={200} alignItems={'center'} spacing={1} direction={'column'}>
        <DashboardButton style={{
          zIndex: 2,
          backgroundColor: override ? "#467b88" : "#1A2027",
        }} onClick={overrideSwap}>Override {name}</DashboardButton>
        <Stack direction={'row'}>
          <Stack direction={'column'} spacing={1}>
            <DisplayBox min={displayMin} max={displayMax} value={value} label={`Set ${type}`}/>
            <DisplayBox min={displayMin} max={displayMax} value={realValue} label={type} />
          </Stack>
          <Stack paddingLeft={2} alignContent={'center'} direction={'row'} sx={{ height: 300 }} >
            <Slider marks disabled={!override  || !buttonStatus} step={0.1} min={min} max={max} orientation="vertical" value={value} onChange={handleChange} />
          </Stack>
        </Stack>
        <Stack spacing={1} direction={'row'}>
          <DashboardButton style={{ backgroundColor: buttonStatus && override ? "#467b88" : "#1A2027" }} onClick={setSliderState}>{buttonStatus && override ? "On" : "Off"}</DashboardButton>
          <DashboardButton style={{width: '50%'}} onClick={reverse}>Reverse</DashboardButton>
          <DashboardButton style={{width: '50%'}} onClick={reset}>Reset</DashboardButton>
        </Stack>
          <Stack spacing={1} direction={'row'}>
          <DashboardButton style={{backgroundColor: direction == "F" ? "#467b88" : "#1A2027"}} onClick={()=> setDir("F")}>Front</DashboardButton>
          <DashboardButton style={{backgroundColor: direction == "B" ? "#467b88" : "#1A2027"}} onClick={()=>setDir("B")}>Back</DashboardButton>
          <DashboardButton style={{backgroundColor: direction == "L" ? "#467b88" : "#1A2027"}} onClick={()=>setDir("L")}>Left</DashboardButton>
          <DashboardButton style={{backgroundColor: direction == "R" ? "#467b88" : "#1A2027"}} onClick={()=>setDir("R")}>Right</DashboardButton>
        </Stack>
      </Stack>
    </>
  );
}
