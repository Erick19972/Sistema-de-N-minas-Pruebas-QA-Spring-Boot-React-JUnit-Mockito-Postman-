import Swal from "sweetalert2";
import FormField from "./common/FormField";
// Estilos
// import "../formularios.css";
import "./../assets/css/fup.css";
// React y hooks
import { useEffect, useState, useRef, useMemo } from "react";

// React Bootstrap
import {
  Form,
  Button,
  Accordion,
  Card,
  CardBody,
  Spinner,
} from "react-bootstrap";
// Icons
import { PiPrinterFill } from "react-icons/pi";
import { VscRunAll } from "react-icons/vsc";
import { FaArrowRightLong } from "react-icons/fa6";
// Servicios
import fupService from "../services/fupService";
import DocumentService from "@services/document.service";
// PropTypes
import PropTypes from "prop-types";
import { loadHook as loadState, SharedState } from "@utils/lattice-design";
import FileCard from "@common/FileCard";
import { usePermission } from "@hooks/usePermission";
import { fetchData } from "pdfjs-dist";
import { PANTALLAS } from "@utils/constantes-sistema/pantallas";
import { usePermissionScreens } from "@hooks/usePermissionScreens";
import LoaderFullWidth from "@common/LoaderFullWidth";
import { useNavigate } from "react-router-dom";
import CatalogosService from "@services/catalogos.service";
import formatters from "@utils/formatters";
import { axiosInstance } from "@utils/axios.config";
import TramiteService from "@services/tramite.service";

export const useIsTramiteReady = SharedState(0);
export const useTramiteStatus = SharedState("SIN_ESTATUS");

export default function FUP_UI({ tipoTramite, trabajador, handleBack, tramiteStatusInicial }) {
  const [plazaId, setPlazaId] = useState(null); // 👈 Estado para guardar solo el ID de la primera plaza
  const [isTramiteReady, setIsTramiteReady] = useIsTramiteReady();
  const [isLoading, setIsLoading] = loadState("useLoader");
  // const [isTramiteReady, setIsTramiteReady] = loadState("useTramiteReady");
  const personaData = JSON.parse(localStorage.getItem("personaData"));
  const [movimiento, setMovimiento] = useState("default");
  const [subMovimientos, setSubMovimientos] = useState(["Alta"]);
  const [subMove, setSubMove] = useState("default");
  const [empleadosHistoricos, setEmpleadosHistoricos] = useState([]);
  const [usuarioSIAPSEZ] = loadState("usuarioSIAPSEZ");
  usePermissionScreens(PANTALLAS.FUP_FILIACION);
  const [indiceEdicion, setIndiceEdicion] = useState(null); // nuevo estado
  const [tramiteStatus, setTramiteStatus] = useTramiteStatus();

  // useEffect(() => {
  //   setHandleSubmit(handleSubmit);
  // }, []);

  const titles = [
    "Información del Usuario",
    "Movimientos",
    "Tipo de Movimientos",
    "Datos del (los) sustituido(s)",
    "Datos del Recurso",
  ];

  // Estado global para almacenar los datos del formulario
  const [formData, setFormData] = useState({
    fup: {
      id: "",
      rfc: "",
      nss: "",
      region: "",
      tipoNomina: "",
      asignacionPerciboReduccionConcepto: "",
      asignacionPerciboReduccionImporte: "",
      compensacionPartida: "",
      compensacionTotal: "",
      compensacionImpuesto: "",
      compensacionTotalAPagar: "",
      compensacionDesde: "",
      compensacionHasta: "",
      fecha: "",
      descripcionPuestoOCategoria: "",
      nuevoCentroDeTrabajo: "",
      status: "",
      empleadoId: "",
      nombre: "",
      primerApellido: "",
      segundoApellido: "",
      quincena: "",
      nivelMaximoDeEstudios: "",
      nivel: "", // <- Asegúrate de tenerlo aquí
      antiguedad: "",
      idTramiteEmpleado: "",
      observaciones: "",
    },
    movimientosFupEntities: [],
    tipoMovimientoFupEntities: [],
    plazasNominasFupEntities: [],
    sustituidoFupEntities: [],
    recursoFupEntities: [],
    idTramiteEmpleado: "",
    // 🔥 Nueva sección: Fechas seleccionadas en Movimiento
    fechasMovimientoGlobal: {
      desde: "",
      hasta: "",
    },
  });

  const [clavesFederales, setClavesFederales] = useState([]);
  const [tiposPuesto, setTiposPuesto] = useState([]);
  const [categoriasCAT, setCategoriasCAT] = useState([]);
  const [plazas, setPlazas] = useState([]);
  const [plazaSeleccionada, setPlazaSeleccionada] = useState(null);
  const [docFup, setDocFup] = useState();
  const [nuevoMovimiento, setNuevoMovimiento] = useState({
    idTipoMovimientoFup: "",
    fupId: "",
    tipoMovimiento: "",
    motivoMovimiento: "",
    codigoPlaza: "7",
    unidad: "",
    subi: "12",
    claveFederal: "",
    horas: "",
    codigo: "",
    tipoFecha: "", // 👈 obligatorio
    quincenaDesde: "", // 👈 obligatorio
    quincenaHasta: "", // 👈 obligatorio
    desde: "",
    hasta: "999999",
  });

  const [nuevaPlazaNomina, setNuevaPlazaNomina] = useState({
    idPlazaNominaFup: "",
    fupId: "",
    claveFederal: "",
    puesto: "",
    categoria: "",
    nivel: "",
    horas: "",
    tipoFecha: "",
    quincenaDesde: "",
    quincenaHasta: "",
    desde: "",
    hasta: "999999",
  });

  const [filtroClave, setFiltroClave] = useState("");
  const [filtroPuesto, setFiltroPuesto] = useState("");
  const [filtroCAT, setFiltroCAT] = useState("");

  const [filtroDescripcionPuesto, setFiltroDescripcionPuesto] = useState("");
  const [filtroDescripcionCategoria, setFiltroDescripcionCategoria] =
    useState("");

  const [modoEdicion, setModoEdicion] = useState(false);
  const [isFetching, setIsFetching] = useState(true);

  const fetchFUP = async () => {
    const docFup = await DocumentService.getDocumentsByTipoDocumento(
      trabajador.idEmpleado || trabajador.idNumeroEmpleado,
      trabajador.tramiteId,
      21
    );

    if (docFup && docFup.length > 0) {
      const firstDoc = docFup[0];
      const file = await getDocument(firstDoc.id);
      const docWithFile = { ...firstDoc, file };
      setDocFup(docWithFile);
      setIsTramiteReady(2);
      setModoEdicion(false);
    } else {
      setIsTramiteReady(1);
      setModoEdicion(true);
    }
  };

  useEffect(() => {
    const countKeys = Object.keys(trabajador).length;
    if(countKeys > 0){
      console.log("trabajador", trabajador);
      const fetchData = async () => {
        if (modoEdicion === true && isTramiteReady === 1) {
             setIsFetching(false);
             return;
        }
        await fetchFUP();
        setIsFetching(false);
      };
      fetchData();

      if (tramiteStatusInicial) {
        setTramiteStatus(tramiteStatusInicial);
    } else {
        setTramiteStatus("SIN_ESTATUS"); 
    }

      if (!trabajador || trabajador === undefined) {
        trabajador = JSON.parse(localStorage.getItem("personaData"));

        if (!trabajador.filiacion) {
          trabajador = { filiacion: trabajador };
        }
      }

      const fupValues = {
        fup: {
          id: "",
          rfc: trabajador.filiacion?.rfc ?? trabajador.persona?.rfc,
          nss: trabajador.filiacion?.nss ?? trabajador.nss,
          region: "",
          tipoNomina: "",
          asignacionPerciboReduccionConcepto: "",
          asignacionPerciboReduccionImporte: "",
          compensacionPartida: "",
          compensacionTotal: "",
          compensacionImpuesto: "",
          compensacionTotalAPagar: "",
          compensacionDesde: "",
          compensacionHasta: "",
          observaciones: "",
          fecha: new Date().toLocaleDateString("en-CA"), // formato yyyy-MM-dd
          descripcionPuestoOCategoria: "",
          nuevoCentroDeTrabajo: "",
          status: 0,
          empleadoId: trabajador.idEmpleado ?? trabajador.idNumeroEmpleado,
          nombre: trabajador.filiacion?.nombre ?? trabajador.persona?.nombre,
          primerApellido:
            trabajador.filiacion?.primerApellido ??
            trabajador.persona?.primerApellido,
          segundoApellido:
            trabajador.filiacion?.segundoApellido ??
            trabajador.persona?.segundoApellido,
          quincena: "",
          nivelMaximoDeEstudios: "",
          antiguedad: "",
          nivel: trabajador.filiacion?.nivel ?? "",
          idTramiteEmpleado: trabajador.tramiteId,
        },
        movimientosFupEntities: [],
        tipoMovimientoFupEntities: [],
        plazasNominasFupEntities: [],
        sustituidoFupEntities: [],
        recursoFupEntities: [],
        idTramiteEmpleado: trabajador.tramiteId,
      };
      setFormData(fupValues);
    }
    return () => {
      setIsTramiteReady(0);
    };
  }, [tramiteStatusInicial, trabajador]);

  useEffect(() => {
    const probarGetFUP = async () => {
      if (!trabajador?.filiacion?.rfc || !trabajador?.tramiteId) {
        console.warn("⚠️ Datos incompletos para probar el endpoint.");
        return;
      }

      try {
        const resultado = await fupService.getFUPPorRFCyTramite(
          trabajador.filiacion.rfc,
          trabajador.tramiteId
        );
      } catch (error) {
        console.error(
          "❌ Error al probar el endpoint FUP por RFC y trámite ID:",
          error
        );
      }
    };

    probarGetFUP();
  }, [tramiteStatusInicial, trabajador]);

  // Manejar cambios en los inputs
  const handleInputChange = (e, section, index = null) => {
    const { name, value } = e.target;

    if (index !== null) {
      setFormData((prev) => {
        const updatedArray = [...(prev[section] || [])];

        if (!updatedArray[index]) {
          updatedArray[index] = {};
        }

        updatedArray[index] = {
          ...updatedArray[index],
          [name]: value,
        };

        return {
          ...prev,
          [section]: updatedArray,
        };
      });
    } else {
      setFormData((prev) => ({
        ...prev,
        [section]: {
          ...prev[section],
          [name]: value,
        },
      }));
    }
  };

  const handleModificarFUP = async () => {
    try {
      const data = await fupService.getFUPPorRFCyTramite(
        trabajador.filiacion?.rfc ?? trabajador.persona?.rfc,
        trabajador.tramiteId
      );
      const fupData = data.fup || {};

      const fupValues = {
        fup: {
          id: Number(fupData.id),
          rfc: fupData.rfc,
          nss: fupData.nss,
          region: fupData.region,
          tipoNomina: fupData.tipoNomina,
          asignacionPerciboReduccionConcepto:
            fupData.asignacionPerciboReduccionConcepto,
          asignacionPerciboReduccionImporte:
            fupData.asignacionPerciboReduccionImporte,
          compensacionPartida: fupData.compensacionPartida,
          compensacionTotal: fupData.compensacionTotal,
          compensacionImpuesto: fupData.compensacionImpuesto,
          compensacionTotalAPagar: fupData.compensacionTotalAPagar,
          compensacionDesde: fupData.compensacionDesde,
          compensacionHasta: fupData.compensacionHasta,
          observaciones: fupData.observaciones,
          fecha: fupData.fecha,
          descripcionPuestoOCategoria: fupData.descripcionPuestoOCategoria,
          nuevoCentroDeTrabajo: fupData.nuevoCentroDeTrabajo,
          status: fupData.status,
          empleadoId: fupData.empleadoId,
          nombre: fupData.nombre,
          primerApellido: fupData.primerApellido,
          segundoApellido: fupData.segundoApellido,
          quincena: fupData.quincena,
          nivelMaximoDeEstudios: fupData.nivelMaximoDeEstudios,
          nivel: fupData.nivel, // ✅ agrega esta línea
          antiguedad: fupData.antiguedad,
          idTramiteEmpleado: fupData.idTramiteEmpleado,
        },
        movimientosFupEntities: data.movimientosFupEntities || [],
        tipoMovimientoFupEntities: data.tipoMovimientoFupEntities || [],
        plazasNominasFupEntities: data.plazasNominasFupEntities || [],
        sustituidoFupEntities: (data.sustituidoFupEntities || []).map(
          (item) => ({
            ...item,
            numeroEmpleado: String(item.numeroEmpleado ?? ""),
          })
        ),
        recursoFupEntities: (data.recursoFupEntities || []).map((item) => ({
          ...item,
          numeroEmpleado: String(item.numeroEmpleado ?? ""),
        })),
        idTramiteEmpleado: data.idTramiteEmpleado,
      };

      setFormData(fupValues);
      setModoEdicion(true);
      setIsTramiteReady(1);
    } catch (error) {
      console.error("❌ Error cargando datos de FUP:", error);
    }
  };

  const generarPayloadFUP = () => {
    const fup = formData.fup || {};

    return {
      fup: {
        id: fup.id,
        rfc: fup.rfc,
        idTramiteEmpleado: fup.idTramiteEmpleado,
        region: fup.region,
        tipoNomina: fup.tipoNomina,
        asignacionPerciboReduccionConcepto:
          fup.asignacionPerciboReduccionConcepto,
        asignacionPerciboReduccionImporte:
          fup.asignacionPerciboReduccionImporte,
        compensacionPartida: fup.compensacionPartida,
        compensacionTotal: fup.compensacionTotal,
        compensacionImpuesto: fup.compensacionImpuesto,
        compensacionTotalAPagar: fup.compensacionTotalAPagar,
        compensacionDesde: fup.compensacionDesde,
        compensacionHasta: fup.compensacionHasta,
        observaciones: fup.observaciones,
        fecha: fup.fecha,
        descripcionPuestoOCategoria: fup.descripcionPuestoOCategoria,
        nuevoCentroDeTrabajo: fup.nuevoCentroDeTrabajo,
        estatus: fup.estatus,
        cumpleReglas: fup.cumpleReglas,
        empleadoId: fup.empleadoId,
        nombre: fup.nombre,
        primerApellido: fup.primerApellido,
        segundoApellido: fup.segundoApellido,
        quincena: fup.quincena,
        nss: fup.nss,
        nivelMaximoDeEstudios: fup.nivelMaximoDeEstudios,
        antiguedad: fup.antiguedad,
        nivel: fup.nivel, // 👈 AGREGA ESTA LÍNEA
      },
      movimientosFupEntities: formData.movimientosFupEntities || [],
      tipoMovimientoFupEntities: formData.tipoMovimientoFupEntities || [],
      plazasNominasFupEntities: formData.plazasNominasFupEntities || [],
      sustituidoFupEntities: formData.sustituidoFupEntities || [],
      recursoFupEntities: formData.recursoFupEntities || [],
      idTramiteEmpleado: fup.idTramiteEmpleado,
    };
  };

  const handleActualizarFUP = async () => {
    setIsLoading(true);
    try {
      const payload = generarPayloadFUP();
      // 🚀 Enviar payload como JSON (NO USAR JSON.stringify aquí)
      await fupService.actualizarFUP(payload);

      mostrarPDFAction();
      // setIsTramiteReady(2);
      fetchFUP();
      setModoEdicion(false);
    } catch (error) {
      if (error.response) {
        console.error("📛 Error del backend:", error.response.data);
        alert(
          error.response.data?.mensaje ||
            "Error del servidor al actualizar FUP."
        );
      } else {
        console.error("❌ Error inesperado:", error.message);
        alert(error.message);
      }
    } finally {
      setIsLoading(false);
    }
  };

  useEffect(() => {
    const cargarCatalogos = async () => {
      try {
        const [claves, puestos, cats] = await Promise.all([
          fupService.getClavesFederales(),
          fupService.getTiposPuesto(),
          fupService.getCategoriasCAT(),
        ]);

        setClavesFederales(claves);
        setTiposPuesto(puestos);
        setCategoriasCAT(cats);
      } catch (error) {
        console.error("❌ Error cargando catálogos:", error);
        setClavesFederales([]);
        setTiposPuesto([]);
        setCategoriasCAT([]);
      }
    };
    cargarCatalogos();
  }, []);

  useEffect(() => {
    const cargarPlazas = async () => {
      try {
        const lista = await fupService.getListaPlazas();
        setPlazas(lista.content || []);
      } catch (error) {
        console.error("❌ Error al cargar plazas:", error);
      }
    };

    cargarPlazas();
  }, []);

  useEffect(() => {
    const empleadoId =
      trabajador?.idNumeroEmpleado ?? trabajador?.idEmpleado ?? null;

    if (!empleadoId) {
      console.warn(
        "⚠️ No se encontró un empleadoId válido. Se cancela la petición."
      );
      return;
    }

    const fetchPlazas = async () => {
      try {
        const data = await fupService.getPlazasPorEmpleadoId(empleadoId);
        const primeraPlaza = data?.plazas_actuales?.[0];
        if (primeraPlaza) {
          setPlazaId(primeraPlaza.id);
        } else {
          console.warn("⚠️ No se encontró ninguna plaza en la respuesta.");
          setPlazaId(null);
        }
      } catch (error) {
        console.error("❌ Error al obtener plazas:", error);
      }
    };

    fetchPlazas();
  }, [trabajador]);

  //HOOK PARA REVISAR PLAZA ID
  useEffect(() => {
    const id = formData.plazasNominasFupEntities[0]?.plaza?.id;
  }, [formData.plazasNominasFupEntities]);

  useEffect(() => {
    const cargarHistorico = async () => {
      const empleadoId =
        formData?.fup?.empleadoId ??
        trabajador?.idNumeroEmpleado ??
        trabajador?.idEmpleado ??
        null;

      if (empleadoId) {
        try {
          const datos = await fupService.getPlazasHistoricasPorEmpleadoId(
            empleadoId
          );
          setEmpleadosHistoricos(datos);
        } catch (error) {
          console.error("❌ Error al cargar plazas históricas:", error);
        }
      }
    };

    cargarHistorico();
  }, [formData?.fup?.empleadoId]);

  useEffect(() => {
    if (
      empleadosHistoricos &&
      empleadosHistoricos.plazas_actuales?.length > 0 &&
      formData.tipoMovimientoFupEntities.length === 0
    ) {
      const plaza = empleadosHistoricos.plazas_actuales[0];

      const nuevoMovimiento = {
        tipoMovimiento: "",
        motivoMovimiento: cleanDecimals(plaza.motivo),
        codigoPlaza: cleanDecimals(plaza.cons),
        unidad: cleanDecimals(plaza.unidad),
        subUnidad: cleanDecimals(plaza.subi),
        claveFederal: plaza.cvefed,
        horas: cleanDecimals(plaza.horas),
        codigo: cleanDecimals(plaza.cod),
        desde: "",
        hasta: "",
      };

      setFormData((prev) => ({
        ...prev,
        tipoMovimientoFupEntities: [nuevoMovimiento],
      }));
    }
  }, [empleadosHistoricos]);

  const cleanDecimals = (value) => {
    if (value == null) return "";
    const str = value.toString();
    return str.endsWith(".0") ? str.replace(".0", "") : str;
  };

  useEffect(() => {
    if (!plazaId) {
      console.warn("⚠️ No hay plazaId válido aún. No se consulta histórico.");
      return;
    }

    const fetchHistorico = async () => {
      try {
        const response = await fupService.getPlazasHistoricas(plazaId);
        const historico = response?.empleados_historicos ?? [];

        const historicosFormateados = historico.map((h) => ({
          isHistorico: true,
          rfc: h.rfc,
          curp: h.curp,
          nombre: h.nombre,
          primerApellido: h.primerApellido,
          segundoApellido: h.segundoApellido,
          tipoNomina: h.tipoNomina ?? "",
          numeroEmpleado: h.idNumeroEmpleado ?? "",
          motivo: h.motivo ?? "",
          desde: h.desde ?? "",
          hasta: h.hasta ?? "",
        }));

        setFormData((prevData) => ({
          ...prevData,
          recursoFupEntities: [
            ...prevData.recursoFupEntities,
            ...historicosFormateados,
          ],
        }));
      } catch (error) {
        console.error("❌ Error al obtener histórico:", error);
      }
    };

    fetchHistorico();
  }, [plazaId]); // 👈 Ahora este efecto solo se ejecuta cuando plazaId está disponible

  useEffect(() => {
    const fetchEmpleado = async () => {
      const rfc = trabajador?.filiacion?.rfc ?? trabajador?.persona?.rfc;

      if (!rfc) {
        console.warn("⚠️ No se encontró un RFC válido en trabajador.");
        return;
      }

      try {
        const empleado = await fupService.getEmpleadoPorRFC(rfc);
      } catch (error) {
        console.error("❌ Error al obtener empleado por RFC:", error);
      }
    };

    fetchEmpleado();
  }, [trabajador]);

  const getDocument = async (id) => {
    const file = await DocumentService.getDocumentById(id);
    return file;
  };

  const seleccionarPlaza = async (id) => {
    try {
      const data = await fupService.getPlazaPorId(id);
      setPlazaSeleccionada(data);

      // Llenar automáticamente campos con datos de la plaza
      setNuevoMovimiento((prev) => ({
        ...prev,
        unidad: data.unidad ?? "",
        subi: data.subUnidad ?? "",
        horas: data.horas ?? "",
        codigo: data.codigoPago ?? "",
      }));
    } catch (error) {
      console.error("❌ Error al obtener plaza por ID:", error);
    }
  };

  const handlePlazaChange = (e) => {
    const valorSeleccionado = e.target.value;
    setNuevoMovimiento({
      ...nuevoMovimiento,
      codigoPlaza: valorSeleccionado,
    });

    const plaza = plazas.find(
      (p) => String(p.plazaConcat) === valorSeleccionado
    );
    if (plaza) {
      seleccionarPlaza(plaza.id); // ✅ Aquí usas tu función
    }
  };

  function autocompleteFilter(jsonArray, inputText, key) {
    return jsonArray.filter((item) =>
      item[key]?.toLowerCase().includes(inputText.toLowerCase())
    );
  }

  // Función para enviar los datos al backend
  const handleSubmit = async () => {
    setIsLoading(true);
    try {
      console.log("🧪 formData:", formData);
      // return
      // setFormData();
      await fupService.guardarFUP(formData);
      await mostrarPDFAction();
      // setIsTramiteReady(true);
      fetchFUP();
    } catch (error) {
      Swal.fire({
        title: "Error al guardar el FUP",
        text: `Error: ${error}`,
        icon: "error",
        showConfirmButton: false,
      });
      console.error("Error al guardar FUP:", error);
    } finally {
      setIsLoading(false);
    }
  };

  const mostrarPDFAction = async () => {
    const docFup = await DocumentService.getDocumentsByTipoDocumento(
      trabajador.idEmpleado ?? trabajador.idNumeroEmpleado,
      trabajador.tramiteId,
      21
    );

    if (docFup && docFup.length > 0) {
      const firstDoc = docFup[0];
      const file = await getDocument(firstDoc.id);
      const docWithFile = { ...firstDoc, file };
      // const docWithFile = { ...firstDoc, file, validado: true };
      setDocFup(docWithFile);
      const blob = new Blob([docWithFile.file], { type: "application/pdf" });
      const pdfUrl = URL.createObjectURL(blob);

      Swal.fire({
        title: "Formato Único Personal (FUP) guardado exitosamente",
        html: `
              <div>
                <iframe src="${pdfUrl}" style="width: 100%; height: 65vh;"></iframe>
              </div>
            `,
        width: "65vw",
        showCancelButton: true,
        confirmButtonText: "Descargar",
        cancelButtonText: "Continuar",
        allowOutsideClick: false,
      }).then((result) => {
        // Si el usuario quiere descargar el PDF
        if (result.isConfirmed) {
          const a = document.createElement("a");
          a.href = pdfUrl;
          a.download = `${rfc}_FUP.pdf`;
          document.body.appendChild(a);
          a.click();
          document.body.removeChild(a);
        }
        URL.revokeObjectURL(pdfUrl);
      });
    }
  };

  return (
    <div className="w-100 mt-3">
      {/* Opciones  */}
      <div className="d-flex flex-column gap-3">
        {formData ? (
          <FUPComponent
            movimiento={movimiento}
            subMove={subMove}
            docFup={docFup}
            formData={formData}
            setFormData={setFormData}
            handleInputChange={handleInputChange}
            handleSubmit={handleSubmit}
            clavesFederales={clavesFederales}
            tiposPuesto={tiposPuesto}
            categoriasCAT={categoriasCAT}
            plazas={plazas}
            nuevoMovimiento={nuevoMovimiento}
            setNuevoMovimiento={setNuevoMovimiento}
            nuevaPlazaNomina={nuevaPlazaNomina}
            setNuevaPlazaNomina={setNuevaPlazaNomina}
            handlePlazaChange={handlePlazaChange}
            // 👉 Agrega estos props que hacen falta:
            filtroClave={filtroClave}
            setFiltroClave={setFiltroClave}
            filtroPuesto={filtroPuesto}
            setFiltroPuesto={setFiltroPuesto}
            filtroCAT={filtroCAT}
            setFiltroCAT={setFiltroCAT}
            filtroDescripcionPuesto={filtroDescripcionPuesto}
            setFiltroDescripcionPuesto={setFiltroDescripcionPuesto}
            filtroDescripcionCategoria={filtroDescripcionCategoria}
            setFiltroDescripcionCategoria={setFiltroDescripcionCategoria}
            modoEdicion={modoEdicion}
            setModoEdicion={setModoEdicion}
            handleModificarFUP={handleModificarFUP}
            indiceEdicion={indiceEdicion}
            setIndiceEdicion={setIndiceEdicion}
            handleActualizarFUP={handleActualizarFUP}
            isFetching={isFetching}
            handleBack={handleBack}
          />
        ) : (
          <></>
        )}
      </div>
    </div>
  );
}

