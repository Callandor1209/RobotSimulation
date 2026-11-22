import { Grid, Stack, styled } from '@mui/system';
import React, { useEffect, useState } from 'react'
import { NetworkTablesTypeInfos } from 'ntcore-ts-client';
import { COLOR_GREEN, COLOR_RED, usePubSub } from './Shared';
import NetworkTableTabProps from './NetworkTableTabProps';
import StatusBox from './StatusBox';
import DashboardButton from './DashboardButton';
import StatusBoxShift from './StatusBoxShift';
import UndoIcon from '@mui/icons-material/Undo';
import TeleButton from './TeleButton';
import ReplayIcon from '@mui/icons-material/Replay';
import LooksIcon from '@mui/icons-material/Looks';
import { Button, Paper } from '@mui/material';

export default function TeleoperatedTab(props: NetworkTableTabProps) {

  const Item = styled(Paper)(({ theme }) => ({
    backgroundColor: theme.palette.mode === 'dark' ? '#1A2027' : '#fff',
    ...theme.typography.body2,
    padding: theme.spacing(2),
    textAlign: 'center',
    color: theme.palette.text.secondary,
  }));

  const { visible, NT_CORE, connected } = props;
  const [turretOn, setTurretOn] = usePubSub<boolean>(NT_CORE, connected, "/Teleop/turretOn", NetworkTablesTypeInfos.kBoolean, true);
  const [hood, setHood] = usePubSub<boolean>(NT_CORE, connected, "/Teleop/hood", NetworkTablesTypeInfos.kBoolean, true);
  const [backup, setBackup] = usePubSub<boolean>(NT_CORE, connected, "/Teleop/backup", NetworkTablesTypeInfos.kBoolean, false);
  const [turn, setTurn] = usePubSub<boolean>(NT_CORE, connected, "/Teleop/turnOn", NetworkTablesTypeInfos.kBoolean, true);
  const [shootAuto, setShootAuto] = usePubSub<boolean>(NT_CORE, connected, "/Teleop/shootAutoOn", NetworkTablesTypeInfos.kBoolean, true);
  const [brownout, setBrownout] = usePubSub<boolean>(NT_CORE, connected, "/Teleop/brownoutDrive", NetworkTablesTypeInfos.kBoolean, false);
  const [intake, setIntakeExtend] = usePubSub<boolean>(NT_CORE, connected, "/Teleop/intakeExtend", NetworkTablesTypeInfos.kBoolean, false);


  return (
    <React.Fragment>
      <Stack sx={{ textAlign: "center", width: "100%" }} direction="row" spacing={2}>
        <Stack sx={{ textAlign: "center", width: "30%" }} direction="column" spacing={2}>
          <StatusBox label="Intake Running" isTrue={props.intake}></StatusBox>
          <StatusBox label={"Shoot Offset: " + props.shootOffset} isTrue={props.shootOffset != 0}></StatusBox>
          <StatusBox label={"Hood Offset: " + props.hoodOffset} isTrue={props.hoodOffset != 0}></StatusBox>
          <StatusBox label={"Turret Offset: " + props.turretOffset} isTrue={props.turretOffset != 0}></StatusBox>
          <StatusBox label={(props.currentZone.length > 0) ? props.currentZone : "NONE_ZONE"} isTrue={props.currentZone.length > 0}></StatusBox>
          <StatusBoxShift label={props.currentShift + " " + props.timeLeft} isTrue={props.currentShift != "INACTIVE"} flashing={props.timeLeft < 5 && props.timeLeft > -1}></StatusBoxShift>
        </Stack>
        <Stack direction="row" paddingTop={2} paddingLeft={6} spacing={10}>
          <Stack direction="row" spacing={6}>

            <Stack direction="column" spacing={4}>
              <Stack>
                <p>Turret Automation</p>
                <Button
                  onClick={() => setTurretOn(!turretOn)}
                  style={{
                    backgroundColor: turretOn ? "#956b03" : "#272b33",
                    fontSize: 150,
                    fontWeight: 'bolder',
                    color: '#FFFFFF',
                    padding: '6px 6px',
                    width: '150px',
                    height: '150px',
                    lineHeight: 1.5
                  }}>
                  <img src="/turret.png" alt="turret" color='#FFFFFF' />
                </Button>
              </Stack>
              <Stack>
                <p>Backup Position</p>
                <Button
                  onClick={() => setBackup(!backup)}
                  style={{
                    backgroundColor: backup ? "#956b03" : "#272b33",
                    fontSize: 200,
                    fontWeight: 'bolder',
                    color: '#FFFFFF',
                    padding: '6px 6px',
                    width: '150px',
                    height: '150px',
                    lineHeight: 1.5
                  }}>
                  <img src="/hoodWhite.png" alt="hood" color='#FFFFFF' />
                </Button>
              </Stack>
            </Stack>

            <Stack direction={'column'} spacing={4}>
              <Stack>
                <p>Hood Automation</p>
                <Button
                  onClick={() => setHood(!hood)}
                  style={{
                    backgroundColor: hood ? "#956b03" : "#272b33",
                    fontSize: 200,
                    fontWeight: 'bolder',
                    color: '#FFFFFF',
                    padding: '6px 6px',
                    width: '150px',
                    height: '150px',
                    lineHeight: 1.5
                  }}>
                  <img src="/hoodWhite.png" alt="hood" color='#FFFFFF' />
                </Button>
              </Stack>
              <Stack>
                <p>Intake Override</p>
                <Button
                  onClick={() => setIntakeExtend(!intake)}
                  style={{
                    backgroundColor: intake ? "#956b03" : "#272b33",
                    fontSize: 200,
                    fontWeight: 'bolder',
                    color: '#FFFFFF',
                    padding: '6px 6px',
                    width: '150px',
                    height: '150px',
                    lineHeight: 1.5
                  }}>
                  <img src="/hoodWhite.png" alt="hood" color='#FFFFFF' />
                </Button>
              </Stack>
            </Stack>
            <Stack direction={'column'} spacing={4}>
              <Stack>
                <p>Shooter Automation</p>
                <Button
                  onClick={() => setShootAuto(!shootAuto)}
                  style={{
                    backgroundColor: shootAuto ? "#956b03" : "#272b33",
                    fontSize: 150,
                    fontWeight: 'bolder',
                    color: '#FFFFFF',
                    padding: '6px 6px',
                    width: '150px',
                    height: '150px',
                    lineHeight: 1.5
                  }}>
                  <img src="/shooter.png" alt="shooter" color='#FFFFFF' />
                </Button>
              </Stack>

              <Stack>
                <p>Brownout Drive</p>
                <Button
                  onClick={() => setBrownout(!brownout)}
                  style={{
                    backgroundColor: brownout ? "#956b03" : "#272b33",
                    fontSize: 200,
                    fontWeight: 'bolder',
                    color: '#FFFFFF',
                    padding: '6px 6px',
                    width: '150px',
                    height: '150px',
                    lineHeight: 1.5
                  }}>
                  <img src="/hoodWhite.png" alt="hood" color='#FFFFFF' />
                </Button>
              </Stack>
            </Stack>
            <Stack>
              <p>Turn Protector</p>
              <Button
                onClick={() => setTurn(!turn)}
                style={{
                  backgroundColor: turn ? "#956b03" : "#272b33",
                  fontSize: 200,
                  fontWeight: 'bolder',
                  color: '#FFFFFF',
                  padding: '6px 6px',
                  width: '150px',
                  height: '150px',
                  lineHeight: 1.5
                }}>
                <img src="/driveChassis.png" alt="drive" color='#FFFFFF' />
              </Button>
            </Stack>

          </Stack>


        </Stack>
      </Stack>
    </React.Fragment >
  );
}
