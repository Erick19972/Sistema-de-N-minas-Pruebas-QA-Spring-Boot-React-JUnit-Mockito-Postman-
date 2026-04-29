import { FormControl, InputLabel, MenuItem, Select } from "@mui/material";
import Card from "@utilitiesComponents/card/Card";
import { loadHook } from "@utils/lattice-design";
import { Button } from "react-bootstrap";
import { SlOptions } from "react-icons/sl";
import { FaPlus, FaSave } from "react-icons/fa";
import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { firmantesService } from "@services/firmantes.service";
import { axiosInstance } from "@utils/axios.config";

const handleChange = (event) => {
  const value = event.target.value;
  setFirmantesData(value);
};

const handleSaveFirmantes = async (firmantes) => {
  try {
    const responseFirmantes = await firmantesService.crearFirmantes(firmantes);
    if (responseFirmantes && responseFirmantes.status == 200) {
      alert("El guardado de firmantes se ejecuto con exito");
    }
  } catch (error) {
    console.error("Error al guardar firmantes:", error);
  }
};

const urls = {
  tiposDocumento: `/recursos_humanos/tipo_documentos/firma-electronica`,
  usuarios: `/recursos_humanos/api/usuarios`,
};

const tiposDocumento = [
  { title: "FUP", value: "fup" },
  { title: "Filiación", value: "Filiacion" },
  { title: "Orden de Presentación", value: "orden-pres" },
];

export default function Firmantes() {
  const [showNuevo, setShowNuevo] = useState(false);

  return (
    <div>
      {showNuevo == false && <Documentos setShowNuevo={setShowNuevo} />}
      {showNuevo == true && <FirmantesUI setShowNuevo={setShowNuevo} />}
    </div>
  );
}

function Documentos({ setShowNuevo }) {
  const [tiposDocumento, setTiposDocumento] = useState(null);
  const [loading, setLoading] = loadHook("useLoader");

  useEffect(() => {
    setLoading(true);
    Promise.all([axiosInstance.get(urls.tiposDocumento)]).then(
      ([documentosResp, usuariosResp]) => {
        console.log(documentosResp.data);
        setTiposDocumento(documentosResp.data);
        setLoading(false);
      }
    );
  }, []);

  return (
    <div className="d-flex flex-column gap-4 align-items-start">
      <Button
        onClick={() => {
          setShowNuevo(true);
        }}
      >
        Agregar Documento
      </Button>
      <Card title={"Documentos"}>
        <TablaDocumentos
          tableHeads={[
            "ID",
            "Documento",
            "Descripción",
            "Habilitado",
            "Tipo de Autorización",
            "Tipo de Carga",
            "Tipo de Trámite",
          ]}
          actionsTh={true}
        >
          {tiposDocumento &&
            tiposDocumento.map((documento) => {
              return <Documento_TR key={documento.id} documento={documento} />;
            })}
        </TablaDocumentos>
      </Card>
    </div>
  );
}