function FUPComponent({
  movimiento,
  subMove,
  docFup,
  formData,
  setFormData,
  handleInputChange,
  handleSubmit,
  clavesFederales,
  tiposPuesto,
  categoriasCAT,
  plazas,
  nuevoMovimiento,
  setNuevoMovimiento,
  nuevaPlazaNomina,
  setNuevaPlazaNomina,
  handlePlazaChange,
  filtroClave,
  setFiltroClave,
  filtroPuesto,
  setFiltroPuesto,
  filtroCAT,
  setFiltroCAT,
  filtroDescripcionPuesto,
  setFiltroDescripcionPuesto,
  filtroDescripcionCategoria,
  setFiltroDescripcionCategoria,
  modoEdicion,
  setModoEdicion,
  handleModificarFUP,

  indiceEdicion,
  setIndiceEdicion,

  handleActualizarFUP = { handleActualizarFUP },
  isFetching,
  handleBack,
}) {
  const { can } = usePermission();
  const [theme] = loadState("useTheme");
  const [tiposMovimiento, setTiposMovimiento] = useState([]);
  const [tiposMovimientoSec, setTiposMovimientoSec] = useState([]);
  const [motivosMovimiento, setMotivosMovimiento] = useState([]);

  useEffect(() => {
CatalogosService.getTiposMovimiento()
      .then((responseData) => {
        // const {data} = response;
        const formattedData = formatters.tiposMovimiento(responseData);
        setTiposMovimiento(formattedData);
      });

    axiosInstance
      .get(
        "recursos_humanos/api/motivos-movimiento/movimientos/obtener/lista-motivos-movimiento"
      )
      .then((responseData) => {
        console.log(responseData);
        const formattedTipos = formatearTiposDeMovimiento(responseData.data);
        const formattedMotivos = formatarMotivosParaFiltro(responseData.data);
        setTiposMovimientoSec(formattedTipos);
        setMotivosMovimiento(formattedMotivos);
      });
  }, []);

  return (
    <div style={{ opacity: 1, pointerEvents: "auto" }}>
      <h3 className="my-3">Formato Unico de Personal (FUP):</h3>

      {!isFetching && modoEdicion && (
        <div className="w-100 mb-5">
          <Accordion id="MainAccordion" className="my-4">
            <Accordion.Item eventKey="0">
              <Accordion.Header>Información del Empleado</Accordion.Header>
              <Accordion.Body>
                <FormularioFUPCompleto
                  formData={formData}
                  handleInputChange={handleInputChange}
                  tiposPuesto={tiposPuesto}
                  categoriasCAT={categoriasCAT}
                  filtroDescripcionPuesto={filtroDescripcionPuesto}
                  setFiltroDescripcionPuesto={setFiltroDescripcionPuesto}
                  filtroDescripcionCategoria={filtroDescripcionCategoria}
                  setFiltroDescripcionCategoria={setFiltroDescripcionCategoria}
                />
                {/* 🔽 Datalist para Puesto (Empleado) */}
                <datalist id="puestoListEmpleado">
                  {tiposPuesto
                    .filter((item) =>
                      item.name
                        ?.toLowerCase()
                        .startsWith(filtroDescripcionPuesto.toLowerCase())
                    )
                    .slice(0, 5)
                    .map((item, index) => (
                      <option key={index} value={item.name}>
                        {item.name}
                      </option>
                    ))}
                </datalist>

                {/* 🔽 Datalist para Categoría (Empleado) */}
                <datalist id="catListEmpleado">
                  {categoriasCAT
                    .filter((item) =>
                      item.name
                        ?.toLowerCase()
                        .startsWith(filtroDescripcionCategoria.toLowerCase())
                    )
                    .slice(0, 5)
                    .map((item, index) => (
                      <option key={index} value={item.name}>
                        {item.name}
                      </option>
                    ))}
                </datalist>
              </Accordion.Body>
            </Accordion.Item>

            <Accordion.Item eventKey="1">
              <Accordion.Header>Compensaciones</Accordion.Header>
              <Accordion.Body>
                <FormularioCompensaciones
                  formData={formData}
                  handleInputChange={handleInputChange}
                />
              </Accordion.Body>
            </Accordion.Item>

            <Accordion.Item eventKey="2">
              <Accordion.Header>Movimientos / Plaza Estatal</Accordion.Header>
              <Accordion.Body>
                <FormularioMovimientos
                  formData={formData}
                  setFormData={setFormData}
                  clavesFederales={clavesFederales}
                  tiposPuesto={tiposPuesto}
                  categoriasCAT={categoriasCAT}
                  filtroClave={filtroClave}
                  setFiltroClave={setFiltroClave}
                  filtroPuesto={filtroPuesto}
                  setFiltroPuesto={setFiltroPuesto}
                  filtroCAT={filtroCAT}
                  setFiltroCAT={setFiltroCAT}
                  indiceEdicion={indiceEdicion} // 👉 AÑADIR
                  setIndiceEdicion={setIndiceEdicion} // 👉 AÑADIR
                  tipoMovimientoOptions={tiposMovimiento}
                />
              </Accordion.Body>
            </Accordion.Item>

            <Accordion.Item eventKey="3">
              <Accordion.Header>
                Tipo de Movimientos / Plaza Federal{" "}
              </Accordion.Header>
              <Accordion.Body>
                <FormularioTipoMovimiento
                  formData={formData}
                  setFormData={setFormData}
                  plazas={plazas}
                  nuevoMovimiento={nuevoMovimiento}
                  setNuevoMovimiento={setNuevoMovimiento}
                  handlePlazaChange={handlePlazaChange}
                  handleInputChange={handleInputChange}
                  tipoMovimientoOptions={tiposMovimientoSec}
                  motivosMovimiento={motivosMovimiento}
                />
              </Accordion.Body>
            </Accordion.Item>

            <Accordion.Item eventKey="5">
              <Accordion.Header>Datos del (los) sustituido(s)</Accordion.Header>
              <Accordion.Body>
                <DatosSustituto
                  formData={formData}
                  setFormData={setFormData}
                  handleInputChange={handleInputChange}
                  tiposMovimiento={tiposMovimiento}
                />
              </Accordion.Body>
            </Accordion.Item>

            <Accordion.Item eventKey="6">
              <Accordion.Header>Datos del Recurso</Accordion.Header>
              <Accordion.Body>
                <DatosRecurso
                  formData={formData}
                  setFormData={setFormData}
                  handleInputChange={handleInputChange}
                  tiposMovimiento={tiposMovimiento}
                />
              </Accordion.Body>
            </Accordion.Item>
          </Accordion>
        </div>
      )}
      {!isFetching && docFup && !modoEdicion && (
        // Mostrar el PDF si ya existe y no se quiere editar
        <div className="w-100">
          {can("Ver Documento FUP") && (
            <div className="d-flex justify-content-center w-100">
              <div className="w-50 mt-5 mb-3">
                <FileCard
                  documentType="FUP"
                  file={docFup}
                  withoutButtons={true}
                />
              </div>
            </div>
          )}
          {can("Editar FUP") && (
            <div className="d-flex flex-column align-items-center">
              {docFup?.validado !== true && (
                <button
                  className="btn btn-warning mt-3"
                  onClick={handleModificarFUP}
                >
                  Modificar FUP
                </button>
              )}
            </div>
          )}
        </div>
      )}

      {!isFetching && docFup && modoEdicion && (
        <div className="d-flex w-100 justify-content-end mt-3 mb-5">
          <button className="w-30" onClick={handleActualizarFUP}>
            Actualizar FUP
          </button>
        </div>
      )}
          
      {/* Botones de acción */}
        {!isFetching && !docFup && can("Crear FUP") && (
          <div className="d-flex w-100 justify-content-end mb-5">
              {/* <button 
                className={`wizard-button bg-${theme}`} 
                style={{ width: "8rem" }} 
                onClick={handleBack}
              >
                {"Atrás"}
              </button> */}

              <button
                className={`bg-${theme}`}
                onClick={() => {
                  console.log("📤 Enviando este formData:", formData);
                  handleSubmit();
                }}
              >
                <span className="text-white me-2">Guardar Fup</span>
                <FaArrowRightLong style={{ fontSize: "1.5rem" }} />
              </button>
          </div>
        )}

      {/* Botones de acción */}
      {/* {!isFetching && !docFup && can("Crear FUP") && (
        <div className="d-flex w-100 justify-content-end mb-5">
          <button
            className={`w-30 bg-${theme}`}
            onClick={() => {
              handleSubmit();
            }}
          >
            <span className="text-white me-2">Guardar Fup</span>
            <FaArrowRightLong style={{ fontSize: "1.5rem" }} />
          </button>
        </div>
      )} */}

      {isFetching && (
        <div className="w-100 my-5">
          <LoaderFullWidth msg="Cargando información del FUP..." />
        </div>
      )}
    </div>
  );
}

