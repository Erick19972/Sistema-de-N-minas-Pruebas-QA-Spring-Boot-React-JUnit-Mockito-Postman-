import { loadHook } from "@utils/lattice-design";
import {
  formatFechaHora,
  nameCasing,
  toMXN,
} from "@utils/main";
import { useEffect, useState } from "react";
import { Button, Modal, Table } from "react-bootstrap";
import { FaUserGraduate } from "react-icons/fa";
import { RiCloseLargeLine } from "react-icons/ri";
import { TbReportMoney } from "react-icons/tb";
import "../Nomina.css";

export default function ModalNominaEmpleado({
  nominaEmpleado,
  showModal,
  setShowModal,
}) {
  const [theme] = loadHook("useTheme");
  const nombreCompleto = nameCasing(
    `${nominaEmpleado.nombre} ${nominaEmpleado.primerApellido} ${nominaEmpleado.segundoApellido}`
  );

  useEffect(() => {
    console.log(nominaEmpleado);
  }, [nominaEmpleado]);

  return (
    <>
      <Modal
        size="lg"
        // fullscreen={true}
        centered
        show={showModal}
        onHide={() => setShowModal(false)}
        id={"modalNominaEmpleado"}
      >
        <Modal.Header
          className={`d-flex mb-2 justify-content-between px-5 pt-3 pb-2 bg-${theme} text-white`}
          // closeButton
        >
          <Modal.Title className="d-flex gap-1">
            <h4 style={{ marginTop: "-0.3rem" }}>
              <TbReportMoney />
            </h4>
            <span
              style={{
                fontSize: "1rem",
                marginTop: "0.04rem",
              }}
            >
              {"Detalle de Conceptos"}
            </span>
          </Modal.Title>

          <h4
            className="hover-pointer close-btn"
            onClick={() => setShowModal(false)}
          >
            <RiCloseLargeLine />
          </h4>
        </Modal.Header>

        <Modal.Body className="d-flex flex-column gap-4 px-5 mt-1 mb-5">
          <div>
            <div className={`d-flex gap-2`}>
              <h3
                style={{
                  marginTop: "-0.2rem",
                }}
              >
                <FaUserGraduate />
              </h3>
              <h3
                style={{
                  fontWeight: 600,
                  textDecoration: "underline",
                }}
              >
                {nombreCompleto}
              </h3>
            </div>

            <p className="m-0 mt-2">
              <span>{"Registro realizado el "}</span>
              <b>
                {formatFechaHora(
                  nominaEmpleado.fechaHoraRegistro
                )}
              </b>
            </p>
          </div>

          <div className="d-flex gap-4">
            <ResumenCard empleado={nominaEmpleado} />
            <EmpleadoCard empleado={nominaEmpleado} />
          </div>

          <div>
            <h3
              className="mb-2"
              style={{ fontWeight: 600 }}
            >
              {"Conceptos"}
            </h3>
            <p
              style={{
                fontSize: "0.9rem",
                opacity: 0.6,
              }}
              className="m-0"
            >
              {"*CV.E. - Clave Estatal"}
            </p>
          </div>

          <Conceptos conceptos={nominaEmpleado.conceptos} />
        </Modal.Body>
      </Modal>
    </>
  );
}

function ResumenCard({ empleado }) {
  const [theme] = loadHook("useTheme");
  return (
    <div
      className={`d-flex flex-column gap-3 py-4 rounded w-40 px-4`}
      style={{
        border: `3px solid var(--${theme})`,
      }}
    >
      <div className="d-flex gap-4 w-100 justify-content-between">
        <p>Total Percepciones:</p>
        <b className="text-green">
          +{toMXN(empleado.totalPercepciones)}
        </b>
      </div>
      <div
        style={{ borderBottom: "1px solid black" }}
        className="d-flex gap-4 w-100 justify-content-between"
      >
        <p>Total Deducciones:</p>
        <b className="text-red">
          -{toMXN(empleado.totalDeducciones)}
        </b>
      </div>
      <div className="d-flex gap-4 w-100 justify-content-between">
        <h4 style={{ fontWeight: 600 }}>Total Neto:</h4>
        <h4
          style={{ fontWeight: 600 }}
          className="text-primary"
        >
          {toMXN(empleado.totalNeto)}
        </h4>
      </div>
    </div>
  );
}

