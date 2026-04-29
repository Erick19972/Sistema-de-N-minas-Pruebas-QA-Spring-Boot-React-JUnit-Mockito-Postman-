import { AgGridReact } from "ag-grid-react";
import {
  AllCommunityModule,
  ModuleRegistry,
} from "ag-grid-community";
import { AG_GRID_LOCALE_ES } from "@ag-grid-community/locale";
import { loadHook } from "@utils/lattice-design";
import { useEffect, useMemo, useRef } from "react";
import { toMXN } from "@utils/main";
import { FaCircle } from "react-icons/fa";
import { TbFilePlus } from "react-icons/tb";
import {
  buildPartialConceptoColObject,
  computeEmpleados,
  getConceptosColObjects,
  validateFilters,
} from "@utils/nomina";

ModuleRegistry.registerModules([AllCommunityModule]);

export default function TablaLotesEmpleadosVirtualizada({
  empleados,
  theads,
  setNominaEmpleado,
  setShowModal,
  searchTerm,
  setConceptoID,
  setShowModalConcepto,
  setMonto,
  setShowModalNotas,
  setCurrentEmpleadoID,
  setCurrentJobID,
  filtroNotas,
  filtroIncidencias,
  setCurrentNumEmpleado,

  visibleRows = { selected: true, unselected: true },
  lote,
  onLoteChange,
}) {
  const [theme] = loadHook("useTheme");

  const computedEmpleados = useMemo(() => {
    return computeEmpleados(empleados, theads);
  }, [empleados, theads]);

  const conceptosColObjects = useMemo(() => {
    return getConceptosColObjects(theads);
  }, [theads]);

  const gridRef = useRef();

  const handleSelectionChanged = () => {
    const selectedIndexes = [];
    const unselectedIndexes = [];

    gridRef.current.api.forEachNode((node, index) => {
      if (node.isSelected()) {
        selectedIndexes.push(index);
      } else {
        unselectedIndexes.push(index);
      }
    });

    // Send both indexes to parent
    onLoteChange(selectedIndexes, unselectedIndexes);
  };

  useEffect(() => {
    console.log("Object Structure [0]", empleados[0]);
  }, []);

  const handleClickEmpleado = (idx) => {
    console.log("idx", idx);
    setNominaEmpleado(empleados[idx]);
    setShowModal(true);
  };

  const handleClickNotas = (data) => {
    setShowModalNotas(true);
    setCurrentEmpleadoID(data.empleadoId);
    setCurrentJobID(data.jobId);
    setCurrentNumEmpleado(data.numeroEmpleado);
  };

  const columnDefs = useMemo(() => {
    const baseNominaCols = [
      {
        headerName: "Num. Emp.",
        field: "numeroEmpleado",
        width: 130,
        cellClass: "numEmpleado",
        cellStyle: {
          justifyContent: "center",
          textDecoration: "underline",
          fontWeight: 700,
          // cursor: "pointer",
        },
        pinned: "left",
        cellRenderer: ({ value, data, node }) => (
          <IDCol
            value={value}
            data={data}
            onClickEmpleado={() =>
              handleClickEmpleado(node.id)
            }
            onClickNotas={() => handleClickNotas(data)}
          />
        ),
        getQuickFilterText: AllowQuickFilter,
      },
      {
        headerName: "Nombre Completo",
        getQuickFilterText: ({ value, data }) => {
          return value
            ? `${value} ${data.primerApellido} ${data.segundoApellido}`
            : "";
        },
        field: "nombre",
        cellRenderer: NombreCompleto,
        flex: 1,
        minWidth: 220,
      },
      {
        headerName: "RFC",
        field: "rfc",
        flex: 1,
        minWidth: 180,
        getQuickFilterText: AllowQuickFilter,
      },
      {
        headerName: "CURP",
        field: "curp",
        flex: 1,
        minWidth: 220,
        getQuickFilterText: AllowQuickFilter,
      },
      {
        headerName: "Centro de Trabajo",
        field: "claveCct",
        flex: 1,
        minWidth: 220,
        getQuickFilterText: AllowQuickFilter,
      },
      {
        headerName: "Clave Federal",
        field: "descClaveFederal",
        flex: 1,
        minWidth: 120,
        getQuickFilterText: AllowQuickFilter,
      },
      {
        headerName: "Puesto",
        field: "descPuesto",
        flex: 1,
        minWidth: 120,
        getQuickFilterText: AllowQuickFilter,
      },
      {
        headerName: "Categoría",
        field: "descCategoria",
        flex: 1,
        minWidth: 120,
        cellStyle: { justifyContent: "center" },
        getQuickFilterText: AllowQuickFilter,
      },
      {
        headerName: "Cuenta Clabe",
        field: "cuentaClabe",
        flex: 1,
        minWidth: 120,
        cellStyle: { justifyContent: "center" },
        getQuickFilterText: AllowQuickFilter,
      },
      {
        headerName: "Banco",
        field: "banco",
        flex: 1,
        minWidth: 120,
        cellStyle: { justifyContent: "center" },
        getQuickFilterText: AllowQuickFilter,
      },
      {
        headerName: "Codigo Postal",
        field: "codigoPostal",
        flex: 1,
        minWidth: 120,
        cellStyle: { justifyContent: "center" },
        getQuickFilterText: AllowQuickFilter,
      },
      {
        headerName: "Región",
        field: "region",
        flex: 1,
        minWidth: 120,
        cellStyle: { justifyContent: "center" },
        getQuickFilterText: AllowQuickFilter,
      },
      {
        headerName: "Habilitado",
        field: "habilitado",
        flex: 1,
        minWidth: 120,
        cellStyle: { justifyContent: "center" },
        getQuickFilterText: AllowQuickFilter,
      },
      {
        headerName: "Zona Escolar",
        field: "zonaEscolar",
        flex: 1,
        minWidth: 120,
        cellStyle: { justifyContent: "center" },
        getQuickFilterText: AllowQuickFilter,
      },
      {
        headerName: "CCT: Zona",
        field: "cctZona",
        flex: 1,
        minWidth: 120,
        cellStyle: { justifyContent: "center" },
        getQuickFilterText: AllowQuickFilter,
      },
      {
        headerName: "CCT: Región",
        field: "cctRegion",
        flex: 1,
        minWidth: 120,
        cellStyle: { justifyContent: "center" },
        getQuickFilterText: AllowQuickFilter,
      },
      {
        headerName: "Nombre Modelo",
        field: "nombreModelo",
        flex: 1,
        minWidth: 120,
        cellStyle: {
          justifyContent: "center",
        },
        getQuickFilterText: AllowQuickFilter,
      },
      {
        headerName: "Nombre Sub Modelo",
        field: "subNombreModelo",
        flex: 1,
        minWidth: 120,
        cellStyle: {
          justifyContent: "center",
        },
        getQuickFilterText: AllowQuickFilter,
      },
      {
        headerName: "Neto",
        field: "totalNeto",
        cellRenderer: ({ value }) => (
          <TotalCell
            monto={value}
            variant="primary"
            isTotal={true}
          />
        ),
        flex: 1,
        minWidth: 120,
        cellStyle: {
          justifyContent: "flex-end",
        },
      },

      {
        headerName: "Total",
        headerClass: "custom-group-header",
        children: [
          {
            headerName: "Percepciones",
            field: "totalPercepciones",
            cellRenderer: ({ value }) => (
              <TotalCell
                monto={value}
                variant="success"
                isTotal={false}
              />
            ),
            flex: 1,
            minWidth: 130,
            cellStyle: {
              justifyContent: "flex-end",
            },
          },
          {
            headerName: "Deducciones",
            field: "totalDeducciones",
            cellRenderer: ({ value }) => (
              <TotalCell
                monto={value}
                variant="danger"
                isTotal={false}
              />
            ),
            flex: 1,
            minWidth: 130,
            cellStyle: {
              justifyContent: "flex-end",
            },
          },
        ],
      },
    ];

    const dynamicCols = buildDynamicColDefs(
      conceptosColObjects,
      setShowModalConcepto,
      setConceptoID,
      setMonto
    );

    console.log(dynamicCols);
    return [
      ...baseNominaCols,
      ...dynamicCols.percepciones,
      ...dynamicCols.deducciones,
    ];
  }, [theads]);

  const isExternalFilterPresent = () =>
    filtroNotas != "todos" ||
    filtroIncidencias != "todos" ||
    visibleRows.selected != true ||
    visibleRows.unselected != true;

  const doesExternalFilterPass = (node) => {
    const isRowSelected = node.isSelected();
    const hasNotas =
      node.data["notas-correccion-pagos"].length > 0;
    const hasIncidencias = node.data.incidencias == true;

    const passesFilters = validateFilters(
      visibleRows,
      filtroNotas,
      filtroIncidencias,
      isRowSelected,
      hasNotas,
      hasIncidencias
    );

    return passesFilters;
  };

  const onGridReady = (params) => {
    if (!lote || !lote.seleccionados) return;

    params.api.forEachNode((node) => {
      if (lote.seleccionados.includes(node.rowIndex)) {
        node.setSelected(true, false, true);
      }
    });
    handleSelectionChanged();
  };

  return (
    <div
      className="ag-theme-alpine"
      style={{ height: "75vh", width: "100%" }}
    >
      <style>{styles(theme)}</style>
      <AgGridReact
        ref={gridRef}
        // rowData={empleados}
        rowData={computedEmpleados}
        localeText={AG_GRID_LOCALE_ES}
        columnDefs={columnDefs}
        rowHeight={60}
        defaultColDef={{
          sortable: true,
          filter: true,
          getQuickFilterText: () => "",
        }}
        // rowSelection="multiple"
        rowSelection={{
          mode: "multiRow",
          checkboxes: true,
          headerCheckbox: true,
          enableClickSelection: false, // Replaces suppressRowClickSelection
          selectAll: "filtered",
        }}
        selectionColumnDef={{
          pinned: "left",
        }}
        isExternalFilterPresent={isExternalFilterPresent}
        doesExternalFilterPass={doesExternalFilterPass}
        quickFilterText={searchTerm}
        onGridReady={onGridReady}
        onSelectionChanged={handleSelectionChanged}
      />
    </div>
  );
}

