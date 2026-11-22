import { Stack } from "@mui/material";
import StandardSizeButton from "./StandardSizedButton";
import { MouseEventHandler } from "react";
import { COLOR_GREEN } from "./Shared";

export default function OverrideComponent(props: {
    label: string,
    callback: MouseEventHandler<HTMLButtonElement>,
    toggledOn: boolean,
    icon: any,
    iconDisabled?: any
}) {
    return <Stack direction={'column'} width={80} spacing={1}>
    <p style={{textAlign: 'center'}}>{props.label}</p>
    <StandardSizeButton 
      onClick={props.callback}
      style={{backgroundColor: props.toggledOn ? COLOR_GREEN : "#272b33"}}>
      {props.toggledOn ? props.icon : (props.iconDisabled ?? props.icon)}
    </StandardSizeButton>
  </Stack>
}