import { loadHook } from "@utils/lattice-design";
import { useState, useMemo, useEffect } from "react";
import { Button, Col, Form, Modal, Row } from "react-bootstrap";
import Card from "@utilitiesComponents/card/Card";
import BusquedaEmpleadoRFC from "@modulesComponents/Nomina/ConceptosPorOficios/BusquedaEmpleadoRfc";
import TablaReintegros from "./TablaReintegros";
import pagosConceptosService from "@services/pagosConceptos.service";
import Swal from "sweetalert2";
import ConceptosOficioService from "@services/nominas/conceptosOficio.service";
import ButtonSelector from "@common/ButtonSelector";
import ConceptoPorOficioDetalle from "@modulesComponents/Nomina/ConceptosPorOficios/ConceptoPorOficioDetalle";
import TableContainer from "@common/TableContainer";
import DocumentosAdicionalesService from "@services/documentosAdicionales.service";
import FileCard from "@common/FileCard";

export default function Reintegros() {
  const [empleadoSelected, setEmpleadoSelected] = useState(null);
  const [conceptosEnDemasiaAgrupados, setConceptosEnDemasiaAgrupados] =
    useState({});
  const [conceptosReintegradosAgrupados, setConceptosReintegradosAgrupados] =
    useState({});
  const [selectedConceptos, setSelectedConceptos] = useState([]);

  const handleEmpleadoSeleccionado = (empleado) => {
    setEmpleadoSelected(empleado);
  };

  const refrescarDatosEmpleado = async () => {
    if (!empleadoSelected) return;
    try {
      const filtros = [
        { campo: "rfc", operador: "=", valor: empleadoSelected.persona.rfc },
        {
          campo: "conceptos.status",
          operador: "in",
          valor:
            "CHEQUE_REINTEGRADO,PAGO_DEMASIA,DEPOSITO_REINTEGREGADO_PARCIAL,CHEQUE_REINTEGRADO_PARCIAL,CHEQUE_REINTEGRADO,DEPOSITO_REINTEGREGADO",
        },
      ];
      const respuestaPagos = await pagosConceptosService.buscarConceptos({
        filtros,
      });
      const pagosEncontrados = respuestaPagos.content || [];
      const searchResult = pagosEncontrados.flatMap((pago) =>
        pago.conceptos.map((concepto) => ({
          ...concepto,
          pagoId: pago.id,
          cheque: pago.cheque,
          plazaId: pago.plazaId,
        }))
      );
      const empleadoActualizado = {
        ...empleadoSelected,
        conceptosDemasia: searchResult,
      };
      setEmpleadoSelected(empleadoActualizado);
    } catch (error) {
      console.error("Error al refrescar los datos del empleado:", error);
    }
  };

  const agruparPorQuincena = (conceptos) => {
    if (!conceptos || conceptos.length === 0) return {};
    return conceptos.reduce((acc, concepto) => {
      const quincena = concepto.desde || "Sin Quincena";
      if (!acc[quincena]) acc[quincena] = [];
      acc[quincena].push({ ...concepto, original: concepto });
      return acc;
    }, {});
  };

  useEffect(() => {
    setSelectedConceptos([]);
    if (!empleadoSelected || !empleadoSelected.conceptosDemasia) {
      setConceptosEnDemasiaAgrupados({});
      setConceptosReintegradosAgrupados({});
      return;
    }
    const demasia = empleadoSelected.conceptosDemasia.filter(
      (c) => c.status === "PAGO_DEMASIA"
    );
    setConceptosEnDemasiaAgrupados(agruparPorQuincena(demasia));
    const reintegrados = empleadoSelected.conceptosDemasia.filter(
      (c) => c.status !== "PAGO_DEMASIA"
    );
    setConceptosReintegradosAgrupados(agruparPorQuincena(reintegrados));
  }, [empleadoSelected]);

  const totalDemasia = useMemo(() => {
    return Object.values(conceptosEnDemasiaAgrupados)
      .flat()
      .reduce((sum, c) => sum + (c.monto || 0), 0);
  }, [conceptosEnDemasiaAgrupados]);

  const totalReintegrado = useMemo(() => {
    return Object.values(conceptosReintegradosAgrupados)
      .flat()
      .reduce((sum, c) => sum + (c.monto || 0), 0);
  }, [conceptosReintegradosAgrupados]);

  return (
    <Card title={"Envia reintegros de saldo excedente"}>
      <div className="d-flex flex-column gap-4">
        <div className="row de-flex">
          <div className="col-5">
            <BusquedaEmpleadoRFC
              onEmpleadoSeleccionado={handleEmpleadoSeleccionado}
              statusToSearch="CHEQUE_REINTEGRADO,PAGO_DEMASIA,DEPOSITO_REINTEGREGADO_PARCIAL,CHEQUE_REINTEGRADO_PARCIAL,CHEQUE_REINTEGRADO,DEPOSITO_REINTEGREGADO"
            />
          </div>
        </div>
        <InfoEmpleado empleado={empleadoSelected} />
        {Object.keys(conceptosEnDemasiaAgrupados).length > 0 && (
          <ContTablaReintegros
            titulo="Conceptos en Demasía"
            conceptosAgrupados={conceptosEnDemasiaAgrupados}
            total={totalDemasia}
            labelTotal="Total Demasía"
            onReintegroExitoso={refrescarDatosEmpleado}
            mostrarAcciones={true}
          />
        )}
        {Object.keys(conceptosReintegradosAgrupados).length > 0 && (
          <ContTablaReintegros
            titulo="Conceptos Reintegrados"
            conceptosAgrupados={conceptosReintegradosAgrupados}
            total={totalReintegrado}
            labelTotal="Total Reintegrado"
            mostrarAcciones={false}
          />
        )}
        {empleadoSelected &&
          Object.keys(conceptosEnDemasiaAgrupados).length === 0 &&
          Object.keys(conceptosReintegradosAgrupados).length === 0 && (
            <div className="text-center p-5 border rounded bg-light">
              <h5>No se encontraron conceptos para este empleado.</h5>
            </div>
          )}
        {empleadoSelected && (
          <Movimientos
            selectedConceptos={selectedConceptos}
            totalDemasia={totalDemasia}
            empleadoId={empleadoSelected.idNumeroEmpleado}
            numEmpleado={empleadoSelected.numeroEmpleado}
            rfc={empleadoSelected.persona.rfc}
          />
        )}
      </div>
    </Card>
  );
}