function EmpleadoCard({ empleado }) {
  const [theme] = loadHook("useTheme");
  let empleadoDataPoints = {
    rfc: "RFC",
    // "plazaId",
    numeroEmpleado: "Num. Emp.",
    claveCct: "CCT",
    // "fechaHoraRegistro",
    descPuesto: "Puesto",
    descClaveFederal: "Cve. Fed.",
    descCategoria: "Categoría",
  };
  const filterMap = Object.keys(empleadoDataPoints);
  const data = filterDataPoint(empleado, filterMap);

  return (
    <div
      className={`bg-${theme} text-white d-grid gap-4 py-4 rounded w-60`}
      style={{
        gridTemplateColumns: "1fr 1fr 1fr",
        border: `3px solid var(--${theme})`,
      }}
    >
      {data.map((data, idx) => (
        <DataPoint
          key={idx}
          data={data}
          empleadoDataPoints={empleadoDataPoints}
        />
      ))}
    </div>
  );
}

function DataPoint({ data, empleadoDataPoints }) {
  return (
    <div className="d-flex gap-1 flex-column align-items-center">
      <span style={{ fontSize: "0.9rem" }}>
        {empleadoDataPoints[data.label]}
      </span>
      <b className="text-center m-0 w-75">{data.value}</b>
    </div>
  );
}

function Conceptos({ conceptos }) {
  let conceptosData = {
    percepciones: [],
    deducciones: [],
  };

  conceptos.forEach((concepto) => {
    if (concepto.tipoConcepto == "PERCEPCION") {
      conceptosData.percepciones.push(concepto);
    }
    if (concepto.tipoConcepto == "DEDUCCION") {
      conceptosData.deducciones.push(concepto);
    }
  });

  useEffect(() => {
    console.log(conceptosData);
  }, []);

  return (
    <div className="d-flex gap-4">
      <TablaConceptos
        titulo={"Percepciones"}
        records={conceptosData.percepciones}
      />
      <TablaConceptos
        titulo={"Deducciones"}
        records={conceptosData.deducciones}
      />
    </div>
  );
}

function TablaConceptos({ titulo, records }) {
  const [theme] = loadHook("useTheme");
  const theads = [
    "CV.E.",
    "Descripción",
    "Importe",
    "Inicio",
    "Fin",
  ];

  useEffect(() => {
    console.log(records);
  });
  return (
    <div
      className="w-50 rounded py-3"
      style={{ border: `3px solid var(--${theme})` }}
    >
      <h5
        style={{ fontWeight: 600 }}
        className={`text-center mb-4 text-${theme}`}
      >
        {titulo}
      </h5>
      <Table
        striped
        bordered
        hover
      >
        <thead>
          <tr>
            {theads.map((th, idx) => (
              <th
                className={`bg-${theme} text-white`}
                style={{
                  verticalAlign: "middle",
                }}
                key={idx}
              >
                {th}
              </th>
            ))}
          </tr>
        </thead>
        <tbody>
          {records
            .filter((record) => record.monto != 0)
            // .sort((a, b) => b.monto - a.monto)
            .map((record, idx) => (
              <tr key={idx}>
                <td className="text-center">
                  {record.claveEstatal}
                </td>
                <td>{record.descripcion}</td>
                <td
                  style={{
                    textAlign: "right",
                  }}
                  className={`${
                    titulo == "Percepciones"
                      ? "text-green"
                      : "text-red"
                  }`}
                >
                  <b>
                    {titulo == "Percepciones" ? "+" : "-"}
                  </b>
                  <b>{toMXN(record.monto)}</b>
                </td>
                <td>{record.desde}</td>
                <td>{record.hasta}</td>
              </tr>
            ))}
        </tbody>
      </Table>
    </div>
  );
}

function filterDataPoint(empleado, filterMap) {
  let data = [];

  Object.keys(empleado).forEach((key) => {
    if (filterMap.includes(key)) {
      let value;

      if (key == "numeroEmpleado") {
        value = Number(empleado[key]);
      } else if (key == "fechaHoraRegistro") {
        value = formatFechaHora(empleado[key]);
      } else {
        value = empleado[key];
      }

      data.push({
        label: key,
        value,
      });
    }
  });

  return data;
}
