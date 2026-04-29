import { Modal, Spinner } from "react-bootstrap";
import ConceptoDetalle from "../Conceptos/ConceptoDetalle";
import ConceptosService from "@services/nominas/conceptos.service";
import { useEffect, useState } from "react";
import { IoReceiptOutline } from "react-icons/io5";
import ReglaService from "@services/regla.service";
import { toMXN } from "@utils/main";

export default function ModalConcepto({
    conceptoID,
    showModal,
    setShowModal,
    monto,
}) {
    const [concepto, setConcepto] = useState(null);
    const [isLoading, setIsLoading] = useState(true);

    useEffect(() => {
        const fetchDetails = async () => {
            if (!conceptoID) return;
            setConcepto(null);
            try {
                const conceptoData =
                    await ConceptosService.getConceptoById(
                        conceptoID
                    );
                if (conceptoData && conceptoData.idRegla) {
                    const reglaData =
                        await ReglaService.getReglaById(
                            conceptoData.idRegla
                        );
                    const conceptoFormula = {
                        ...conceptoData,
                        contenidoRegla:
                            reglaData?.contenidoRegla,
                        tipoRegla: reglaData?.tipoRegla,
                    };
                    setConcepto(conceptoFormula);
                } else {
                    setConcepto(conceptoData);
                }
            } catch (error) {
                console.error(error);
                setConcepto(null);
            } finally {
                setIsLoading(false);
            }
        };

        if (showModal) {
            fetchDetails();
        }
    }, [conceptoID, showModal]);

    return (
        <Modal
            size="lg"
            show={showModal}
            onHide={() => setShowModal(false)}
            centered
        >
            <Modal.Header closeButton>
                <span>Detalles de Concepto</span>
            </Modal.Header>
            <Modal.Body className="px-4 pt-0">
                <div
                    className="d-flex flex-column align-items-center py-4 px-3"
                    style={{
                        maxHeight: "60vh",
                        overflowY: "auto",
                    }}
                >
                    {!concepto && (
                        <Spinner className="my-5" />
                    )}

                    {concepto && (
                        <ResumenConcepto
                            monto={monto}
                            concepto={concepto}
                        />
                    )}

                    {concepto && (
                        <ConceptoDetalle
                            concepto={concepto}
                        />
                    )}
                </div>
            </Modal.Body>
        </Modal>
    );
}

function ResumenConcepto({ monto, concepto }) {
    console.log(concepto);

    return (
        <div className="w-100 d-flex justify-content-between align-items-start mb-4">
            <div className="d-flex w-100 justify-content-start gap-3">
                <h1 className="mb-0 text-primary">
                    <IoReceiptOutline />
                </h1>
                <h3
                    style={{
                        marginTop: "0.5rem",
                    }}
                >
                    {toMXN(monto)}
                </h3>
            </div>

            <div className="d-flex flex-column gap-1 w-100 align-items-end mt-1">
                <p
                    style={{ fontSize: "1.1rem" }}
                    className="fw-bold mb-0 text-right text-decoration-underline"
                >
                    {concepto.descripcion}
                </p>
                <p className="mb-0 text-muted fs-8 fw-bold">
                    {concepto.tipoConcepto === "P"
                        ? "PERCEPCION"
                        : "DEDUCCION"}
                </p>
                <p className="mb-0 text-muted fs-8">
                    {"Clave Estatal "}
                    {concepto.codigoEstatal}
                </p>
            </div>
        </div>
    );
}
