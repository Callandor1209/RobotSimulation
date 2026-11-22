import { useEffect, useState } from "react";
import { NetworkTables, NetworkTablesTypeInfo, NetworkTablesTypeInfos, NetworkTablesTypes } from "ntcore-ts-client";
import NetworkTableTabProps from "./NetworkTableTabProps";
import ManualSegment from "./ManualSegment";
import { Stack } from "@mui/system";
import ManualSegmentDRIVE from "./ManualSegmentDRIVE";
import StatusBox from "./StatusBox";

interface ManualTabProps {
  visible: boolean,
  NT_CORE: NetworkTables | undefined,
  connected: boolean
  intake: boolean
  currentHood: string,
  currentShoot: string
}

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

export default function ManualTab(props: ManualTabProps) {
  const { visible, NT_CORE, connected } = props;
  return (
    <>
      <Stack direction={'row'} spacing={10}>
        <ManualSegment NT_CORE={NT_CORE}
          connected={connected}
          name={"Shot"}
          type={"Speed"}
          link={"shootSpeed"}
          min={-10}
          max={90}
          displayMin={-10}
          displayMax={90} />
        <ManualSegment NT_CORE={NT_CORE}
          connected={connected}
          name={"Hood"}
          type={"Position"}
          link={"hoodPosition"}
          min={0}
          max={1}
          displayMin={0}
          displayMax={1} />
      </Stack>
      {/* 
      <ManualSegmentDRIVE NT_CORE={NT_CORE}
        connected={connected}
        name={"Drive"}
        type={"M/S"}
        link={"driveSpeed"}
        min={-10}
        max={10}
        displayMin={0}
        displayMax={10} /> */}

      <Stack width={"25%"} paddingLeft={5} spacing={5} direction={"row"}>
        <Stack spacing={2} width={"50%"}>
          <p>Hood Position</p>
          <StatusBox label={props.currentHood != null ? props.currentHood : "0"} isTrue={false}></StatusBox>
        </Stack>
        <Stack spacing={2} width={"50%"}>
          <p>Shoot Position</p>
          <StatusBox label={props.currentShoot != null ? props.currentShoot : "0"} isTrue={false}></StatusBox>
        </Stack>
      </Stack>
    </>
  );
}



