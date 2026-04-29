import { useState, useMemo, useEffect } from "react";
import { Button, Form, Spinner } from "react-bootstrap";
import { FaArrowLeft, FaArrowUp } from "react-icons/fa";
import { PiMicrosoftExcelLogoFill } from "react-icons/pi";
import Swal from "sweetalert2";
import LoaderFullWidth from "@common/LoaderFullWidth";
import { STATUS } from "@utils/constantes-sistema/statusPagos";
import nominaCalculoService from "@services/nominas/nominaCalculo.service";
import { useNavigate } from "react-router-dom";
import { CiCalculator2 } from "react-icons/ci";

export default function AccionesPreNomina({
    exportarExcel,
    can,
    detalleNomina,
    setNewStatus,
    updateJobStatus,
    setShowModalConfirm,
}) {
    const navigate = useNavigate();
    const [showEstatusSelect, setShowEstatusSelect] =
        useState(false);
    const [isUpdating, setIsUpdating] = useState(false);

    // Todas las opciones base
    const estatusOpciones = useMemo(() => STATUS, []);

    // Estatus actual del job
    const currentBusinessStatus =
        detalleNomina?.["job-status"]?.businessJobStatus;

    // Reglas de transición (según tus reglas)
    const ALLOWED_BY_STATUS = {
        PRE_NOMINA: ["VALIDACION", "ARCHIVADO"],
        VALIDACION: [
            "REVISADO_POR_PAGOS_CON_NOTAS",
            "REVISADO_POR_PAGOS_EXITOSAMENTE",
            "ARCHIVADO",
            "PRE_NOMINA",
        ],
        REVISADO_POR_PAGOS_CON_NOTAS: [
            "VALIDACION",
            "ARCHIVADO",
            "PRE_NOMINA",
        ],
        REVISADO_POR_PAGOS_EXITOSAMENTE: [
            "AUTORIZACION",
            "ARCHIVADO",
            "PRE_NOMINA",
        ],
        AUTORIZACION: [
            "DEPOSITO_PAGADO",
            "ARCHIVADO",
            "PRE_NOMINA",
        ],
        REVISION_PAGOS: [
            "REVISADO_POR_PAGOS_EXITOSAMENTE",
            "REVISADO_POR_PAGOS_CON_NOTAS",
            "ARCHIVADO",
            "PRE_NOMINA",
        ],
    };

    // Opciones filtradas según estatus actual
    const opcionesFiltradas = useMemo(() => {
        const allowed =
            ALLOWED_BY_STATUS[currentBusinessStatus];
        if (allowed?.length) {
            return estatusOpciones.filter((op) =>
                allowed.includes(op.value)
            );
        }
        return estatusOpciones; // fallback: todas
    }, [currentBusinessStatus, estatusOpciones]);

    // Estado del select (local a este componente)
    const [selectedStatus, setSelectedStatus] =
        useState("");

    // Asegura que selectedStatus siempre esté dentro de opcionesFiltradas
    useEffect(() => {
        const first = opcionesFiltradas[0]?.value ?? "";
        setSelectedStatus((prev) =>
            opcionesFiltradas.some(
                (op) => op.value === prev
            )
                ? prev
                : first
        );
    }, [opcionesFiltradas]);

    const handleConfirmStatusChange = async () => {
        if (!detalleNomina || !selectedStatus) {
            Swal.fire(
                "Error",
                "No hay datos de nómina o estatus seleccionado.",
                "error"
            );
            return;
        }

        setIsUpdating(true);
        const jobId = detalleNomina["job-status"]?.jobId;
        const totalNetoJob = detalleNomina.empleados.reduce(
            (sum, emp) => sum + emp.totalNeto,
            0
        );

        if (totalNetoJob <= 0) {
            Swal.fire(
                "Información",
                "La nómina no requiere actualización ya que el neto es cero o menor.",
                "info"
            );
            setIsUpdating(false);
            setShowEstatusSelect(false);
            return;
        }
        try {
            const responseTotales =
                await nominaCalculoService.updateStatusForJob(
                    jobId,
                    selectedStatus
                );
            /*const responseConceptos =
                await nominaCalculoService.updateConceptosStatusForJob(
                    jobId,
                    selectedStatus
                );*/
            console.log(responseTotales);
            Swal.fire(
                "¡Éxito!",
                `Se han actualizado el estatus.`,
                "success"
            );
        } catch (error) {
            console.error(
                "Error al actualizar el estatus:",
                error
            );
            const errorMsg =
                error.response?.data?.message ||
                "Ocurrió un error inesperado.";
            Swal.fire(
                "Error",
                `No se pudo actualizar el estatus: ${errorMsg}`,
                "error"
            );
        } finally {
            setIsUpdating(false);
            setShowEstatusSelect(false);
            setNewStatus(selectedStatus);
            updateJobStatus(jobId, selectedStatus);
        }
    };

    return (
        <div>
            {isUpdating && (
                <div className="w-100">
                    <LoaderFullWidth
                        msg={"Espere un momento por favor."}
                    />
                </div>
            )}
            {!isUpdating && (
                <div className="d-flex flex-column align-items-start gap-3">
                    {/* {can("Exportar Excel Aplicar") && ( */}
                    <Button
                        className="pt-1 pb-2 w-100"
                        onClick={exportarExcel}
                    >
                        {"Exportar Excel "}
                        <span
                            style={{
                                fontSize: "1.3rem",
                            }}
                        >
                            <PiMicrosoftExcelLogoFill />
                        </span>
                    </Button>
                    {/* )} */}

                    <div className="d-flex gap-2">
                        <Button
                            onClick={() => {
                                navigate(
                                    "/nomina/registros-calculo"
                                );
                            }}
                        >
                            <span
                                style={{
                                    fontSize: "1.3rem",
                                }}
                                className="me-2"
                            >
                                <FaArrowLeft />
                            </span>
                            <span className="mt-1">
                                {"Regresar"}
                            </span>
                        </Button>
                        {/* {can("Aplicar Nómina") && ( */}
                        <Button
                            className="pt-2 d-flex gap-2 align-items-center"
                            onClick={() =>
                                setShowEstatusSelect(true)
                            }
                        >
                            <span className="mt-1">
                                {"Cambiar Estatus"}
                            </span>
                            <span
                                style={{
                                    fontSize: "1.3rem",
                                }}
                            >
                                <FaArrowUp />
                            </span>
                        </Button>
                        {/* )} */}
                        {(detalleNomina["job-status"]
                            .businessJobStatus ===
                            "PRE_NOMINA" ||
                            detalleNomina["job-status"]
                                .businessJobStatus ===
                                "REVISADO_POR_PAGOS_CON_NOTAS") && (
                            <Button
                                className="pt-2 px-4 d-flex gap-2 align-items-center"
                                onClick={() =>
                                    setShowModalConfirm(
                                        true
                                    )
                                }
                            >
                                <span className="mt-2">
                                    {"Recalcular"}
                                </span>
                                <span
                                    style={{
                                        fontSize: "1.8rem",
                                    }}
                                >
                                    <CiCalculator2 />
                                </span>
                            </Button>
                        )}
                    </div>
                    {showEstatusSelect && (
                        <AccionesCambiarEstatus
                            setSelectedStatus={
                                setSelectedStatus
                            }
                            selectedStatus={selectedStatus}
                            opcionesFiltradas={
                                opcionesFiltradas
                            }
                            isUpdating={isUpdating}
                            handleConfirmStatusChange={
                                handleConfirmStatusChange
                            }
                            setShowEstatusSelect={
                                setShowEstatusSelect
                            }
                        />
                    )}
                </div>
            )}
        </div>
    );
}