function AllowQuickFilter({ value }) {
  return value ? `${value}` : "";
}

const styles = (theme) => `
    .ag-cell {
        display: flex;
        align-items: center; /* vertical alignment */
    }

    .ag-cell:has(.nombreCompleto) {
        line-height: 2; /* your desired line height */
    }
    
    .ellipsis-cell {
        white-space: nowrap;
        overflow: hidden;
        text-overflow: ellipsis;
    }

    /* Header background */
    .ag-theme-alpine .ag-header {
        background-color: var(--${theme}); /* Replace with your desired bg color */
    }

    /* Header text color */
    .ag-theme-alpine .ag-header-cell-label {
        color: white;
    }

    .ag-header-cell-resize {
    &:after {
        background-color: white;
        opacity: 0.3;
    }

    .actions-col .ag-header-cell-label {
        justify-content: center;
    }
`;

const NombreCompleto = ({ data: empleado }) => {
  return (
    <div className="nombreCompleto">
      <p className="m-0">{`${empleado.nombre}`}</p>
      <p className="m-0">
        {`${empleado.primerApellido} ${empleado.segundoApellido}`}
      </p>
    </div>
  );
};

function IDCol({
  value,
  data,
  onClickEmpleado,
  onClickNotas,
}) {
  return (
    <div
      style={{ position: "relative" }}
      className="h-100 d-flex align-items-center w-100 justify-content center"
    >
      <NotasStatus
        data={data}
        onClickNotas={onClickNotas}
      />
      <span
        onClick={onClickEmpleado}
        className="m-0 idStr"
      >
        {value}
      </span>
    </div>
  );
}

