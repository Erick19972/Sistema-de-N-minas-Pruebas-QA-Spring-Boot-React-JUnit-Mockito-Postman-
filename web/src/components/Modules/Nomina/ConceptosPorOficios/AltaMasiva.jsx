import Card from "@utilitiesComponents/card/Card";
import { loadHook } from "@utils/lattice-design";
import { useEffect, useState, useCallback } from "react";
import { Button, Form, Spinner } from "react-bootstrap";
import TablaEmpleadosVirtualizada from "../TablaEmpleadosVirtualizada";
import * as XLSX from "xlsx";
import LoaderFullWidth from "@common/LoaderFullWidth";
import { usePermission } from "@hooks/usePermission";
import { usePermissionScreens } from "@hooks/usePermissionScreens";
import { PANTALLAS } from "@utils/constantes-sistema/pantallas";
import ProcesoNomina from "@services/nominas/procesoNomina.service";
import { FaCircleInfo } from "react-icons/fa6";

export default function AltaMasiva({
  onAceptar,
  onCancelar,
  empleadosYaSeleccionados = [],
}) {
  const [searchTerm, setSearchTerm] = useState("");
  const [searchInResults, setSearchInResults] = useState("");
  const [empleados, setEmpleados] = useState(null);
  const [omitidos, setOmitidos] = useState([]);
  const [filtro, setFiltro] = useState(filtrosArray[0].value);

  const [loading, setLoading] = useState(true);
  const [showConfigParams, setShowConfigParams] = useState(false);
  const [visibleRows, setVisibleRows] = useState({
    selected: true,
    unselected: true,
  });
  const [lote, setLote] = useState(null); 
  const [initialTotal, setInitialTotal] = useState(0);
  const [filteredCount, setFilteredCount] = useState(0);

  const { can } = usePermission();
  usePermissionScreens(PANTALLAS.CALCULO_DE_NOMINA);
  const [file, setFile] = useState(null);
  const [isAccepting, setIsAccepting] = useState(false);
  const [tableKey, setTableKey] = useState(Date.now());

  const handleFileChange = (e) => {
    const excelFile = e.target.files[0];
    if (!excelFile) return;

    const reader = new FileReader();
    reader.onload = (evt) => {
      const data = evt.target.result;
      const workbook = XLSX.read(data, {
        type: "binary",
      });

      const sheetName = workbook.SheetNames[0];
      const sheet = workbook.Sheets[sheetName];

      const rows = XLSX.utils.sheet_to_json(sheet, {
        header: 1,
        defval: "",
      });

      const rfcs = rows
        .map((row) => row[0])
        .filter((rfc) => rfc && rfc.toString().trim() !== "");

      const filteredEmpleados = empleados.filter((empleado) =>
        rfcs.includes(empleado.rfc)
      );
      setEmpleados(filteredEmpleados);
      setInitialTotal(filteredEmpleados.length);
      setFilteredCount(filteredEmpleados.length);
      setLote({
        seleccionados: [],
        omitidos: filteredEmpleados.map((_, i) => i),
      });
    };

    reader.readAsBinaryString(excelFile);
  };

  useEffect(() => {
    if (empleados) {
      const seleccionadosIds = new Set(
        empleadosYaSeleccionados.map((e) => e.idRegistroEmpleado)
      );
      const nuevosSeleccionados = [];
      const nuevosOmitidos = [];

      empleados.forEach((empleado, index) => {
        if (seleccionadosIds.has(empleado.idRegistroEmpleado)) {
          nuevosSeleccionados.push(index);
        } else {
          nuevosOmitidos.push(index);
        }
      });
      setLote({
        seleccionados: nuevosSeleccionados,
        omitidos: nuevosOmitidos,
      });
      setTableKey(Date.now());
    }
  }, [empleados, empleadosYaSeleccionados]);

  useEffect(() => {
    buscarEmpleado();
  }, []);

  async function buscarEmpleado() {
    setLoading(true);
    setEmpleados(null);
    setLote(null);
    setSearchInResults("");

    const axiosResp = await ProcesoNomina.getEmpleadoFiltrado(
      filtro,
      searchTerm
    );

    if (axiosResp && axiosResp.length > 0) {
      setEmpleados(axiosResp);
      setInitialTotal(axiosResp.length);
      setFilteredCount(axiosResp.length); 
    } else {
      setEmpleados([]);
      setInitialTotal(0);
      setFilteredCount(0); 
    }
    setLoading(false);
  }

  const handleAceptarClick = () => {
    setIsAccepting(true);
    const empleadosSeleccionados = lote.seleccionados.map(
      (idx) => empleados[idx]
    );
    setTimeout(() => {
      onAceptar(empleadosSeleccionados);
      setIsAccepting(false);
    }, 500);
  };

  const handleFilterCountChange = useCallback((count) => {
    setFilteredCount(count);
  }, []);

  return (
    <Card title={"Seleccionar Personal"}>
      <div className="d-flex flex-column gap-4 align-items-start w-100">
        {(loading || !lote) && <LoaderFullWidth />}

        {!loading && lote && (
          <>
            {empleados.length > 0 ? (
              <>
                <BuscarMasExtraInfo
                  searchInResults={searchInResults}
                  setSearchInResults={setSearchInResults}
                  visibleRows={visibleRows}
                  setVisibleRows={setVisibleRows}
                  lote={lote}
                  can={can}
                  totalResults={filteredCount}
                  handleFileChange={handleFileChange}
                />
                <div className="d-flex justify-content-end mt-3 gap-2">
                  <Button
                    variant="secondary"
                    onClick={onCancelar}
                    disabled={isAccepting}
                  >
                    Cancelar
                  </Button>
                  <Button
                    variant="primary"
                    onClick={handleAceptarClick}
                    disabled={lote.seleccionados.length === 0 || isAccepting}
                  >
                    {isAccepting ? (
                      <>
                        <Spinner
                          as="span"
                          animation="border"
                          size="sm"
                          role="status"
                          aria-hidden="true"
                        />
                        <span className="ms-2">Procesando...</span>
                      </>
                    ) : (
                      `Aceptar (${lote.seleccionados.length} seleccionados)`
                    )}
                  </Button>
                </div>
                <TablaEmpleadosVirtualizada
                  key={tableKey} 
                  empleados={empleados}
                  quickFilterText={searchInResults}
                  visibleRows={visibleRows}
                  loteState={lote}
                  onLoteChange={(selectedIndexes, unselectedIndexes) => {
                    setLote({
                      seleccionados: selectedIndexes,
                      omitidos: unselectedIndexes,
                    });
                  }}
                  onFilterCountChange={handleFilterCountChange}
                   setTotalResults={setFilteredCount}
                />
              </>
            ) : (
              <h3 className="text-center w-100 my-4">Sin Resultados</h3>
            )}
          </>
        )}
      </div>
      <hr />
    </Card>
  );
}

