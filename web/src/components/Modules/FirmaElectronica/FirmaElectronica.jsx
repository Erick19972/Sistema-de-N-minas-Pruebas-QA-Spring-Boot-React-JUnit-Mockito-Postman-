import { usePermission } from "@hooks/usePermission";
import { PANTALLAS } from "@utils/constantes-sistema/pantallas";
import { usePermissionScreens } from "@hooks/usePermissionScreens";
import DocumentosService from "@services/firma-electronica/documentos-pendientes.service";
import React, { useEffect, useState } from "react";
import { Badge, Form } from "react-bootstrap";
import ModalAccionesDocumento from "./ModalAccionesDocumento";
import { FaCircleInfo } from "react-icons/fa6";
import { IoPerson } from "react-icons/io5";
import { TiDocumentText } from "react-icons/ti";
import "./FirmaElectronica.css";
import {
    formatFecha,
    haystackSearch,
    nameCasing,
} from "@utils/main";
import { loadHook } from "@utils/lattice-design";
import ModalFirmarDocumento from "./ModalFirmarDocumento";
import LoaderFullWidth from "@common/LoaderFullWidth";
import ModalNotasRechazo from "./ModalNotasRechazo";
import TablaDocumentosVirtualizada from "./TablaDocumentosVirtualizada";
import AccionesDocumento from "./AccionesDocumento";

export default function FirmaElectronica() {
    const { can } = usePermission();
    usePermissionScreens(PANTALLAS.FIRMA_ELECTRONICA);
    
    const [documentos, setDocumentos] = useState(null);
    const [currentDocumento, setCurrentDocumento] =
        useState(null);
    const [show, setShow] = useState(false);
    const [searchTerm, setSearchTerm] = useState("");
    const [filtro, setFiltro] = useState("ALL");
    const [showFirmar, setShowFirmar] = useState(false);
    const [showModalNotas, setShowModalNotas] =
        useState(false);
    const [notas, setNotas] = useState(null);
    const [usuarioRechazo, setUsuarioRechazo] =
        useState(null);
    const searchKeys = [
        "fechaCarga",
        "folio",
        "nombreEmpleado",
        "nombreDocumento",
        "nombreTramite",
        "rfc",
    ];
    const [vista, setVista] = useState("lista");

    useEffect(() => {
        // console.log("Hola ui v2");
        if (!documentos) {
            DocumentosService.getDocumentosPendientes().then(
                (documentosResp) => {
                    console.log(documentosResp);
                    setDocumentos(documentosResp);
                }
            );
        }
    }, [documentos]);

    return (
        <div>
            <Opciones
                searchTerm={searchTerm}
                setSearchTerm={setSearchTerm}
                filtro={filtro}
                setFiltro={setFiltro}
                vista={vista}
                setVista={setVista}
            />

            <ModalAccionesDocumento
                show={show}
                setShow={setShow}
                documento={currentDocumento}
                setCurrentDocumento={setCurrentDocumento}
                setDocumentos={setDocumentos}
                documentos={documentos}
            />

            <ModalNotasRechazo
                show={showModalNotas}
                setShow={setShowModalNotas}
                notas={notas}
                setNotas={setNotas}
                usuarioRechazo={usuarioRechazo}
                setUsuarioRechazo={setUsuarioRechazo}
            />

            {currentDocumento && showFirmar && (
                <ModalFirmarDocumento
                    show={showFirmar}
                    setShow={setShowFirmar}
                    documento={currentDocumento}
                    setCurrentDocumento={
                        setCurrentDocumento
                    }
                    setDocumentos={setDocumentos}
                />
            )}

            {!documentos && <LoaderFullWidth />}

            {vista == "lista" && documentos && (
                <TablaDocumentosVirtualizada
                    documentos={documentos}
                    setCurrentDocumento={
                        setCurrentDocumento
                    }
                    setShow={setShow}
                    setShowFirmar={setShowFirmar}
                    setShowModalNotas={setShowModalNotas}
                    setNotas={setNotas}
                    setUsuarioRechazo={setUsuarioRechazo}
                    puedeFirmar={puedeFirmar}
                    isFirmante={isFirmante}
                    filtro={filtro}
                    searchTerm={searchTerm}
                    searchKeys={searchKeys}
                    can = {can}
                />
            )}
            
            {vista == "documentos" && (
                <div
                    className="d-grid mb-5"
                    style={{
                        gridTemplateColumns:
                            "repeat(3,1fr)",
                        columnGap: "3rem",
                        rowGap: "3rem",
                        maxHeight: "75vh",
                        overflow: "scroll",
                    }}
                >
                    {documentos &&
                        documentos
                            .sort((a, b) => {
                                return (
                                    new Date(b.fechaCarga) -
                                    new Date(a.fechaCarga)
                                );
                            })
                            .filter((doc, i) => {
                                return (
                                    aplicarFiltro(
                                        filtro,
                                        doc
                                    ) &&
                                    haystackSearch(
                                        searchTerm,
                                        searchKeys,
                                        doc
                                    )
                                );
                            })
                            .map((doc, idx) => (
                                <DocumentoAFirmar
                                    setShow={setShow}
                                    setShowFirmar={
                                        setShowFirmar
                                    }
                                    key={idx}
                                    documento={doc}
                                    setCurrentDocumento={
                                        setCurrentDocumento
                                    }
                                    setShowModalNotas={
                                        setShowModalNotas
                                    }
                                    setNotas={setNotas}
                                    setUsuarioRechazo={
                                        setUsuarioRechazo
                                    }
                                    can={can}
                                />
                            ))}
                </div>
            )}
        </div>
    );
}

