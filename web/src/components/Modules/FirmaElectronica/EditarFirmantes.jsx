import LoaderFullWidth from "@common/LoaderFullWidth";
import DocumentosService from "@services/firma-electronica/documentos-pendientes.service";
import { useEffect, useState } from "react";
import { Button, Form } from "react-bootstrap";
import { FaEdit, FaTimes } from "react-icons/fa";
import {
    FaCheck,
    FaPlus,
    FaFileSignature,
} from "react-icons/fa6";
import { IoTime } from "react-icons/io5";

export default function EditarFirmantes({
    documento,
    setCurrentDocumento,
    firmantesDisp,
    setFirmantesDisp,
    updateDocumentos,
}) {
    const [newFirmanteID, setNewFirmanteID] =
        useState(null);
    const [updating, setUpdating] = useState(false);

    useEffect(() => {
        const firmantesRFCs = documento.firmantes.map(
            (doc) => doc.usuarioRfc
        );

        DocumentosService.getFirmantesDisponibles(
            documento.tipoDocumentoId
        ).then((firmantesResp) => {
            console.log(firmantesResp);

            const nuevosFirmantes =
                firmantesResp.firmantes.filter(
                    (firmante) =>
                        !firmantesRFCs.includes(
                            firmante.usuarioRfc
                        )
                );

            console.log(nuevosFirmantes);
            setFirmantesDisp(nuevosFirmantes);
            if (nuevosFirmantes.length > 0) {
                setNewFirmanteID(nuevosFirmantes[0].id);
            }
        });
    }, []);

    function agregarFirmante() {
        setUpdating(true);
        const newFirmante = firmantesDisp.find(
            (f) => f.id == newFirmanteID
        );
        // console.log("payload", newFirmante, documento);
        console.log({
            documentoId: documento.id,
            firmanteId: newFirmante.id,
        });
        // return;
        DocumentosService.asignarFirmantes({
            documentoId: documento.id,
            payload: [
                ...documento.firmantes.map((f) => f.id),
                newFirmante.id,
            ],
        }).then((resp) => {
            console.log("resp", resp);

            const updatedDoc = {
                ...documento,
                firmantes: [
                    ...documento.firmantes,
                    { ...newFirmante, status: "PENDING" },
                ],
            };
            setCurrentDocumento(updatedDoc);
            updateDocumentos(updatedDoc);

            const newFirmantesDisp = firmantesDisp.filter(
                (f) => f.id != newFirmanteID
            );
            // console.log(newFirmantesDisp);

            setFirmantesDisp(newFirmantesDisp);
            if (newFirmantesDisp.length > 0) {
                setNewFirmanteID(newFirmantesDisp[0].id);
            } else {
                setNewFirmanteID(null);
            }
            setUpdating(false);
        });
    }

    function eliminarFirmante(firmante) {
        setUpdating(true);
        console.log("payload", {
            documentoId: documento.id,
            firmanteId: firmante.id,
        });
        // return;
        DocumentosService.eliminarFirmante({
            documentoId: documento.id,
            firmanteId: firmante.id,
        }).then((resp) => {
            console.log("resp", resp);
            setFirmantesDisp([...firmantesDisp, firmante]);
            setNewFirmanteID(
                [...firmantesDisp, firmante][0].id
            );
            const updatedDoc = {
                ...documento,
                firmantes: documento.firmantes.filter(
                    (f) => f.id != firmante.id
                ),
            };
            setCurrentDocumento(updatedDoc);
            updateDocumentos(updatedDoc);
            setUpdating(false);
        });
    }

    return (
        <div>
            {updating ? (
                <LoaderFullWidth
                    msg={"Actualizando firmantes..."}
                />
            ) : (
                <div>
                    <div className="mb-4">
                        <h5 className="mb-3">
                            <FaFileSignature className="me-2" />
                            Firmantes Asignados (
                            {documento.firmantes.length})
                        </h5>
                        {documento.firmantes.length > 0 ? (
                            <div className="list-group">
                                {documento.firmantes.map(
                                    (firmante, idx) => (
                                        <div
                                            key={idx}
                                            className="list-group-item d-flex justify-content-between align-items-center"
                                        >
                                            <div className="d-flex align-items-center">
                                                <div className="me-3">
                                                    {firmante.status ===
                                                    "PENDING" ? (
                                                        <IoTime
                                                            className="text-warning"
                                                            size={
                                                                20
                                                            }
                                                        />
                                                    ) : (
                                                        <FaCheck
                                                            className="text-success"
                                                            size={
                                                                20
                                                            }
                                                        />
                                                    )}
                                                </div>
                                                <div>
                                                    <strong>
                                                        {
                                                            firmante.usuarioNombre
                                                        }
                                                    </strong>
                                                    <br />
                                                    <small className="text-muted">
                                                        Estado:{" "}
                                                        {firmante.status ===
                                                        "PENDING"
                                                            ? "Pendiente"
                                                            : "Firmado"}
                                                    </small>
                                                </div>
                                            </div>
                                            {firmante.status ===
                                                "PENDING" && (
                                                <Button
                                                    className="py-1"
                                                    size="sm"
                                                    onClick={() => {
                                                        eliminarFirmante(
                                                            firmante
                                                        );
                                                    }}
                                                >
                                                    <FaTimes />
                                                </Button>
                                            )}
                                        </div>
                                    )
                                )}
                            </div>
                        ) : (
                            <div className="alert alert-info">
                                <i className="fas fa-info-circle me-2"></i>
                                No hay firmantes asignados a
                                este documento.
                            </div>
                        )}
                    </div>

                    {firmantesDisp &&
                    firmantesDisp.length > 0 ? (
                        <div className="border-top pt-4">
                            <h5 className="mb-3">
                                <FaEdit className="me-2" />
                                Agregar Nuevo Firmante
                            </h5>
                            <Form.Group className="mb-3">
                                <Form.Label>
                                    Seleccionar Usuario
                                </Form.Label>
                                <Form.Select
                                    value={
                                        newFirmanteID
                                            ? newFirmanteID
                                            : 0
                                    }
                                    onChange={(e) => {
                                        setNewFirmanteID(
                                            e.target.value
                                        );
                                    }}
                                >
                                    {firmantesDisp &&
                                        firmantesDisp.map(
                                            (
                                                firmante,
                                                idx
                                            ) => (
                                                <option
                                                    key={
                                                        idx
                                                    }
                                                    value={
                                                        firmante.id
                                                    }
                                                    // selected={idx == 0}
                                                >
                                                    {
                                                        firmante.usuarioNombre
                                                    }
                                                </option>
                                            )
                                        )}
                                </Form.Select>
                            </Form.Group>
                            <Button
                                className="w-100"
                                onClick={agregarFirmante}
                            >
                                <>
                                    <FaPlus className="me-2" />
                                    Agregar Firmante
                                </>
                            </Button>
                        </div>
                    ) : (
                        <p className="mt-5 text-center">
                            <b>
                                {
                                    "No hay firmantes disponibles para agregrar"
                                }
                            </b>
                        </p>
                    )}
                </div>
            )}
        </div>
    );
}
