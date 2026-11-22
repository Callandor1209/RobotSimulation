import { NetworkTables } from "ntcore-ts-client";

export default interface TeleopTabProps {
    visible: boolean,
    NT_CORE: NetworkTables | undefined,
    connected: boolean
    intake: boolean
    currentZone: string
    currentShift: string 
    timeLeft: number
    firstShift: string
    hoodPosition: number
    shootOffset: number
    hoodOffset: number
    turretOffset: number
}