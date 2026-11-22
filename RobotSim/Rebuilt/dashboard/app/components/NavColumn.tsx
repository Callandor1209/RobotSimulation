import { Grid, ListItemButton, ListItemIcon, ListItemText, Divider, List } from "@mui/material";
import SmartToyOutlinedIcon from '@mui/icons-material/SmartToyOutlined';
import SportsEsportsOutlinedIcon from '@mui/icons-material/SportsEsportsOutlined';
import RefreshIcon from '@mui/icons-material/Refresh';
import Computer from '@mui/icons-material/Computer';
import AltRouteIcon from '@mui/icons-material/AltRoute';
import { ToggleOnOutlined } from "@mui/icons-material";
import { Connection } from "../Types";
import ToggleOnIcon from '@mui/icons-material/ToggleOn';
import SettingsApplicationsSharpIcon from '@mui/icons-material/SettingsApplicationsSharp';

interface NavColumnProps {
  selectedTab: string,
  handleTabClick: (tab: string) => void,
  resetDashboard: () => void,
  connection: Connection,
  changeConnection: () => void
}

export default function NavColumn(props: NavColumnProps) {
  function getIcon() {
    if (props.connection === "Simulation") {
      return <Computer />;
    } else {
      return <SmartToyOutlinedIcon />;
    }
  }


  return (
    <Grid size={{ xs: 2, sm: 2, md: 2 }}>
      <ListItemButton selected={props.selectedTab == "Autonomous"} onClick={() => props.handleTabClick("Autonomous")}>
        <ListItemIcon>
          <SmartToyOutlinedIcon />
        </ListItemIcon>
        <ListItemText primary="Autonomous" />
      </ListItemButton>
      <Divider sx={{ my: 1 }} />
      <ListItemButton selected={props.selectedTab == "Teleop"} onClick={() => props.handleTabClick("Teleop")}>
        <ListItemIcon>
          <SportsEsportsOutlinedIcon />
        </ListItemIcon>
        <ListItemText primary="Teleop" />
      </ListItemButton>
      <Divider sx={{ my: 1 }} />
      <ListItemButton selected={props.selectedTab == "Override"} onClick={() => props.handleTabClick("Override")}>
        <ListItemIcon>
          <ToggleOnIcon />
        </ListItemIcon>
        <ListItemText primary="Override" />
      </ListItemButton>
      <Divider sx={{ my: 1 }} />
      <ListItemButton selected={props.selectedTab == "Manual"} onClick={() => props.handleTabClick("Manual")}>
        <ListItemIcon>
          <SettingsApplicationsSharpIcon />
        </ListItemIcon>
        <ListItemText primary="Manual" />
      </ListItemButton>
      <Divider sx={{ my: 1 }} />
      <ListItemButton onClick={() => props.resetDashboard()}>
        <ListItemIcon>
          <RefreshIcon />
        </ListItemIcon>
        <ListItemText primary="Refresh" />
      </ListItemButton>
      <Divider sx={{ my: 1 }} />
      <ListItemButton onClick={() => props.changeConnection()}>
        <ListItemIcon>
          {getIcon()}
        </ListItemIcon>
        <ListItemText primary={props.connection} />
        <ListItemIcon>
          <AltRouteIcon />
        </ListItemIcon>
      </ListItemButton>
    </Grid>
  )
}