function ContTablaReintegros({
  titulo,
  conceptosAgrupados,
  total,
  labelTotal,
  onReintegroExitoso,
  mostrarAcciones,
}) {
  const [theme] = loadHook("useTheme");
  return (
    <div className="mb-4 mt-3">
      <h3 className={`text-${theme}`}>{titulo}</h3>
      <hr />
      {Object.entries(conceptosAgrupados).map(([quincena, conceptos]) => (
        <div key={quincena} className="mb-4">
          <h5 className={`text-${theme}`}>Quincena: {quincena}</h5>
          <TablaReintegros
            data={conceptos}
            onReintegroExitoso={onReintegroExitoso}
            mostrarAcciones={mostrarAcciones}
            titulo={titulo}
          />
        </div>
      ))}
      <div className="d-flex justify-content-end mt-3">
        <div
          className="bg-light p-3 rounded shadow-sm"
          style={{ borderLeft: `5px solid var(--${theme})` }}
        >
          <span className="me-3 fs-5">{labelTotal}:</span>
          <b className="fs-5">
            {total.toLocaleString("es-MX", {
              style: "currency",
              currency: "MXN",
            })}
          </b>
        </div>
      </div>
    </div>
  );
}

function InfoEmpleado({ empleado }) {
  const [theme] = loadHook("useTheme");
  if (!empleado) return null;
  const empleadoInfo = [
    {
      title: "Nombre",
      value: `${empleado.persona.nombre} ${empleado.persona.primerApellido} ${empleado.persona.segundoApellido}`,
    },
    { title: "Num. Empleado", value: empleado.numeroEmpleado },
    { title: "RFC", value: empleado.persona.rfc },
  ];
  return (
    <div
      className="d-grid rounded py-3 px-4 bg-white mb-4"
      style={{
        gridTemplateColumns: "1fr 1fr",
        rowGap: "1rem",
        columnGap: "2rem",
        border: `2.8px solid var(--${theme})`,
      }}
    >
      {empleadoInfo.map((emp, i) => (
        <div key={i} className="d-flex gap-1 align-items-end">
          <span
            style={{ color: "#999", fontSize: "0.9rem" }}
          >{`${emp.title}:`}</span>
          <b>{emp.value}</b>
        </div>
      ))}
    </div>
  );
}

