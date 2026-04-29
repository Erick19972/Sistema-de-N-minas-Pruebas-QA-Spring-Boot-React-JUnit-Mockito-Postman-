import { useEffect, useState } from "react";
import {
    Row,
    Col,
    Badge,
    Button,
    Modal,
    Spinner,
    Form,
} from "react-bootstrap";
import { AiOutlineSignature } from "react-icons/ai";
import { IoPerson } from "react-icons/io5";
import "./FirmaElectronica.css";
import EditarFirmantes from "./EditarFirmantes";
import { puedeFirmar } from "./FirmaElectronica";
import { loadHook } from "@utils/lattice-design";
import DocumentosService from "@services/firma-electronica/documentos-pendientes.service";
import { RxCross2 } from "react-icons/rx";
import LoaderFullWidth from "@common/LoaderFullWidth";

export default function ModalFirmarDocumento({
    show,
    setShow,
    documento,
    setCurrentDocumento,
    setDocumentos,
}) {
    const [usuario] = loadHook("useUsuario");
    const [documentURL, setDocumentURL] = useState(null);
    const [status, setStatus] = useState("idle");
    const firmanteId = documento.firmantes.find(
        (firmante) => firmante.usuarioId === usuario.id
    )?.id;
    const [success, setSuccess] = useState(null);
    const [isRejecting, setIsRejecting] = useState(false);

    useEffect(() => {
        if (documento) {
            DocumentosService.getDocumentById(
                documento.id
            ).then((document) => {
                const blob = new Blob([document], {
                    type: "application/pdf",
                });
                const fileUrl = URL.createObjectURL(blob);
                setDocumentURL(fileUrl);
            });
        }
    }, [documento]);

    useEffect(() => {
        console.log(documento);
        DocumentosService.getDocumentById(
            documento.id
        ).then((document) => {
            const blob = new Blob([document], {
                type: "application/pdf",
            });
            const fileUrl = URL.createObjectURL(blob);
            setDocumentURL(fileUrl);
        });
    }, [success]);

    const handleReject = (motivo, documento) => {
        setIsRejecting(false);
        setStatus("loading");

        const payload = {
            rechazar: {
                idEmpleado: documento.idRegistroEmpleado,
                idTramite: documento.idTramiteEmpleado,
                idTipoDocumento: documento.tipoDocumentoId,
                usuarioId: usuario.id,
            },
            nota: {
                tipoNotaId: 3,
                usuarioCreacionId: usuario.id,
                revisada: false,
                usuarioRevisionId: null,
                tramiteEmpleadoId:
                    documento.idTramiteEmpleado,
                descripcion: motivo,
            },
        };
        console.log(payload);

        DocumentosService.rechazarDocumento(
            payload.rechazar
        ).then((responseRechazar) => {
            console.log(responseRechazar);
            DocumentosService.agregarNotaRechazo(
                payload.nota
            ).then((responseNota) => {
                console.log(responseNota);
                setStatus("rejected");
                setDocumentos(null);
            });
        });

        // setTimeout(() => {
        //     setStatus("rejected");
        //     return
        // }, 1000);
    };

    const handleFirmar = () => {
        setStatus("loading");
        const send = {
            documentoId: documento.id,
            usuarioId: usuario.id,
            firmanteId: firmanteId,
        };
        console.log(send);
        // setTimeout(() => {
        //     setStatus("success");
        // }, 1000);
        DocumentosService.firmarDocumento(send).then(
            (response) => {
                console.log(response);
                setStatus("success");
                setDocumentos(null);
            }
        );
    };

    return (
        <Modal
            show={show}
            onHide={() => {
                setShow(false);
                setTimeout(() => {
                    setStatus("idle");
                    setDocumentURL(null);
                    setCurrentDocumento(null);
                }, 500);
            }}
            // size="full"
            centered
            id="modalAccionesDocumento"
        >
            {/* Header */}
            <Modal.Header closeButton>
                <span>Firmar Documento</span>
            </Modal.Header>

            {/* Body */}
            <Modal.Body>
                {!documentURL && <LoaderFullWidth />}
                {documentURL && (
                    <div>
                        <div className="d-flex w-100 justify-content-between align-items-start">
                            <Title documento={documento} />

                            <DocStatus
                                documento={documento}
                            />
                        </div>

                        <iframe
                            src={`${documentURL}`}
                            style={{
                                width: "100%",
                                height:
                                    !documento.validado &&
                                    !isRejecting
                                        ? "60vh"
                                        : isRejecting
                                        ? "45vh"
                                        : "70vh",
                                frameBorder: "0",
                            }}
                        />
                    </div>
                )}
            </Modal.Body>

            {/* Footer */}
            <Modal.Footer className="d-flex gap-2 justify-content-between w-100">
                {!documento.validado &&
                    status != "loading" && (
                        <div className="d-flex w-100 justify-content-center">
                            {!puedeFirmarDocumento(
                                usuario.rfc,
                                documento.firmantes
                            ) &&
                                !yaFirmo(
                                    usuario.rfc,
                                    documento.firmantes
                                ) && (
                                    <p className="text-center m-0 fs-9 text-danger py-3">
                                        {
                                            "Aún no puedes firmar este documento."
                                        }
                                    </p>
                                )}
                            {yaFirmo(
                                usuario.rfc,
                                documento.firmantes
                            ) && (
                                <p className="text-center m-0 fs-9 text-success py-3">
                                    {
                                        "Ya has firmado este documento."
                                    }
                                </p>
                            )}
                        </div>
                    )}

                {status == "loading" && (
                    <div className="d-flex w-100 justify-content-center py-2 px-2">
                        <Spinner animation="border" />
                    </div>
                )}

                {status != "idle" &&
                    status != "loading" && (
                        <StatusMessage status={status} />
                    )}

                {isRejecting && (
                    <IsRejecting
                        handleReject={handleReject}
                        setIsRejecting={setIsRejecting}
                        documento={documento}
                    />
                )}

                {!documento.validado &&
                    status != "loading" &&
                    status != "success" &&
                    status != "error" &&
                    status != "rejected" &&
                    !isRejecting &&
                    puedeFirmarDocumento(
                        usuario.rfc,
                        documento.firmantes
                    ) && (
                        <>
                            <Button
                                variant="light"
                                className="fw-semibold px-4 py-2 bg-secondary"
                                // disabled={
                                //     !isFirmante(
                                //         usuario.rfc,
                                //         documento.firmantes
                                //     )
                                // }
                                onClick={() =>
                                    setIsRejecting(true)
                                }
                            >
                                <div className="d-flex align-items-center">
                                    <span
                                        style={{
                                            marginTop:
                                                "-0.27rem",
                                        }}
                                        className="fs-5 me-1"
                                    >
                                        <RxCross2 />
                                    </span>
                                    <span className="fs-8">
                                        {"Rechazar"}
                                    </span>
                                </div>
                            </Button>

                            <Button
                                className="fw-semibold px-4 py-2"
                                onClick={handleFirmar}
                            >
                                <span className="fs-5 me-1">
                                    <AiOutlineSignature />
                                </span>

                                {"Firmar"}
                            </Button>
                        </>
                    )}
            </Modal.Footer>
        </Modal>
    );
}

