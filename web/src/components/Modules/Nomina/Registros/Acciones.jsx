import { Form, Button } from "react-bootstrap";
import { IoReload } from "react-icons/io5";
import SwitchFiltros from "../SwitchFiltros";
import { FaArchive } from "react-icons/fa";
import { useState } from "react";
import ModalArchivar from "./ModalArchivar";
import InfoTip from "@common/InfoTip";

export default function Acciones({
    searchTerm,
    setSearchTerm,
    fetchRegistros,
    filtros,
    setFiltros,
    visibleRows,
    setVisibleRows,
    lote,
    registros,
    setLote,
    hideEstatusFilter,
    showReportButton,
    onReportButtonClick,
}) {
    const [showModalArchivar, setShowModalArchivar] =
        useState(false);

    return (
        <div>
            <div className="mb-3 w-100 d-flex align-items-end gap-2">
                <div>
                    <p className="mb-2 fs-8 text-muted">
                        <b>{"Buscar"}</b>
                    </p>
                    <Form.Control
                        style={{ width: "15rem" }}
                        type="text"
                        placeholder="Escribe aquí..."
                        value={searchTerm}
                        onChange={(e) => {
                            setSearchTerm(e.target.value);
                        }}
                    />
                </div>

                <SelectPeriodo
                    filtros={filtros}
                    setFiltros={setFiltros}
                />

                {!hideEstatusFilter && (
                    <SelectEstatus
                        filtros={filtros}
                        setFiltros={setFiltros}
                    />
                )}
                <div className="ms-auto d-flex gap-2">
                    {showReportButton && (
                        <Button
                            variant="primary"
                            onClick={onReportButtonClick}
                            disabled={lote.seleccionados.length === 0}
                            title={
                                lote.seleccionados.length === 0
                                    ? "Selecciona registros para generar el reporte"
                                    : "Generar Reporte de Prenómina"
                            }
                        >
                            <i className="fas fa-file-alt me-2"></i>
                            Generar Reporte
                        </Button>
                    )}
                <Button
                    className="ms-auto"
                    onClick={() => fetchRegistros()}
                >
                    <IoReload className="fs-4" />
                </Button>
                </div>
            </div>

            {lote.seleccionados.length > 0 && (
                <AccionesArchivar
                    visibleRows={visibleRows}
                    setVisibleRows={setVisibleRows}
                    lote={lote}
                    setShowModalArchivar={
                        setShowModalArchivar
                    }
                    showReportButton={showReportButton}
                />
            )}

            {lote.seleccionados.length < 1 && !showReportButton && (
                <InfoTip text="Para archivar registros, selecciona uno o más elementos de la tabla" />
            )}

            <ModalArchivar
                show={showModalArchivar}
                setShow={setShowModalArchivar}
                seleccionados={lote.seleccionados}
                fetchRegistros={fetchRegistros}
                registros={registros}
                setLote={setLote}
                setVisibleRows={setVisibleRows}
            />
        </div>
    );
}

function AccionesArchivar({
    visibleRows,
    setVisibleRows,
    lote,
    setShowModalArchivar,
    showReportButton,
}) {
    return (
        <div className="d-flex justify-content-between align-items-center mb-3">
            <SwitchFiltros
                visibleRows={visibleRows}
                setVisibleRows={setVisibleRows}
                lote={lote}
            />
        {!showReportButton && (
            <Button
                className="py-2"
                onClick={() => setShowModalArchivar(true)}
            >
                <div className="d-flex align-items-center gap-2">
                    <span
                        style={{
                            marginBottom: "0.2rem",
                            display: "inline-block",
                        }}
                    >
                        <FaArchive />
                    </span>
                    <span>{"Archivar Selección"}</span>
                </div>
            </Button>
        )}
        </div>
    );
}

function SelectPeriodo({ filtros, setFiltros }) {
    return (
        <div className="d-flex flex-column justify-content-between">
            <p className="mb-2 fs-8 text-muted">
                <b>{"Seleccionar Periodo"}</b>
            </p>
            <Form.Select
                onChange={(e) => {
                    setFiltros({
                        ...filtros,
                        periodo: e.target.value,
                    });
                }}
                value={filtros.periodo}
                style={{ width: "15rem" }}
                // disabled
            >
                <option value={"todos"}>Todos</option>
                {[...Array(24)].map((_, idx) => {
                    const newIdx = `${
                        idx + 1 < 10 ? "0" : ""
                    }${idx + 1}`;
                    const quincenaID = `2025${newIdx}`;
                    return (
                        <option
                            key={idx}
                            value={Number(quincenaID)}
                        >
                            {/* {`Quincena ${idx + 1}`} */}
                            {Number(quincenaID)}
                        </option>
                    );
                })}
            </Form.Select>
        </div>
    );
}

function SelectEstatus({ filtros, setFiltros }) {
    return (
        <div className="d-flex flex-column justify-content-between">
            <p className="mb-2 fs-8 text-muted">
                <b>{"Seleccionar Estatus"}</b>
            </p>
            <Form.Select
                onChange={(e) =>
                    setFiltros({
                        ...filtros,
                        businessStatus: e.target.value,
                    })
                }
                value={filtros.businessStatus}
                style={{ width: "20rem" }}
                // disabled
            >
                {opcionesEstatus.map((opcion, idx) => (
                    <option
                        key={idx}
                        value={opcion.value}
                    >
                        {opcion.label}
                    </option>
                ))}
            </Form.Select>
        </div>
    );
}

const opcionesEstatus = [
    { value: "TODOS", label: "Todos" },
    { value: "PRE_NOMINA", label: "Pre-Nomina" },
    { value: "VALIDACION", label: "Validación" },
    { value: "AUTORIZACION", label: "Autorización" },
    {
        value: "REVISADO_POR_PAGOS_CON_NOTAS",
        label: "Revisado por pagos con notas",
    },
    {
        value: "REVISADO_POR_PAGOS_EXITOSAMENTE",
        label: "Revisado por pagos exitosamente",
    },
    { value: "REVISION_PAGOS", label: "Revisión de pagos" },
    { value: "ARCHIVADO", label: "Archivado" },
    { value: "NULO", label: "Sin Datos" },
];