function NotasStatus({ data, onClickNotas }) {
  const openNotasModal = () => {
    onClickNotas();
    console.log(data);
  };

  const notasStatus = data[
    "notas-correccion-pagos"
  ]?.reduce(
    (acc, nota) => {
      acc.total += 1;
      if (!nota.revisada) acc.status = false;
      return acc;
    },
    { status: true, total: 0 }
  );

  return (
    <>
      {data["notas-correccion-pagos"].length > 0 && (
        <span
          onClick={openNotasModal}
          style={{
            fontSize: "0.7rem",
            position: "absolute",
            top: -10,
            right: -10,
          }}
          className={`${
            notasStatus.status
              ? "text-success"
              : "text-danger"
          } hover-pointer`}
        >
          <FaCircle />
        </span>
      )}
      {data["notas-correccion-pagos"].length == 0 && (
        <span
          onClick={openNotasModal}
          style={{
            fontSize: "1.35rem",
            position: "absolute",
            top: -8,
            right: -14,
          }}
          className="text-primary addNoteIcon hover-pointer"
        >
          <TbFilePlus />
        </span>
      )}
    </>
  );
}

function MontoCell({
  th,
  montoStr,
  setShowModalConcepto,
  setConceptoID,
  setMonto,
}) {
  const handleClick = () => {
    if (th.idConcepto) {
      setShowModalConcepto(true);
      setConceptoID(th.idConcepto);
      setMonto(montoStr);
    }
  };

  return (
    <p
      className="m-0"
      onClick={handleClick}
    >
      {toMXN(montoStr)}
    </p>
  );
}

