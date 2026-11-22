import "../globals.css";
import { styled } from '@mui/material/styles';
import { Grid, Paper, Stack } from '@mui/material';
import SportsEsportsOutlinedIcon from '@mui/icons-material/SportsEsportsOutlined';
import PowerOffIcon from '@mui/icons-material/PowerOff';
import PowerIcon from '@mui/icons-material/Power';
import CameraAltOutlined from '@mui/icons-material/CameraAltOutlined';


import { COLOR_GREEN, COLOR_RED, darkTheme } from './Shared';

const Item = styled(Paper)(({ theme }) => ({
  backgroundColor: theme.palette.mode === 'dark' ? '#1A2027' : '#fff',
  ...theme.typography.body2,
  padding: theme.spacing(2),
  textAlign: 'center',
  color: theme.palette.text.secondary,
}));

const matchTimeFormatter = new Intl.NumberFormat('en-US', { maximumFractionDigits: 0 });

interface StatusBarProps {
  transition: boolean
  connected: boolean,
  alliance: string,
  driverStation: number,
  joystick0: boolean,
  joystick1: boolean,
  joystick2: boolean,
  matchTime: number,
  cameraFL: boolean,
  cameraFR: boolean,
  cameraBL: boolean,
  cameraBR: boolean,
  cameraTrack: boolean,
}

export default function StatusBar(props: StatusBarProps) {
  const { transition, connected, alliance, driverStation, joystick0, joystick1, joystick2, matchTime } = props;

  let allianceColor = '#808080'
  switch (alliance) {
    case "Blue":
      allianceColor = '#1565c0'
      break;
    case "Red":
      allianceColor = '#ff1744'
      break;
    default:
  }

  return (
    <Grid size={{ xs: 9, sm: 9, md: 9 }}>
      <Stack direction="row" alignItems="stretch" justifyContent="space-evenly" spacing={2}>
        <Item key="alliance" sx={{ width: '70%', fontSize: '2rem', backgroundColor: allianceColor }}>
          {alliance}
        </Item>
        <Item key="dstation" sx={{ width: '100%', fontSize: '2rem' }}>
          DS: {driverStation}
        </Item>
        <Item key="controllers" sx={{ padding: '0px', width: '80%' }}>
          <SportsEsportsOutlinedIcon sx={{ fontSize: '5rem', color: joystick0 ? COLOR_GREEN : COLOR_RED }} />
          <SportsEsportsOutlinedIcon sx={{ fontSize: '5rem', color: joystick2 ? COLOR_GREEN : COLOR_RED }} />
        </Item>
        <Item key="cameras" sx={{ padding: '0px', width: '30%', alignContent: "center"
        }}>
          <Stack direction="row">
            <Stack direction="column">
              <CameraAltOutlined sx={{ padding: '5px', fontSize: '2.6rem', color: props.cameraFL ? COLOR_GREEN : COLOR_RED }} />
              <CameraAltOutlined sx={{ padding: '5px', fontSize: '2.6rem', color: props.cameraBL ? COLOR_GREEN : COLOR_RED }} />
            </Stack>
            <Stack direction="column">
              <CameraAltOutlined sx={{ padding: '5px', fontSize: '2.6rem', color: props.cameraFR ? COLOR_GREEN : COLOR_RED }} />
              <CameraAltOutlined sx={{ padding: '5px', fontSize: '2.6rem', color: props.cameraBR ? COLOR_GREEN : COLOR_RED }} />
            </Stack>
          </Stack>
        </Item>
        <Item key="connected">{connected ? <PowerIcon sx={{ fontSize: '3rem', color: COLOR_GREEN }} /> : <PowerOffIcon sx={{ fontSize: '3rem', color: COLOR_RED }} />}</Item>
        <Item key="time" sx={{ fontSize: '3rem', width: '50%', padding: '5px' }}>
          {connected ? matchTimeFormatter.format(matchTime) : (<span style={{ color: COLOR_RED }}>!</span>)}
        </Item>
      </Stack>
    </Grid >
  )
}