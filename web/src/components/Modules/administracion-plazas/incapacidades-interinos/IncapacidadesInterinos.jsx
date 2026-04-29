import { useState, useMemo, useEffect, useCallback } from "react";
import {
  Container,
  Row,
  Col,
  Form,
  Button,
  InputGroup,
  Alert,
  Modal,
  Table,
  Spinner,
} from "react-bootstrap";
import Card from "@utilitiesComponents/card/Card";
import { axiosInstance } from "@utils/axios.config";
import EmpleadoService from "@services/empleado.service";
import FormField from "@common/FormField";
import TabuladoresService from "@services/nominas/tabuladores.service";
import FormGenerarPlaza from "./FormGenerarPlaza";
import IncidenciasService from "@services/control-asistencia/incidencias";
import ConceptosPercepcionService from "@services/nominas/concepto.percepciones";
import fupService from "@services/fupService";

const useDebounce = (value, delay) => {
  const [debouncedValue, setDebouncedValue] = useState(value);
  useEffect(() => {
    const handler = setTimeout(() => {
      setDebouncedValue(value);
    }, delay);
    return () => {
      clearTimeout(handler);
    };
  }, [value, delay]);
  return debouncedValue;
};

const GUINDA = "#4b0f0f";
const GUINDA_LIGHT = "#5b1717";

const initialStateTitular = {
  id: null,
  nombre: "",
  numEmpleado: "",
  numIMSS: "",
  centroTrabajo: "",
  puesto: "",
  cvefed: "",
  puestoName: "",
  categoriaName: "",
  sueldoDiario: "",
  puestoId: null,
  codigoPago: "",
  unidad: "",
  subUnidad: "",
  horas: 0,
  clavePresupuestal: "",
  conPlaza: "",
};

const initialStateIncap = {
  serie: "",
  dias: "",
  desde: "",
  hasta: "",
  status: "Inicial",
  motivo: "Enfermedad general",
};

const initialStateInterino = {
  id: null,
  nombre: "",
  numEmpleado: "",
  rfc: "",
  numIMSS: "",
  puesto: "",
  cvefed: "",
  puestoName: "",
  categoriaName: "",
  estudios: "",
  centroTrabajo: "",
  banco: "",
  cuenta: "",
  sueldoDiario: "",
  sueldoTotal: "",
};

function parsearFecha(valorFecha) {
  if (!valorFecha) return null;
  return new Date(valorFecha + "T00:00:00");
}

function formatearFecha(fecha) {
  if (!fecha || isNaN(fecha.getTime())) return "";
  const anio = fecha.getFullYear();
  const mes = (fecha.getMonth() + 1).toString().padStart(2, "0");
  const dia = fecha.getDate().toString().padStart(2, "0");
  return `${anio}-${mes}-${dia}`;
}

function calcularDiferenciaDias(inicio, fin) {
  const ms = fin.getTime() - inicio.getTime();
  return Math.round(ms / (1000 * 60 * 60 * 24)) + 1;
}

