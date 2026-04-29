import { useEffect, useState, useMemo } from "react";
import { loadHook } from "@utils/lattice-design";
import SeccionarDataEmpleado from "@utils/seccionar-data-empleado";
import { Form, Tabs, Tab, Button } from "react-bootstrap";
import TableContainer from "@common/TableContainer";
import { axiosInstance } from "@utils/axios.config";
import DatosPersonalesService from "@services/empleados/datos-personales";

const nivelMaximoDeEstudiosURL = `/recursos_humanos/catalogos/datos_personales/nivel-maximo-estudios`;

const estadoCivilURL = `/recursos_humanos/catalogos/datos_personales/estado-civil`;

const getNestedValue = (obj, path) => {
  if (!path) return undefined;
  return path
    .split(".")
    .reduce((acc, part) => acc && acc[part], obj);
};

export default function DatosPersonales({ empleado }) {
  const [seccionesEmpleado, setSeccionesEmpleado] =
    useState(null);
  const [nominasPlazasActuales, setNominasPlazasActuales] =
    useState([]);
  const [
    nominasPlazasHistoricas,
    setNominasPlazasHistoricas,
  ] = useState([]);
  const [capitalHumanoPlazas, setCapitalHumanoPlazas] =
    useState([]);
  const [editingSectionIndex, setEditingSectionIndex] =
    useState(null);
  const [draftEmpleado, setDraftEmpleado] = useState(null);

  useEffect(() => {
    if (empleado) {
      const nivelMaximoDeEstudiosId =
        empleado.filiacion.nivelMaximoDeEstudiosId;
      console.log(empleado);
      const empleadoMap = mapEmpleado(empleado);
      const estadoCivilId =
        empleado.filiacion.estadoCivilId;
      if (nivelMaximoDeEstudiosId && estadoCivilId) {
        Promise.all([
          axiosInstance.get(
            `${nivelMaximoDeEstudiosURL}/${nivelMaximoDeEstudiosId}`
          ),
          axiosInstance.get(
            `${estadoCivilURL}/${estadoCivilId}`
          ),
        ]).then(([nmeResp, ecResp]) => {
          setSeccionesEmpleado(
            SeccionarDataEmpleado(
              empleado,
              nmeResp.data.estuidos,
              ecResp.data.descripcion,
              empleadoMap
            )
          );
        });
      } else {
        setSeccionesEmpleado(
          SeccionarDataEmpleado(
            empleado,
            null,
            null,
            empleadoMap
          )
        );
      }
    }
  }, [empleado]);

  useEffect(() => {
    if (!empleado?.idEmpleado) return;
    const fetchPlazas = async () => {
      try {
        // Datos para la pestaña "Plazas"
        const res = await axiosInstance.get(
          `/recursos_humanos/empleados/${empleado.idEmpleado}/capital-humano/plazas`
        );
        // Datos para la pestaña "Nóminas"
        const his = await axiosInstance.get(
          `/recursos_humanos/empleados/${
            empleado.idEmpleado
            // }/capital-humano/plazas/historicos`
          }/plazas/historicos`
        );

        setCapitalHumanoPlazas(
          res.data.plazas_actuales || []
        );
        setNominasPlazasActuales(
          his.data.plazas_actuales || []
        );
        setNominasPlazasHistoricas(
          his.data.plazas_historicas || []
        );
      } catch (error) {
        console.error("❌ Error al cargar plazas:", error);
      }
    };
    fetchPlazas();
  }, [empleado]);

  const handleEditar = (sectionIndex) => {
    setDraftEmpleado(
      JSON.parse(JSON.stringify(seccionesEmpleado || []))
    );
    setEditingSectionIndex(sectionIndex);
  };

  const handleCancelar = () => {
    setEditingSectionIndex(null);
    setDraftEmpleado(null);
  };

  const handleGuardar = async () => {
    if (draftEmpleado) {
      const formData = mapToForm(
        draftEmpleado,
        editingSectionIndex,
        empleado
      );
      console.log(formData, empleado.idEmpleado);
      DatosPersonalesService.updateDatosPersonales(
        empleado.idEmpleado,
        formData
      )
        .then((response) => {
          console.log(response);
          setSeccionesEmpleado(draftEmpleado);
        })
        .catch((error) => {
          console.error(
            "❌ Error al actualizar datos personales:",
            error
          );
        });
    }
    handleCancelar();
  };

  const updateDraftValue = (
    scope,
    sectionIndex,
    itemIndex,
    newValue
  ) => {
    if (scope !== "empleado") return;
    const current = JSON.parse(
      JSON.stringify(draftEmpleado || [])
    );
    if (current?.[sectionIndex]?.payload?.[itemIndex]) {
      current[sectionIndex].payload[itemIndex].value =
        newValue;
      setDraftEmpleado(current);
    }
  };

  const columns = useMemo(
    () => [
      {
        Header: "Clave Presupuestal",
        accessor: "clavePresupuestal",
      },
      { Header: "Clave Federal", accessor: "cvefed" },
      { Header: "Horas", accessor: "horas" },
      { Header: "Motivo", accessor: "motivo" },
      { Header: "Unidad", accessor: "unidad" },
      { Header: "Cód. Pago", accessor: "cod" },
    ],
    []
  );
  const tableHeads = columns.map((col) => col.Header);

  const nominasColumns = useMemo(
    () => [
      {
        Header: "Centro de Trabajo",
        accessor: "claveCct",
      },
      {
        Header: "Clave Presupuestal ",
        accessor: "plazaConcat",
      },
      {
        Header: "Código de Pago",
        accessor: "codigoPago",
      },
      { Header: "Unidad", accessor: "unidad" },
      { Header: "SubUnidad", accessor: "subUnidad" },
      {
        Header: "Clave Federal",
        accessor: "puesto.cvefed",
      },
      {
        Header: "Puesto",
        accessor: "puesto.puestoName",
      },
      {
        Header: "Categoría",
        accessor: "categoriaPuesto",
      },
      { Header: "Horas", accessor: "horas" },
    ],
    []
  );

  const nominasTableHeads = nominasColumns.map(
    (col) => col.Header
  );

  const renderNominasTableBody = (data) => {
    if (!data || data.length === 0) {
      return (
        <tr>
          <td
            colSpan={nominasColumns.length}
            className="text-center text-muted p-4"
          >
            No se encontraron registros.
          </td>
        </tr>
      );
    }
    return data.map((plaza, index) => (
      <tr
        key={plaza.id || `hist-${index}`}
        className="text-center"
      >
        {nominasColumns.map((col) => {
          const cellValue = getNestedValue(
            plaza,
            col.accessor
          );
          return (
            <td key={col.accessor}>{cellValue ?? "—"}</td>
          );
        })}
      </tr>
    ));
  };

  const renderTableBody = (data) => {
    if (!data || data.length === 0) {
      return (
        <tr>
          <td
            colSpan={columns.length}
            className="text-center text-muted p-4"
          >
            No se encontraron registros.
          </td>
        </tr>
      );
    }
    return data.map((plaza, index) => (
      <tr
        key={plaza.plaza_id || `hist-${index}`}
        className="text-center"
      >
        {columns.map((col) => {
          const cellValue = plaza[col.accessor];
          return (
            <td key={col.accessor}>{cellValue ?? "N/A"}</td>
          );
        })}
      </tr>
    ));
  };

  return (
    <div className={"pb-5 mb-4"}>
      <style>
        {`
                .nav-tabs .nav-item { margin-right: 0.5rem; }
                .nav-tabs .nav-link { background-color: #510000; color: white; border-radius: 10px 10px 0 0; border: none; padding: 0.5rem 1.25rem; font-weight: 500; transition: all 0.2s ease-in-out; }
                .nav-tabs .nav-link:hover, .nav-tabs .nav-link:focus { transform: translateY(-3px); box-shadow: 0 4px 12px rgba(0, 0, 0, 0.2); background-color: #670000; }
                .nav-tabs .nav-link.active { background-color: #3c0000; color: white; border-bottom: 2px solid white; transform: translateY(-3px); box-shadow: 0 6px 16px rgba(0, 0, 0, 0.3); }
                .btn-guinda { background:#4b0f0f; border-color:#4b0f0f; color:#fff; }
                .btn-guinda:hover { background:#5b1717; border-color:#5b1717; color:#fff; }
                .btn-guinda-outline { background:transparent; border:1px solid #4b0f0f; color:#4b0f0f; }
                .btn-guinda-outline:hover { background:#f6f1f1; color:#4b0f0f; }
                `}
      </style>

      <div className="d-flex flex-column gap-3">
        {seccionesEmpleado?.map((seccion, si) => {
          const isEditing = editingSectionIndex === si;
          const displaySeccion = isEditing
            ? draftEmpleado[si]
            : seccion;

          return (
            <Seccion
              key={`emp-${seccion.title}-${si}`}
              seccion={displaySeccion}
              editMode={isEditing}
              scope="empleado"
              sectionIndex={si}
              onChangeValue={updateDraftValue}
              handleEditar={() => handleEditar(si)}
              handleCancelar={handleCancelar}
              handleGuardar={handleGuardar}
            />
          );
        })}

        <h1 className="my-5 text-center">
          Información de Plazas
        </h1>

        <Tabs
          defaultActiveKey="plazas"
          id="tabs-plazas"
          className="mb-3 justify-content-center nav-tabs"
        >
          <Tab
            eventKey="plazas"
            title="Nóminas"
          >
            <TableContainer
              title="Plazas Actuales"
              tableHeads={nominasTableHeads}
            >
              {renderNominasTableBody(
                nominasPlazasActuales
              )}
            </TableContainer>

            <div className="mt-5"></div>

            <TableContainer
              title="Plazas Históricas"
              tableHeads={nominasTableHeads}
            >
              {/* {renderTableBody( */}
              {renderNominasTableBody(
                nominasPlazasHistoricas
              )}
            </TableContainer>
          </Tab>
          <Tab
            eventKey="ch"
            title="Plazas"
          >
            <TableContainer
              title="Plazas de Capital Humano"
              tableHeads={tableHeads}
            >
              {renderTableBody(capitalHumanoPlazas)}
            </TableContainer>
          </Tab>
        </Tabs>
      </div>
    </div>
  );
}

function Seccion({
  seccion,
  editMode,
  scope,
  sectionIndex,
  onChangeValue,
  handleEditar,
  handleCancelar,
  handleGuardar,
}) {
  return (
    <div
      className={"pb-5 mb-4"}
      style={{
        borderBottom: "1px solid black",
      }}
    >
      <div className="d-flex justify-content-between align-items-center mb-5">
        <h2 className="text-gray-200 m-0">
          {seccion.title !== "null" ? seccion.title : ""}
        </h2>
        <EditActions
          editMode={editMode}
          handleEditar={handleEditar}
          handleCancelar={handleCancelar}
          handleGuardar={handleGuardar}
        />
      </div>
      <div
        className="d-grid"
        style={{
          gridTemplateColumns: "repeat(6, 1fr)",
          rowGap: "2rem",
          columnGap: "1.5rem",
        }}
      >
        {seccion.payload.slice(0, 12).map((dp, i) => (
          <DataPoint
            key={i}
            dp={dp}
            editMode={editMode}
            onChange={(val) =>
              onChangeValue?.(scope, sectionIndex, i, val)
            }
          />
        ))}
      </div>
    </div>
  );
}

function DataPoint({ dp, editMode, onChange }) {
  const [theme] = loadHook("useTheme");
  const [checked, setChecked] = useState(
    dp.label === "Transferencia Bancaria"
      ? !!dp.value
      : false
  );
  const isCheck =
    dp.label === "Transferencia Bancaria" ||
    dp.label === "Cheque";

  return (
    <div
      className="d-flex flex-column align-items-center gap-2"
      style={{ minWidth: "100%", maxWidth: "100%" }}
    >
      <b
        className={`text-${theme} text-center`}
        style={{
          width: "100%",
          whiteSpace: "nowrap",
          overflow: "hidden",
          textOverflow: "ellipsis",
        }}
        title={dp.label}
      >
        {dp.label}
      </b>

      {isCheck ? (
        <div className="d-flex justify-content-center w-100">
          <Form.Check
            type={"checkbox"}
            checked={editMode ? checked : !!dp.value}
            value={dp.label}
            disabled={!editMode}
            onChange={() => {
              const next = !checked;
              setChecked(next);
              onChange?.(next);
            }}
          />
        </div>
      ) : editMode ? (
        <Form.Control
          size="sm"
          className="text-center"
          value={dp.value ?? ""}
          onChange={(e) => onChange?.(e.target.value)}
        />
      ) : (
        <p
          className={`bg-${theme} text-white text-center rounded px-2 py-1`}
          style={{
            width: "100%",
            wordBreak: "break-word",
            minHeight: "40px",
            display: "flex",
            alignItems: "center",
            justifyContent: "center",
          }}
          title={
            dp.value != null ? String(dp.value) : "N/A"
          }
        >
          {dp.value != null
            ? !isNaN(dp.value) && Number(dp.value) % 1 === 0
              ? parseInt(dp.value)
              : dp.value
            : "N/A"}
        </p>
      )}
    </div>
  );
}

function EditActions({
  editMode,
  handleEditar,
  handleCancelar,
  handleGuardar,
}) {
  return (
    <>
      {!editMode ? (
        <>
          <Button
            className="btn-guinda px-4"
            onClick={handleEditar}
          >
            Editar
          </Button>
        </>
      ) : (
        <div className="d-flex gap-2">
          <Button
            className="btn-guinda-outline px-4"
            onClick={handleCancelar}
          >
            Cancelar
          </Button>
          <Button
            className="btn-guinda px-4"
            onClick={handleGuardar}
          >
            Guardar
          </Button>
        </div>
      )}
    </>
  );
}

function mapEmpleado(empleado) {
  const { filiacion, numEmpleado, tipoEmpleado, estudios } =
    empleado;
  return {
    general: {
      nombre: filiacion.nombre,
      primerApellido: filiacion.primerApellido,
      segundoApellido: filiacion.segundoApellido,
      estadoCivil: filiacion.estadoCivil,
      generoId: filiacion.generoId,
      curp: filiacion.curp,
      nss: filiacion.nss,
      rfc: filiacion.rfc,
      email: filiacion.email,
      telefono: filiacion.telefono,
    },
    laboral: {
      anioEgreso: filiacion.anioEgreso,
      cedula: filiacion.cedula,
      nivelMaximoDeEstudios:
        filiacion.nivelMaximoDeEstudiosId,
      escuelaEgreso: filiacion.escuelaEgreso,
      area: filiacion.area,
      actInact: filiacion.actInact,
      folioCredencial: filiacion.folioCredencial,
      numeroEmpleado: numEmpleado,
      tipoEmpleado: tipoEmpleado,
      estudios: estudios,
    },
    financiero: {
      cuentaClabe: filiacion.cuentaClabe,
      banco: filiacion.banco,
      metodoDePago: filiacion.metodoPago,
    },
  };
}

function mapToForm(draftEmpleado, sectionIndex, empleado) {
  const currentSection = draftEmpleado[sectionIndex];
  console.log("currentSection", currentSection);
  switch (sectionIndex) {
    case 0:
      return {
        persona: {
          nombre: currentSection.payload[0].value,
          primerApellido: currentSection.payload[1].value,
          segundoApellido: currentSection.payload[2].value,
          rfc: currentSection.payload[7].value,
        },
        curp: currentSection.payload[3].value,
        estadoCivil: Number(
          empleado.filiacion.estadoCivilId
        ),
        nss: currentSection.payload[5].value,

        domicilio: currentSection.payload[6].value,
        email: currentSection.payload[8].value,
        telefono: currentSection.payload[9].value,
        generoId: currentSection.payload[11].value,
      };
    case 1:
      return {
        estado: currentSection.payload[0].value,
        numeroEmpleado: currentSection.payload[1].value,
        nivelMaximoDeEstudios:
          currentSection.payload[2].value,
        anioEgreso: currentSection.payload[3].value,
        area: currentSection.payload[4].value,
        cedula: currentSection.payload[5].value,
        escuelaEgreso: currentSection.payload[6].value,
        estudios: currentSection.payload[7].value,
        folioCredencial: currentSection.payload[8].value,
        tipoEmpleado: currentSection.payload[9].value,
      };
    case 2:
      return {
        transferenciaBancaria:
          currentSection.payload[0].value,
        cheque: currentSection.payload[1].value,
        cuentaClabe: currentSection.payload[2].value,
        banco: currentSection.payload[3].value,
      };
    default:
      return {};
  }
}