function DocumentoAFirmar({
    documento,
    setCurrentDocumento,
    setShow,
    setShowFirmar,
    setShowModalNotas,
    setNotas,
    setUsuarioRechazo,
    can,
}) {
    const [usuario] = loadHook("useUsuario");
    const [theme] = loadHook("useTheme");
    const total = documento.firmantes.length;
    const firmados = documento.firmantes.filter(
        (f) => f.status != "PENDING"
    ).length;

    return (
        <div
            className="pb-2 bg-white rounded-3 border border-2 documento-a-firmar"
            style={{
                // maxWidth: "300px",
                overflow: "hidden",
            }}
        >
            {/* Header guinda SIAPSEZ */}
            <div
                className="px-3 py-3 d-flex align-items-center justify-content-between"
                style={{
                    backgroundColor: "#4F100D",
                    color: "white",
                    fontSize: "1.3rem",
                }}
            >
                <strong>{documento.nombreDocumento}</strong>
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
            </div>

            {/* Cuerpo de tarjeta */}
            <div className="pb-3 py-3 px-3 gap-3 d-flex flex-column justify-content-between">
                <div>
                    <div className="mb-2 d-flex gap-1">
                        <p
                            style={{
                                fontSize: "1.1rem",
                                textDecoration: "underline",
                            }}
                            className="fw-bold w-90 mb-0"
                        >
                            {documento.nombreTramite}
                        </p>

                        <p
                            className="mb-0"
                            style={{
                                fontSize: "2.5rem",
                                marginTop: "-1rem",
                            }}
                        >
                            <TiDocumentText />
                        </p>
                    </div>

                    <div
                        className={`d-flex gap-1 text-${theme}`}
                    >
                        <p className="m-0">
                            <IoPerson />
                        </p>
                        <p
                            className={`fw-bold w-80 mb-2`}
                            style={{ fontSize: "1.1rem" }}
                        >
                            {documento.nombreEmpleado &&
                                nameCasing(
                                    documento.nombreEmpleado
                                )}
                        </p>
                    </div>

                    <div className="mb-4">
                        <p
                            // style={{ textAlign: "right" }}
                            className="w-100 small mb-4"
                        >
                            <span className="me-1 text-primary">
                                <FaCircleInfo />
                            </span>
                            <b>{firmados}</b> de{" "}
                            <b>{total}</b> han firmado
                        </p>

                        <div className="mb-1 d-flex justify-content-start w-100 gap-2">
                            <span className="small">
                                Fecha de carga:
                            </span>{" "}
                            <b>
                                {formatFecha(
                                    documento.fechaCarga
                                )}
                            </b>
                        </div>
                        <div className="mb-1 d-flex justify-content-start w-100 gap-2">
                            <span className="small">
                                Folio:
                            </span>{" "}
                            <b>{documento.folio}</b>
                        </div>
                        <div className="mb-1 d-flex justify-content-start w-100 gap-2">
                            <span className="small">
                                RFC:
                            </span>{" "}
                            <b>{documento.rfc}</b>
                        </div>
                    </div>
                </div>

                {/* Botones */}
                <AccionesDocumento
                    documento={documento}
                    setShow={setShow}
                    setCurrentDocumento={
                        setCurrentDocumento
                    }
                    setNotas={setNotas}
                    setShowModalNotas={setShowModalNotas}
                    setUsuarioRechazo={setUsuarioRechazo}
                    isFirmante={isFirmante(
                        usuario.rfc,
                        documento.firmantes
                    )}
                    puedeFirmar={puedeFirmar(
                        usuario.rfc,
                        documento.firmantes
                    )}
                    setShowFirmar={setShowFirmar}
                    can = {can}
                />
            </div>
        </div>
    );
}

