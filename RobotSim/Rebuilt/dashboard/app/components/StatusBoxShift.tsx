import { Box, Paper, Stack, styled } from "@mui/material";
import { ThreeSixtyOutlined } from "@mui/icons-material";
import { Gauge } from '@mui/x-charts/Gauge';

const Item = styled(Paper)(({ theme }) => ({
    backgroundColor: theme.palette.mode === 'dark' ? '#1A2027' : '#fff',
    ...theme.typography.body2,
    padding: theme.spacing(2),
    textAlign: 'center',
    color: theme.palette.text.secondary,
}));


export default function DisplayBox(props: {
    label: string,
    isTrue: boolean
    flashing: boolean
}) {
    return <Stack alignItems={'center'} direction={'column'} width={"100%"} spacing={1}>
        <Item sx={{ textAlign: "center", width: '100%', fontSize: 30, animation: props.flashing ? "flash 1s infinite" : "solid", "@keyframes flash": {
          "0%": { opacity: 1 },
          "50%": { opacity: 0 },
          "100%": { opacity: 1 }
        }, backgroundColor: props.isTrue ? "#0dad42" : "#ee1919" }}>{props.label}
        </Item>
    </Stack>
}
