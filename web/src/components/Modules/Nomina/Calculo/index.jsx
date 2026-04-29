import Card from "@utilitiesComponents/card/Card";
import { loadHook } from "@utils/lattice-design";
import { useEffect, useState } from "react";
import { ProgressBar } from "react-bootstrap";
import { BsDatabaseFillGear } from "react-icons/bs";
import TablaEmpleadosVirtualizada from "../TablaEmpleadosVirtualizada";
import * as XLSX from "xlsx";
import LoaderFullWidth from "@common/LoaderFullWidth";
import { usePermission } from "@hooks/usePermission";
import { usePermissionScreens } from "@hooks/usePermissionScreens";
import { PANTALLAS } from "@utils/constantes-sistema/pantallas";
import { useNavigate } from "react-router-dom";
import AccionesCalculo from "./AccionesCalculo";
import ConfigCalculadora from "./ConfigCalculadora.jsx";
import Procesando from "./Procesando";
import { axiosInstance } from "@utils/axios.config";

const empleadoURL = `/recursos_humanos/proceso-nomina/filtros/empleados`;

export default function CalculoNomina() {
  usePermissionScreens(PANTALLAS.CALCULO_DE_NOMINA);
  const { can } = usePermission();
  const navigate = useNavigate();
  const [currentVista, setCurrentVista] = useState("configuracion");
  const [searchInResults, setSearchInResults] = useState("");
  const [empleados, setEmpleados] = useState(null);
  const [omitidos, setOmitidos] = useState([]);
  const [calculoForm, setCalculoForm] = useState({
    tipo_nomina: "ordinaria",
    periodo: "",
    periodo_formatted: "",
    descripcion: "",
    year: "",
    tabulador: null,
    periodo_hasta: "",
    periodo_hasta_formatted: "",
    year_hasta: "",
  });
  const [loading, setLoading] = useState(false);
  const [showConfigParams, setShowConfigParams] = useState(false);
  const [visibleRows, setVisibleRows] = useState({
    selected: true,
    unselected: true,
  });
  const [lote, setLote] = useState({
    seleccionados: [],
    omitidos: [],
  });
  const [totalResults, setTotalResults] = useState(0);
  const [error, setError] = useState("");
  const [file, setFile] = useState(null);

  useEffect(() => {
    fetchEmpleados();
  }, []);

  const updateLote = (selectedIndexes, unselectedIndexes) => {
    setLote({
      seleccionados: selectedIndexes,
      omitidos: unselectedIndexes,
    });
  };

  function fetchEmpleados() {
    setLoading(true);
    // console.log(searchTerm, filtro);
    // return;
    setEmpleados(null);
    setSearchInResults("");
    axiosInstance
      .get(`${empleadoURL}`)
      // .get(`${empleadoURL}?${filtro}=${searchTerm}`)
      .then((axiosResp) => {
        console.log("Object structure", axiosResp.data[0]);
        if (axiosResp.data.length > 0) {
          setEmpleados(axiosResp.data);
          setLote({
            seleccionados: [],
            omitidos: axiosResp.data.map((_, i) => i),
          });
          setTotalResults(axiosResp.data.length);
        } else {
          setEmpleados([]);
        }
        setLoading(false);
      });
  }

  function calcularNomina(calculoForm) {
    // console.log(calculoForm);
    setCurrentVista("calculando");
  }

  const handleFileChange = (e) => {
    console.log("handleFileChange");

    const excelFile = e.target.files[0];
    if (!excelFile) return;

    const reader = new FileReader();
    reader.onload = (evt) => {
      const filteredEmpleados = filterEmpleadosByListaRFCs(evt, empleados);
      console.log(filteredEmpleados);

      setEmpleados(filteredEmpleados);
      setTotalResults(filteredEmpleados.length);
      setLote({
        seleccionados: [],
        omitidos: filteredEmpleados.map((_, i) => i),
      });
    };
    reader.readAsBinaryString(excelFile);
  };

  return (
    <>
      {currentVista == "calculando" && (
        <Procesando
          calculoForm={calculoForm}
          empleados={empleados}
          setCurrentVista={setCurrentVista}
          lote={lote.seleccionados}
        />
      )}
      {currentVista == "configuracion" && (
        <Card title={"Seleccionar Personal"}>
          <div className="d-flex flex-column gap-4 align-items-start w-100">
            {!empleados && <LoaderFullWidth />}

            {empleados && empleados.length > 0 && (
              <>
                <AccionesCalculo
                  empleados={empleados}
                  omitidos={omitidos}
                  searchInResults={searchInResults}
                  setSearchInResults={setSearchInResults}
                  showConfigParams={showConfigParams}
                  setShowConfigParams={setShowConfigParams}
                  visibleRows={visibleRows}
                  setVisibleRows={setVisibleRows}
                  lote={lote}
                  can={can}
                  totalResults={totalResults}
                  file={file}
                  setFile={setFile}
                  handleFileChange={handleFileChange}
                  navigate={navigate}
                />
                {can("Calculadora") && showConfigParams && (
                  <ConfigCalculadora
                    calcularNomina={calcularNomina}
                    omitidos={omitidos}
                    calculoForm={calculoForm}
                    setCalculoForm={setCalculoForm}
                    exportarExcel={exportarExcel}
                    error={error}
                    setError={setError}
                    lote={lote}
                    empleados={empleados}
                    can={can}
                  />
                )}
              </>
            )}

            {empleados && empleados.length > 0 && (
              <TablaEmpleadosVirtualizada
                empleados={empleados}
                quickFilterText={searchInResults}
                visibleRows={visibleRows}
                setVisibleRows={setVisibleRows}
                loteState={lote}
                onLoteChange={updateLote}
                setTotalResults={setTotalResults}
              />
            )}

            {empleados && empleados.length == 0 && (
              <h3 className="text-center w-100 my-4">Sin Resultados</h3>
            )}
          </div>
        </Card>
      )}
    </>
  );
}