function AccionesCambiarEstatus({
    setSelectedStatus,
    selectedStatus,
    opcionesFiltradas,
    isUpdating,
    handleConfirmStatusChange,
    setShowEstatusSelect,
}) {
    return (
        <div className="d-flex flex-column gap-2 mt-2 p-3 border border-2 rounded w-100">
            <Form.Select
                aria-label="Seleccionar estatus"
                value={selectedStatus}
                onChange={(e) =>
                    setSelectedStatus(e.target.value)
                }
            >
                {opcionesFiltradas.map((opcion) => (
                    <option
                        key={opcion.value}
                        value={opcion.value}
                    >
                        {opcion.label}
                    </option>
                ))}
            </Form.Select>

            <div className="d-flex gap-2 justify-content-end mt-2">
                <Button
                    className="w-100"
                    variant="secondary"
                    onClick={() =>
                        setShowEstatusSelect(false)
                    }
                >
                    Cancelar
                </Button>
                <Button
                    className="w-100"
                    variant="primary"
                    onClick={handleConfirmStatusChange}
                    disabled={isUpdating}
                >
                    {isUpdating ? (
                        <Spinner
                            as="span"
                            animation="border"
                            size="sm"
                            role="status"
                            aria-hidden="true"
                        />
                    ) : (
                        "Confirmar"
                    )}
                </Button>
            </div>
        </div>
    );
}