function FormularioFUPCompleto({
  formData = { fup: {} },
  handleInputChange,
  tiposPuesto,
  categoriasCAT,
  filtroDescripcionPuesto,
  setFiltroDescripcionPuesto,
  filtroDescripcionCategoria,
  setFiltroDescripcionCategoria,
}) {
  // ✅ Nuevo centro de trabajo
  const [centrosTrabajo, setCentrosTrabajo] = useState([]);

  const [showDropdown, setShowDropdown] = useState(false);

  const [maxLengthCentroTrabajo, setMaxLengthCentroTrabajo] = useState(null);

  const handleCustomSelect = (clave) => {
    handleInputChange(
      { target: { name: "nuevoCentroDeTrabajo", value: clave } },
      "fup"
    );
    setMaxLengthCentroTrabajo(clave.length);
  };

  useEffect(() => {
    const fetchCentrosTrabajo = async () => {
      try {
        const data = await fupService.getCentrosDeTrabajo();
        setCentrosTrabajo(data);
      } catch (error) {
        console.error("❌ Error cargando centros de trabajo", error);
      }
    };

    fetchCentrosTrabajo();
  }, []);

  const opcionesFiltradas = centrosTrabajo.filter((ct) =>
    ct.claveCct
      .toLowerCase()
      .startsWith((formData.fup.nuevoCentroDeTrabajo || "").toLowerCase())
  );

  return (
    <div id="GridMenuContainer" className="py-3">
      {/* Empleado ID */}
      <FormField
        label="ID del Empleado"
        name="empleadoId"
        type="number"
        placeholder="* ID del empleado"
        value={formData.fup.empleadoId}
        onChange={(e) => handleInputChange(e, "fup")}
        disabled
      />

      {/* Nombre y Apellidos */}
      {[
        { label: "Apellido Paterno", name: "primerApellido" },
        { label: "Apellido Materno", name: "segundoApellido" },
        { label: "Nombre(s)", name: "nombre" },
      ].map((item) => (
        <FormField
          key={item.name}
          label={item.label}
          name={item.name}
          type="text"
          placeholder={`* ${item.label}`}
          value={formData.fup[item.name]}
          onChange={(e) => handleInputChange(e, "fup")}
          disabled
        />
      ))}

      {/* RFC */}
      <FormField
        label="RFC"
        name="rfc"
        type="text"
        placeholder="* RFC"
        value={formData.fup.rfc}
        onChange={(e) => handleInputChange(e, "fup")}
        disabled
      />

      {/* NSS */}
      <FormField
        label="NSS"
        name="nss"
        type="text"
        placeholder="* NSS"
        value={formData.fup.nss}
        onChange={(e) => handleInputChange(e, "fup")}
        disabled
      />

      {/* Región */}
      <FormField
        label="Región"
        name="region"
        type="text"
        placeholder="* Región"
        value={formData.fup.region}
        onChange={(e) => handleInputChange(e, "fup")}
        min={1}
        max={13}
        maxLength={2}
        allowedChars="numerico"
      />

      {/* Tipo de Nómina */}
      <Form.Group>
        <Form.Label className="fw-bold">Tipo de Nómina</Form.Label>
        <Form.Select
          name="tipoNomina"
          value={formData.fup.tipoNomina}
          onChange={(e) => handleInputChange(e, "fup")}
        >
          <option value="" disabled>
            * Tipo de nómina
          </option>
          <option value="Base">Base</option>
          <option value="Eventual">Interino</option>
        </Form.Select>
      </Form.Group>

      {/* Antigüedad */}
      <FormField
        label="Antigüedad"
        name="antiguedad"
        type="date"
        placeholder="* Antigüedad"
        value={formData.fup.antiguedad}
        onChange={(e) => handleInputChange(e, "fup")}
      />

      {/* Nuevo Centro de Trabajo */}
      <Form.Group style={{ position: "relative" }}>
        <Form.Label className="fw-bold">Nuevo Centro de Trabajo</Form.Label>
        <Form.Control
          type="text"
          name="nuevoCentroDeTrabajo"
          placeholder="* Nuevo Centro de Trabajo"
          value={formData.fup.nuevoCentroDeTrabajo}
          autoComplete="off"
          onClick={() => setShowDropdown(true)}
          onFocus={() => setShowDropdown(true)}
          onBlur={() => {
            setTimeout(() => setShowDropdown(false), 150);

            const esValido = centrosTrabajo.some(
              (ct) => ct.claveCct === formData.fup.nuevoCentroDeTrabajo
            );

            if (!esValido) {
              handleInputChange(
                { target: { name: "nuevoCentroDeTrabajo", value: "" } },
                "fup"
              );
              setMaxLengthCentroTrabajo(null); // limpia longitud permitida también
            }
          }}
          onChange={(e) => {
            const value = e.target.value;
            if (
              maxLengthCentroTrabajo === null ||
              value.length <= maxLengthCentroTrabajo
            ) {
              handleInputChange(e, "fup");
            }
          }}
          style={{
            border: "1px solid #5a2320",
            borderRadius: "6px",
            cursor: "text",
          }}
        />

        {showDropdown && opcionesFiltradas.length > 0 && (
          <>
            {/* Triángulo hacia arriba (punta del menú) */}
            <div
              style={{
                position: "absolute",
                top: "100%",
                left: "20px",
                width: 0,
                height: 0,
                borderLeft: "6px solid transparent",
                borderRight: "6px solid transparent",
                borderBottom: "8px solid #1c1c1c",
                zIndex: 10000,
              }}
            ></div>

            {/* Lista negra con scroll */}
            <ul
              style={{
                position: "absolute",
                top: "calc(100% + 8px)",
                left: 0,
                right: 0,
                maxHeight: "200px",
                overflowY: "auto",
                backgroundColor: "#1c1c1c",
                border: "1px solid #333",
                borderRadius: "8px",
                zIndex: 9999,
                margin: 0,
                padding: "4px 0",
                listStyle: "none",
                boxShadow: "0 6px 16px rgba(0,0,0,0.5)",
              }}
            >
              {opcionesFiltradas.map((ct) => (
                <li
                  key={ct.id}
                  onMouseDown={() => handleCustomSelect(ct.claveCct)}
                  style={{
                    padding: "10px 14px",
                    color: "#fff",
                    cursor: "pointer",
                    fontFamily: "monospace",
                    fontSize: "0.88rem",
                    whiteSpace: "nowrap",
                  }}
                  onMouseEnter={(e) =>
                    (e.currentTarget.style.backgroundColor = "#333")
                  }
                  onMouseLeave={(e) =>
                    (e.currentTarget.style.backgroundColor = "transparent")
                  }
                >
                  {ct.claveCct}
                </li>
              ))}
            </ul>
          </>
        )}
      </Form.Group>

      {/* Descripción del puesto */}
      <Form.Group className="d-none">
        <Form.Label className="fw-bold">Puesto</Form.Label>
        <Form.Control
          type="text"
          name="descripcionPuestoOCategoria"
          placeholder="Descripción Puesto"
          value={formData.fup.descripcionPuestoOCategoria || ""}
          list="puestoListEmpleado"
          onChange={(e) => {
            handleInputChange(e, "fup");
            setFiltroDescripcionPuesto(e.target.value);
          }}
        />
      </Form.Group>

      <Form.Group className="d-none">
        <Form.Label className="fw-bold">Categoría</Form.Label>
        <Form.Control
          type="text"
          name="descripcionCategoria"
          placeholder="Descripción Categoría"
          value={formData.fup.descripcionCategoria}
          list="catListEmpleado"
          onChange={(e) => {
            handleInputChange(e, "fup");
            setFiltroDescripcionCategoria(e.target.value);
          }}
        />
      </Form.Group>

      <FormField
        label="Nivel Máximo de Estudios"
        name="nivelMaximoDeEstudios"
        type="text"
        placeholder="* Nivel Máximo de Estudios"
        value={formData.fup.nivelMaximoDeEstudios}
        onChange={(e) => handleInputChange(e, "fup")}
      />

      <FormField
        label="Nivel"
        name="nivel"
        type="text"
        placeholder="* Nivel"
        value={formData.fup.nivel}
        onChange={(e) => handleInputChange(e, "fup")}
      />

      {/* Status */}
      <Form.Group className="d-none">
        <Form.Label className="fw-bold">Status</Form.Label>
        <Form.Select
          name="status"
          value={formData.fup.status}
          onChange={(e) => handleInputChange(e, "fup")}
        >
          <option value={1}>Activo</option>
          <option value={2}>Inactivo</option>
        </Form.Select>
      </Form.Group>

      {/* Quincena */}
      <FormField
        label="Quincena"
        name="quincena"
        type="text"
        placeholder="* Quincena"
        value={formData.fup.quincena}
        onChange={(e) => {
          const value = e.target.value;
          // Solo permitir hasta 6 dígitos numéricos
          if (/^\d{0,6}$/.test(value)) {
            handleInputChange(e, "fup");
          }
        }}
      />

      {/* Fecha */}
      <FormField
        label="Fecha"
        name="fecha"
        type="date"
        value={formData.fup.fecha}
        onChange={(e) => handleInputChange(e, "fup")}
        disabled="true"
      />

      {/* CHECAR ESTILO DE ESTE FORMULARIO */}
      <div></div>
      <div></div>
      <FormField
        label="Observaciones"
        name="observaciones"
        type="textarea"
        placeholder="* Observaciones"
        value={formData.fup.observaciones}
        onChange={(e) => handleInputChange(e, "fup")}
        rows={5}
        className="textarea-observaciones"
      />

      <style jsx>{`
        @media (min-width: 768px) {
          .textarea-observaciones {
            width: 250% !important;
          }
        }

        @media (max-width: 767px) {
          .textarea-observaciones {
            width: 100% !important;
          }
        }
      `}</style>
    </div>
  );
}