function StatusMessage({ status }) {
    return (
        <div className="pb-2 w-100">
            {status == "success" && (
                <>
                    <p className="text-center mb-0 text-primary">
                        <b>
                            {
                                "¡Documento firmado exitosamente!"
                            }
                        </b>
                    </p>
                    <p className="text-center mb-0 fs-8">
                        {"(Ya puede cerrar esta ventana)"}
                    </p>
                </>
            )}
            {status == "error" && (
                <p className="text-center mb-0 text-danger">
                    {"Error al firmar el documento"}
                </p>
            )}
            {status == "rejected" && (
                <>
                    <p className="text-center mb-1 text-warning">
                        <b>
                            {
                                "Documento rechazado exitosamente."
                            }
                        </b>
                    </p>
                    <p className="text-center mb-0 fs-8">
                        {"(Ya puede cerrar esta ventana)"}
                    </p>
                </>
            )}
        </div>
    );
}

function Title({ documento }) {
    return (
        <div>
            <p className="m-0 fs-5">
                <b>{documento.nombreDocumento}</b>
            </p>
            <p>{documento.nombreTramite}</p>
        </div>
    );
}

function DocStatus({ documento }) {
    return (
        <Badge
            style={{ fontSize: "0.9rem" }}
            bg={
                documento.validado
                    ? `success`
                    : documento.validado == false
                    ? "danger"
                    : "warning"
            }
        >
            {documento.validado
                ? `Validado`
                : documento.validado == false
                ? "Rechazado"
                : "Pendiente"}
        </Badge>
    );
}

function IsRejecting({
    handleReject,
    setIsRejecting,
    documento,
}) {
    const [motivo, setMotivo] = useState("");

    return (
        <div className="w-100 d-flex flex-column align-items-start gap-2 mb-3">
            <p className="fs-9 mb-0">
                {
                    "Escribe un motivo por el cual estas rechazando el documento:"
                }
            </p>
            <Form.Control
                className="mb-2 w-100"
                as={"textarea"}
                rows={3}
                value={motivo}
                onChange={(e) => setMotivo(e.target.value)}
            />

            <div className="d-flex w-100 justify-content-end gap-2">
                <Button
                    className="py-1 bg-secondary"
                    onClick={() => setIsRejecting(false)}
                >
                    Cancelar
                </Button>
                <Button
                    className="py-1"
                    onClick={() =>
                        handleReject(motivo, documento)
                    }
                >
                    Rechazar
                </Button>
            </div>
        </div>
    );
}

export const puedeFirmarDocumento = (rfc, firmantes) => {
    if(!firmantes || firmantes.length == 0) {
        return false;
    }
    // console.log(firmantes);
    const pendientes = firmantes.filter(
        (firmante) => firmante.status == "PENDING"
    );
    if (pendientes[0].usuarioRfc == rfc) {
        return true;
    } else {
        return false;
    }
};

const yaFirmo = (rfc, firmantes) => {
    const firmados = firmantes.filter(
        (firmante) => firmante.status == "SIGNED"
    );
    return firmados.some(
        (firmante) => firmante.usuarioRfc == rfc
    );
};
