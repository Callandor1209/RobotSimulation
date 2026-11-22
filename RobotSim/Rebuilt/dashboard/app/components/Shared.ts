import { useEffect, useState } from 'react';
import { createTheme } from '@mui/material/styles';
import { NetworkTables, NetworkTablesTopic, NetworkTablesTypeInfo, NetworkTablesTypes } from 'ntcore-ts-client';

export const darkTheme = createTheme({
  palette: {
    mode: 'dark',
  },
});

export const COLOR_GREEN = '#4caf50';
export const COLOR_RED = '#b71c1c';

export function usePubSub<T extends NetworkTablesTypes>(ntCore: NetworkTables | undefined, connected: boolean, path: string, typeInfo: NetworkTablesTypeInfo, defaultValue: T): [T, (value: T) => void] {
  
  const [valueFromLocal, setValueFromLocal] = useState<T>(defaultValue);
  const [valueFromRobot, setValueFromRobot] = useState<T>(defaultValue);
  const [publisherI, setPublisher] = useState<NetworkTablesTopic<T> | undefined>();
  let hasLoadedNTCore = false;


  useEffect(() => {
    if (ntCore !== undefined) {
      if (hasLoadedNTCore || connected == false) {
        return;
      }
      hasLoadedNTCore = true;
      const pubPath = "/ReactDash/FromDashboard" + path;
      const subPath = "/ReactDash/FromRobot" + path;
      const publisher = ntCore.createTopic<T>(pubPath, typeInfo, defaultValue);
      publisher.publish();
      setPublisher(publisher);
      ntCore.createTopic<T>(subPath, typeInfo)
        .subscribe((value: T | null) => {
          let val = value ?? defaultValue;
          setValueFromRobot(val);
        });
    }
  }, [ntCore]);

  const setValue = (value: T) => {
    setValueFromLocal(value);
    if (publisherI !== undefined) publisherI.setValue(value);
  }

  return [connected ? valueFromRobot : valueFromLocal, setValue];
}