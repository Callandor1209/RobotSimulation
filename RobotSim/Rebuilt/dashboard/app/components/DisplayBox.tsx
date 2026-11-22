import { Box, Stack } from "@mui/material";
import { ThreeSixtyOutlined } from "@mui/icons-material";
import { Gauge } from '@mui/x-charts/Gauge';


export default function DisplayBox(props: {
    label: string,
    value: number
    min: number
    max: number
}) {
    return <Stack alignItems={'center'} direction={'column'} width={80} spacing={1}>
        <p style={{ textAlign: 'center' }}>{props.label}</p>
        <Gauge width={100} height={100} value={props.value} valueMin={props.min} valueMax={props.max}>
        </Gauge>
    </Stack>
}