function Opciones({
    searchTerm,
    setSearchTerm,
    filtro,
    setFiltro,
    vista,
    setVista,
}) {
    return (
        <div className="mb-4 d-flex align-items-center justify-content-between w-100">
            <div
                className="d-grid w-30 gap-2"
                style={{ gridTemplateColumns: "6fr 3fr" }}
            >
                <Form.Control
                    type="text"
                    placeholder="Buscar"
                    value={searchTerm}
                    onChange={(e) => {
                        setSearchTerm(e.target.value);
                    }}
                />
                <Form.Select
                    value={filtro}
                    onChange={(e) => {
                        setFiltro(e.target.value);
                    }}
                >
                    <option value={"ALL"}>Todos</option>
                    <option value={"VALIDATED"}>
                        Validados
                    </option>
                    <option value={"PENDING"}>
                        Pendientes
                    </option>
                    <option value={"REJECTED"}>
                        Rechazados
                    </option>
                </Form.Select>
            </div>

            <div className="d-flex align-items-center gap-3">
                <span>Vista: Documentos / Lista</span>
                <Form.Check
                    checked={vista == "lista"}
                    onChange={(e) => {
                        setVista(
                            e.target.checked
                                ? "lista"
                                : "documentos"
                        );
                    }}
                    type="switch"
                    id="custom-switch"
                    // label="Vista: Documentos / Tabla"
                />
            </div>
        </div>
    );
}

function aplicarFiltro(filtro, data) {
    if (filtro != "ALL") {
        switch (filtro) {
            case "PENDING":
                return data.validado == null;
                break;
            case "VALIDATED":
                return data.validado;
                break;
            case "REJECTED":
                return data.validado == false;
                break;
            default:
                break;
        }
    } else {
        return true;
    }
}

export function puedeFirmar(rfc, firmantes) {
    const pendientes = firmantes.filter(
        (firmante) => firmante.status == "PENDING"
    );

    // Find the pendiente with the smallest ordenFirma
    const nextToSign = pendientes.reduce((min, curr) => {
        if (
            min === null ||
            (curr.ordenFirma != null &&
                curr.ordenFirma < min.ordenFirma)
        ) {
            return curr;
        }
        return min;
    }, null);

    // console.log(pendientes, nextToSign);
    if (pendientes.length == 0) {
        return false;
    } else if (nextToSign.usuarioRfc === rfc) {
        return true;
    } else {
        return false;
    }
}

export function isFirmante(rfc, firmantes) {
    // console.log(firmantes, rfc);
    return firmantes.some(
        (firmante) => firmante.usuarioRfc === rfc
    );
}