const filtrosArray = [
  { value: "rfc", label: "RFC" },
  { value: "numeroEmpleado", label: "Numero de Empleado" },
  { value: "nombre", label: "Nombre" },
  { value: "primerApellido", label: "Primer Apellido" },
  { value: "segundoApellido", label: "Segundo Apellido" },
  { value: "curp", label: "CURP" },
  { value: "centroTrabajo", label: "Centro de Trabajo" },
  { value: "claveFederal", label: "Clave Federal" },
  { value: "puesto", label: "Puesto" },
  { value: "categoria", label: "Categoría" },
  { value: "codigoPago", label: "Código de Pago" },
  { value: "unidad", label: "Unidad" },
  { value: "subUnidad", label: "Sub Unidad" },
  { value: "horas", label: "Horas" },
];

function BuscarMasExtraInfo({
  searchInResults,
  setSearchInResults,
  visibleRows,
  setVisibleRows,
  lote,
  can,
  totalResults, 
  handleFileChange,
}) {
  const [brandTheme] = loadHook("useTheme");

  return (
    <div
      className={`pt-4 mb-4 d-flex gap-4 w-100 justify-content-between`}
    >
      <div className="d-flex flex-column gap-3 justify-content-between align-items-start">
        <div>
          <div className="d-flex gap-3 mb-0">
            <Form.Control
              className="mb-2"
              style={{
                width: "15rem",
              }}
              type="text"
              placeholder="Buscar en resultados..."
              value={searchInResults}
              onChange={(e) => {
                setSearchInResults(e.target.value);
              }}
              name="search"
            />

            <div
              style={{ gap: "0.3rem" }}
              className={`d-flex mb-1 align-items-end`}
            >
              <b
                className={`m-0 text-${brandTheme}`}
                style={{
                  fontWeight: 600,
                  fontSize: "1.38rem",
                }}
              >
                {totalResults}
              </b>
              <span
                style={{
                  marginBottom: "0.2rem",
                }}
              >
                {"resultados"}
              </span>
            </div>
          </div>
          <div
            className={`d-flex flex-column mb-2 gap-2 py-2`}
            style={{ paddingLeft: "0.35rem" }}
          >
            <div className="d-flex gap-2 w-100">
              <Form.Switch
                type="switch"
                checked={visibleRows.selected}
                onChange={() => {
                  const prev = visibleRows.selected;
                  setVisibleRows({
                    ...visibleRows,
                    selected: !prev,
                  });
                }}
              />
              <b
                style={{
                  fontSize: "1.1rem",
                }}
              >
                {lote.seleccionados.length}
              </b>
              <span>{"Seleccionados"}</span>
            </div>

            <div className="d-flex gap-2 w-100">
              <Form.Switch
                type="switch"
                checked={visibleRows.unselected}
                onChange={() => {
                  const prev = visibleRows.unselected;
                  setVisibleRows({
                    ...visibleRows,
                    unselected: !prev,
                  });
                }}
              />
              <b
                style={{
                  fontSize: "1.1rem",
                }}
              >
                {lote.omitidos.length}
              </b>
              <span>{"Omitidos"}</span>
            </div>
          </div>
        </div>
      </div>

      <div className="d-flex flex-column justify-content-between align-items-end gap-5">
        <div>
          <SeleccionadorPorExcel
            onChange={handleFileChange}
            can={can}
          />
        </div>
      </div>
    </div>
  );
}

function SeleccionadorPorExcel({ onChange, can }) {
    return (
        <div className="w-100 d-flex flex-column align-items-center gap-2">
            {can("Subir Archivo Calculo") && (
                <Form.Control
                    onChange={onChange}
                    type="file"
                />
            )}

            <div>
                <div className="w-100 d-flex pt-2 gap-2">
                    <span>
                        <FaCircleInfo />
                    </span>
                    <p
                        className="text-center w-100"
                        style={{
                            // width: "17rem",
                            fontSize: "0.85rem",
                        }}
                    >{`Sube un archivo excel que contenga una lista de RFCs`}</p>
                </div>
            </div>
        </div>
    );
}