FormularioFUPCompleto.propTypes = {
  formData: PropTypes.shape({
    fup: PropTypes.shape({
      id: PropTypes.number,
      rfc: PropTypes.string,
      nss: PropTypes.string,
      region: PropTypes.string,
      tipoNomina: PropTypes.string,
      antiguedad: PropTypes.string,
      observaciones: PropTypes.string,
      fecha: PropTypes.string,
      descripcionPuestoOCategoria: PropTypes.string,
      nuevoCentroDeTrabajo: PropTypes.string,
      status: PropTypes.number,
      empleadoId: PropTypes.number,
      nombre: PropTypes.string,
      primerApellido: PropTypes.string,
      segundoApellido: PropTypes.string,
      quincena: PropTypes.string,
    }).isRequired,
  }).isRequired,
  handleInputChange: PropTypes.func.isRequired,
};

function FormularioCompensaciones({ formData, handleInputChange }) {
  return (
    <div id="GridMenuContainer" className="py-3">
      <FormField
        label="Asignación Perc-Deduc (Concepto)"
        name="asignacionPerciboReduccionConcepto"
        type="text"
        value={formData.fup.asignacionPerciboReduccionConcepto ?? ""}
        onChange={(e) => handleInputChange(e, "fup")}
      />

      <FormField
        label="Asignación Perc-Deduc (Importe)"
        name="asignacionPerciboReduccionImporte"
        type="number"
        value={formData.fup.asignacionPerciboReduccionImporte ?? ""}
        onChange={(e) => handleInputChange(e, "fup")}
      />

      <FormField
        label="Partida"
        name="compensacionPartida"
        type="number"
        value={formData.fup.compensacionPartida ?? ""}
        onChange={(e) => handleInputChange(e, "fup")}
      />

      <FormField
        label="Total"
        name="compensacionTotal"
        type="number"
        value={formData.fup.compensacionTotal ?? ""}
        onChange={(e) => handleInputChange(e, "fup")}
      />

      <FormField
        label="Impuesto"
        name="compensacionImpuesto"
        type="number"
        value={formData.fup.compensacionImpuesto ?? ""}
        onChange={(e) => handleInputChange(e, "fup")}
      />

      <FormField
        label="Total a Pagar"
        name="compensacionTotalAPagar"
        type="number"
        value={formData.fup.compensacionTotalAPagar ?? ""}
        onChange={(e) => handleInputChange(e, "fup")}
      />

      <FormField
        label="Efectos Desde"
        name="compensacionDesde"
        type="text"
        placeholder="* Desde"
        value={formData.fup.compensacionDesde ?? ""}
        onChange={(e) => {
          const value = e.target.value;
          if (/^\d{0,6}$/.test(value)) {
            handleInputChange(e, "fup");
          }
        }}
      />

      <FormField
        label="Efectos Hasta"
        name="compensacionHasta"
        type="text"
        placeholder="* Hasta"
        value={formData.fup.compensacionHasta ?? ""}
        onChange={(e) => {
          const value = e.target.value;
          if (/^\d{0,6}$/.test(value)) {
            handleInputChange(e, "fup");
          }
        }}
      />
    </div>
  );
}

FormularioCompensaciones.propTypes = {
  formData: PropTypes.shape({
    fup: PropTypes.shape({
      asignacionPerciboReduccionConcepto: PropTypes.string,
      asignacionPerciboReduccionImporte: PropTypes.oneOfType([
        PropTypes.string,
        PropTypes.number,
      ]),
      compensacionPartida: PropTypes.oneOfType([
        PropTypes.string,
        PropTypes.number,
      ]),
      compensacionTotal: PropTypes.oneOfType([
        PropTypes.string,
        PropTypes.number,
      ]),
      compensacionImpuesto: PropTypes.oneOfType([
        PropTypes.string,
        PropTypes.number,
      ]),
      compensacionTotalAPagar: PropTypes.oneOfType([
        PropTypes.string,
        PropTypes.number,
      ]),
      compensacionDesde: PropTypes.string,
      compensacionHasta: PropTypes.string,
    }).isRequired,
  }).isRequired,
  handleInputChange: PropTypes.func.isRequired,
};

// Formulario para los datos del sustituto
// Este formulario permite agregar y eliminar sustitutos
function FormularioMovimientos({
  formData,
  setFormData,
  clavesFederales,
  tiposPuesto,
  categoriasCAT,
  filtroClave,
  setFiltroClave,
  filtroPuesto,
  setFiltroPuesto,
  filtroCAT,
  setFiltroCAT,
  indiceEdicion,
  setIndiceEdicion,
  tipoMovimientoOptions,
}) {
  const [movimiento, setMovimiento] = useState({
    idMovimientos: "",
    fupId: "",
    tipoMovimientoId: "",
    claveFederal: "",
    puesto: "",
    puestoId: "",
    cat: "",
    desde: "",
    hasta: "999999",
    documentacionAnexa: "",
    quincena: "FECHA ESPECIFICA",
    quincenaDesde: "",
    quincenaHasta: "",
  });

  const [quincenaOptions] = useState([
    { value: "POR QUINCENA", label: "Numero de Quincena" },
    { value: "FECHA ESPECIFICA", label: "Fecha Especifica" },
  ]);

  const [mostrarFormulario, setMostrarFormulario] = useState(false);
  // const [tipoMovimientoOptions, setTipoMovimientoOptions] = useState([]);
  const [puestosOptions, setPuestosOptions] = useState([]);
  const [clavesFederalesOptions, setClavesFederalesOptions] = useState([]);
  const [categoriasOptions, setCategoriasOptions] = useState([]);

  useEffect(() => {
    axiosInstance
      .get(`/recursos_humanos/api/tipo-movimiento`)
      .then((response) => {
        const sortedData = [...response.data].sort((a, b) =>
          a.idTipoMovimiento.localeCompare(b.idTipoMovimiento, "es", {
            numeric: true,
            sensitivity: "base",
          })
        );
      });
  });

  //       const formattedOptions = sortedData.map((item) => ({
  //         value: item.idTipoMovimiento,
  //         label: `${item.idTipoMovimiento} ${item.descripcionLarga}`,
  //       }));

  //       setTipoMovimientoOptions(formattedOptions);
  //     })
  //     .catch((error) => {
  //       console.error("Error al obtener tipo de movimiento:", error);
  //     });
  // }, []);

  useEffect(() => {
    setClavesFederalesOptions(
      clavesFederales.map((cf) => cf.cvefed).filter(Boolean)
    );
  }, [clavesFederales]);

  useEffect(() => {
    const fetchPuestos = async () => {
      if (movimiento.claveFederal) {
        const result = await fupService.getPuestosPorClaveFederal(
          movimiento.claveFederal
        );
        const cleaned = removeDuplicatesByKey(result, "puestoName");
        setPuestosOptions(cleaned);

        setMovimiento((prev) => ({
          ...prev,
          puesto: "",
          puestoId: "",
          cat: "",
        }));
        setCategoriasOptions([]);
      }
    };
    fetchPuestos();
  }, [movimiento.claveFederal]);

  useEffect(() => {
    const fetchCategorias = async () => {
      if (movimiento.puesto && movimiento.claveFederal) {
        const puestoObj = puestosOptions.find(
          (p) => typeof p === "object" && p.puestoName === movimiento.puesto
        );
        const puestoId = puestoObj?.puestoId;

        if (!puestoId) {
          setCategoriasOptions([]);
          setMovimiento((prev) => ({ ...prev, cat: "" }));
          return;
        }

        const result = await fupService.getCategoriasPorClaveYPuesto(
          movimiento.claveFederal,
          puestoId
        );

        const categorias = result.map((r) => r.categoriaName);
        const cleaned = removeDuplicates(categorias);
        setCategoriasOptions(cleaned);

        if (cleaned.length === 0) {
          setMovimiento((prev) => ({ ...prev, cat: "" }));
        }
      }
    };
    fetchCategorias();
  }, [movimiento.puesto, movimiento.claveFederal]);

  const limpiarMovimiento = () => {
    setMovimiento({
      idMovimientos: "",
      fupId: "",
      tipoMovimientoId: "",
      claveFederal: "",
      puesto: "",
      puestoId: "",
      cat: "",
      desde: "",
      hasta: "999999",
      documentacionAnexa: "",
      quincena: "FECHA ESPECIFICA",
      quincenaDesde: "",
      quincenaHasta: "",
    });
  };

  const agregarMovimiento = () => {
    if (!movimiento) return;

    let desde = movimiento.desde;
    let hasta = movimiento.hasta;

    if (movimiento.quincena === "POR QUINCENA") {
      desde = movimiento.quincenaDesde;
      hasta = movimiento.quincenaHasta;
    }

    const nuevoMovimiento = {
      ...movimiento,
      desde,
      hasta,
      isEdited: true,
    };

    if (indiceEdicion !== null) {
      const nuevos = [...formData.movimientosFupEntities];
      nuevos[indiceEdicion] = nuevoMovimiento;
      setFormData((prev) => ({
        ...prev,
        movimientosFupEntities: nuevos,
      }));
      setIndiceEdicion(null);
    } else {
      setFormData((prev) => ({
        ...prev,
        movimientosFupEntities: [
          ...prev.movimientosFupEntities,
          nuevoMovimiento,
        ],
      }));
    }

    limpiarMovimiento();
    setMostrarFormulario(false);
  };

  const editarMovimiento = (index) => {
    const mov = formData.movimientosFupEntities[index];
    setMovimiento(mov);
    setIndiceEdicion(index);
    setMostrarFormulario(true);
  };

  const eliminarMovimiento = (index) => {
    setFormData((prev) => ({
      ...prev,
      movimientosFupEntities: prev.movimientosFupEntities.filter(
        (_, i) => i !== index
      ),
    }));
  };

  const fields = useMemo(
    () => [
      {
        label: "Tipo Movimiento",
        name: "tipoMovimientoId",
        type: "select",
        options: tipoMovimientoOptions,
      },
      {
        label: "Clave Federal",
        name: "claveFederal",
        type: "text",
        suggestions: clavesFederalesOptions,
      },
      {
        label: "Puesto",
        name: "puesto",
        type: "text",
        suggestions: puestosOptions.map((p) =>
          typeof p === "object" ? p.puestoName : p
        ),
      },
      {
        label: "CAT",
        name: "cat",
        type: "text",
        suggestions: categoriasOptions,
      },
      {
        label: "Tipo Fecha",
        name: "quincena",
        type: "select",
        options: quincenaOptions,
      },
    ],
    [
      tipoMovimientoOptions,
      clavesFederalesOptions,
      puestosOptions,
      categoriasOptions,
      quincenaOptions,
    ]
  );

  return (
    <>
      <div className="table-responsive">
        <table
          className="table table-striped table-bordered"
          style={{ fontSize: "0.8rem" }}
        >
          <thead>
            <tr>
              <th>Tipo Movimiento</th>
              <th>Clave Federal</th>
              <th>Puesto</th>
              <th>CAT</th>
              <th>Desde</th>
              <th>Hasta</th>
              <th>Acciones</th>
            </tr>
          </thead>
          <tbody className="table-group-divider">
            {formData.movimientosFupEntities?.length > 0 ? (
              formData.movimientosFupEntities.map((mov, index) => (
                <tr key={index}>
                  <td>{mov.tipoMovimientoId}</td>
                  <td>{mov.claveFederal}</td>
                  <td>{mov.puesto}</td>
                  <td>{mov.cat}</td>
                  <td>{mov.desde}</td>
                  <td>{mov.hasta}</td>
                  <td className="d-flex gap-2 flex-wrap">
                    <button
                      className="btn btn-warning btn-sm"
                      onClick={() => editarMovimiento(index)}
                    >
                      Editar
                    </button>
                    <button
                      className="btn btn-danger btn-sm"
                      onClick={() => eliminarMovimiento(index)}
                    >
                      Eliminar
                    </button>
                  </td>
                </tr>
              ))
            ) : (
              <tr>
                <td colSpan={8} style={{ textAlign: "center" }}>
                  Aún no hay datos
                </td>
              </tr>
            )}
          </tbody>
        </table>
      </div>

      {!mostrarFormulario ? (
        <button
          className="btn btn-primary"
          onClick={() => setMostrarFormulario(true)}
        >
          Añadir Movimiento
        </button>
      ) : (
        <>
          <div id="GridMenuContainer" className="py-3">
            {fields.map(({ label, name, type, options, suggestions }) => (
              <FormField
                key={name}
                label={label}
                name={name}
                type={type}
                placeholder={`* ${label}`}
                value={movimiento[name] ?? ""}
                options={options}
                suggestions={suggestions}
                onChange={(e) => {
                  let valor = e.target.value;
                  if (type !== "select") valor = valor.toUpperCase();

                  setMovimiento((prev) => ({
                    ...prev,
                    [name]: valor,
                  }));

                  if (["desde", "hasta"].includes(name)) {
                    setFormData((prev) => ({
                      ...prev,
                      fechasMovimientoGlobal: {
                        ...prev.fechasMovimientoGlobal,
                        [name]: valor,
                      },
                    }));
                  }
                }}
              />
            ))}

            {movimiento.quincena === "POR QUINCENA" ? (
              <>
                <FormField
                  label="Quincena Desde"
                  name="quincenaDesde"
                  type="text"
                  placeholder="* Quincena Desde"
                  value={movimiento.quincenaDesde}
                  onChange={(e) => {
                    const value = e.target.value;
                    if (/^\d{0,6}$/.test(value)) {
                      setMovimiento((prev) => ({
                        ...prev,
                        quincenaDesde: value,
                      }));
                    }
                  }}
                />
                <FormField
                  label="Quincena Hasta"
                  name="quincenaHasta"
                  type="text"
                  placeholder="* Quincena Hasta"
                  value={movimiento.quincenaHasta}
                  onChange={(e) => {
                    const value = e.target.value;
                    if (/^\d{0,6}$/.test(value)) {
                      setMovimiento((prev) => ({
                        ...prev,
                        quincenaHasta: value,
                      }));
                    }
                  }}
                />
              </>
            ) : (
              <>
                <FormField
                  label="Desde"
                  name="desde"
                  type="date"
                  placeholder="* Desde"
                  value={movimiento.desde}
                  onChange={(e) =>
                    setMovimiento((prev) => ({
                      ...prev,
                      desde: e.target.value,
                    }))
                  }
                />
                <FormField
                  label="Hasta"
                  name="hasta"
                  type="text"
                  placeholder="* Hasta"
                  value={movimiento.hasta}
                  onChange={(e) => {
                    const value = e.target.value;
                    if (/^\d{0,6}$/.test(value)) {
                      setMovimiento((prev) => ({
                        ...prev,
                        hasta: value,
                      }));
                    }
                  }}
                />
              </>
            )}
          </div>

          <div className="w-100 d-flex justify-content-end pt-3 pb-2">
            <button
              type="button"
              onClick={agregarMovimiento}
              className="btn btn-primary me-2"
            >
              Agregar
            </button>
            <button
              type="button"
              onClick={() => {
                limpiarMovimiento();
                setMostrarFormulario(false);
              }}
              className="btn btn-secondary ms-3"
            >
              Cancelar
            </button>
          </div>
        </>
      )}
    </>
  );
}

