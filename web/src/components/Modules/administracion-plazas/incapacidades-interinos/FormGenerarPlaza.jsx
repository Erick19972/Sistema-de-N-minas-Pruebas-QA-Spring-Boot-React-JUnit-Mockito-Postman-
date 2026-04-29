import { useState, useEffect } from "react";
import { Row, Col, Form, Button, Spinner, Alert } from "react-bootstrap";
import PlazaService from "@services/plaza.service";
import formatters from "@utils/formatters";
import Swal from "sweetalert2";

export default function FormGenerarPlaza({
  interino,
  plazaTitular,
  catalogos,
  fechaInicioIncap,
  fechaFinIncap,
  interinoPuestoData,
  interinoSueldoTotal,
  onPlazaGenerada,
}) {
  const [codigoPago, setCodigoPago] = useState("");
  const [unidad, setUnidad] = useState("");
  const [subunidad, setSubunidad] = useState("");
  const [motivo, setMotivo] = useState("");
  const [periodo, setPeriodo] = useState("");
  const [horas, setHoras] = useState(0);
  const [clavePresupuestal, setClavePresupuestal] = useState("");
  const [consecutivo, setConsecutivo] = useState("");

  const [isSavingPlaza, setIsSavingPlaza] = useState(false);
  const [plazaError, setPlazaError] = useState(null);

  useEffect(() => {
    if (plazaTitular) {
      setCodigoPago(plazaTitular.codigoPago || "");
      setUnidad(plazaTitular.unidad || "");
      setSubunidad(plazaTitular.subUnidad || "");
      setHoras(plazaTitular.horas || 0);
      setClavePresupuestal(plazaTitular.clavePresupuestal || "");
      setConsecutivo(plazaTitular.conPlaza || "");
    }
  }, [plazaTitular]);

  useEffect(() => {
    if (fechaInicioIncap && fechaFinIncap) {
      const periodoDesde = formatters.convertirFechaAPeriodo(fechaInicioIncap);
      const periodoHasta = formatters.convertirFechaAPeriodo(fechaFinIncap);
      let textoPeriodo = "";
      if (periodoDesde && periodoHasta) {
        if (periodoDesde === periodoHasta) {
          textoPeriodo = String(periodoDesde);
        } else {
          textoPeriodo = `${periodoDesde} - ${periodoHasta}`;
        }
      }
      setPeriodo(textoPeriodo);
    } else {
      setPeriodo("");
    }
  }, [fechaInicioIncap, fechaFinIncap]);

  const handleGuardarPlaza = async () => {
    if (!interino?.id || !interino.centroTrabajo) {
      setPlazaError("Interino o Centro de Trabajo no seleccionado.");
      return;
    }
    if (!plazaTitular) {
      setPlazaError("No se han cargado los datos de la plaza titular.");
      return;
    }
    if (!fechaInicioIncap || !fechaFinIncap) {
      setPlazaError("Faltan las fechas de inicio y fin de la incapacidad.");
      return;
    }
    if (!interinoPuestoData) {
      setPlazaError(
        "No se pudieron cargar los datos del puesto del interino (Tabulador). Verifique la Clave, Puesto y Categoría del interino."
      );
      return;
    }

    setIsSavingPlaza(true);
    setPlazaError(null);

    try {
      const cctDataResponse = await PlazaService.getCentroTrabajoPorCCTCVE(
        interino.centroTrabajo
      );
      const cctObjetoNomina = cctDataResponse[0];
      if (!cctObjetoNomina)
        throw new Error("Datos del Centro de Trabajo no encontrados.");

      const cvefedString = interinoPuestoData.cvefed;
      const horasPadded = String(Number(horas)).padStart(2, "0");
      const horasString = String(Number(horas));
      const codigoPagoStr = String(codigoPago);
      const unidadStr = String(unidad);
      const subUnidadStr = String(subunidad);
      const paddedCodigoPago = String(codigoPago).padStart(2, "0");

      const clavePresupuestalBase = `1103${codigoPagoStr}${unidadStr}${subUnidadStr}${cvefedString}${horasPadded}.`;
      const plazaConcatBase = `${paddedCodigoPago}${unidadStr}${subUnidadStr}  ${cvefedString}${horasString}.0`;

      const payloadRH = {
        id: 0,
        cvefed: {
          id: interinoPuestoData.claveFederalId,
          cvefed: interinoPuestoData.cvefed,
        },
        clavePresupuestal: clavePresupuestalBase,
        cons: "",
        numero: interino.numEmpleado,
        motivo: motivo,
        horas: Number(horas),
        subUnidad: subunidad,
        unidad: unidad,
        cod: Number(codigoPago) || 0,
        nivelSueldo: 0,
        estatusId: 4,
      };

      //  PAYLOAD DE NÓMINA
      const payloadNomina = {
        id: 0,
        puesto: {
          id: interinoPuestoData.catPuestoId || 0,
          puestoId: interinoPuestoData.puestoId || 0,
          claveFederalId: interinoPuestoData.claveFederalId || 0,
          categoriaId: interinoPuestoData.categoriaId || 0,
          modeloId: interinoPuestoData.modeloId || null,
          nivel: interinoPuestoData.subModelo || "",
          tipoNomina: interinoPuestoData.modelo || "",
        },
        plazaConcat: plazaConcatBase,
        centroTrabajo: cctObjetoNomina,
        tipoPlaza: { id: 0, nombre: "INTERINO" },
        clavePresupuestal: clavePresupuestalBase,
        conPlaza: interino.numEmpleado,
        horas: Number(horas),
        categoriaPuesto: interinoPuestoData.categoriaName || "",
        subUnidad: subunidad,
        codigoPago: codigoPago,
        unidad: unidad,
        estatusId: 4,
        dividirPlaza: 0,
        objetivo: "",
        proyecto: "",
        programa: "",
        subPrograma: "",
        componente: "",
        actividad: "",
        unid: "",
      };

      const [respuestaRH, respuestaCH] = await Promise.all([
        PlazaService.agregarPlazaCapitalHumano(payloadRH),
        PlazaService.agregarPlazaNomina(payloadNomina),
      ]);

      const nuevaPlazaIdRH = respuestaRH?.plaza?.id;
      const nuevaPlazaIdCH = respuestaCH?.plaza?.id;

      if (!nuevaPlazaIdRH || !nuevaPlazaIdCH) {
        const errorMsg =
          respuestaRH?.mensaje ||
          respuestaCH?.mensaje ||
          "Las respuestas de creación no devolvieron un ID en la propiedad 'plaza'.";
        throw new Error(errorMsg);
      }

      const payloadAsignacionCH = {
        empleadoId: interino.id,
        capitalHumanoPlazaId: nuevaPlazaIdRH,
        fechaInicio: fechaInicioIncap,
        fechaFin: fechaFinIncap,
      };

      const payloadAsignacionRH = {
        empleadoId: interino.id,
        plazaId: nuevaPlazaIdCH,
        fechaInicio: fechaInicioIncap,
        fechaFin: fechaFinIncap,
        centroTrabajoId: cctObjetoNomina.id,
      };


      await Promise.all([
        PlazaService.asignarEmpleadoAPlaza(payloadAsignacionRH),
        PlazaService.asignarEmpleadoACapitalHumanoPlaza(payloadAsignacionCH),
      ]);
;
      const montoTotal = parseFloat(interinoSueldoTotal) || 0;

      const payloadOficio = {
        desde: formatters.convertirFechaAPeriodo(fechaInicioIncap),
        hasta: formatters.convertirFechaAPeriodo(fechaFinIncap),
        monto: montoTotal,
        empleadoId: String(interino.id),
        percepcion_id: "1",
        tipo_calculo: 1,
        oficio: null,
        num_oficio: null,
        beneficiarios: null,
      };

      await PlazaService.enviarEmpleadoOficio(payloadOficio);

      Swal.fire({
        title: "¡Éxito!",
        text: "Se creó la plaza correctamente y se asignó el interino.",
        icon: "success",
        confirmButtonColor: "#4b0f0f",
      });

      onPlazaGenerada(respuestaRH?.plaza || respuestaRH);

      setCodigoPago("");
      setUnidad("");
      setSubunidad("");
      setHoras(0);
      setMotivo("");
      setPeriodo("");
      setClavePresupuestal("");
      setConsecutivo("");
    } catch (err) {
      const errorMsg =
        err.response?.data?.message ||
        err.message ||
        "Error en el flujo de 4 pasos.";
      setPlazaError(errorMsg);
      console.error("Error en el flujo de 4 pasos:", err);
    } finally {
      setIsSavingPlaza(false);
    }
  };

  return (
    <div className="border-top pt-3 mt-3">
      <h5 className="mb-3 fw-semibold">Nueva Plaza a Generar para Interino</h5>
      <Row className="g-3">
        <Col md={4}>
          <Form.Label>Código de Pago</Form.Label>
          <Form.Control
            className="siapsez-input"
            value={codigoPago}
            onChange={(e) => setCodigoPago(e.target.value)}
          />
        </Col>
        <Col md={4}>
          <Form.Label>Unidad</Form.Label>
          <Form.Control
            className="siapsez-input"
            value={unidad}
            onChange={(e) => setUnidad(e.target.value)}
          />
        </Col>
        <Col md={4}>
          <Form.Label>Subunidad</Form.Label>
          <Form.Control
            className="siapsez-input"
            value={subunidad}
            onChange={(e) => setSubunidad(e.target.value)}
          />
        </Col>
        <Col md={6}>
          <Form.Label>Horas</Form.Label>
          <Form.Control
            type="number"
            className="siapsez-input"
            value={horas}
            onChange={(e) => setHoras(Number(e.target.value))}
          />
        </Col>

        <Col md={6}>
          <Form.Label>Motivo</Form.Label>
          <Form.Control
            className="siapsez-input"
            value={motivo}
            onChange={(e) => setMotivo(e.target.value)}
          />
        </Col>
        <Col md={12}>
          <hr />
        </Col>
        <Col md={12}>
          <h5 className="mb-3 fw-semibold">Periodo</h5>
          <Form.Label>Periodo de Aplicación (Quincenas)</Form.Label>
          <Form.Control
            className="siapsez-input"
            value={periodo}
            readOnly
            placeholder="Se calculará con las fechas de incapacidad"
          />
        </Col>
        <Col md={12} className="d-flex justify-content-end">
          <Button
            className="btn-guinda"
            onClick={handleGuardarPlaza}
            disabled={isSavingPlaza}
          >
            {isSavingPlaza ? (
              <>
                <Spinner as="span" animation="border" size="sm" />
                <span className="ms-2">Generando...</span>
              </>
            ) : (
              "Generar y Asignar Plaza"
            )}
          </Button>
        </Col>
        {plazaError && (
          <Col md={12}>
            <Alert variant="danger">{plazaError}</Alert>
          </Col>
        )}
      </Row>
    </div>
  );
}
