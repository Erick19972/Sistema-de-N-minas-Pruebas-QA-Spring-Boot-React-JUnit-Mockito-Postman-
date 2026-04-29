import { axiosInstance } from "@utils/axios.config";
import { useState, useEffect } from "react";
import { AgGridReact } from "ag-grid-react";
import {
  AllCommunityModule,
  ModuleRegistry,
} from "ag-grid-community";
import { useRef } from "react";
import { AG_GRID_LOCALE_ES } from "@ag-grid-community/locale";
import { Button, Form, Spinner } from "react-bootstrap";
import { FaTrash, FaUpload } from "react-icons/fa6";
import { FaCheckCircle } from "react-icons/fa";
import { IoClose } from "react-icons/io5";
import centrosDeTrabajoService from "@services/centros-trabajo";
import LoaderFullWidth from "@common/LoaderFullWidth";
import { TbReload } from "react-icons/tb";

ModuleRegistry.registerModules([AllCommunityModule]);

export default function CentrosDeTrabajoV2() {
  const [centrosDeTrabajo, setCentrosDeTrabajo] =
    useState(null);
  const [search, setSearch] = useState("");
  const fileInputRef = useRef(null);
  const [file, setFile] = useState(null);

  const handleFileChange = (e) => {
    setFile({
      file: e.target.files[0],
      name: e.target.files[0].name,
    });
  };

  const handleUpload = async (formData) => {
    const resp = await centrosDeTrabajoService.cargaMasiva(
      formData
    );
    return resp;
  };

  useEffect(() => {
    fetchData();
  }, []);

  const fetchData = async () => {
    setCentrosDeTrabajo(null);
    centrosDeTrabajoService
      .getAll()
      .then((data) => {
        setCentrosDeTrabajo(data);
      })
      .catch((error) => {
        console.error(
          "Error al obtener centros de trabajo:",
          error
        );
      });
  };

  return (
    <div>
      <div className="d-flex gap-2 w-100 justify-content-between mb-3">
        <div className="d-flex align-items-center gap-2">
          <Form.Control
            style={{ width: "20rem" }}
            type="text"
            placeholder="Buscar"
            value={search}
            onChange={(e) => setSearch(e.target.value)}
          />
          <Button
            onClick={() => fetchData()}
            className="py-2"
          >
            <TbReload />
          </Button>
        </div>

        <FileUploader
          file={file}
          setFile={setFile}
          handleFileChange={handleFileChange}
          handleUpload={handleUpload}
          fileInputRef={fileInputRef}
          fetchData={fetchData}
        />
      </div>

      {!centrosDeTrabajo && (
        <LoaderFullWidth msg="Cargando..." />
      )}
      {centrosDeTrabajo && (
        <div style={{ height: "65vh", width: "100%" }}>
          <AgGridReact
            rowData={centrosDeTrabajo}
            columnDefs={getColumnDefs()}
            quickFilterText={search}
            // autoSizeStrategy={{
            //   type: "fitCellContents",
            // }}
            defaultColDef={{
              flex: 1,
              minWidth: 100,
              getQuickFilterText: ({ value }) =>
                value ?? "--",
              valueFormatter: ({ value }) => value ?? "--",
            }}
          />
        </div>
      )}
    </div>
  );
}

function FileUploader({
  file,
  setFile,
  handleFileChange,
  handleUpload,
  fileInputRef,
  fetchData,
}) {
  const [loading, setLoading] = useState(false);
  const handleClick = () => {
    fileInputRef.current?.click();
  };
  const [success, setSuccess] = useState(false);

  const onUpload = async () => {
    setLoading(true);
    const formData = new FormData();
    formData.append("file", file.file);
    const resp = await handleUpload(formData);
    setTimeout(() => {
      setSuccess(true);
      setLoading(false);
    }, 1000);
    // console.log(resp);
    // setLoading(false);
  };

  const handleReset = () => {
    setFile(null);
    setSuccess(false);
  };

  return (
    <>
      {loading && (
        <div className="d-flex justify-content-center align-items-center gap-3">
          <Spinner
            animation="border"
            role="status"
          />
          <span className="visually-hidden">
            Cargando...
          </span>
        </div>
      )}

      {success && (
        <div className="d-flex justify-content-center align-items-center gap-1">
          <span
            className="text-success"
            style={{
              marginTop: "-0.2rem",
              fontSize: "1.05rem",
            }}
          >
            <FaCheckCircle />
          </span>
          <span className="text-success">
            {"Archivo subido correctamente"}
          </span>
          <span
            className="text-muted"
            style={{
              cursor: "pointer",
              fontSize: "1.1rem",
            }}
            onClick={handleReset}
          >
            <IoClose />
          </span>
        </div>
      )}

      {!file && !loading && (
        <Button
          onClick={handleClick}
          className="py-2"
        >
          <div className="d-flex align-items-center gap-1">
            <FaUpload />
            <span>{"Carga Masiva"}</span>
          </div>
        </Button>
      )}

      {file && !loading && !success && (
        <div className="d-flex align-items-center gap-3">
          <FaTrash
            onClick={() => setFile(null)}
            style={{ cursor: "pointer" }}
          />
          <span className="text-decoration-underline">
            {file.name}
          </span>
          <Button
            className="py-2"
            onClick={onUpload}
          >
            {"Subir Archivo"}
          </Button>
        </div>
      )}

      <Form.Control
        type="file"
        ref={fileInputRef}
        onChange={handleFileChange}
        className="d-none"
      />
    </>
  );
}

function getColumnDefs() {
  return [
    { headerName: "ID", field: "id" },
    { headerName: "Clave CCT", field: "claveCct" },
    { headerName: "Nombre", field: "nombre", flex: 4 },
    { headerName: "Región", field: "serreg" },
    { headerName: "Municipio", field: "municipio" },
    { headerName: "Localidad", field: "localidad" },

    // { headerName: "Zona Escolar", field: "zonaEscolar" },
    // { headerName: "Colonia", field: "colonia" },
    // { headerName: "Codigo Postal", field: "codPostal" },
    // { headerName: "Sector", field: "sector" },
    {
      headerName: "Habilitado",
      field: "habilitado",
      valueFormatter: ({ value }) =>
        value == "S" ? "Si" : "No",
    },
    // { headerName: "Clave Sector", field: "cctSector" },
    // { headerName: "Clave Zona", field: "cctZona" },
    // { headerName: "Clave Region", field: "cctSerreg" },
  ];
}