// Validación con PropTypes
FormularioMovimientos.propTypes = {
  formData: PropTypes.shape({
    movimientosFupEntities: PropTypes.arrayOf(
      PropTypes.shape({
        idMovimientos: PropTypes.oneOfType([
          PropTypes.number,
          PropTypes.oneOf([null]),
        ]),
        fupId: PropTypes.oneOfType([PropTypes.number, PropTypes.oneOf([null])]),
        tipoMovimientoId: PropTypes.string,
        claveFederal: PropTypes.string,
        puesto: PropTypes.string,
        cat: PropTypes.string,
        quincena: PropTypes.string,
        desde: PropTypes.string,
        hasta: PropTypes.string,
        documentacionAnexa: PropTypes.string,
      })
    ),
  }),
  setFormData: PropTypes.func.isRequired,
};

function FormularioTipoMovimiento({
  formData,
  setFormData,
  plazas,
  nuevoMovimiento,
  setNuevoMovimiento,
  handlePlazaChange,
  handleInputChange,
  tipoMovimientoOptions,
  motivosMovimiento,
}) {
  const [mostrarFormulario, setMostrarFormulario] = useState(false);
  // const [tipoMovimientoOptions, setTipoMovimientoOptions] = useState([]);
  const [motivosMovimientoOptions, setMotivosMovimientoOptions] = useState([]);
  const [indiceEdicion, setIndiceEdicion] = useState(null);
  const [clavesFederales, setClavesFederales] = useState([]);
  const [filtroClave, setFiltroClave] = useState("");
  const [maxLengthClaveFederal, setMaxLengthClaveFederal] = useState(null);

  const editarMovimiento = (index) => {
    const movimientoSeleccionado = formData.tipoMovimientoFupEntities[index];
    setNuevoMovimiento(movimientoSeleccionado);
    setIndiceEdicion(index);
    setMostrarFormulario(true);
  };

  const agregarMovimiento = () => {
    if (!nuevoMovimiento) return;

    // Si tipoFecha = POR QUINCENA, usar quincenaDesde y quincenaHasta como "desde" y "hasta"
    let desde = nuevoMovimiento.desde;
    let hasta = nuevoMovimiento.hasta;

    if (nuevoMovimiento.tipoFecha === "POR QUINCENA") {
      desde = nuevoMovimiento.quincenaDesde;
      hasta = nuevoMovimiento.quincenaHasta;
    }

    const movimientoFinal = {
      ...nuevoMovimiento,
      desde,
      hasta,
      isEdited: true,
    };

    if (indiceEdicion !== null) {
      const nuevos = [...formData.tipoMovimientoFupEntities];
      nuevos[indiceEdicion] = movimientoFinal;

      setFormData((prevData) => ({
        ...prevData,
        tipoMovimientoFupEntities: nuevos,
      }));

      setIndiceEdicion(null);
    } else {
      setFormData((prevData) => ({
        ...prevData,
        tipoMovimientoFupEntities: [
          ...prevData.tipoMovimientoFupEntities,
          movimientoFinal,
        ],
      }));
    }

    setNuevoMovimiento({
      idTipoMovimientoFup: "",
      fupId: "",
      tipoMovimiento: "",
      motivoMovimiento: "",
      codigoPlaza: "7",
      unidad: "",
      subi: "12",
      claveFederal: "",
      horas: "",
      codigo: "",
      tipoFecha: "",
      quincenaDesde: "",
      quincenaHasta: "",
      desde: "",
      hasta: "",
    });

    setMostrarFormulario(false);
  };

  const eliminarTipoMovimiento = async (index) => {
    const tipoMov = formData.tipoMovimientoFupEntities[index];

    if (!tipoMov) {
      console.warn(
        `⚠️ No se encontró ningún tipoMovimiento en el índice ${index}`
      );
      return;
    }

    if (tipoMov.idTipoMovimientoFup && tipoMov.fupId) {
      try {
        const response = await fupService.eliminarDatoFup({
          tipoDatoFup: 2,
          fupId: tipoMov.fupId,
          idDatoFupSel: tipoMov.idTipoMovimientoFup,
        });
      } catch (error) {
        console.error("❌ Error eliminando en backend:", error);
        return;
      }
    }
    setFormData((prevData) => ({
      ...prevData,
      tipoMovimientoFupEntities: prevData.tipoMovimientoFupEntities.filter(
        (_, i) => i !== index
      ),
    }));
  };

  useEffect(() => {
    fupService
      .getClavesFederalesDesdeCatPuestos()
      .then((data) => {
        setClavesFederales(data); // data debe contener { cvefed, descripcion }
      })
      .catch((error) => {
        console.error(
          "❌ Error al cargar claves federales desde cat-puestos:",
          error
        );
      });
  }, []);

  const handleCustomSelectClaveFederal = (clave) => {
    setNuevoMovimiento((prev) => ({
      ...prev,
      claveFederal: clave,
    }));
    setMaxLengthClaveFederal(clave.length);
  };

  useEffect(() => {
    const clave = nuevoMovimiento.claveFederal?.trim().toUpperCase();
    if (!clave) return;

    const delay = setTimeout(() => {
      const clavesNormalizadas = clavesFederales.map((item) =>
        item.cvefed.trim().toUpperCase()
      );

      const longitudesValidas = [
        ...new Set(clavesNormalizadas.map((c) => c.length)),
      ];
      const maxLongitud = Math.max(...longitudesValidas);
      const minLongitud = Math.min(...longitudesValidas);

      const esValida = clavesNormalizadas.includes(clave);

      if (esValida) {
        setMaxLengthClaveFederal(clave.length);
        return;
      }

      if (clave.length < minLongitud) {
        console.warn("🧹 Clave inválida e incompleta. Se limpia.");
        setNuevoMovimiento((prev) => ({ ...prev, claveFederal: "" }));
        setMaxLengthClaveFederal(null);
        return;
      }
      if (longitudesValidas.includes(clave.length)) {
        console.warn(
          "⚠️ Longitud válida pero sin coincidencia exacta. Se limpia."
        );
        setNuevoMovimiento((prev) => ({ ...prev, claveFederal: "" }));
        setMaxLengthClaveFederal(null);
        return;
      }
      if (clave.length > maxLongitud) {
        console.warn("🚫 Clave demasiado larga. Se limpia.");
        setNuevoMovimiento((prev) => ({ ...prev, claveFederal: "" }));
        setMaxLengthClaveFederal(null);
        return;
      }
    }, 4500);

    return () => clearTimeout(delay);
  }, [nuevoMovimiento.claveFederal, clavesFederales]);

  useEffect(() => {
    if (
      formData?.fechasMovimientoGlobal?.desde &&
      formData?.fechasMovimientoGlobal?.hasta &&
      mostrarFormulario &&
      indiceEdicion === null // 👈 importante: no sobrescribas si estás editando
    ) {
      setNuevoMovimiento((prev) => ({
        ...prev,
        desde: formData.fechasMovimientoGlobal.desde,
        hasta: formData.fechasMovimientoGlobal.hasta,
      }));
    }
  }, [mostrarFormulario, formData.fechasMovimientoGlobal]);

  const handleTipoMovimientoChange = (e) => {
    const claveTipoSeleccionado = e.target.value;
    setNuevoMovimiento((prev) => ({
      ...prev,
      tipoMovimiento: claveTipoSeleccionado,
      motivoMovimiento: "",
    }));

    const motivosFiltrados = motivosMovimiento.filter(
      (motivo) => motivo.claveTipoMovimiento === claveTipoSeleccionado
    );

    setMotivosMovimientoOptions(motivosFiltrados);
  };

  const empleadoId = formData.fup?.empleadoId;

  useEffect(() => {
    const obtenerPlazas = async () => {
      try {
        if (!empleadoId) {
          console.warn("⚠️ No se encontró un empleadoId válido.");
          return;
        }
        const response = await fupService.getPlazasPorEmpleadoId(empleadoId);
        if (
          Array.isArray(response.plazas_actuales) &&
          response.plazas_actuales.length > 0
        ) {
          const plaza = response.plazas_actuales[0];

          const nuevoMovimiento = {
            tipoMovimiento: "",
            motivoMovimiento: "",
            codigoPlaza: plaza.codigoPago,
            unidad: plaza.unidad,
            subi: plaza.subUnidad,
            claveFederal: plaza.puesto?.cvefed,
            horas: plaza.horas,
            codigo: plaza.conPlaza,
            conPlaza: plaza.conPlaza,
            desde: "",
            hasta: "",
          };

          setFormData((prev) => ({
            ...prev,
            tipoMovimientoFupEntities: [nuevoMovimiento],
          }));
        } else {
          console.warn(
            "⚠️ El formato de plazas_actuales no es un arreglo o está vacío."
          );
        }
      } catch (error) {
        console.error("❌ Error al obtener las plazas:", error);
      }
    };

    obtenerPlazas();
  }, [empleadoId]);

  const fields = useMemo(
    () => [
      {
        label: "Tipo Movimiento",
        name: "tipoMovimiento",
        type: "select",
        options: tipoMovimientoOptions,
        onChange: handleTipoMovimientoChange,
      },
      {
        label: "Motivo Movimiento",
        name: "motivoMovimiento",
        type: "select",
        options: motivosMovimientoOptions,
      },
      {
        label: "Código Plaza",
        name: "codigoPlaza",
        type: "text", // editable ahora
      },
      {
        label: "Unidad",
        name: "unidad",
        type: "select",
        options: [
          { value: "99", label: "99" },
          { value: "54", label: "54" },
        ],
      },
      {
        label: "Sub Unidad",
        name: "subi",
        type: "text", // editable ahora
      },
      {
        label: "Clave Federal",
        name: "claveFederal",
        type: "text",
        list: "claveFederalList",
      },
      {
        label: "Horas",
        name: "horas",
        type: "number",
      },
      {
        label: "Código",
        name: "codigo",
        type: "text",
        autoComplete: "off",
      },
      {
        label: "Tipo Fecha",
        name: "tipoFecha",
        type: "select",
        options: [
          { value: "POR QUINCENA", label: "Número de Quincena" },
          { value: "FECHA ESPECIFICA", label: "Fecha Específica" },
        ],
      },
    ],
    [tipoMovimientoOptions, motivosMovimientoOptions]
  );

  useEffect(() => {
    axiosInstance
      .get(`/recursos_humanos/api/tipo-movimiento`)
      .then((response) => {
        const data = response.data;
      });
  });

  //       // Ordenar alfanuméricamente por idTipoMovimiento
  //       const sortedData = [...data].sort((a, b) =>
  //         a.idTipoMovimiento.localeCompare(b.idTipoMovimiento, "es", {
  //           numeric: true,
  //           sensitivity: "base",
  //         })
  //       );

  //       const formattedOptions = sortedData.map((item) => ({
  //         value: item.idTipoMovimiento,
  //         label: `${item.idTipoMovimiento} ${item.descripcionLarga}`,
  //       }));

  //       setTipoMovimientoOptions(formattedOptions);
  //     })
  //     .catch((error) => {
  //       console.error("Error al obtener tipo de movimiento:", error);
  //     });
  // }, []);

  const camposVisiblesEnTabla = fields.filter(
    (field) => field.name !== "tipoFecha"
  );

  return (
    <>
      <div className="table-responsive">
        <table
          className="table table-striped table-bordered"
          style={{ fontSize: "0.8rem" }}
        >
          <thead>
            <tr>
              {camposVisiblesEnTabla.map((field) => (
                <th key={field.name}>{field.label}</th>
              ))}
              <th>Desde</th>
              <th>Hasta</th>
              <th>Acciones</th>
            </tr>
          </thead>
          <tbody className="table-group-divider">
            {formData.tipoMovimientoFupEntities.length > 0 ? (
              formData.tipoMovimientoFupEntities.map((mov, index) => {
                return (
                  <tr key={index}>
                    {camposVisiblesEnTabla.map((field) => (
                      <td key={field.name}>
                        {[
                          "motivoMovimiento",
                          "codigoPlaza",
                          "unidad",
                          "subUnidad",
                          "horas",
                          "codigo",
                        ].includes(field.name)
                          ? Math.trunc(Number(mov[field.name]))
                          : mov[field.name]}
                      </td>
                    ))}
                    <td>{mov.desde}</td>
                    <td>{mov.hasta}</td>
                    <td className="d-flex gap-2 flex-wrap">
                      <button
                        className="btn btn-warning btn-sm"
                        onClick={() => editarMovimiento(index)}
                      >
                        Editar
                      </button>
                      <button
                        className="btn btn-danger btn-sm"
                        onClick={() => eliminarTipoMovimiento(index)}
                      >
                        Eliminar
                      </button>
                    </td>
                  </tr>
                );
              })
            ) : (
              <tr>
                <td
                  colSpan={camposVisiblesEnTabla.length + 3}
                  style={{ textAlign: "center" }}
                >
                  Aún no hay datos
                </td>
              </tr>
            )}
          </tbody>
        </table>
      </div>

      {!mostrarFormulario ? (
        <button
          className="btn btn-primary"
          onClick={() => setMostrarFormulario(true)}
        >
          Añadir Movimiento
        </button>
      ) : (
        <>
          <div id="GridMenuContainer" className="py-3">
            {fields.map(
              ({
                label,
                name,
                type,
                options,
                disabled,
                onChange,
                list,
                autoComplete,
                value,
              }) => (
                <FormField
                  key={name}
                  label={label}
                  name={name}
                  type={type}
                  placeholder={`* ${label}`}
                  value={nuevoMovimiento[name] ?? ""}
                  options={options}
                  disabled={disabled}
                  list={list}
                  autoComplete={autoComplete}
                  onChange={(e) => {
                    let valor = e.target.value;

                    if (type !== "select") {
                      valor = valor.toUpperCase();
                    }

                    setNuevoMovimiento((prev) => ({
                      ...prev,
                      [name]: valor,
                    }));

                    if (name === "claveFederal") {
                      // lógica si necesitas algo específico
                    }

                    if (["desde", "hasta"].includes(name)) {
                      setFormData((prev) => ({
                        ...prev,
                        fechasMovimientoGlobal: {
                          ...prev.fechasMovimientoGlobal,
                          [name]: valor,
                        },
                      }));
                    }

                    // ✅ Llama al onChange específico si existe en el campo
                    if (typeof onChange === "function") {
                      onChange(e);
                    }
                  }}
                />
              )
            )}

            {/* 🔁 Campos condicionales: Quincena o Fecha */}
            {nuevoMovimiento.tipoFecha === "POR QUINCENA" ? (
              <>
                <FormField
                  label="Quincena Desde"
                  name="quincenaDesde"
                  type="text"
                  placeholder="* Quincena Desde"
                  value={nuevoMovimiento.quincenaDesde}
                  onChange={(e) => {
                    const value = e.target.value;
                    if (/^\d{0,6}$/.test(value)) {
                      setNuevoMovimiento((prev) => ({
                        ...prev,
                        quincenaDesde: value,
                      }));
                    }
                  }}
                />

                <FormField
                  label="Quincena Hasta"
                  name="quincenaHasta"
                  type="text"
                  placeholder="* Quincena Hasta"
                  value={nuevoMovimiento.quincenaHasta}
                  onChange={(e) => {
                    const value = e.target.value;
                    if (/^\d{0,6}$/.test(value)) {
                      setNuevoMovimiento((prev) => ({
                        ...prev,
                        quincenaHasta: value,
                      }));
                    }
                  }}
                />
              </>
            ) : (
              <>
                <FormField
                  label="Desde"
                  name="desde"
                  type="date"
                  placeholder="* Desde"
                  value={nuevoMovimiento.desde}
                  onChange={(e) =>
                    setNuevoMovimiento((prev) => ({
                      ...prev,
                      desde: e.target.value,
                    }))
                  }
                />
                <FormField
                  label="Hasta"
                  name="hasta"
                  type="text"
                  placeholder="* Hasta"
                  value={nuevoMovimiento.hasta}
                  onChange={(e) => {
                    const value = e.target.value;
                    if (/^\d{0,6}$/.test(value)) {
                      setNuevoMovimiento((prev) => ({
                        ...prev,
                        hasta: value,
                      }));
                    }
                  }}
                />
              </>
            )}

            {/* 🔽 Datalist para clave federal */}
            <datalist id="claveFederalList">
              {clavesFederales
                .filter((item) =>
                  item.cvefed
                    ?.toLowerCase()
                    .startsWith(filtroClave.toLowerCase())
                )
                .slice(0, 5)
                .map((item) => (
                  <option key={item.id} value={item.cvefed} />
                ))}
            </datalist>
          </div>

          <div className="w-100 d-flex justify-content-end pt-3 pb-2">
            <button
              type="button"
              onClick={agregarMovimiento}
              className="btn btn-primary me-2"
            >
              Agregar
            </button>
            <button
              type="button"
              onClick={() => setMostrarFormulario(false)}
              className="btn btn-secondary ms-3"
            >
              Cancelar
            </button>
          </div>
        </>
      )}
    </>
  );
}

