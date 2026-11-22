import React from 'react';
import { FormControlLabel, Grid, Radio, RadioGroup, Stack, TextField } from '@mui/material';
import WarningIcon from '@mui/icons-material/Warning';
import CheckBoxIcon from '@mui/icons-material/CheckBox';

import { COLOR_GREEN, COLOR_RED, darkTheme } from './Shared';

interface AutonomousTabProps {
  selectedAuto: string,
  autoOptions: string[],
  autoDelay: number,
  selectedAutoFromRobot: string,
  autoDelayFromRobot: number,
  handleRadioChange: (event: React.ChangeEvent<HTMLInputElement>) => void,
  handleAutoDelayChange: (delay: number) => void,
}

export default function AutonomousTab(props: AutonomousTabProps) {
  const { selectedAuto, autoOptions, autoDelay, selectedAutoFromRobot, autoDelayFromRobot, handleRadioChange, handleAutoDelayChange } = props;

  return (
    <>
      <Grid size={{ xs: 5, sm: 5, md: 5 }}>
        <RadioGroup
          value={selectedAuto}
          onChange={handleRadioChange}
        >
          {autoOptions.map((option, _) => (
            <FormControlLabel value={option} control={<Radio />} label={option} slotProps={{ typography: { fontSize: '1.3rem' } }} />
          ))}
        </RadioGroup>
      </Grid>
      <Grid size={{ xs: 4, sm: 4, md: 4 }}>
        <TextField
          fullWidth
          disabled
          label="Dashboard Selected Autonomous"
          value={selectedAuto}
          sx={{ marginBottom: darkTheme.spacing(2) }}
          slotProps={{ input: { sx: { fontSize: '2rem' } } }}
        />
        {selectedAuto === selectedAutoFromRobot
          ? <CheckBoxIcon sx={{ fontSize: 50, color: COLOR_GREEN }} />
          : <WarningIcon sx={{ fontSize: 50, color: COLOR_RED }} />
        }
        <TextField
          fullWidth
          disabled
          label="Robot Selected Autonomous"
          value={selectedAutoFromRobot}
          sx={{ marginTop: darkTheme.spacing(2) }}
          slotProps={{ input: { sx: { fontSize: '2rem' } } }}
        />
        <Stack direction={"row"} spacing={2} alignItems={"center"} marginTop={4}>
          <TextField
            fullWidth
            label="Auto Delay (Seconds)"
            defaultValue={0}
            slotProps={{ input: { sx: { fontSize: '2rem' } } }}
            onChange={(e) => handleAutoDelayChange(Number(e.currentTarget.value))} />
          {autoDelay === autoDelayFromRobot
            ? <CheckBoxIcon sx={{ fontSize: 50, color: COLOR_GREEN }} />
            : <WarningIcon sx={{ fontSize: 50, color: COLOR_RED }} />
          }
        </Stack>
      </Grid>
    </>
  );
}