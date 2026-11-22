import { Stack } from "@mui/material";
import StandardSizeButton from "./StandardSizedButton";
import { MouseEventHandler } from "react";
import { COLOR_GREEN } from "./Shared";
import { Button, styled } from "@mui/material";

export default function OverrideComponent(props: {
    label: string,
    callback: MouseEventHandler<HTMLButtonElement>,
    toggledOn: boolean,
    icon: any,
    iconDisabled?: any

    //  <p style={{ textAlign: 'center', fontSize: 16 }}>{props.label}</p>
}) {
    return <Stack direction={'column'} spacing={2}>
        
        <Button
            onClick={props.callback}
            style={{
                backgroundColor: props.toggledOn ? "#eaa906" : "#272b33",
                fontSize: 150,
                fontWeight: 'bolder',
                color: '#FFFFFF',
                padding: '6px 6px',
                width: '200px',
                height: '200px',
                lineHeight: 1.5
            }}>
            {props.icon}
        </Button>
    </Stack>
}