FormularioTipoMovimiento.propTypes = {
  formData: PropTypes.shape({
    tipoMovimientoFupEntities: PropTypes.arrayOf(
      PropTypes.shape({
        idTipoMovimientoFup: PropTypes.string,
        fupId: PropTypes.number,
        tipoMovimiento: PropTypes.string,
        motivoMovimiento: PropTypes.string,
        codigoPlaza: PropTypes.string,
        unidad: PropTypes.number,
        subi: PropTypes.number,
        claveFederal: PropTypes.string,
        horas: PropTypes.number,
        codigo: PropTypes.string,
        desde: PropTypes.string,
        hasta: PropTypes.string,
      })
    ),
  }),
  handleInputChange: PropTypes.func.isRequired,
};

/// Formulario para los datos del recurso
// Este formulario permite agregar y eliminar recursos
function DatosSustituto({
  formData = { sustituidoFupEntities: [] },
  setFormData,
  tiposMovimiento,
}) {
  const [mostrarFormulario, setMostrarFormulario] = useState(false);
  const [camposDeshabilitados, setCamposDeshabilitados] = useState(true);
  const [indiceEdicion, setIndiceEdicion] = useState(null);
  const [showCurpError, setShowCurpError] = useState(false);

  const [nuevoSustituto, setNuevoSustituto] = useState({
    idSustituido: null,
    fupId: null,
    numeroEmpleado: "",
    tipoNomina: "",
    rfc: "",
    curp: "",
    primerApellido: "",
    segundoApellido: "",
    nombre: "",
    motivo: "",
    tipoFecha: "POR FECHA",
    tipoMovimiento: "",
    desde: "",
    hasta: "999999",
    quincenaDesde: "", // <--- agregado
    quincenaHasta: "", // <--- agregado
  });

  // Limpia los campos del sustituto
  const vaciarSustituto = () => {
    setNuevoSustituto((prevData) => ({
      ...prevData,
      numeroEmpleado: "",
      tipoNomina: "",
      curp: "",
      primerApellido: "",
      segundoApellido: "",
      nombre: "",
      motivo: "",
      tipoMovimiento: "",
      desde: "",
      hasta: "",
    }));
  };

  const editarSustituto = (index) => {
    const seleccionado = formData.sustituidoFupEntities[index];
    setNuevoSustituto(seleccionado);
    setIndiceEdicion(index);
    setCamposDeshabilitados(true);
    setMostrarFormulario(true);
  };

  useEffect(() => {
    if (indiceEdicion !== null) return;

    if (
      mostrarFormulario &&
      formData?.fechasMovimientoGlobal?.desde &&
      formData?.fechasMovimientoGlobal?.hasta
    ) {
      setNuevoSustituto((prev) => ({
        ...prev,
        desde: formData.fechasMovimientoGlobal.desde,
        hasta: formData.fechasMovimientoGlobal.hasta,
      }));
    }
  }, [mostrarFormulario, formData.fechasMovimientoGlobal]);

  // Búsqueda automática por RFC al salir del campo
  const buscarSustitutoPorRFC = async (rfc) => {
    if (!rfc || rfc.length < 13) {
      vaciarSustituto();
      setCamposDeshabilitados(true);
      return;
    }
    try {
      const response = await fupService.getEmpleadoPorRFC(rfc);
      const empleado = Array.isArray(response?.content)
        ? response.content[0]
        : null;

      if (empleado && empleado.persona) {
        // Mapear el tipo de nómina: E → Base, I → Interino
        let tipoNominaDesc = "";
        switch (empleado.tipoNomina) {
          case "E":
            tipoNominaDesc = "Base";
            break;
          case "I":
            tipoNominaDesc = "Interino";
            break;
          default:
            tipoNominaDesc = empleado.tipoNomina ?? "";
        }

        console.log("current empleado", empleado);
        setNuevoSustituto((prevData) => ({
          ...prevData,
          rfc: empleado.persona.rfc ?? "",
          curp: empleado.curp ?? "",
          numeroEmpleado: empleado.numeroEmpleado ?? "",
          tipoNomina: tipoNominaDesc, // ← ya traducido
          primerApellido: empleado.persona.primerApellido ?? "",
          segundoApellido: empleado.persona.segundoApellido ?? "",
          tipoMovimiento: empleado.tipoMovimiento ?? "",
          nombre: empleado.persona.nombre ?? "",
        }));

        setCamposDeshabilitados(true);
      } else {
        vaciarSustituto();
        setCamposDeshabilitados(false);
        console.warn("⚠️ No se encontró información del sustituto.");
      }
    } catch (error) {
      console.error("❌ Error al buscar el sustituto:", error);
      vaciarSustituto();
      setCamposDeshabilitados(false);
    }
  };

  const handleRfcChange = (e) => {
    const rfcValue = e.target.value.toUpperCase();
    setNuevoSustituto(prev => ({...prev, rfc: rfcValue}));
    if (rfcValue.length === 13) {
      buscarSustitutoPorRFC(rfcValue); 
    }
  };

  const handleValidateCurp = async () => {
    const curp = nuevoSustituto.curp.trim().toUpperCase();

    const curpRegex =
      /^[A-Z]{1}[AEIOU]{1}[A-Z]{2}\d{2}(0[1-9]|1[0-2])(0[1-9]|[12]\d|3[01])[HM]{1}(AS|BC|BS|CC|CL|CM|CS|CH|DF|DG|GT|GR|HG|JC|MC|MN|MS|NT|NL|OC|PL|QT|QR|SP|SL|SR|TC|TS|TL|VZ|YN|ZS|NE)[B-DF-HJ-NP-TV-Z]{3}[A-Z\d]{1}\d$/;

    const esValido = curpRegex.test(curp);
    setShowCurpError(!esValido);
  };

  const agregarSustituido = () => {
    if (!nuevoSustituto) return;

    // Copia el objeto y agrega desde/hasta si corresponde
    const nuevo = { ...nuevoSustituto };

    if (nuevo.tipoFecha === "POR QUINCENA") {
      nuevo.desde = nuevo.quincenaDesde;
      nuevo.hasta = nuevo.quincenaHasta;
    }

    nuevo.isEdited = true;

    if (indiceEdicion !== null) {
      const nuevos = [...formData.sustituidoFupEntities];
      nuevos[indiceEdicion] = nuevo;

      setFormData((prevData) => ({
        ...prevData,
        sustituidoFupEntities: nuevos,
      }));

      setIndiceEdicion(null);
    } else {
      setFormData((prevData) => ({
        ...prevData,
        sustituidoFupEntities: [...prevData.sustituidoFupEntities, nuevo],
      }));
    }

    setNuevoSustituto({
      idSustituido: null,
      fupId: null,
      numeroEmpleado: "",
      tipoNomina: "",
      rfc: "",
      curp: "",
      primerApellido: "",
      segundoApellido: "",
      nombre: "",
      motivo: "",
      tipoMovimiento: "",
      desde: "",
      hasta: "",
      tipoFecha: "POR FECHA", // opcional
      quincenaDesde: "", // opcional
      quincenaHasta: "", // opcional
    });

    setMostrarFormulario(false);
    setCamposDeshabilitados(true);
  };

  const eliminarSustituto = async (index) => {
    const sustituto = formData.sustituidoFupEntities[index];

    if (!sustituto) {
      console.warn(`⚠️ No se encontró sustituto en el índice ${index}`);
      return;
    }

    if (sustituto.idSustituido && sustituto.fupId) {
      try {
        const response = await fupService.eliminarDatoFup({
          tipoDatoFup: 3,
          fupId: sustituto.fupId,
          idDatoFupSel: sustituto.idSustituido,
        });
      } catch (error) {
        console.error("❌ Error eliminando sustituto en backend:", error);
        return;
      }
    } else {
    }

    setFormData((prevData) => ({
      ...prevData,
      sustituidoFupEntities: prevData.sustituidoFupEntities.filter(
        (_, i) => i !== index
      ),
    }));
  };

  const fields = useMemo(
    () => [
      {
        label: "RFC",
        name: "rfc",
        type: "text",
        onChange: handleRfcChange,
        maxLength: 13,
      },
      { label: "Número de Empleado", name: "numeroEmpleado", type: "text" },
      { label: "Tipo Nómina", name: "tipoNomina", type: "text" },
      {
        label: "CURP",
        name: "curp",
        type: "text",
        maxLength: 18,
        onBlur: handleValidateCurp,
      },
      { label: "Apellido Paterno", name: "primerApellido", type: "text" },
      { label: "Apellido Materno", name: "segundoApellido", type: "text" },
      { label: "Nombre(s)", name: "nombre", type: "text" },
      {
        label: "Motivo",
        name: "motivo",
        type: "select",
        options: tiposMovimiento,
      },
      {
        label: "Tipo Fecha",
        name: "tipoFecha",
        type: "select",
        options: [
          { value: "POR FECHA", label: "Fecha específica" },
          { value: "POR QUINCENA", label: "Número de Quincena" },
        ],
      },
    ],
    [tiposMovimiento]
  );

  return (
    <>
      <div className="table-responsive">
        <table
          className="table table-striped table-bordered"
          style={{ fontSize: "0.8rem" }}
        >
          <thead>
            <tr>
              {fields
                .filter(({ name }) => name !== "tipoFecha")
                .map(({ label }) => (
                  <th key={label}>{label}</th>
                ))}
              <th>Desde</th>
              <th>Hasta</th>
              <th>Acciones</th>
            </tr>
          </thead>
          <tbody>
            {formData.sustituidoFupEntities.length > 0 ? (
              formData.sustituidoFupEntities.map((sust, index) => {
                return (
                  <tr key={index}>
                    {fields
                      .filter(({ name }) => name !== "tipoFecha")
                      .map(({ name }) => (
                        <td key={name}>{sust[name]}</td>
                      ))}
                    <td>{sust.desde}</td>
                    <td>{sust.hasta}</td>
                    <td className="d-flex gap-2 flex-wrap">
                      <button
                        className="btn btn-warning btn-sm"
                        onClick={() => editarSustituto(index)}
                      >
                        Editar
                      </button>
                      <button
                        className="btn btn-danger btn-sm"
                        onClick={() => eliminarSustituto(index)}
                      >
                        Eliminar
                      </button>
                    </td>
                  </tr>
                );
              })
            ) : (
              <tr>
                <td
                  colSpan={
                    fields.filter(({ name }) => name !== "tipoFecha").length + 3
                  }
                  style={{ textAlign: "center" }}
                >
                  Aún no hay datos
                </td>
              </tr>
            )}
          </tbody>
        </table>
      </div>

      {!mostrarFormulario && (
        <button
          className="btn btn-primary"
          onClick={() => setMostrarFormulario(true)}
        >
          Agregar Sustituto
        </button>
      )}

      {mostrarFormulario && (
        <>
          <div className="row py-3">
            {fields.map(({ label, name, type, onBlur, maxLength, options, onChange: specificOnChange }) => {
              const tipoFechaSeleccionado = nuevoSustituto["tipoFecha"];
              const esDesde = name === "desde";
              const esHasta = name === "hasta";

              if (
                (esDesde || esHasta) &&
                tipoFechaSeleccionado === "POR QUINCENA"
              ) {
                return null;
              }

              const finalOnChange = specificOnChange 
                ? specificOnChange 
                : (e) => setNuevoSustituto({ ...nuevoSustituto, [name]: e.target.value }); 

              return (
                <div className="col-md-4 col-12 mb-3" key={name}>
                  {type === "select" ? (
                    <>
                      <label
                        htmlFor={name}
                        className="form-label"
                        style={{ color: "black" }}
                      >
                        {label}
                      </label>
                      <select
                        id={name}
                        className="form-control"
                        style={{ color: "black", height: "40px" }}
                        value={nuevoSustituto[name] ?? ""}
                        onChange={(e) =>
                          setNuevoSustituto({
                            ...nuevoSustituto,
                            [name]: e.target.value,
                          })
                        }
                      >
                        <option value="" disabled hidden>
                          * Selecciona {label}
                        </option>
                        {options.map((opt) => (
                          <option key={opt.value} value={opt.value}>
                            {opt.label}
                          </option>
                        ))}
                      </select>
                    </>
                  ) : (
                    <FormField
                      label={label}
                      name={name}
                      type={type}
                      placeholder={`* ${label}`}
                      maxLength={maxLength}
                      value={nuevoSustituto[name] ?? ""}
                      onChange={finalOnChange}
                      onBlur={onBlur}
                      disabled={false}
                      errorMessage={name === "curp" ? "CURP no válido" : ""}
                      showErrorMessage={name === "curp" ? showCurpError : false}
                      styleInput={{
                        color: "black",
                        height: "40px",
                        borderColor: "#ccc",
                        width: "100%",
                      }}
                    />
                  )}
                </div>
              );
            })}

            {/* Mostrar Desde / Hasta solo si "POR FECHA" está seleccionado */}
            {nuevoSustituto["tipoFecha"] === "POR FECHA" && (
              <>
                <div className="col-md-4 col-12 mb-3">
                  <FormField
                    label="Desde"
                    name="desde"
                    type="date"
                    placeholder="* Desde"
                    value={nuevoSustituto["desde"] ?? ""}
                    onChange={(e) =>
                      setNuevoSustituto({
                        ...nuevoSustituto,
                        desde: e.target.value,
                      })
                    }
                    styleInput={{
                      color: "black",
                      width: "100%",
                      height: "40px",
                      borderColor: "#ccc",
                    }}
                  />
                </div>
                <div className="col-md-4 col-12 mb-3">
                  <FormField
                    label="Hasta"
                    name="hasta"
                    type="text"
                    placeholder="* Hasta"
                    value={nuevoSustituto["hasta"] ?? ""}
                    onChange={(e) => {
                      const value = e.target.value;
                      if (/^\d{0,6}$/.test(value)) {
                        setNuevoSustituto({ ...nuevoSustituto, hasta: value });
                      }
                    }}
                    styleInput={{
                      color: "black",
                      width: "100%",
                      height: "40px",
                      borderColor: "#ccc",
                    }}
                  />
                </div>
              </>
            )}

            {/* Mostrar Quincena Desde / Hasta solo si "POR QUINCENA" está seleccionado */}
            {nuevoSustituto["tipoFecha"] === "POR QUINCENA" && (
              <>
                <div className="col-md-4 col-12 mb-3">
                  <FormField
                    label="Quincena Desde"
                    name="quincenaDesde"
                    type="text"
                    placeholder="* Quincena Desde"
                    value={nuevoSustituto["quincenaDesde"] ?? ""}
                    onChange={(e) => {
                      const value = e.target.value;
                      if (/^\d{0,6}$/.test(value)) {
                        setNuevoSustituto({
                          ...nuevoSustituto,
                          quincenaDesde: value,
                        });
                      }
                    }}
                    styleInput={{
                      color: "black",
                      width: "100%",
                      height: "40px",
                      borderColor: "#ccc",
                    }}
                  />
                </div>
                <div className="col-md-4 col-12 mb-3">
                  <FormField
                    label="Quincena Hasta"
                    name="quincenaHasta"
                    type="text"
                    placeholder="* Quincena Hasta"
                    value={nuevoSustituto["quincenaHasta"] ?? ""}
                    onChange={(e) => {
                      const value = e.target.value;
                      if (/^\d{0,6}$/.test(value)) {
                        setNuevoSustituto({
                          ...nuevoSustituto,
                          quincenaHasta: value,
                        });
                      }
                    }}
                    styleInput={{
                      color: "black",
                      width: "100%",
                      height: "40px",
                      borderColor: "#ccc",
                    }}
                  />
                </div>
              </>
            )}
          </div>

          <div className="w-100 d-flex justify-content-end pt-3 pb-2">
            <button
              type="button"
              onClick={agregarSustituido}
              className="btn btn-success"
            >
              Agregar
            </button>
            <button
              type="button"
              onClick={() => setMostrarFormulario(false)}
              className="btn btn-secondary ms-2"
            >
              Cancelar
            </button>
          </div>
        </>
      )}
    </>
  );
}

