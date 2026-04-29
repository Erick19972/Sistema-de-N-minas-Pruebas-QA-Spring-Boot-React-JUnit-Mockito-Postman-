import { Modal, Button, Spinner } from "react-bootstrap";
import { useEffect, useState } from "react";
import { loadHook } from "@utils/lattice-design";
import nominaCalculoService from "@services/nominas/nominaCalculo.service";

export default function ModalArchivar({
    show,
    setShow,
    seleccionados,
    registros,
    fetchRegistros,
    setLote,
    setVisibleRows,
}) {
    const [isArchiving, setIsArchiving] = useState(false);
    const [theme] = loadHook("useTheme");
    const [success, setSuccess] = useState(false);

    useEffect(() => {
        if (!show) {
            setTimeout(() => {
                setSuccess(false);
                setIsArchiving(false);
            }, 500);
        }
    }, [show]);

    const handleArchivar = () => {
        setIsArchiving(true);
        const payload = registros
            .filter((_, idx) => seleccionados.includes(idx))
            .map((registro) => registro.jobId);
        console.log(payload);
        // return;

        const promises = payload.map((jobId) => {
            return nominaCalculoService.updateStatusForJob(
                jobId,
                "ARCHIVADO"
            );
        });
        Promise.all(promises).then((responses) => {
            console.log(responses);
            setIsArchiving(false);
            setSuccess(true);

            setTimeout(() => {
                setLote({
                    seleccionados: [],
                    omitidos: [],
                });
                setShow(false);
                fetchRegistros();
                setVisibleRows({
                    selected: true,
                    unselected: true,
                });
            }, 2000);
        });
        // nominaCalculoService.updateStatusForJob(payload);
    };

    return (
        <Modal
            show={show}
            onHide={() => setShow(false)}
            centered
        >
            <Modal.Header closeButton>
                <p className="fw-bold mb-0">{"Archivar"}</p>
            </Modal.Header>
            <Modal.Body className="px-5 py-5">
                {!isArchiving && !success && (
                    <p className="text-center mb-0">
                        {"¿Archivar "}
                        <b>{seleccionados.length}</b>
                        {" registros?"}
                    </p>
                )}

                {isArchiving && !success && (
                    <div className="d-flex w-100 justify-content-center align-items-center py-4 px-5">
                        <Spinner
                            animation="border"
                            size="xl"
                            role="status"
                            aria-hidden="true"
                            className={`text-${theme}`}
                        />
                    </div>
                )}

                {success && <SuccessMessage />}
            </Modal.Body>

            {!isArchiving && !success && (
                <Modal.Footer>
                    <div className="d-flex w-100 gap-2 justify-content-between">
                        <Button
                            className="py-2"
                            onClick={() => setShow(false)}
                        >
                            {"Cancelar"}
                        </Button>
                        <Button
                            className="py-2"
                            variant="primary"
                            onClick={handleArchivar}
                        >
                            {"Confirmar"}
                        </Button>
                    </div>
                </Modal.Footer>
            )}
        </Modal>
    );
}

function SuccessMessage() {
    return (
        <div className="d-flex w-100 justify-content-center align-items-center my-5">
            <h4 className="text-success">
                {"Registros archivados correctamente"}
            </h4>
        </div>
    );
}
