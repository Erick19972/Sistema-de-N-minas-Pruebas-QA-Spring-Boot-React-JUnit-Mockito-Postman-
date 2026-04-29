import React, { useMemo, useState } from "react";
import TableContainer from "@common/TableContainer";

export default function ReporteBurofilePagoBuro({
  initialMode = "PAGOBURO", // "BUROFILE" | "PAGOBURO" | "PENSION" | "CFDI"
  rowsBurofileProp = [],
  rowsPagoBuroProp = [],
  rowsPensionProp = [],
  rowsCfdiProp = [],
  onGenerateBurofile,
  onGeneratePagoBuro,
  onGeneratePension,
  onGenerateCfdi,
}) {
  const [mode, setMode] = useState(initialMode);
  const [search, setSearch] = useState("");
  const [period, setPeriod] = useState("");
  const [selectedIds, setSelectedIds] = useState(new Set());

  // === Mock data ===
  const mockBurofile = useMemo(
    () => [
      { id: 201, jobId: 201, empleado: "Ana Torres", rfc: "TORA900101HDF", puesto: "Docente", ct: "Sec. Téc. 11", periodo: "Octubre 2025", estatus: "PRE_NOMINA" },
      { id: 202, jobId: 202, empleado: "Carlos León", rfc: "LEOC880512HDF", puesto: "Prefecto", ct: "Primaria 5", periodo: "Octubre 2025", estatus: "PRE_NOMINA" },
    ],
    []
  );
  const mockPagoBuro = useMemo(
    () => [
      { id: 301, jobId: 301, empleado: "María Juárez", rfc: "JUAM920705MDF", puesto: "Administrativo", ct: "Jardín de Niños Luz", periodo: "Octubre 2025", estatus: "PRE_NOMINA" },
      { id: 302, jobId: 302, empleado: "Pedro López", rfc: "LOPP850729HDF", puesto: "Docente", ct: "Sec. Téc. 21", periodo: "Octubre 2025", estatus: "PRE_NOMINA" },
    ],
    []
  );
  const mockPension = useMemo(
    () => [
      { id: 401, jobId: 401, empleado: "Luis Herrera", rfc: "HERL920814HDF", puesto: "Docente", ct: "Secundaria General 5", periodo: "Octubre 2025", estatus: "PRE_NOMINA" },
    ],
    []
  );
  const mockCfdi = useMemo(
    () => [
      { id: 501, jobId: 501, empleado: "Rosa Martínez", rfc: "MARR850205HDF", puesto: "Intendente", ct: "Primaria Benito Juárez", periodo: "Octubre 2025", estatus: "PRE_NOMINA" },
    ],
    []
  );

  // === Selección de datos por modo ===
  const allRows =
    mode === "BUROFILE"
      ? rowsBurofileProp.length ? rowsBurofileProp : mockBurofile
      : mode === "PAGOBURO"
      ? rowsPagoBuroProp.length ? rowsPagoBuroProp : mockPagoBuro
      : mode === "PENSION"
      ? rowsPensionProp.length ? rowsPensionProp : mockPension
      : rowsCfdiProp.length ? rowsCfdiProp : mockCfdi;

  // === Filtro rápido ===
  const filteredRows = useMemo(() => {
    const q = search.trim().toLowerCase();
    const p = period.trim().toLowerCase();
    return allRows.filter((r) => {
      const matchSearch =
        !q ||
        (r.empleado || "").toLowerCase().includes(q) ||
        (r.rfc || "").toLowerCase().includes(q) ||
        (r.ct || "").toLowerCase().includes(q) ||
        (r.puesto || "").toLowerCase().includes(q) ||
        (r.estatus || "").toLowerCase().includes(q) ||
        String(r.jobId || "").toLowerCase().includes(q);
      const matchPeriod = !p || (r.periodo || "").toLowerCase().includes(p);
      return matchSearch && matchPeriod;
    });
  }, [allRows, search, period]);

  const tableHeads = ["", "ID Cálculo", "Empleado", "RFC", "Puesto", "Centro de Trabajo", "Periodo", "Estatus"];

  // === Selección múltiple ===
  const toggleRow = (id) => {
    setSelectedIds((prev) => {
      const next = new Set(prev);
      next.has(id) ? next.delete(id) : next.add(id);
      return next;
    });
  };
  const allVisibleIds = filteredRows.map((r) => r.id ?? r.jobId);
  const allChecked = allVisibleIds.length > 0 && allVisibleIds.every((id) => selectedIds.has(id));
  const someChecked = !allChecked && allVisibleIds.some((id) => selectedIds.has(id));
  const toggleAll = () => {
    setSelectedIds((prev) => {
      const next = new Set(prev);
      if (allChecked) allVisibleIds.forEach((id) => next.delete(id));
      else allVisibleIds.forEach((id) => next.add(id));
      return next;
    });
  };

  // === Acción principal ===
  const handleGenerate = () => {
    const selectedRows = allRows.filter((r) => selectedIds.has(r.id ?? r.jobId));
    if (!selectedRows.length) {
      alert("Selecciona al menos un cálculo.");
      return;
    }
    const names = selectedRows.map((r) => r.jobId).join(", ");
    switch (mode) {
      case "BUROFILE":
        onGenerateBurofile?.(selectedRows) || alert(`Generar BUROFILE para: ${names}`);
        break;
      case "PAGOBURO":
        onGeneratePagoBuro?.(selectedRows) || alert(`Generar PAGOBURO para: ${names}`);
        break;
      case "PENSION":
        onGeneratePension?.(selectedRows) || alert(`Generar PENSIÓN ALIMENTICIA para: ${names}`);
        break;
      case "CFDI":
        onGenerateCfdi?.(selectedRows) || alert(`Generar CFDI para: ${names}`);
        break;
      default:
        break;
    }
  };

  const tabStyle = (isActive) => ({
    borderRadius: 50,
    fontSize: "13.5px",
    padding: "5px 12px",
    transition: "all 0.2s ease",
    background: isActive ? "#4b0f0f" : "#f7eaea",
    color: isActive ? "#fff" : "#4b0f0f",
    border: "1px solid #4b0f0f",
    minWidth: 120,
  });

  // === Custom filtro (UI superior con alineación exacta) ===
  const customFiltro = (
    <div className="d-flex flex-column gap-3">
      <style>
        {`
          .pbb-field {
            display: flex;
            flex-direction: column;
            justify-content: flex-end;
            height: 64px;
          }
          .pbb-field label {
            margin: 0 0 4px 0;
            line-height: 1;
          }
          .pbb-input {
            height: 38px;
            border-radius: 10px;
            font-size: 14px;
          }
          .pbb-btn-gen {
            height: 38px;
            border-radius: 10px;
            min-width: 160px;
            font-size: 14px;
            background: #4b0f0f;
            color: #fff;
            border: 1px solid #4b0f0f;
            display: flex;
            align-items: center;
            justify-content: center; /* centra texto horizontal y verticalmente */
            padding: 0; /* sin padding extra */
            text-align: center;
          }
        `}
      </style>

      <div className="d-flex align-items-end gap-2 flex-wrap">
        {/* Tabs */}
        {[
          ["BUROFILE", "Burofile"],
          ["PAGOBURO", "PagoBuro"],
          ["PENSION", "Pensión Alimenticia"],
          ["CFDI", "CFDI"],
        ].map(([key, label]) => (
          <button
            key={key}
            type="button"
            className="btn fw-bold"
            style={tabStyle(mode === key)}
            onClick={() => { setMode(key); setSelectedIds(new Set()); }}
          >
            {label}
          </button>
        ))}

        {/* Filtros + Generar */}
        <div className="ms-auto d-flex align-items-end gap-3 flex-wrap">
          <div className="pbb-field">
            <label className="small fw-bold" style={{ color: "#4b0f0f" }}>Buscar</label>
            <input
              className="form-control pbb-input"
              placeholder="Nombre, RFC, CT, periodo..."
              value={search}
              onChange={(e) => setSearch(e.target.value)}
              style={{ minWidth: 200 }}
            />
          </div>

          <div className="pbb-field">
            <label className="small fw-bold" style={{ color: "#4b0f0f" }}>Período</label>
            <input
              className="form-control pbb-input"
              placeholder="YYYY / QQ"
              value={period}
              onChange={(e) => setPeriod(e.target.value)}
              style={{ minWidth: 140}}
            />
          </div>

          <div className="pbb-field">
            <label className="small" style={{ visibility: "hidden" }}>.</label>
            <button
              type="button"
              className="btn fw-bold pbb-btn-gen"
              onClick={handleGenerate}
              disabled={selectedIds.size === 0}
            >
              {`Generar ${mode}`}
              {selectedIds.size ? ` (${selectedIds.size})` : ""}
            </button>
          </div>
        </div>
      </div>

      <div className="small text-muted">{selectedIds.size} seleccionado(s)</div>
    </div>
  );

  // === Render principal ===
  return (
    <TableContainer
      title={`Reporte ${
        mode === "BUROFILE"
          ? "Burofile"
          : mode === "PAGOBURO"
          ? "PagoBuro"
          : mode === "PENSION"
          ? "Pensión Alimenticia"
          : "CFDI"
      }`}
      tableHeads={tableHeads}
      customFiltro={customFiltro}
      withCard={true}
    >
      {filteredRows.length === 0 && (
        <tr>
          <td colSpan={tableHeads.length} className="text-center py-4 text-muted">
            No hay registros.
          </td>
        </tr>
      )}

      {filteredRows.map((row, idx) => {
        const id = row.id ?? row.jobId ?? idx;
        const checked = selectedIds.has(id);
        return (
          <tr key={id}>
            <td className="text-center">
              <input
                type="checkbox"
                checked={checked}
                onChange={() => toggleRow(id)}
              />
            </td>
            <td className="text-center">{row.jobId}</td>
            <td>{row.empleado}</td>
            <td className="text-center">{row.rfc}</td>
            <td>{row.puesto}</td>
            <td>{row.ct}</td>
            <td className="text-center">{row.periodo}</td>
            <td className="text-center">{row.estatus}</td>
          </tr>
        );
      })}

      {filteredRows.length > 0 && (
        <tr>
          <td className="text-center">
            <input
              type="checkbox"
              checked={allChecked}
              ref={(el) => { if (el) el.indeterminate = someChecked; }}
              onChange={toggleAll}
            />
          </td>
          <td colSpan={tableHeads.length - 1} className="text-muted small">
            {allChecked
              ? "Quitar selección de todos los visibles"
              : someChecked
              ? "Seleccionar todos los visibles (parcialmente seleccionado)"
              : "Seleccionar todos los visibles"}
          </td>
        </tr>
      )}
    </TableContainer>
  );
}