DatosSustituto.propTypes = {
  formData: PropTypes.shape({
    sustituidoFupEntities: PropTypes.arrayOf(
      PropTypes.shape({
        idSustituido: PropTypes.number,
        fupId: PropTypes.number,
        numeroEmpleado: PropTypes.string,
        tipoNomina: PropTypes.string,
        rfc: PropTypes.string,
        curp: PropTypes.string,
        primerApellido: PropTypes.string,
        segundoApellido: PropTypes.string,
        nombre: PropTypes.string,
        motivo: PropTypes.string,
        desde: PropTypes.string,
        hasta: PropTypes.string,
      })
    ),
  }).isRequired,
  handleInputChange: PropTypes.func.isRequired,
};

/// Formulario para los datos del recurso
// Este formulario permite agregar y eliminar recursos
function DatosRecurso({
  formData = { recursoFupEntities: [] },
  setFormData,
  tiposMovimiento,
}) {
  const [camposDeshabilitados, setCamposDeshabilitados] = useState(true);
  const [mostrarFormulario, setMostrarFormulario] = useState(false);
  const [indiceEdicion, setIndiceEdicion] = useState(null);
  const [showCurpError, setShowCurpError] = useState(false);

  const [nuevoRecurso, setNuevoRecurso] = useState({
    rfc: "",
    numeroEmpleado: "",
    tipoNomina: "",
    curp: "",
    primerApellido: "",
    segundoApellido: "",
    nombre: "",
    motivo: "",
    tipoFecha: "POR FECHA",
    desde: "",
    hasta: "999999",
  });

  const editarRecurso = (index) => {
    const seleccionado = formData.recursoFupEntities[index];
    setNuevoRecurso(seleccionado);
    setIndiceEdicion(index);
    setCamposDeshabilitados(true);
    setMostrarFormulario(true);
  };

  const vaciarNuevoRecurso = () => {
    setNuevoRecurso((prevData) => ({
      ...prevData,
      numeroEmpleado: "",
      tipoNomina: "",
      curp: "",
      primerApellido: "",
      segundoApellido: "",
      nombre: "",
      motivo: "",
      desde: "",
      hasta: "",
    }));
  };

  const buscarRecursoPorRFC = async (rfc) => {
   if (!rfc || rfc.length < 13) {
      vaciarNuevoRecurso();
      setCamposDeshabilitados(true);
      return;
    }

    try {
      const response = await fupService.getEmpleadoPorRFC(rfc);
      const empleado = Array.isArray(response?.content)
        ? response.content[0]
        : null;

      if (empleado && empleado.persona) {
        // Mapear tipo de nómina
        let tipoNominaDesc = "";
        switch (empleado.tipoNomina) {
          case "E":
            tipoNominaDesc = "Base";
            break;
          case "I":
            tipoNominaDesc = "Interino";
            break;
          default:
            tipoNominaDesc = empleado.tipoNomina ?? "";
        }

        setNuevoRecurso((prevData) => ({
          ...prevData,
          rfc: empleado.persona.rfc ?? "",
          numeroEmpleado: empleado.numeroEmpleado ?? "",
          tipoNomina: tipoNominaDesc,
          curp: empleado.curp ?? "",
          primerApellido: empleado.persona.primerApellido ?? "",
          segundoApellido: empleado.persona.segundoApellido ?? "",
          nombre: empleado.persona.nombre ?? "",

          // Ya no necesitas estos campos por ahora, así que los quitamos
          // motivo: prevData.motivo || "",
          // desde: prevData.desde || "",
          // hasta: prevData.hasta || "",
        }));

        setCamposDeshabilitados(true);
      } else {
        vaciarNuevoRecurso();
        setCamposDeshabilitados(false);
        console.warn("⚠️ No se encontró información del recurso.");
      }
    } catch (error) {
      console.error("❌ Error al buscar el recurso:", error);
      vaciarNuevoRecurso();
      setCamposDeshabilitados(false);
    }
  };

  const handleRfcChange = (e) => {
    const rfcValue = e.target.value.toUpperCase();
    setNuevoRecurso(prev => ({...prev, rfc: rfcValue}));
    if (rfcValue.length === 13) {
      buscarRecursoPorRFC(rfcValue); 
    }
  };

  const handleValidateCurp = async () => {
    const curp = nuevoSustituto.curp.trim().toUpperCase();

    const curpRegex =
      /^[A-Z]{1}[AEIOU]{1}[A-Z]{2}\d{2}(0[1-9]|1[0-2])(0[1-9]|[12]\d|3[01])[HM]{1}(AS|BC|BS|CC|CL|CM|CS|CH|DF|DG|GT|GR|HG|JC|MC|MN|MS|NT|NL|OC|PL|QT|QR|SP|SL|SR|TC|TS|TL|VZ|YN|ZS|NE)[B-DF-HJ-NP-TV-Z]{3}[A-Z\d]{1}\d$/;

    const esValido = curpRegex.test(curp);
    setShowCurpError(!esValido);
  };

  useEffect(() => {
    if (indiceEdicion !== null) return;

    if (
      mostrarFormulario &&
      formData?.fechasMovimientoGlobal?.desde &&
      formData?.fechasMovimientoGlobal?.hasta
    ) {
      setNuevoRecurso((prev) => ({
        ...prev,
        desde: formData.fechasMovimientoGlobal.desde,
        hasta: formData.fechasMovimientoGlobal.hasta,
      }));
    }
  }, [mostrarFormulario, formData.fechasMovimientoGlobal]);

  const agregarRecurso = () => {
    if (!nuevoRecurso) return;

    // Copiamos el recurso actual
    let recursoNuevo = {
      ...nuevoRecurso,
      isEdited: true,
    };

    // Si es tipo quincena, reflejamos los valores en desde y hasta
    if (recursoNuevo.tipoFecha === "POR QUINCENA") {
      recursoNuevo.desde = recursoNuevo.quincenaDesde || "";
      recursoNuevo.hasta = recursoNuevo.quincenaHasta || "";

      // Opcional: para mostrar "Quincena 444"
      // recursoNuevo.desde = `Quincena ${recursoNuevo.quincenaDesde || ""}`;
      // recursoNuevo.hasta = `Quincena ${recursoNuevo.quincenaHasta || ""}`;
    }

    if (indiceEdicion !== null) {
      // Modo edición
      const nuevosRecursos = [...formData.recursoFupEntities];
      nuevosRecursos[indiceEdicion] = recursoNuevo;

      setFormData((prevData) => ({
        ...prevData,
        recursoFupEntities: nuevosRecursos,
      }));

      setIndiceEdicion(null);
    } else {
      // Modo nuevo
      setFormData((prevData) => ({
        ...prevData,
        recursoFupEntities: [...prevData.recursoFupEntities, recursoNuevo],
      }));
    }

    // Limpiar formulario
    setNuevoRecurso({
      idRecurso: null,
      fupId: null,
      numeroEmpleado: "",
      tipoNomina: "",
      rfc: "",
      curp: "",
      primerApellido: "",
      segundoApellido: "",
      nombre: "",
      motivo: "",
      tipoFecha: "",
      desde: "",
      hasta: "",
      quincenaDesde: "",
      quincenaHasta: "",
    });

    setMostrarFormulario(false);
    setCamposDeshabilitados(true);
  };

  const eliminarRecurso = async (index) => {
    const recurso = formData.recursoFupEntities[index];

    if (!recurso) {
      console.warn(`⚠️ No se encontró recurso en el índice ${index}`);
      return;
    }

    if (recurso.idRecurso && recurso.fupId) {
      try {
        const response = await fupService.eliminarDatoFup({
          tipoDatoFup: 4,
          fupId: recurso.fupId,
          idDatoFupSel: recurso.idRecurso,
        });
      } catch (error) {
        console.error("❌ Error eliminando recurso en backend:", error);
        return;
      }
    } else {
    }

    setFormData((prevData) => ({
      ...prevData,
      recursoFupEntities: prevData.recursoFupEntities.filter(
        (_, i) => i !== index
      ),
    }));
  };

  const fields = useMemo(
    () => [
      {
        label: "RFC",
        name: "rfc",
        type: "text",
        onChange: handleRfcChange,
        maxLength: 13,
      },
      { label: "Número de Empleado", name: "numeroEmpleado", type: "text" },
      { label: "Tipo Nómina", name: "tipoNomina", type: "text" },
      {
        label: "CURP",
        name: "curp",
        type: "text",
        maxLength: 18,
        onBlur: handleValidateCurp,
      },
      { label: "Apellido Paterno", name: "primerApellido", type: "text" },
      { label: "Apellido Materno", name: "segundoApellido", type: "text" },
      { label: "Nombre(s)", name: "nombre", type: "text" },
      // ✅ Campo SELECT corregido
      {
        label: "Tipo Fecha",
        name: "tipoFecha",
        type: "select",
        options: [
          { value: "POR FECHA", label: "Fecha específica" },
          { value: "POR QUINCENA", label: "Número de Quincena" },
        ],
      },

      { label: "Desde", name: "desde", type: "date" },
      { label: "Hasta", name: "hasta", type: "date" },
      {
        label: "Motivo",
        name: "motivo",
        type: "select",
        options: tiposMovimiento,
      },
    ],
    [tiposMovimiento]
  );

  return (
    <>
      <div className="table-responsive">
        <table
          className="table table-striped table-bordered"
          style={{ fontSize: "0.8rem", minWidth: "700px" }} // puedes ajustar el ancho mínimo si lo deseas
        >
          <thead>
            <tr>
              {fields
                .filter(({ name }) => name !== "tipoFecha")
                .map(({ label }) => (
                  <th key={label}>{label}</th>
                ))}
              <th>Acciones</th>
            </tr>
          </thead>
          <tbody>
            {formData.recursoFupEntities.length > 0 ? (
              formData.recursoFupEntities.map((recurso, index) => {
                return (
                  <tr key={index}>
                    {fields
                      .filter(({ name }) => name !== "tipoFecha")
                      .map(({ name }) => (
                        <td key={name}>{recurso[name]}</td>
                      ))}
                    <td className="d-flex flex-wrap gap-2">
                      <button
                        className="btn btn-warning btn-sm"
                        onClick={() => editarRecurso(index)}
                      >
                        Editar
                      </button>
                      <button
                        className="btn btn-danger btn-sm"
                        onClick={() => eliminarRecurso(index)}
                      >
                        Eliminar
                      </button>
                    </td>
                  </tr>
                );
              })
            ) : (
              <tr>
                <td colSpan={fields.length + 1} style={{ textAlign: "center" }}>
                  Aún no hay datos
                </td>
              </tr>
            )}
          </tbody>
        </table>
      </div>

      {!mostrarFormulario && (
        <button
          className="btn btn-primary"
          onClick={() => setMostrarFormulario(true)}
        >
          Agregar Recurso
        </button>
      )}

      {/* Si el formulario está visible, se muestran los campos para agregar un nuevo recurso */}
      {mostrarFormulario && (
        <>
          <div id="GridMenuContainer" className="py-3">
            {fields
              .filter(({ name }) => name !== "desde" && name !== "hasta") // ❌ Excluir fechas del mapeo general
              .map(({ label, name, type, options, ...rest }) => (
                <FormField
                  key={name}
                  label={label}
                  name={name}
                  type={type}
                  value={nuevoRecurso[name] ?? ""}
                  onChange={(e) =>
                    setNuevoRecurso({
                      ...nuevoRecurso,
                      [name]: e.target.value,
                    })
                  }
                  options={options}
                  {...rest}
                />
              ))}

            {/* ✅ Campos dinámicos: Desde/Hasta o Quincena Desde/Hasta */}
            {nuevoRecurso.tipoFecha === "POR FECHA" && (
              <>
                <FormField
                  label="Desde"
                  name="desde"
                  type="date"
                  value={nuevoRecurso.desde ?? ""}
                  onChange={(e) =>
                    setNuevoRecurso({ ...nuevoRecurso, desde: e.target.value })
                  }
                />
                <FormField
                  label="Hasta"
                  name="hasta"
                  type="text" // ← ahora es un campo de texto
                  value={nuevoRecurso.hasta ?? ""}
                  onChange={(e) => {
                    const value = e.target.value;
                    if (/^\d{0,6}$/.test(value)) {
                      // ← solo números, máximo 6 dígitos
                      setNuevoRecurso({ ...nuevoRecurso, hasta: value });
                    }
                  }}
                />
              </>
            )}

            {nuevoRecurso.tipoFecha === "POR QUINCENA" && (
              <>
                <FormField
                  label="Quincena Desde"
                  name="quincenaDesde"
                  type="text"
                  value={nuevoRecurso.quincenaDesde ?? ""}
                  onChange={(e) => {
                    const value = e.target.value;
                    if (/^\d{0,6}$/.test(value)) {
                      // ← solo números, máx. 6 dígitos
                      setNuevoRecurso({
                        ...nuevoRecurso,
                        quincenaDesde: value,
                      });
                    }
                  }}
                />

                <FormField
                  label="Quincena Hasta"
                  name="quincenaHasta"
                  type="text"
                  value={nuevoRecurso.quincenaHasta ?? ""}
                  onChange={(e) => {
                    const value = e.target.value;
                    if (/^\d{0,6}$/.test(value)) {
                      // ← solo números, máx. 6 dígitos
                      setNuevoRecurso({
                        ...nuevoRecurso,
                        quincenaHasta: value,
                      });
                    }
                  }}
                />
              </>
            )}
          </div>

          <div className="w-100 d-flex justify-content-end pt-3 pb-2">
            <button className="btn btn-success" onClick={agregarRecurso}>
              Agregar
            </button>
            <button
              className="btn btn-secondary ms-2"
              onClick={() => setMostrarFormulario(false)}
            >
              Cancelar
            </button>
          </div>
        </>
      )}
    </>
  );
}