const filterEmpleadosByListaRFCs = (evt, empleados) => {
  const data = evt.target.result;
  const workbook = XLSX.read(data, {
    type: "binary",
  });

  // Get the first sheet
  const sheetName = workbook.SheetNames[0];
  const sheet = workbook.Sheets[sheetName];

  // Read as arrays instead of objects (no headers)
  const rows = XLSX.utils.sheet_to_json(sheet, {
    header: 1, // ✅ returns a 2D array
    defval: "", // empty cells = ""
  });

  // Extract first column (RFCs), filter out empty
  const listaRFCs = rows
    .map((row) => row[0]) // take first cell of each row
    .filter((rfc) => rfc && rfc.toString().trim() !== "");

  console.log("RFCs:", listaRFCs);
  const filteredEmpleados = empleados.filter((empleado) =>
    listaRFCs.includes(empleado.rfc)
  );
  console.log("Empleados:", filteredEmpleados);

  return filteredEmpleados;
};

function exportarExcel(empleados, lote, calculoForm) {
  console.log(empleados);
  console.log(lote.seleccionados);
  const filteredEmpleados = lote.seleccionados.map((idx) => empleados[idx]);

  const excelEmpleados = filteredEmpleados.map((emp) => ({
    Empleado: emp.numeroEmpleado,
    "Nombre Compledo": `${emp.nombre} ${emp.primerApellido} ${emp.segundoApellido}`,
    RFC: emp.rfc,
    CURP: emp.curp,
    "Centro de Trabajo": emp.claveCct,
    "Clave Federal": emp.claveFederal,
    Región: emp.region,
    Puesto: emp.puesto,
    Horas: emp.horas,
    "Tipo Nómina": emp.tipoNomina,
    Categoría: emp.categoria,
    "Región CCT": emp.centroTrabajoRegion,
    "Clave Zona": emp.claveZona,
    "Zona Escolar": emp.zonaEscolar,
    Modelo: emp.modeloNombre,
    "Tipo Modelo": emp.tipoModelo,
    "Modelo Sub Nombre": emp.modeloSubNombre,
    "Código de Pago": emp.codigoPago,
    Unidad: emp.unidad,
    "Sub-Unidad": emp.subUnidad,
  }));

  // Crea una nueva hoja de trabajo
  const worksheet = XLSX.utils.json_to_sheet(excelEmpleados);
  // Crea un libro de trabajo
  const workbook = XLSX.utils.book_new();
  // Agrega la hoja de trabajo al libro
  XLSX.utils.book_append_sheet(workbook, worksheet, "Datos");
  // Exporta el archivo
  XLSX.writeFile(workbook, `${calculoForm.descripcion}.xlsx`);
}
