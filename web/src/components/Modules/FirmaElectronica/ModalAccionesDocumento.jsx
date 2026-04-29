import React, { useState } from "react";
import {
    Row,
    Col,
    Badge,
    Button,
    Modal,
} from "react-bootstrap";
import { AiOutlineSignature } from "react-icons/ai";
import { IoPerson } from "react-icons/io5";
import "./FirmaElectronica.css";
import EditarFirmantes from "./EditarFirmantes";
import { puedeFirmar } from "./FirmaElectronica";
import { loadHook } from "@utils/lattice-design";

export default function ModalAccionesDocumento({
    show,
    setShow,
    documento,
    setCurrentDocumento,
    setDocumentos,
    documentos,
}) {
    const [usuario] = loadHook("useUsuario");
    const [firmantesDisp, setFirmantesDisp] =
        useState(null);

    function updateDocumentos(updatedDoc) {
        setDocumentos(
            documentos.map((doc) => {
                return doc.id === updatedDoc.id
                    ? updatedDoc
                    : doc;
            })
        );
    }
    return (
        <Modal
            show={show}
            // onHide={() => setShow(false)}
            onHide={() => {
                setShow(false);
                setCurrentDocumento(null);
                // setDocumentos(null);
            }}
            // size="full"
            centered
            id="modalAccionesDocumento"
        >
            {/* Header */}
            <Modal.Header closeButton>
                <b>Detalles Documento</b>
            </Modal.Header>

            {/* Body */}
            <Modal.Body className="py-5">
                {documento && (
                    <div
                        style={{
                            maxHeight: "65vh",
                            overflowY: "scroll",
                        }}
                        className="py-2 px-4 mx-3 mb-3 data-documento"
                    >
                        <div className="mb-4">
                            <div className="d-flex align-items-start w-100 justify-content-between">
                                <h4 className="fw-bold">
                                    {
                                        documento.nombreDocumento
                                    }
                                </h4>

                                <Badge
                                    style={{
                                        fontSize: "0.9rem",
                                    }}
                                    bg={
                                        documento.validado
                                            ? `success`
                                            : "warning"
                                    }
                                >
                                    {documento.validado
                                        ? `Validado`
                                        : "Pendiente"}
                                </Badge>
                            </div>
                            <p className="mb-2">
                                {documento.nombreTramite}
                            </p>
                        </div>

                        <div className="d-flex flex-column gap-2">
                            <div className="d-flex gap-1">
                                <p
                                    className="mb-0 text-primary"
                                    style={{
                                        marginTop:
                                            "-0.07rem",
                                        fontSize: "1.2rem",
                                    }}
                                >
                                    <IoPerson />
                                </p>
                                <b
                                    className="mb-0"
                                    style={{
                                        fontSize: "1.3rem",
                                    }}
                                >
                                    {
                                        documento.nombreEmpleado
                                    }
                                </b>
                            </div>

                            <div className="data-point">
                                <span>Folio:</span>
                                <b>{documento.folio}</b>
                            </div>
                            <div className="data-point">
                                <span>RFC:</span>
                                <b>{documento.rfc}</b>
                            </div>
                            <div className="data-point">
                                <span>Fecha de carga:</span>
                                <b>
                                    {documento.fechaCarga}
                                </b>
                            </div>
                            <div className="data-point">
                                <span>
                                    Fecha de actualización:
                                </span>
                                <b>
                                    {documento.fechaActualizacion
                                        ? documento.fechaActualizacion
                                        : "--"}
                                </b>
                            </div>
                            <div className="data-point">
                                <span>
                                    Fecha de validación:
                                </span>
                                <b>
                                    {documento.fechaValidacion
                                        ? documento.fechaValidacion
                                        : "--"}
                                </b>
                            </div>
                            <div className="data-point">
                                <span>
                                    Tipo de documento:
                                </span>
                                <b>
                                    {
                                        documento.tipoDocumentoId
                                    }
                                </b>
                            </div>
                        </div>

                        <div className="mt-5">
                            <EditarFirmantes
                                documento={documento}
                                setCurrentDocumento={
                                    setCurrentDocumento
                                }
                                firmantesDisp={
                                    firmantesDisp
                                }
                                setFirmantesDisp={
                                    setFirmantesDisp
                                }
                                updateDocumentos={
                                    updateDocumentos
                                }
                            />
                        </div>
                    </div>
                )}
            </Modal.Body>

            {/* Footer */}
            {/* <Modal.Footer>
                {documento && (
                    <>
                        <Button
                            variant="light"
                            className="fw-semibold px-4"
                            disabled={
                                !puedeFirmar(
                                    usuario.rfc,
                                    documento.firmantes
                                )
                            }
                        >
                            Rechazar
                        </Button>
                        <Button
                            disabled={
                                !puedeFirmar(
                                    usuario.rfc,
                                    documento.firmantes
                                )
                            }
                            className="fw-semibold px-5"
                        >
                            <AiOutlineSignature />
                            Firmar
                        </Button>
                    </>
                )}
            </Modal.Footer> */}
        </Modal>
    );
}