function Documento_TR({ documento }) {
  return (
    <tr>
      <td>{documento.id}</td>
      <td>
        <Link className="link" to={"#"}>
          {documento.nombreDocumento}
        </Link>
      </td>
      <td>{documento.descripcion}</td>
      <td>{documento.habilitado}</td>
      <td>{documento.tipoAutorizacionId}</td>
      <td>{documento.tipoCargaId}</td>
      <td>{documento.tipoTramiteId}</td>
      <td>
        <Button>Agregar Firmantes</Button>
      </td>
    </tr>
  );
}
function FirmantesUI({ setShowNuevo }) {
  const [tiposDocumento, setTiposDocumento] = useState(null);
  const [usuarios, setUsuarios] = useState(null);
  const [loading, setLoading] = loadHook("useLoader");
  const [firmantesData, setFirmantesData] = useState({
    usuarioId: null,
    tipoDocumentoId: null,
    tipoAccionId: null,
    usoFirma: "",
    notificar: true,
  });

  const handleTipoDocumentoChange = (nuevoValor) => {
    setFirmantesData((prev) => ({
      ...prev,
      tipoDocumentoId: nuevoValor,
    }));
  };

  useEffect(() => {
    setLoading(true);
    Promise.all([
      axiosInstance.get(urls.tiposDocumento),
      axiosInstance.get(urls.usuarios),
    ]).then(([documentosResp, usuariosResp]) => {
      setTiposDocumento(documentosResp.data);
      setUsuarios(usuariosResp.data);
      setLoading(false);
    });
  }, []);

  return (
    <div className="d-flex flex-column gap-4 align-items-start">
      {tiposDocumento && usuarios && (
        <>
          {/* <Button>Nuevo</Button> */}
          <Card title={"Agregar Firmantes a Tipo de Documento"}>
            <div className="d-flex flex-row gap-3 align-items-end mb-3">
              <div className="d-flex flex-column gap-2">
                <b className="m-0">Tipo de Documento</b>
                {tiposDocumento && (
                  <MUI_Select
                    options={tiposDocumento}
                    onChange={handleTipoDocumentoChange}
                  />
                )}
              </div>
              <Button
                style={{ height: "3.5rem" }}
                onClick={handleAddFirmanteRow}
              >
                <FaPlus className="me-2" />
                Agregar Firmante
              </Button>
            </div>
            <TablaFirmantes
              tableHeads={["Orden", "Accion", "Puesto", "Firmante"]}
              actionsTh={true}
            >
              <Test_TR usuarios={usuarios} />
            </TablaFirmantes>

            <div className="center mt-4 gap-3">
              <Button
                onClick={() => {
                  setShowNuevo(false);
                }}
              >
                Cancelar
              </Button>
              <Button onClick={handleSaveFirmantes}>
                <FaSave className="me-2" />
                Guardar
              </Button>
            </div>
          </Card>
        </>
      )}
    </div>
  );
}

function Test_TR({ usuarios }) {
  return (
    <tr>
      <td>
        <Select defaultValue={"test"} className="bg-white">
          <MenuItem value={"test"}>1</MenuItem>
        </Select>
      </td>
      <td>
        <Select defaultValue={"test"} className="bg-white">
          <MenuItem value={"test"}>Elaboró</MenuItem>
        </Select>
      </td>
      <td>
        <Select defaultValue={"test"} className="bg-white">
          <MenuItem value={"test"}>Subsecretaria</MenuItem>
        </Select>
      </td>
      <td>
        <Select defaultValue={usuarios[0].id} className="bg-white">
          {usuarios.map((usuario) => (
            <MenuItem key={usuario.id} value={usuario.id}>
              {usuario.nombre}
            </MenuItem>
          ))}
        </Select>
      </td>
      <td className="center" style={{ height: "4.7rem" }}>
        <SlOptions />
      </td>
    </tr>
  );
}

function MUI_Select({ options, onChange }) {
  return (
    <FormControl style={{ width: "10rem" }}>
      <Select
        labelId="select-label"
        defaultValue={options[0]?.id || ""}
        onChange={(e) => onChange(e.target.value)}
      >
        {options.map((option) => (
          <MenuItem key={option.id} value={option.id}>
            {option.nombreDocumento}
          </MenuItem>
        ))}
      </Select>
    </FormControl>
  );
}

function TablaFirmantes({ tableHeads, actionsTh, children }) {
  const [theme] = loadHook("useTheme");
  return (
    <div className="table-responsive">
      <table className="table table-hover table-striped">
        <thead>
          <tr>
            {tableHeads.map((th) => {
              return (
                <th key={th} className={`bg-${theme} text-white`}>
                  {th}
                </th>
              );
            })}
            {actionsTh && (
              <th className={`bg-${theme} text-white text-center`}>Acciones</th>
            )}
          </tr>
        </thead>

        <tbody>{children}</tbody>
      </table>
    </div>
  );
}

function TablaDocumentos({ tableHeads, actionsTh, children }) {
  const [theme] = loadHook("useTheme");
  return (
    <div className="table-responsive">
      <table className="table table-hover table-striped">
        <thead>
          <tr>
            {tableHeads.map((th) => {
              return (
                <th key={th} className={`bg-${theme} text-white`}>
                  {th}
                </th>
              );
            })}
            {actionsTh && (
              <th className={`bg-${theme} text-white text-center`}>Acciones</th>
            )}
          </tr>
        </thead>

        <tbody>{children}</tbody>
      </table>
    </div>
  );
}
