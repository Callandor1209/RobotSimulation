import { useEffect, useState } from "react";
import { NetworkTables, NetworkTablesTypeInfo, NetworkTablesTypeInfos, NetworkTablesTypes } from "ntcore-ts-client";
import { Stack } from "@mui/system";;
import { PrecisionManufacturingOutlined, AutoFixOffOutlined, AutoFixHighOutlined } from "@mui/icons-material";
import OverrideComponent from "./OverrideComponent";
import { usePubSub } from "./Shared";
import RotateRightIcon from '@mui/icons-material/RotateRight';
import LooksIcon from '@mui/icons-material/Looks';
import DashboardButton from "./DashboardButton";


interface ManualTabProps {
    visible: boolean,
    NT_CORE: NetworkTables | undefined,
    connected: boolean
    intake: boolean
}

export default function ManualTab(props: ManualTabProps) {
    const { visible, NT_CORE, connected } = props;

    const [shiftOverride, setShiftOverride] = usePubSub<boolean>(NT_CORE, connected, "/Teleop/shiftOverride", NetworkTablesTypeInfos.kBoolean, false);
    const [shift, setShift] = usePubSub<string>(NT_CORE, connected, "/Teleop/shift", NetworkTablesTypeInfos.kString, "T");
    const [turretOverride, setTurretOverride] = usePubSub<boolean>(NT_CORE, connected, "/Teleop/turretOverride", NetworkTablesTypeInfos.kBoolean, false);
    const [turret, setTurret] = usePubSub<string>(NT_CORE, connected, "/Teleop/turretMode", NetworkTablesTypeInfos.kString, "G");

    const [zoneOverride, setZoneOverride] = usePubSub<boolean>(NT_CORE, connected, "/Teleop/zoneOverride", NetworkTablesTypeInfos.kBoolean, false);
    const [zone, setZone] = usePubSub<string>(NT_CORE, connected, "/Teleop/zone", NetworkTablesTypeInfos.kString, "A");
    const [intakeLimitOverride, setIntakeLimitOverride] = usePubSub<boolean>(NT_CORE, connected, "/Teleop/intakeLimitOverride", NetworkTablesTypeInfos.kBoolean, false);
    const [hoodLimitOverride, setHoodLimitOverride] = usePubSub<boolean>(NT_CORE, connected, "/Teleop/hoodLimitOverride", NetworkTablesTypeInfos.kBoolean, false);
    const [turretLimitOverride, setTurretLimitOverride] = usePubSub<boolean>(NT_CORE, connected, "/Teleop/turretLimitOverride", NetworkTablesTypeInfos.kBoolean, false);
    const [mechanismAutomationOverride, setMechanismAutomationOverride] = usePubSub<boolean>(NT_CORE, connected, "/Teleop/mechanismAutoOverride", NetworkTablesTypeInfos.kBoolean, false);
    return (
        <>
        <Stack direction="column">
            <Stack direction="row" spacing={2}>
                <OverrideComponent label={"Intake Override"} callback={() => setIntakeLimitOverride(!intakeLimitOverride)} toggledOn={intakeLimitOverride} icon={<PrecisionManufacturingOutlined fontSize='large' />} />
                <OverrideComponent label={"Hood Override"} callback={() => setHoodLimitOverride(!hoodLimitOverride)} toggledOn={hoodLimitOverride} icon={<LooksIcon fontSize='large' />} />
                <OverrideComponent label={"Turret Override"} callback={() => setTurretLimitOverride(!turretLimitOverride)} toggledOn={turretLimitOverride} icon={<RotateRightIcon fontSize='large' />} />
                <OverrideComponent label={"Mechanism Automation"} callback={() => setMechanismAutomationOverride(!mechanismAutomationOverride)} toggledOn={mechanismAutomationOverride} icon={<AutoFixOffOutlined fontSize='large' />} iconDisabled={<AutoFixHighOutlined fontSize='large' />} />
            </Stack>



            <Stack justifyContent="center" paddingTop={5} spacing={2} direction="row" style={{}}>
                <Stack direction="column" spacing={2}>
                    <p>Shift Override</p>
                    <Stack direction={'row'}>
                        <DashboardButton
                            onClick={() => setShiftOverride(!shiftOverride)}
                            style={{
                                width: "100%",
                                backgroundColor: shiftOverride ? '#468292' : "#272b33",
                            }}>
                            Override
                        </DashboardButton>
                    </Stack>
                    <Stack direction="column">
                        <Stack spacing={2} sx={{ width: "100%" }} direction={'row'}>
                            <DashboardButton
                                onClick={() => setShift("T")}
                                style={{
                                    backgroundColor: shift == "T" ? '#468292' : "#272b33",
                                }}>
                                Tran.
                            </DashboardButton>
                            <Stack spacing={2} direction={'row'}>
                                <DashboardButton
                                    onClick={() => setShift("A")}
                                    style={{
                                        backgroundColor: shift == "A" ? '#468292' : "#272b33",
                                    }}>
                                    Act.
                                </DashboardButton>
                                <DashboardButton
                                    onClick={() => setShift("I")}
                                    style={{
                                        backgroundColor: shift == "I" ? '#468292' : "#272b33",
                                    }}>
                                    Ina.
                                </DashboardButton>
                                <DashboardButton
                                    onClick={() => setShift("E")}
                                    style={{
                                        backgroundColor: shift == "E" ? '#468292' : "#272b33",
                                    }}>
                                    End.
                                </DashboardButton>
                            </Stack>
                        </Stack>
                    </Stack>
                </Stack>
                <Stack direction="column" spacing={2}>
                    <p>Turret Override</p>
                    <Stack direction={'row'}>
                        <DashboardButton
                            onClick={() => setTurretOverride(!turretOverride)}
                            style={{
                                width: "100%",
                                backgroundColor: turretOverride ? '#468292' : "#272b33",
                            }}>
                            Override
                        </DashboardButton>
                    </Stack>
                    <Stack spacing={2} direction={'row'} sx={{ width: "100%" }}>
                        <DashboardButton
                            onClick={() => setTurret("G")}
                            style={{
                                width: "25%",
                                backgroundColor: turret == "G" ? '#468292' : "#272b33",
                            }}>
                            Goal
                        </DashboardButton>
                        <DashboardButton
                            onClick={() => setTurret("F")}
                            style={{
                                width: "25%",
                                backgroundColor: turret == "F" ? '#468292' : "#272b33",
                            }}>
                            Feed
                        </DashboardButton>
                    </Stack>
                </Stack>
                <Stack direction="column" spacing={2}>
                    <p>Zone Override</p>
                    <Stack direction={'row'}>
                        <DashboardButton
                            onClick={() => setZoneOverride(!zoneOverride)}
                            style={{
                                width: "100%",
                                backgroundColor: zoneOverride ? '#468292' : "#272b33",
                            }}>
                            Override
                        </DashboardButton>
                    </Stack>
                    <Stack spacing={2} direction={'row'} sx={{ width: "100%" }}>
                        <DashboardButton
                            onClick={() => setZone("A")}
                            style={{
                                width: "50%",
                                backgroundColor: zone == "A" ? '#468292' : "#272b33",
                            }}>
                            Alliance
                        </DashboardButton>
                        <DashboardButton
                            onClick={() => setZone("N")}
                            style={{
                                width: "50%",
                                backgroundColor: zone == "N" ? '#468292' : "#272b33",
                            }}>
                            Neutral
                        </DashboardButton>
                    </Stack>
                </Stack>
            </Stack>
            </Stack>
        </>
    );
}