DatosRecurso.propTypes = {
  formData: PropTypes.shape({
    recursoFupEntities: PropTypes.arrayOf(
      PropTypes.shape({
        numeroEmpleado: PropTypes.string,
        tipoNomina: PropTypes.string,
        rfc: PropTypes.string,
        curp: PropTypes.string,
        primerApellido: PropTypes.string,
        segundoApellido: PropTypes.string,
        nombre: PropTypes.string,
        motivo: PropTypes.string,
        desde: PropTypes.string,
        hasta: PropTypes.string,
      })
    ),
  }),
  handleInputChange: PropTypes.func.isRequired,
};

const removeDuplicates = (arr) => [...new Set(arr)];

const removeDuplicatesByKey = (arr, key) => {
  const seen = new Set();
  return arr.filter((item) => {
    const val = item[key];
    if (seen.has(val)) return false;
    seen.add(val);
    return true;
  });
};

function formatearTiposDeMovimiento(data) {
  const movimientosUnicos = new Map();

  data.forEach((item) => {
    const descripcion = item.descripcionTipoMovimiento;
    if (!movimientosUnicos.has(descripcion)) {
      movimientosUnicos.set(descripcion, {
        value: item.claveTipoMovimiento,
        label: `${item.claveTipoMovimiento} - ${descripcion}`,
      });
    }
  });

  return Array.from(movimientosUnicos.values());
}

function formatarMotivosParaFiltro(data) {
  if (!Array.isArray(data)) {
    console.error("El dato de entrada no es un arreglo.");
    return [];
  }

  return data.map((item) => ({
    value: item.claveMotivo,
    label: `${item.claveMotivo} - ${
      item.descripcionMotivo || "Sin descripción"
    }`,
    claveTipoMovimiento: item.claveTipoMovimiento,
  }));
}

export function DynamicFinishButton() {
  const { can } = usePermission();
  const [theme] = loadState("useTheme");
  const [isTramiteReady] = useIsTramiteReady();
  const navigate = useNavigate();
  const [tramiteStatus] = useTramiteStatus();

  const shouldRenderButton = isTramiteReady === 2 || tramiteStatus === "FINALIZADO";

 const handleClick = async () => {
    if (!shouldRenderButton) {
      return;
    }

    const personaData = JSON.parse(localStorage.getItem("personaData"));
    const idTramiteEmpleado = personaData?.tramiteId;
    if (!idTramiteEmpleado) {
      await Swal.fire({
        title: "Error de Trámite",
        text: "No se encontró el ID del trámite para finalizar la operación.",
        icon: "error",
      });
      return;
    }

    try {
      await TramiteService.updateTramiteStatus(
        idTramiteEmpleado, 
        "FIRMA_ELECTRONICA"
      );

      await Swal.fire({
        title: "¡Trámite Finalizado!",
        text: "El estado del trámite se ha actualizado a FIRMA_ELECTRONICA.",
        icon: "success",
        confirmButtonText: "Aceptar",
      });

      navigate("/gestion-plazas/tramites/buscar");

    } catch (error) {
      console.error("Error al finalizar el trámite:", error);
      const errorMessage =
        error.response?.data?.mensaje ||
        "Ocurrió un error al intentar actualizar el estado del trámite. Por favor, intente de nuevo.";

      await Swal.fire({
        title: "Error",
        text: errorMessage,
        icon: "error",
        confirmButtonText: "Aceptar",
      });
    }
  };
  // const handleClick = () => {
  //   console.log("✅ isTramiteReady:", isTramiteReady);
  //   console.log("✅ can('Crear FUP'):", can("Crear FUP"));
  //   return
    
  //   if(isTramiteReady == 2){
  //     navigate("/gestion-plazas/tramites/buscar");
  //   } 
  //   // else if( isTramiteReady == 1 && can("Crear FUP")) {
  //   //   handleSubmit();
  //   // } else {
  //   //   alert("No tienes permisos para guardar el FUP");
  //   // }
  // }

  return (
    <div className="wizard-footer-right">
      {/* {isTramiteReady === 0 && (
        <Spinner animation="border" role="status"/>
      )} */}
      {shouldRenderButton && (
        <button
          className={`wizard-button bg-${theme} fs-9`}
          onClick={handleClick}
        >
          {/* {isTramiteReady == 1 && (
            <>
              <span className="text-white me-2">Guardar Fup</span>
              <FaArrowRightLong style={{ fontSize: "1.5rem" }} />
            </>
          )} */}
          {/* {isTramiteReady == 2 && ( */}
            <span className="text-white">
              {"Finalizar Trámite"}
            </span>
          {/* )} */}
        </button>
      )}
    </div>
  )
}