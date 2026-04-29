import {
    Modal,
    Button,
    Spinner,
    Alert,
} from "react-bootstrap";
import { loadHook } from "@utils/lattice-design";
import nominaCalculoService from "@services/nominas/nominaCalculo.service";
import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import { FaInfo } from "react-icons/fa6";
import prenominaService from "@services/nominas/prenomina";

export default function ModalConfirmarRecalculo({
    showModalConfirm,
    setShowModalConfirm,
    jobID,
    lote,
    detalleNomina,
}) {
    const [isUpdating, setIsUpdating] = useState(false);
    const navigate = useNavigate();
    const [theme] = loadHook("useTheme");

    const handleRecalcularNomina = async () => {
        // console.log(jobID);
        setIsUpdating(true);
        if (lote.seleccionados.length === 0) {
            nominaCalculoService
                .recalcularNomina(jobID)
                .then((response) => {
                    console.log(response);
                    setTimeout(() => {
                        navigate(
                            "/nomina/registros-calculo"
                        );
                    }, 1000);
                })
                .finally(() => {
                    setIsUpdating(false);
                });
        } else {
            const seleccionados =
                detalleNomina.empleados.filter((_, index) =>
                    lote.seleccionados.includes(index)
                );
            let payload = seleccionados.map((empleado) => ({
                idEmpleado: empleado.empleadoId,
                idPlaza: empleado.plazaId,
            }));
            payload = {
                empleados: payload,
            };
            console.log(jobID, payload);

            prenominaService
                .recalcularNominaParcial(jobID, payload)
                .then((response) => {
                    console.log(response);
                    setTimeout(() => {
                        navigate(
                            "/nomina/registros-calculo"
                        );
                    }, 1000);
                })
                .finally(() => {
                    setIsUpdating(false);
                });
        }
    };

    return (
        <Modal
            show={showModalConfirm}
            onHide={() => setShowModalConfirm(false)}
            centered
        >
            <Modal.Header closeButton>
                <p className="fw-bold mb-0">
                    {"Aplicar Recalculo"}
                </p>
            </Modal.Header>
            <Modal.Body className="px-4 py-4">
                {lote.seleccionados.length === 0 && (
                    <AdvertenciaLoteVacio />
                )}
                {lote.seleccionados.length > 0 && (
                    <InformacionLote lote={lote} />
                )}
            </Modal.Body>
            <Modal.Footer>
                {isUpdating && (
                    <div className="d-flex w-100 justify-content-center my-2">
                        <Spinner
                            animation="border"
                            size="md"
                            role="status"
                            aria-hidden="true"
                            className={`text-${theme}`}
                        />
                    </div>
                )}
                {!isUpdating && (
                    <>
                        <Button
                            variant="secondary"
                            onClick={() =>
                                setShowModalConfirm(false)
                            }
                        >
                            {"Cancelar"}
                        </Button>
                        <Button
                            variant="primary"
                            onClick={() =>
                                handleRecalcularNomina()
                            }
                        >
                            {"Confirmar"}
                        </Button>
                    </>
                )}
            </Modal.Footer>
        </Modal>
    );
}

function InformacionLote({ lote }) {
    const totalSeleccionados = lote.seleccionados.length;
    const totalOmitidos = lote.omitidos.length;
    return (
        <div className="w-100 d-flex flex-column align-items-end gap-4">
            <div className="w-100">
                <p className="fw-bold mb-1 fs-5">
                    {`Has seleecionado ${totalSeleccionados} empleado${
                        totalSeleccionados > 1 ? "s" : ""
                    }.`}
                </p>
                <p className="text-muted fs-9">
                    {`(${totalOmitidos} omitidos)`}
                </p>
            </div>
            <Alert
                variant="warning"
                className="w-100 text-center py-2 shadow-sm"
                icon={<FaInfo />}
            >
                {
                    "Esta acción aplicara el recalculo solo a los empleados seleccionados."
                }
            </Alert>
        </div>
    );
}

function AdvertenciaLoteVacio() {
    return (
        <>
            <p className="text-danger fw-bold fs-5 mb-5">
                {"No has seleecionado ningún empleado."}
            </p>
            <div className="d-flex flex-column align-items-end gap-2">
                <Alert
                    variant="danger"
                    className="w-100 text-center py-2 shadow-sm"
                >
                    {
                        "Esta acción aplicara el recalculo a todos los empleados."
                    }
                </Alert>
                <p className="text-right fw-bold mb-0">
                    {
                        "¿Estás seguro de que deseas continuar?"
                    }
                </p>
            </div>
        </>
    );
}