export default function IncapacidadesInterinos() {
  const [rfc, setRfc] = useState("");
  const [titular, setTitular] = useState(initialStateTitular);
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState(null);
  const [plazasTitular, setPlazasTitular] = useState([]);
  const [selectedPlazaId, setSelectedPlazaId] = useState("");

  const [incap, setIncap] = useState(initialStateIncap);
  const [interino, setInterino] = useState(initialStateInterino);

  const [showInterinoModal, setShowInterinoModal] = useState(false);
  const [buscarInterino, setBuscarInterino] = useState("");
  const [interinos, setInterinos] = useState([]);
  const [cargandoInterinos, setCargandoInterinos] = useState(false);
  const [errorInterinos, setErrorInterinos] = useState(null);
  const [isSaving, setIsSaving] = useState(false);
  const [saveError, setSaveError] = useState(null);
  const [saveSuccess, setSaveSuccess] = useState(null);

  const [catalogos, setCatalogos] = useState({
    clavesFed: [],
    puestos: [],
    categorias: [],
    centrosTrabajo: [],
  });
  const [puestoOptions, setPuestoOptions] = useState([]);
  const [categoriaOptions, setCategoriaOptions] = useState([]);
  const [interinoValidation, setInterinoValidation] = useState({});
  const [areCatalogsLoaded, setAreCatalogsLoaded] = useState(false);
  const [interinoPuestoData, setInterinoPuestoData] = useState(null);

  const debouncedInterinoCveFed = useDebounce(interino.cvefed, 300);
  const debouncedInterinoPuesto = useDebounce(interino.puestoName, 300);

  useEffect(() => {
    const loadInitialData = async () => {
      try {
        const [clavesFedData, centrosTrabajoData, puestosData, categoriasData] =
          await Promise.all([
            fupService.getClavesFederalesDesdeCatPuestos(),
            IncidenciasService.getAllCentrosDeTrabajo(),
            ConceptosPercepcionService.getNombrePuesto(),
            ConceptosPercepcionService.getNombreCategoria(),
          ]);
        setCatalogos({
          clavesFed: clavesFedData || [],
          centrosTrabajo: centrosTrabajoData || [],
          puestos: puestosData || [],
          categorias: categoriasData || [],
        });
      } catch (error) {
        console.error("Error al cargar catálogos iniciales:", error);
      } finally {
        setAreCatalogsLoaded(true);
      }
    };
    loadInitialData();
  }, []);

  useEffect(() => {
    const fetchPuestos = async () => {
      if (!debouncedInterinoCveFed) {
        setPuestoOptions([]);
        return;
      }
      try {
        const result = await fupService.getPuestosPorClaveFederal(
          debouncedInterinoCveFed
        );
        setPuestoOptions(result || []);
      } catch (error) {
        setPuestoOptions([]);
      }
    };
    fetchPuestos();
  }, [debouncedInterinoCveFed]);

  useEffect(() => {
    const fetchCategorias = async () => {
      if (!debouncedInterinoPuesto || !debouncedInterinoCveFed) {
        setCategoriaOptions([]);
        return;
      }
      const puestoSeleccionado = puestoOptions.find(
        (p) =>
          p.puestoName.toLowerCase() === debouncedInterinoPuesto.toLowerCase()
      );
      if (!puestoSeleccionado?.puestoId) {
        setCategoriaOptions([]);
        return;
      }
      try {
        const result = await fupService.getCategoriasPorClaveYPuesto(
          debouncedInterinoCveFed,
          puestoSeleccionado.puestoId
        );
        setCategoriaOptions(result || []);
      } catch (error) {
        setCategoriaOptions([]);
      }
    };
    fetchCategorias();
  }, [debouncedInterinoPuesto, debouncedInterinoCveFed, puestoOptions]);

  useEffect(() => {
    const fetchInterinoSalary = async () => {
      if (
        !debouncedInterinoCveFed ||
        !debouncedInterinoPuesto ||
        !interino.categoriaName
      ) {
        setInterino((prev) => ({
          ...prev,
          sueldoDiario: "—",
          sueldoTotal: "—",
        }));
        setInterinoPuestoData(null);
        return;
      }
      setInterino((prev) => ({ ...prev, sueldoDiario: "Cargando..." }));
      setInterinoPuestoData(null);

      try {
        const response = await TabuladoresService.getInterinoSueldoYDatos(
          debouncedInterinoCveFed,
          debouncedInterinoPuesto,
          interino.categoriaName
        );

        const ammount = response?.tabulador?.ammount;
        const sueldoDiarioNum = ammount / 15;
        const sueldoDiarioStr = isNaN(sueldoDiarioNum)
          ? "No Encontrado"
          : sueldoDiarioNum.toFixed(2);

        setInterino((prev) => ({ ...prev, sueldoDiario: sueldoDiarioStr }));
        setInterinoPuestoData(response.puesto);
      } catch (err) {
        console.error("Error fetching interino salary:", err);
        setInterino((prev) => ({ ...prev, sueldoDiario: "Error" }));
        setInterinoPuestoData(null);
      }
    };

    fetchInterinoSalary();
  }, [
    debouncedInterinoCveFed,
    debouncedInterinoPuesto,
    interino.categoriaName,
  ]);

  useEffect(() => {
    const sueldoDiarioNum = parseFloat(interino.sueldoDiario);
    const diasNum = parseInt(incap.dias, 10);

    if (
      isNaN(sueldoDiarioNum) ||
      sueldoDiarioNum <= 0 ||
      isNaN(diasNum) ||
      diasNum <= 0
    ) {
      setInterino((prev) => ({ ...prev, sueldoTotal: "—" }));
      return;
    }

    const total = sueldoDiarioNum * diasNum;
    setInterino((prev) => ({ ...prev, sueldoTotal: total.toFixed(2) }));
  }, [interino.sueldoDiario, incap.dias]);

  useEffect(() => {
    if (!areCatalogsLoaded) return;

    const newMessages = {};
    const { centroTrabajo, cvefed, puestoName, categoriaName } = interino;

    if (
      centroTrabajo?.trim() &&
      !catalogos.centrosTrabajo.some(
        (ct) => ct.claveCct.toLowerCase() === centroTrabajo.trim().toLowerCase()
      )
    ) {
      newMessages.centroTrabajo = "Este Centro de Trabajo no existe.";
    }

    if (
      cvefed?.trim() &&
      !catalogos.clavesFed.some(
        (c) => c.cvefed.toLowerCase() === cvefed.trim().toLowerCase()
      )
    ) {
      newMessages.cvefed = "Esta Clave Federal no existe.";
    }

    if (
      puestoName?.trim() &&
      cvefed?.trim() &&
      puestoOptions.length > 0 &&
      !puestoOptions.some(
        (p) => p.puestoName.toLowerCase() === puestoName.trim().toLowerCase()
      )
    ) {
      newMessages.puestoName =
        "El Puesto no corresponde a la Clave Federal o es inexistente.";
    }

    if (
      categoriaName?.trim() &&
      puestoName?.trim() &&
      categoriaOptions.length > 0 &&
      !categoriaOptions.some(
        (c) =>
          c.categoriaName.toLowerCase() === categoriaName.trim().toLowerCase()
      )
    ) {
      newMessages.categoriaName =
        "La Categoría no corresponde al Puesto/Clave o es inexistente.";
    }

    setInterinoValidation(newMessages);
  }, [interino, catalogos, puestoOptions, categoriaOptions, areCatalogsLoaded]);

  const getPlazaDetails = useCallback(async (plaza) => {
    if (!plaza) {
      return {
        centroTrabajo: "No disponible",
        puesto: "N/A",
        cvefed: "N/A",
        puestoName: "N/A",
        categoriaName: "N/A",
        puestoId: null,
        sueldoDiario: "—",
        codigoPago: "N/A",
        unidad: "N/A",
        subUnidad: "N/A",
        horas: 0, 
        clavePresupuestal: "",
        conPlaza: "",
        categoriaPuesto: "", 
      };
    }

    const puestoConcatenado = plaza.puesto
      ? `${plaza.puesto.cvefed} ${plaza.puesto.puestoName} ${plaza.puesto.categoriaName}`
      : "N/A";

    const responseTab = await TabuladoresService.getTabuladorByParams({
      cveId: plaza.puesto?.claveFederalId,
      puestoId: plaza.puesto?.puestoId,
      categoriaId: plaza.puesto?.categoriaId,
      percepcionId: 1,
    });

    let tabulador;
    if (responseTab) {
      tabulador = responseTab.find((t) => t.pk.tipoTabuladorId == 2);
    }

    const sueldoDiarioNum = tabulador?.ammount / 15;

    return {
      centroTrabajo: plaza.claveCct ?? "No disponible",
      puesto: puestoConcatenado,
      cvefed: plaza.puesto?.cvefed ?? "N/A",
      puestoName: plaza.puesto?.puestoName ?? "N/A",
      categoriaName: plaza.puesto?.categoriaName ?? "N/A",
      puestoId: plaza.puesto?.puestoId ?? null,
      sueldoDiario: isNaN(sueldoDiarioNum) ? "—" : sueldoDiarioNum.toFixed(2),
      codigoPago: plaza.codigoPago ?? "",
      unidad: plaza.unidad ?? "",
      subUnidad: plaza.subUnidad ?? "",
      horas: plaza.horas || 0,
      clavePresupuestal: plaza.clavePresupuestal ?? "",
      conPlaza: plaza.conPlaza ?? "",
      categoriaPuesto: plaza.categoriaPuesto ?? "",
    };
  }, []);

  const handleIncapDesdeChange = (e) => {
    const nuevaFechaDesde = e.target.value;
    const fechaDesdeObj = parsearFecha(nuevaFechaDesde);
    const numDias = parseInt(incap.dias, 10);
    const fechaHastaObj = parsearFecha(incap.hasta);

    if (!isNaN(numDias) && numDias > 0 && fechaDesdeObj) {
      const nuevaFechaHasta = new Date(fechaDesdeObj);
      nuevaFechaHasta.setDate(nuevaFechaHasta.getDate() + numDias - 1);
      setIncap({
        ...incap,
        desde: nuevaFechaDesde,
        hasta: formatearFecha(nuevaFechaHasta),
      });
    } else if (
      fechaHastaObj &&
      fechaDesdeObj &&
      fechaHastaObj >= fechaDesdeObj
    ) {
      const diffDias = calcularDiferenciaDias(fechaDesdeObj, fechaHastaObj);
      setIncap({
        ...incap,
        desde: nuevaFechaDesde,
        dias: diffDias.toString(),
      });
    } else {
      setIncap({ ...incap, desde: nuevaFechaDesde, dias: "" });
    }
  };

  const handleIncapDiasChange = (e) => {
    const nuevosDias = e.target.value;
    const numDias = parseInt(nuevosDias, 10);
    const fechaDesdeObj = parsearFecha(incap.desde);
    const fechaHastaObj = parsearFecha(incap.hasta);

    if (!isNaN(numDias) && numDias > 0) {
      if (fechaDesdeObj) {
        const nuevaFechaHasta = new Date(fechaDesdeObj);
        nuevaFechaHasta.setDate(nuevaFechaHasta.getDate() + numDias - 1);
        setIncap({
          ...incap,
          dias: nuevosDias,
          hasta: formatearFecha(nuevaFechaHasta),
        });
      } else if (fechaHastaObj) {
        const nuevaFechaDesde = new Date(fechaHastaObj);
        nuevaFechaDesde.setDate(nuevaFechaDesde.getDate() - numDias + 1);
        setIncap({
          ...incap,
          dias: nuevosDias,
          desde: formatearFecha(nuevaFechaDesde),
        });
      } else {
        setIncap({ ...incap, dias: nuevosDias });
      }
    } else {
      setIncap({ ...incap, dias: nuevosDias });
    }
  };

  const handleIncapHastaChange = (e) => {
    const nuevaFechaHasta = e.target.value;
    const fechaHastaObj = parsearFecha(nuevaFechaHasta);
    const numDias = parseInt(incap.dias, 10);
    const fechaDesdeObj = parsearFecha(incap.desde);

    if (fechaDesdeObj && fechaHastaObj && fechaHastaObj >= fechaDesdeObj) {
      const diffDias = calcularDiferenciaDias(fechaDesdeObj, fechaHastaObj);
      setIncap({
        ...incap,
        hasta: nuevaFechaHasta,
        dias: diffDias.toString(),
      });
    } else if (!isNaN(numDias) && numDias > 0 && fechaHastaObj) {
      const nuevaFechaDesde = new Date(fechaHastaObj);
      nuevaFechaDesde.setDate(nuevaFechaDesde.getDate() - numDias + 1);
      setIncap({
        ...incap,
        hasta: nuevaFechaHasta,
        desde: formatearFecha(nuevaFechaDesde),
      });
    } else {
      setIncap({ ...incap, hasta: nuevaFechaHasta, dias: "" });
    }
  };

  const styles = `
      .btn-guinda{ background:${GUINDA}; border-color:${GUINDA}; }
      .btn-guinda:hover{ background:${GUINDA_LIGHT}; border-color:${GUINDA_LIGHT}; }
      .siapsez-select, .siapsez-input { border-color: ${GUINDA}; }
      .section-note { background:#fff6f2; border: 1px solid #f3d3c9; }
      .tabla-interinos thead th { position: sticky; top: 0; background: #fff; z-index: 1; }
      .tabla-interinos tbody tr:hover { background: #fff8f8; cursor: pointer; }
    `;

  useEffect(() => {
    if (saveSuccess || saveError) {
      const timer = setTimeout(() => {
        setSaveSuccess(null);
        setSaveError(null);
      }, 5000);
      return () => clearTimeout(timer);
    }
  }, [saveSuccess, saveError]);

  useEffect(() => {
    if (!showInterinoModal) return;

    const cargarInterinos = async () => {
      if (interinos.length > 0) return;

      setCargandoInterinos(true);
      setErrorInterinos(null);

      try {
        const params = {
          page: 0,
          size: 100,
          tipoEmpleado: "II",
          rfc: "",
        };

        const response = await axiosInstance.get(
          "/recursos_humanos/empleados",
          { params }
        );
        const interinosFiltrados = (response.data.content || []).filter(
          (empleado) => empleado.tipoEmpleado == "II"
        );

        setInterinos(interinosFiltrados);
      } catch (err) {
        console.error("Error al cargar los interinos:", err);
        setErrorInterinos(
          "No se pudieron cargar los datos de los interinos. Inténtalo de nuevo."
        );
      } finally {
        setCargandoInterinos(false);
      }
    };

    cargarInterinos();
  }, [showInterinoModal]);

  const handleBuscarTitular = async () => {
    if (!rfc) {
      setError("Por favor, ingresa un RFC para buscar.");
      return;
    }
    setIsLoading(true);
    setError(null);
    setSaveError(null);
    setSaveSuccess(null);
    setTitular(initialStateTitular);
    setPlazasTitular([]);
    setSelectedPlazaId("");

    try {
      const response = await axiosInstance.get(
        "/recursos_humanos/empleados/buscar",
        {
          params: { criterio: rfc },
        }
      );

      const data = response.data[0];
      const empleado = data?.empleado;
      const allPlazas = data?.plazas || [];

      if (!empleado)
        throw new Error(
          "No se encontró ningún empleado con el RFC o No. Empleado proporcionado."
        );
      setPlazasTitular(allPlazas);
      const plazaActual = allPlazas[0];
      setSelectedPlazaId(plazaActual?.id ? String(plazaActual.id) : "");

      const plazaDetails = await getPlazaDetails(plazaActual);

      setTitular({
        id: empleado.idNumeroEmpleado,
        nombre: [
          empleado.persona.nombre,
          empleado.persona.primerApellido,
          empleado.persona.segundoApellido,
        ]
          .filter(Boolean)
          .join(" "),
        numEmpleado: empleado.numeroEmpleado || "—",
        numIMSS: empleado.nss || "—",
        ...plazaDetails,
      });
      setInterino((prev) => ({
        ...prev,
        centroTrabajo: plazaDetails.centroTrabajo,
        puesto: plazaDetails.puesto,
        cvefed: plazaDetails.cvefed,
        puestoName: plazaDetails.puestoName,
        categoriaName: plazaDetails.categoriaName,
      }));
    } catch (err) {
      setError(err.response?.data?.message || err.message);
    } finally {
      setIsLoading(false);
    }
  };

  const handlePlazaChange = async (e) => {
    const newPlazaId = e.target.value;
    setSelectedPlazaId(newPlazaId);
    const selectedPlaza = plazasTitular.find(
      (p) => String(p.id) === newPlazaId
    );
    setTitular((prev) => ({ ...prev, sueldoDiario: "Cargando..." }));

    const plazaDetails = await getPlazaDetails(selectedPlaza);
    setTitular((prev) => ({
      ...prev,
      ...plazaDetails,
    }));
    setInterino((prev) => ({
      ...prev,
      centroTrabajo: plazaDetails.centroTrabajo,
      puesto: plazaDetails.puesto,
      cvefed: plazaDetails.cvefed,
      puestoName: plazaDetails.puestoName,
      categoriaName: plazaDetails.categoriaName,
    }));
  };

  const interinosFiltrados = useMemo(() => {
    const q = buscarInterino.trim().toLowerCase();
    if (!q) return interinos;
    return interinos.filter((i) =>
      [
        i.persona.nombre,
        i.persona.primerApellido,
        i.numeroEmpleado,
        i.persona.rfc,
        i.nss,
      ]
        .join(" ")
        .toLowerCase()
        .includes(q)
    );
  }, [buscarInterino, interinos]);
  const elegirInterino = (i) => {
    setInterino((prev) => ({ 
    ...prev, 
    id: i.idNumeroEmpleado,
    nombre: [
      i.persona.nombre,
      i.persona.primerApellido,
      i.persona.segundoApellido,
    ]
      .filter(Boolean)
      .join(" "),
    numEmpleado: i.numeroEmpleado || "",
    rfc: i.persona.rfc || "",
    numIMSS: i.nss || "",
    estudios: i.estudios ?? "",
    banco: i.banco ?? "",
    cuenta: i.cuentaClabe ?? "",
  }));
    setShowInterinoModal(false);
  };

  const handleGuardar = async () => {
    setSaveError(null);
    setSaveSuccess(null);

    if (!titular.id) {
      setSaveError("Debes buscar y encontrar un empleado titular válido.");
      return;
    }
    if (!interino.id) {
      setSaveError("Debes seleccionar un interino de la lista.");
      return;
    }
    if (!incap.serie || !incap.desde || !incap.hasta || !incap.dias) {
      setSaveError(
        "Completa todos los campos de la incapacidad (serie, días, desde, hasta)."
      );
      return;
    }

    setIsSaving(true);

    const payload = {
      empleadoTitularId: titular.id,
      empleadoInternoId: interino.id,
      numeroSerieIncapacidad: incap.serie,
      desde: incap.desde,
      hasta: incap.hasta,
      puestoId: titular.puestoId,
      puestoInternoId: titular.puestoId,
      claveCCT: interino.centroTrabajo,
      motivo: incap.motivo,
      status: incap.status,
      puesto: titular.puesto,
      sueldoDiario: titular.sueldoDiario,
    };

    try {
      const response = await axiosInstance.post(
        "/recursos_humanos/incapacidades",
        payload
      );
      setSaveSuccess("¡Incapacidad registrada con éxito!");

      setRfc("");
      setTitular(initialStateTitular);
      setIncap(initialStateIncap);
      setInterino(initialStateInterino);
      setError(null);
    } catch (err) {
      const message =
        err.response?.data?.message ||
        "Ocurrió un error al guardar. Revisa los datos e inténtalo de nuevo.";
      setSaveError(message);
      console.error("Error al guardar:", err);
    } finally {
      setIsSaving(false);
    }
  };

  const limpiarModal = () => {
    setShowInterinoModal(false);
    setBuscarInterino("");
  };

  const renderizarCuerpoTablaInterinos = () => {
    if (cargandoInterinos) {
      return (
        <tr>
          <td colSpan={5} className="text-center py-4">
            <Spinner animation="border" style={{ color: GUINDA }} />
            <span className="ms-2">Cargando interinos...</span>
          </td>
        </tr>
      );
    }

    if (errorInterinos) {
      return (
        <tr>
          <td colSpan={5} className="text-center">
            <Alert variant="danger">{errorInterinos}</Alert>
          </td>
        </tr>
      );
    }

    if (interinosFiltrados.length === 0) {
      return (
        <tr>
          <td colSpan={5} className="text-center text-muted py-4">
            Sin resultados para la búsqueda.
          </td>
        </tr>
      );
    }

    return interinosFiltrados.map((i) => (
      <tr key={i.idNumeroEmpleado} onDoubleClick={() => elegirInterino(i)}>
        <td>{`${i.persona.nombre} ${i.persona.primerApellido || ""} ${
          i.persona.segundoApellido || ""
        }`}</td>
        <td>{i.numeroEmpleado}</td>
        <td>{i.persona.rfc}</td>
        <td>{i.nss}</td>
        <td className="text-end">
          <Button
            size="sm"
            className="btn-guinda"
            onClick={() => elegirInterino(i)}
          >
            Elegir
          </Button>
        </td>
      </tr>
    ));
  };

  const handlePlazaGenerada = (nuevaPlaza) => {
    console.log("¡Plaza generada desde el componente hijo!", nuevaPlaza);
    setSaveSuccess(`¡Plaza ${nuevaPlaza.clave} generada con éxito!`);
  };

  const handleInterinoChange = ({ target: { name, value } }) => {
    setInterino((prev) => ({ ...prev, [name]: value.toUpperCase() }));
  };

  return (
    <Container fluid className="py-4">
      <style>{styles}</style>

      <Row className="justify-content-center">
        <Col xs={12} lg={10} xl={9} xxl={8}>
          <Card className="mb-4">
            <div className="mb-2 fw-semibold">
              Captura Número de Empleado o RFC del Titular
            </div>
            <Row className="g-2">
              <Col md={9}>
                <Form.Control
                  className="siapsez-input"
                  placeholder="Número Empleado o RFC del titular"
                  value={rfc}
                  onChange={(e) => setRfc(e.target.value.toUpperCase())}
                  onKeyUp={(e) => e.key === "Enter" && handleBuscarTitular()}
                />
              </Col>
              <Col md={3} className="d-grid">
                <Button
                  className="btn-guinda"
                  onClick={handleBuscarTitular}
                  disabled={isLoading}
                >
                  {isLoading ? (
                    <>
                      <Spinner as="span" animation="border" size="sm" />{" "}
                      Buscando...
                    </>
                  ) : (
                    "Buscar"
                  )}
                </Button>
              </Col>
            </Row>
            {error && (
              <Alert variant="danger" className="mt-3">
                {error}
              </Alert>
            )}
          </Card>

          <Row className="g-4">
            <Col lg={6}>
              <Card title="Datos del titular">
                <Row className="g-3">
                  <Col md={12}>
                    <Form.Label>Nombre del titular</Form.Label>
                    <Form.Control
                      value={titular.nombre}
                      placeholder="—"
                      readOnly
                    />
                  </Col>
                  <Col md={6}>
                    <Form.Label>Número de empleado</Form.Label>
                    <Form.Control
                      value={titular.numEmpleado}
                      placeholder="—"
                      readOnly
                    />
                  </Col>
                  <Col md={6}>
                    <Form.Label>IMSS</Form.Label>
                    <Form.Control
                      value={titular.numIMSS}
                      placeholder="—"
                      readOnly
                    />
                  </Col>
                  {plazasTitular.length > 1 && (
                    <Col md={12}>
                      <Form.Label>Seleccionar Plaza del Titular</Form.Label>
                      <Form.Select
                        className="siapsez-select"
                        value={selectedPlazaId}
                        onChange={handlePlazaChange}
                      >
                        <option value="">-- Elige una plaza --</option>
                        {plazasTitular.map((plaza) => (
                          <option key={plaza.id} value={plaza.id}>
                            {plaza.plazaConcat}
                          </option>
                        ))}
                      </Form.Select>
                    </Col>
                  )}
                  <Col md={12}>
                    <Form.Label>Centro de trabajo</Form.Label>
                    <Form.Control
                      value={titular.centroTrabajo}
                      placeholder="—"
                      readOnly
                    />
                  </Col>
                  {/* <Col md={8}>
                    <Form.Label>Puesto</Form.Label>
                    <Form.Control
                      value={titular.puesto}
                      placeholder="—"
                      readOnly
                    />
                  </Col> */}
                  <Col md={4}>
                    <Form.Label>Clave</Form.Label>
                    <Form.Control
                      value={titular.cvefed}
                      placeholder="—"
                      readOnly
                    />
                  </Col>
                  <Col md={8}>
                    <Form.Label>Puesto</Form.Label>
                    <Form.Control
                      value={titular.puestoName}
                      placeholder="—"
                      readOnly
                    />
                  </Col>
                  <Col md={8}>
                    <Form.Label>Categoría</Form.Label>
                    <Form.Control
                      value={titular.categoriaName}
                      placeholder="—"
                      readOnly
                    />
                  </Col>
                  <Col md={4}>
                    <Form.Label>Sueldo diario</Form.Label>
                    <InputGroup>
                      <InputGroup.Text>$</InputGroup.Text>
                      <Form.Control
                        value={titular.sueldoDiario}
                        placeholder="—"
                        readOnly
                      />
                    </InputGroup>
                  </Col>
                </Row>
              </Card>
            </Col>

            <Col lg={6}>
              <Card title="Datos de la incapacidad">
                <Row className="g-3">
                  <Col md={6}>
                    <Form.Label>No. de serie</Form.Label>
                    <Form.Control
                      className="siapsez-input"
                      value={incap.serie}
                      onChange={(e) =>
                        setIncap({ ...incap, serie: e.target.value })
                      }
                    />
                  </Col>
                  <Col md={6}>
                    <Form.Label>Días</Form.Label>
                    <FormField
                      value={incap.dias}
                      onChange={handleIncapDiasChange}
                      placeholder=""
                      allowedChars="numerico"
                    />
                  </Col>
                  <Col md={6}>
                    <Form.Label>Desde</Form.Label>
                    <Form.Control
                      type="date"
                      className="siapsez-input"
                      value={incap.desde}
                      onChange={handleIncapDesdeChange}
                    />
                  </Col>
                  <Col md={6}>
                    <Form.Label>Hasta</Form.Label>
                    <Form.Control
                      type="date"
                      className="siapsez-input"
                      value={incap.hasta}
                      onChange={handleIncapHastaChange}
                    />
                  </Col>
                  <Col md={12}>
                    <Form.Label className="mb-2 d-block">Status</Form.Label>
                    <div className="d-flex gap-4">
                      {["Inicial", "Continua"].map((opt) => (
                        <Form.Check
                          key={opt}
                          type="radio"
                          id={`status-${opt}`}
                          name="status"
                          label={opt}
                          checked={incap.status === opt}
                          onChange={() => setIncap({ ...incap, status: opt })}
                        />
                      ))}
                    </div>
                  </Col>
                  <Col md={12}>
                    <Form.Label className="mb-2 d-block">Motivo</Form.Label>
                    <div className="d-flex flex-column gap-2">
                      {[
                        "Enfermedad general",
                        "Incapacidad por maternidad",
                        "Accidente de trabajo",
                      ].map((m) => (
                        <Form.Check
                          key={m}
                          type="radio"
                          id={`motivo-${m}`}
                          name="motivo"
                          label={m}
                          checked={incap.motivo === m}
                          onChange={() => setIncap({ ...incap, motivo: m })}
                        />
                      ))}
                    </div>
                  </Col>
                </Row>
              </Card>
            </Col>
          </Row>

          <Card title="Datos del interino" className="mt-4">
            <div className="d-flex justify-content-start mb-3">
              <Button
                className="btn-guinda"
                onClick={() => setShowInterinoModal(true)}
              >
                Seleccionar interino
              </Button>
            </div>
            <Row className="g-3">
              <Col md={6}>
                <Form.Label>Nombre</Form.Label>
                <Form.Control
                  className="siapsez-input"
                  value={interino.nombre}
                  readOnly
                  placeholder="Selecciona un interino de la lista"
                />
              </Col>
              <Col md={6}>
                <Form.Label>Número de empleado</Form.Label>
                <Form.Control
                  className="siapsez-input"
                  value={interino.numEmpleado}
                  readOnly
                />
              </Col>
              <Col md={6}>
                <Form.Label>RFC</Form.Label>
                <Form.Control
                  className="siapsez-input"
                  value={interino.rfc}
                  readOnly
                />
              </Col>
              <Col md={6}>
                <Form.Label>IMSS</Form.Label>
                <Form.Control
                  className="siapsez-input"
                  value={interino.numIMSS}
                  onChange={(e) =>
                    setInterino({ ...interino, numIMSS: e.target.value })
                  }
                />
              </Col>
              <Col md={6}>
                <Form.Label>Estudios</Form.Label>
                <Form.Control
                  className="siapsez-input"
                  value={interino.estudios}
                  onChange={(e) =>
                    setInterino({ ...interino, estudios: e.target.value })
                  }
                />
              </Col>

              <Col md={6}>
                <Form.Label>Banco</Form.Label>
                <Form.Control
                  className="siapsez-input"
                  value={interino.banco}
                  onChange={(e) =>
                    setInterino({ ...interino, banco: e.target.value })
                  }
                />
              </Col>
              <Col md={12}>
                <Form.Label>Cuenta bancaria o CLABE</Form.Label>
                <Form.Control
                  className="siapsez-input"
                  value={interino.cuenta}
                  onChange={(e) =>
                    setInterino({ ...interino, cuenta: e.target.value })
                  }
                />
              </Col>
              {/* <Col md={6}>
                <Form.Label>Puesto</Form.Label>
                <Form.Control
                  className="siapsez-input"
                  value={interino.puesto}
                  onChange={(e) =>
                    setInterino({ ...interino, puesto: e.target.value })
                  }
                />
              </Col> */}
              <Col md={6}>
                <Form.Label>Centro de trabajo</Form.Label>
                <Form.Control
                  className="siapsez-input"
                  name="centroTrabajo"
                  value={interino.centroTrabajo}
                  onChange={handleInterinoChange}
                  list="cct-list"
                />
                <datalist id="cct-list">
                  {catalogos.centrosTrabajo.map((ct) => (
                    <option key={ct.claveCct} value={ct.claveCct} />
                  ))}
                </datalist>
                {interinoValidation.centroTrabajo && (
                  <small className="text-danger d-block mt-1">
                    {interinoValidation.centroTrabajo}
                  </small>
                )}
              </Col>
              <Col md={6}>
                <Form.Label>Clave Federal</Form.Label>
                <Form.Control
                  className="siapsez-input"
                  name="cvefed"
                  value={interino.cvefed}
                  onChange={handleInterinoChange}
                  list="claves-list"
                />
                <datalist id="claves-list">
                  {[...new Set(catalogos.clavesFed.map((cf) => cf.cvefed))].map(
                    (cvefed) => (
                      <option key={cvefed} value={cvefed} />
                    )
                  )}
                </datalist>
                {interinoValidation.cvefed && (
                  <small className="text-danger d-block mt-1">
                    {interinoValidation.cvefed}
                  </small>
                )}
              </Col>
              <Col md={6}>
                <Form.Label>Puesto</Form.Label>
                <Form.Control
                  className="siapsez-input"
                  name="puestoName"
                  value={interino.puestoName}
                  onChange={handleInterinoChange}
                  list="puestos-list"
                />
                <datalist id="puestos-list">
                  {[...new Set(puestoOptions.map((p) => p.puestoName))].map(
                    (puestoName) => (
                      <option key={puestoName} value={puestoName} />
                    )
                  )}
                </datalist>
                {interinoValidation.puestoName && (
                  <small className="text-danger d-block mt-1">
                    {interinoValidation.puestoName}
                  </small>
                )}
              </Col>
              <Col md={6}>
                <Form.Label>Categoría</Form.Label>
                <Form.Control
                  className="siapsez-input"
                  name="categoriaName"
                  value={interino.categoriaName}
                  onChange={handleInterinoChange}
                  list="categorias-list"
                />
                <datalist id="categorias-list">
                  {[
                    ...new Set(categoriaOptions.map((c) => c.categoriaName)),
                  ].map((categoriaName) => (
                    <option key={categoriaName} value={categoriaName} />
                  ))}
                </datalist>
                {interinoValidation.categoriaName && (
                  <small className="text-danger d-block mt-1">
                    {interinoValidation.categoriaName}
                  </small>
                )}
              </Col>

              <Col md={6}>
                <Form.Label>Sueldo diario (Interino)</Form.Label>
                <InputGroup>
                  <InputGroup.Text>$</InputGroup.Text>
                  <Form.Control
                    value={interino.sueldoDiario}
                    placeholder="—"
                    readOnly
                    aria-label="Sueldo diario del interino"
                    className={
                      isNaN(parseFloat(interino.sueldoDiario)) &&
                      interino.sueldoDiario !== "Cargando..." &&
                      interino.sueldoDiario !== "—"
                        ? "text-danger"
                        : ""
                    }
                  />
                </InputGroup>
              </Col>

              <Col md={6}>
                <Form.Label>
                  Sueldo Total (por {incap.dias || 0} días)
                </Form.Label>
                <InputGroup>
                  <InputGroup.Text>$</InputGroup.Text>
                  <Form.Control
                    value={interino.sueldoTotal}
                    placeholder="—"
                    readOnly
                    aria-label="Sueldo total del interino por los días de incapacidad"
                  />
                </InputGroup>
              </Col>
              <Col md={12}>
                <Alert variant="light" className="section-note">
                  <div className="fw-semibold mb-1">
                    Cálculo sugerido para Nómina
                  </div>
                  <div className="small">
                    Con base en el{" "}
                    <em>puesto y categoría del empleado incapacitado</em>, se
                    toma el sueldo del tabulador de interinos, se divide entre{" "}
                    <strong>15</strong> y el resultado se multiplica por los
                    días incluidos en la quincena (sin rebasar 15). Se aplica
                    consecutivamente hasta la fecha de término de la
                    incapacidad.
                  </div>
                </Alert>
              </Col>
              {/* {interino.id && (  */}
              <Col md={12}>
                <FormGenerarPlaza
                  interino={interino}
                  plazaTitular={titular}
                  catalogos={catalogos}
                  fechaInicioIncap={incap.desde}
                  fechaFinIncap={incap.hasta}
                  interinoPuestoData={interinoPuestoData}
                  interinoSueldoTotal={interino.sueldoTotal}
                  onPlazaGenerada={handlePlazaGenerada}
                />
              </Col>
              {/* )} */}
            </Row>
          </Card>

          <Row className="mt-4">
            <Col>
              {saveSuccess && <Alert variant="success">{saveSuccess}</Alert>}
              {saveError && <Alert variant="danger">{saveError}</Alert>}
            </Col>
          </Row>
          <Row className="mt-2">
            <Col className="d-flex justify-content-end gap-2">
              <Button variant="outline-secondary" disabled={isSaving}>
                Cancelar
              </Button>
              <Button
                className="btn-guinda"
                onClick={handleGuardar}
                disabled={isSaving}
              >
                {isSaving ? (
                  <>
                    <Spinner
                      as="span"
                      animation="border"
                      size="sm"
                      role="status"
                      aria-hidden="true"
                    />
                    <span className="ms-2">Guardando...</span>
                  </>
                ) : (
                  "Guardar"
                )}
              </Button>
            </Col>
          </Row>
        </Col>
      </Row>

      <Modal show={showInterinoModal} onHide={limpiarModal} size="lg" centered>
        <Modal.Header closeButton>
          <Modal.Title>Seleccionar interino</Modal.Title>
        </Modal.Header>
        <Modal.Body>
          <Row className="g-2 mb-3">
            <Col md={8}>
              <Form.Control
                placeholder="Buscar por nombre, RFC, número de empleado o IMSS…"
                value={buscarInterino}
                onChange={(e) => setBuscarInterino(e.target.value)}
              />
            </Col>
            <Col md={4} className="text-md-end d-grid">
              <Button
                variant="outline-secondary"
                onClick={() => setBuscarInterino("")}
              >
                Limpiar búsqueda
              </Button>
            </Col>
          </Row>
          <div
            className="table-responsive tabla-interinos"
            style={{ maxHeight: 360 }}
          >
            <Table hover className="align-middle mb-0">
              <thead>
                <tr>
                  <th>Nombre</th>
                  <th>No. empleado</th>
                  <th>RFC</th>
                  <th>IMSS</th>
                  <th className="text-end">Acciones</th>
                </tr>
              </thead>
              <tbody>{renderizarCuerpoTablaInterinos()}</tbody>
            </Table>
          </div>
          <div className="small text-muted mt-2">
            Tip: también puedes <strong>doble-clic</strong> en una fila para
            seleccionarla.
          </div>
        </Modal.Body>
        <Modal.Footer>
          <Button variant="secondary" onClick={limpiarModal}>
            Cerrar
          </Button>
        </Modal.Footer>
      </Modal>
    </Container>
  );
}