function Movimientos({
  selectedConceptos = [],
  totalDemasia = 0,
  empleadoId,
  numEmpleado,
  rfc,
}) {
  const [theme] = loadHook("useTheme");
  const [usuarioSIAPSEZ] = loadHook("useUsuario");
  const [_, setIsLoading] = loadHook("useLoader");
  const [monto, setMonto] = useState();
  const [file, setFile] = useState();
  const [files, setFiles] = useState([]);
  const [conceptos, setConceptos] = useState([]);
  const [showModal, setShowModal] = useState(false);
  const [conceptoSeleccionado, setConceptoSeleccionado] = useState(null);
  const [page, setPage] = useState(0);
  const [rowsPerPage, setRowsPerPage] = useState(10);
  const [total, setTotal] = useState(0);
  const [descuento, setDescuento] = useState(0);
  const [numDescuentos, setNumDescuentos] = useState("");
  const [error, setError] = useState("");
  const [pages, setPages] = useState("COMPROBANTE");
  const tableHeads = [
    "Num Empleado",
    "RFC",
    "Clave Estatal",
    "Monto",
    "Desde",
    "Hasta",
  ];
  const options = [
    {
      label: "COMPROBANTE DE PAGO",
      value: "COMPROBANTE",
    },
    {
      label: "GENERAR DESCUENTOS",
      value: "DESCUENTOS",
    },
  ];

  const totalADescontar = useMemo(() => {
    const num = Number(numDescuentos);
    if (num > 0 && num <= 24) {
      return totalDemasia;
    }
    return 0;
  }, [numDescuentos, totalDemasia]);

  useEffect(() => {
    const num = Number(numDescuentos);

    if (num > 24) {
      setError("El máximo es 24 quincenas.");
      setDescuento(0);
    } else if (num >= 0 && num <= 24) {
      setError("");
      if (num > 0) {
        const descuentoCalculado = totalDemasia / num;
        setDescuento(descuentoCalculado);
      } else {
        setDescuento(0);
      }
    }
  }, [numDescuentos, totalDemasia]);

  useEffect(() => {
    fetchData();
  }, [page, rowsPerPage]);

  useEffect(() => {
    fetchData();
    fetchFiles();
  }, []);

  const fetchData = async () => {
    const conceptos = await ConceptosOficioService.getEmpleadosPorOficio(
      page,
      rowsPerPage,
      { rfc: rfc, cveEstatal: 54 }
    );
    setConceptos(conceptos.content);
    setTotal(conceptos.totalElements);
  };

  const fetchFiles = async () => {
    const datas =
      await DocumentosAdicionalesService.getDocumentoAdicionalByIdEmpleadoAndTipoArchivo(
        empleadoId,
        64
      );

    if (!datas || datas.length === 0) {
      console.log("No se encontraron archivos.");
      return [];
    }
    const filePromises = datas.map(async (data) => {
      const file = await DocumentosAdicionalesService.getFileById(data.id);
      return { ...data, file: file };
    });
    const combinedFiles = await Promise.all(filePromises);

    console.log(combinedFiles);
    setFiles(combinedFiles);
  };

  const submitFile = async () => {
    const formDataFile = new FormData();
    formDataFile.append("idNumeroEmpleado", empleadoId);
    formDataFile.append("numeroEmpleado", numEmpleado);
    formDataFile.append("tipoDocumentoId", 64);
    formDataFile.append("monto", monto);
    formDataFile.append("usuarioCargaId", usuarioSIAPSEZ.id);
    formDataFile.append("archivo", file);
    setIsLoading(true);
    try {
      const file = await DocumentosAdicionalesService.createDocumentoAdicional(
        formDataFile
      );
      console.log(file);
      // await fetchConvenio();
      setIsLoading(false);
      // setIsEditingFile(false);
      Swal.fire(
        "Guardado",
        "El reintegro ha sido guardado correctamente.",
        "success"
      );
      fetchFiles();
    } catch (err) {
      setIsLoading(false);
      console.error(err);
      Swal.fire("Error", "No se pudo guardar el reintegro.", "error");
    }
  };

  const handleChangePage = (_, newPage) => {
    setPage(newPage);
  };

  const handleChangeRowsPerPage = (event) => {
    setRowsPerPage(parseInt(event.target.value, 10));
    setPage(0);
  };

  const handleRowClick = (concepto) => {
    setConceptoSeleccionado(concepto);
    setShowModal(true);
  };

  const handleCloseModal = () => {
    setShowModal(false);
    setConceptoSeleccionado(null);
  };

  const handleNumDescuentosChange = (e) => {
    let value = e.target.value;
    value = value.replace(/[^0-9]/g, "");
    if (value.length > 2) {
      value = value.slice(0, 2);
    }
    setNumDescuentos(value);
  };

  function obtenerCicloQuincenal(fecha = new Date()) {
    const anio = fecha.getFullYear();
    const mes = fecha.getMonth();
    const dia = fecha.getDate();

    const quincenasDeMesesAnteriores = mes * 2;
    const numeroDeQuincena = quincenasDeMesesAnteriores + (dia <= 15 ? 1 : 2);
    return anio * 100 + numeroDeQuincena;
  }

  const handleSubmit = async () => {
    const confirmacion = await Swal.fire({
      title: "¿Estás seguro?",
      text: `Se generarán ${numDescuentos} descuentos de nómina.`,
      icon: "question",
      showCancelButton: true,
      confirmButtonColor: "#3085d6",
      cancelButtonColor: "#d33",
      confirmButtonText: "Sí, generar",
      cancelButtonText: "Cancelar",
    });

    if (!confirmacion.isConfirmed) {
      return;
    }

    const calcularCiclosFuturos = (cicloInicial, cantidad) => {
      const ciclos = [];
      let anio = Math.floor(cicloInicial / 100);
      let quincena = cicloInicial % 100;

      for (let i = 0; i < cantidad; i++) {
        ciclos.push(anio * 100 + quincena);
        quincena++;
        if (quincena > 24) {
          quincena = 1;
          anio++;
        }
      }
      return ciclos;
    };

    try {
      Swal.fire({
        title: "Generando conceptos...",
        text: "Por favor, espera.",
        allowOutsideClick: false,
        didOpen: () => {
          Swal.showLoading();
        },
      });

      const cicloInicial = obtenerCicloQuincenal();
      const ciclosAGenerar = calcularCiclosFuturos(
        cicloInicial,
        Number(numDescuentos)
      );

      for (const ciclo of ciclosAGenerar) {
        const data = {
          desde: ciclo,
          hasta: ciclo,
          monto: descuento,
          tipo_calculo: 1,
          empleadoId: empleadoId,
          percepcion_id: 364,
        };
        await ConceptosOficioService.createConceptoPorOficio(data);
      }

      Swal.fire({
        icon: "success",
        title: "¡Completado!",
        text: `Se generaron ${numDescuentos} conceptos correctamente.`,
      });
      fetchData();
    } catch (error) {
      console.error("Error al crear los conceptos:", error);
      Swal.fire({
        icon: "error",
        title: "Error",
        text: "Ocurrió un problema al generar los conceptos. Por favor, intenta de nuevo.",
      });
    }
  };

  const handleDelete = async (id) => {
    setIsLoading(true);
    await DocumentosAdicionalesService.deleteDocumentoAdicional(id).then(() => {
      setIsLoading(false);
      Swal.fire({
        title: "Comprobante eliminado!",
        text: "El comprobante ha sido eliminado correctamente.",
        icon: "success",
        timer: 2000,
        showConfirmButton: false,
      }).then(() => {
        fetchFiles();
      });
    });
  };

  return (
    <>
      <ButtonSelector
        options={options}
        value={pages}
        onChange={(valor) => setPages(valor)}
      />
      {pages === "COMPROBANTE" ? (
        <Card title="Subir comprobante de abono">
          <div className="w-100">
            <div className="d-flex gap-3 mt-4">
              <Form.Control
                style={{ width: "15rem" }}
                type="number"
                min={0}
                value={monto}
                onChange={(e) => setMonto(e.target.value)}
                placeholder="Escribe aquí la cantidad"
              />
              <Form.Control
                style={{ width: "25rem" }}
                type="file"
                accept="application/pdf"
                onChange={(e) => setFile(e.target.files[0])}
              />
              <Button
                style={{ width: "12rem" }}
                className="py-2"
                onClick={submitFile}
              >
                Subir Comprobante
              </Button>
            </div>
          </div>
          <hr />
          <Row className="g-3">
            {Array.from({ length: Math.max(3, files.length) }).map((_, idx) => {
              const doc = files[idx];
              if (doc) {
                return (
                  <Col key={idx} md={6} xl={4}>
                    <FileCard
                      file={doc}
                      fileNameText={`comprobante.pdf`}
                      documentType={`Monto: $${doc.monto}`}
                      deleteFunction={() => handleDelete(doc.id)}
                      withoutValidateButton
                      withoutReplaceButton
                      withoutRejectButton
                    />
                  </Col>
                );
              } else {
                return (
                  <Col key={idx} md={6} xl={4}>
                    <div style={{ height: "100%" }} />
                  </Col>
                );
              }
            })}
          </Row>
        </Card>
      ) : (
        <Card title="Generar descuentos de nómina">
          <TableContainer
            title="Descuentos"
            tableHeads={tableHeads}
            paginationConfig={{
              type: "lg",
              total: total,
              page: page,
              rowsPerPage: rowsPerPage,
              handleChangePage: handleChangePage,
              handleChangeRowsPerPage: handleChangeRowsPerPage,
            }}
          >
            {conceptos.map((c) => (
              <tr key={c.id}>
                <td
                  className="text-center"
                  onClick={() => handleRowClick(c)}
                  style={{ cursor: "pointer" }}
                >
                  {parseInt(c.numeroEmpleado)}
                </td>
                <td
                  className="text-center"
                  onClick={() => handleRowClick(c)}
                  style={{ cursor: "pointer" }}
                >
                  {c.rfc}
                </td>
                <td
                  className="text-center"
                  onClick={() => handleRowClick(c)}
                  style={{ cursor: "pointer" }}
                >
                  {c.codigoEstatal || "—"}
                </td>
                <td
                  className="text-end"
                  onClick={() => handleRowClick(c)}
                  style={{ cursor: "pointer" }}
                >
                  {c.monto
                    ? `$${Number(c.monto).toLocaleString("es-MX", {
                        minimumFractionDigits: 2,
                        maximumFractionDigits: 2,
                      })}`
                    : "$0.00"}
                </td>
                <td
                  className="text-center"
                  onClick={() => handleRowClick(c)}
                  style={{ cursor: "pointer" }}
                >
                  {c.desde || "—"}
                </td>
                <td
                  className="text-center"
                  onClick={() => handleRowClick(c)}
                  style={{ cursor: "pointer" }}
                >
                  {c.hasta || "—"}
                </td>
              </tr>
            ))}
          </TableContainer>

          <Modal
            show={showModal}
            onHide={handleCloseModal}
            dialogClassName="modal-xl-custom"
            centered
          >
            <Modal.Header closeButton>
              <Modal.Title>Detalle del Concepto por Oficio</Modal.Title>
            </Modal.Header>
            <Modal.Body>
              <ConceptoPorOficioDetalle concepto={conceptoSeleccionado} />
            </Modal.Body>
            <Modal.Footer>
              <Button onClick={handleCloseModal}>Cerrar</Button>
            </Modal.Footer>
          </Modal>
          <div className="d-flex flex-column gap-4 mt-2">
            <div className="d-flex flex-wrap gap-3 align-items-end">
              <div>
                <Form.Control
                  style={{ width: "15rem" }}
                  type="text"
                  inputMode="numeric"
                  placeholder="Num. de descuentos"
                  value={numDescuentos}
                  onChange={handleNumDescuentosChange}
                  isInvalid={!!error}
                />
                {error && (
                  <Form.Text className="text-danger">{error}</Form.Text>
                )}
              </div>
              <div className="bg-white d-flex gap-1 flex-column align-items-center p-3 rounded shadow-sm border">
                <p style={{ fontSize: "0.9rem" }} className="m-0">
                  Descuento Quincenal
                </p>
                <b>
                  {descuento.toLocaleString("es-MX", {
                    style: "currency",
                    currency: "MXN",
                  })}
                </b>
              </div>
              <div className="bg-white d-flex gap-1 flex-column align-items-center p-3 rounded shadow-sm border">
                <p style={{ fontSize: "0.9rem" }} className="m-0">
                  Total a Descontar
                </p>
                <b>
                  {totalADescontar.toLocaleString("es-MX", {
                    style: "currency",
                    currency: "MXN",
                  })}
                </b>
              </div>
            </div>
            <Button
              className="align-self-start"
              onClick={handleSubmit}
              disabled={
                !numDescuentos ||
                Number(numDescuentos) > 24 ||
                Number(numDescuentos) === 0
              }
            >
              Generar Reintegros
            </Button>
          </div>
        </Card>
      )}
    </>
  );
}
