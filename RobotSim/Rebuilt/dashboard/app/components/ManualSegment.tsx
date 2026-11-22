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

interface ManualSegmentTabs {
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



export default function ManualSegment(props: ManualSegmentTabs) {
  const { NT_CORE, connected, name, type, link, min, max, displayMin, displayMax} = props;
  const [value, setValue] = usePubSub<number>(NT_CORE, connected, `/Teleop/${link}`, NetworkTablesTypeInfos.kDouble, 0);
  const [override, setOverride] = usePubSub<boolean>(NT_CORE, connected, `/Teleop/override${link}`, NetworkTablesTypeInfos.kBoolean, false);
  const realValue = useSub<number>(NT_CORE, `/ReactDash/Main/rpub/${link}`, NetworkTablesTypeInfos.kDouble, 0);
  const [buttonStatus, setButtonStatus] = useState(false);
  const [savedValue, setSavedValue] = useState(0);

  const handleChange = (event: Event, newValue: number) => {
    setValue(newValue);
  };

  function reset() {
    let set = 0;
    setValue(set);
  }

  function overrideSwap() {
    if (override) setValue(0);
    setOverride(!override);
  }

  function reverse() {
    let set = value * -1;
    setValue(set);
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
      <Stack width={150} alignItems={'center'} spacing={1} direction={'column'}>
        <DashboardButton style={{
          zIndex: 2,
          backgroundColor: override ? "#467b88" : "#1A2027", fontSize: 16
        }} onClick={overrideSwap}>Override {name}</DashboardButton>
        <Stack direction={'row'}>
          <Stack direction={'column'} spacing={3}>
            <DisplayBox min={displayMin} max={displayMax} value={value} label={`${type}`}/>
          </Stack>
          <Stack paddingLeft={2} paddingTop={2} alignContent={'center'} direction={'row'} sx={{ height: 300 }} >
            <Slider disabled={!override  || !buttonStatus} step={0.01} min={min} max={max} orientation="vertical" value={value} onChange={handleChange} />
          </Stack>
        </Stack>
        <Stack width={"100%"} spacing={1} direction={'row'} paddingTop={2}>
          <DashboardButton style={{ width:"100%", backgroundColor: buttonStatus && override ? "#467b88" : "#1A2027", fontSize: 12 }} onClick={setSliderState}>{buttonStatus && override ? "On" : "Off"}</DashboardButton>
          <DashboardButton style={{ width:"100%", fontSize: 12}} onClick={reset}>Reset</DashboardButton>
        </Stack>
      </Stack>
    </>
  );
}