function MontoHeader({ displayName, th }) {
  return (
    <div className="d-flex gap-1 flex-column align-items-center text-white w-100">
      <b>{displayName}</b>
      <span>{th.descripcion}</span>
      <span
        style={{
          fontSize: "0.7rem",
        }}
      >{`(${th.tipoConcepto})`}</span>
    </div>
  );
}

function TotalCell({ monto, variant, isTotal = false }) {
  const styles = isTotal ? { fontSize: "1rem" } : {};
  return (
    <span
      className={`${
        monto != 0
          ? monto > 0
            ? `text-${variant}`
            : monto < 0
            ? `text-danger`
            : ""
          : ""
      } ${isTotal ? "fw-bold" : ""}`}
      style={styles}
    >{`${monto != 0 ? toMXN(monto) : "--"}`}</span>
  );
}

function buildConceptoColDef(
  colDataObject,
  setShowModalConcepto,
  setConceptoID,
  setMonto
) {
  return {
    ...buildPartialConceptoColObject(colDataObject),
    cellRenderer: ({ value }) => {
      return (
        <MontoCell
          th={colDataObject}
          montoStr={value}
          setShowModalConcepto={setShowModalConcepto}
          setConceptoID={setConceptoID}
          setMonto={setMonto}
        />
      );
    },
  };
}

function buildDynamicColDefs(
  dynamicColsData,
  setShowModalConcepto,
  setConceptoID,
  setMonto
) {
  const dynamicColDefinitions = {
    percepciones: [],
    deducciones: [],
  };
  dynamicColsData.percepciones.forEach((colDataObject) => {
    dynamicColDefinitions.percepciones.push(
      buildConceptoColDef(
        colDataObject,
        setShowModalConcepto,
        setConceptoID,
        setMonto
      )
    );
  });
  dynamicColsData.deducciones.forEach((colDataObject) => {
    dynamicColDefinitions.deducciones.push(
      buildConceptoColDef(
        colDataObject,
        setShowModalConcepto,
        setConceptoID,
        setMonto
      )
    );
  });
  return dynamicColDefinitions;
}
