import { useEffect, useState, useRef } from "react";
import styles from "./FormOrdenPres.module.css";
import Card from "@utilitiesComponents/card/Card";
import CustomForm from "@utilitiesComponents/form/CustomForm";
import { ordenPresentacionService } from "../../../../services/OrdenPresentacionService";
import OrdenDePresentacion14 from "@utilitiesComponents/pdf-templates/OrdenDePresentacion/OrdenDePresentacion14";
import ModuloModal from "@utilitiesComponents/modal/ModuloModal";
import Swal from "sweetalert2";
import OrdenDePresentacion57 from "@utilitiesComponents/pdf-templates/OrdenDePresentacion57";
import { Form } from "react-bootstrap";
import FileCard from "@common/FileCard";
import DocumentService from "@services/document.service";
import { loadHook as loadState } from "@utils/lattice-design";
import { PANTALLAS } from "@utils/constantes-sistema/pantallas";
import { usePermissionScreens } from "@hooks/usePermissionScreens";

import { usePermission } from "@hooks/usePermission";
import fupService from "@services/fupService";
import { use } from "react";

export default function Formulario({
  categoria: propCategoria,
  formWizardRef,
  datosPersonales: propDatosPersonales,
}) {
  const { can } = usePermission();
  usePermissionScreens([PANTALLAS.LLENAR_ORDEN_DE_PRESENTACION]);
  const [isLoading, setIsLoading] = loadState("useLoader");
  const [formData, setFormData] = useState({ hasNombramiento: "true" });
  const [fields, setFields] = useState([]);
  const [datosOrden, setDatosOrden] = useState({});
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [isEditing, setIsEditing] = useState(false);
  const [showForm, setShowForm] = useState(false);
  const [doc, setDoc] = useState(null);
  const [nombreTipo, setNombreTipo] = useState();
  const [currentDate, setCurrentDate] = useState();
  const datosPersonalesRef = useRef(propDatosPersonales);
  const categoriaRef = useRef(propCategoria);
  const personaData = JSON.parse(localStorage.getItem("personaData"));
  const RFC = localStorage.getItem("currentRfc");
  const [centrosTrabajo, setCentrosTrabajo] = useState([]);
  const [nombreCompleto, setNombreCompleto] = useState("");

  const formatDateWithWords = (dateString) => {
    if (!dateString || dateString == undefined) return "No especificado";

    const date = new Date(dateString + "T00:00:00");
    const day = date.getDate();
    const month = date.toLocaleString("es-MX", { month: "long" });
    const year = date.getFullYear();

    return `${day} de ${month} de ${year}`;
  };

  useEffect(() => {
    const now = new Date();
    const utcMinus5 = new Date(now.getTime() - 5 * 60 * 60 * 1000);

    const yyyy = utcMinus5.getFullYear();
    const mm = String(utcMinus5.getMonth() + 1).padStart(2, "0");
    const dd = String(utcMinus5.getDate()).padStart(2, "0");

    const date = `${yyyy}-${mm}-${dd}`;

    setCurrentDate(date);

    // Actualizamos las referencias si las props cambian
    datosPersonalesRef.current = propDatosPersonales?.filiacion;
    categoriaRef.current = propCategoria;

    let datos = datosPersonalesRef.current;
    let strgData = JSON.parse(localStorage.getItem("personaData"));
    datos = strgData.filiacion ? strgData.filiacion : strgData.persona;
    console.log(datos);
    datosPersonalesRef.current = datos;

    let cat = categoriaRef.current;
    if (cat == null || cat === undefined) {
      cat = localStorage.getItem("tipoVacante");
      categoriaRef.current = cat;
    }
    let nombreCompleto = `${datosPersonalesRef.current?.nombre} ${datosPersonalesRef.current?.primerApellido} ${datosPersonalesRef.current?.segundoApellido}`;
    actualizarCampos(formData.hasNombramiento ? "docente" : "administrativo");

    setNombreCompleto(nombreCompleto);
    fetchOrden();
  }, []);

  useEffect(() => {
    let datos = datosPersonalesRef.current;
    if (!datos) {
      const strgData = JSON.parse(localStorage.getItem("personaData"));
      datos = strgData.filiacion ? strgData.filiacion : strgData.persona;
    }

    const nombreCompleto = `${datos?.nombre} ${datos?.primerApellido} ${datos?.segundoApellido}`;
    const tipo = formData.hasNombramiento ? "docente" : "administrativo";

    actualizarCampos(tipo, nombreCompleto);
  }, [formData.hasNombramiento]);

  // Hook useEffect que se ejecuta una sola vez cuando el componente se
  // monta (por el arreglo de dependencias vacío [])
  useEffect(() => {
    // Función asíncrona para obtener los centros de trabajo desde el backend
    const fetchCentrosTrabajo = async () => {
      try {
        // Llama al servicio fupService para obtener la lista de centros de trabajo
        const data = await fupService.getCentrosDeTrabajo();

        // Muestra en consola los datos obtenidos exitosamente
        console.log("✅ Centros de trabajo:", data);

        // Guarda los datos obtenidos en el estado centrosTrabajo
        setCentrosTrabajo(data);
      } catch (error) {
        // Si ocurre un error en la petición, lo muestra en consola
        console.error("❌ Error al obtener centros de trabajo:", error);
      }
    };

    // Llama a la función que obtiene los centros de trabajo
    fetchCentrosTrabajo();
  }, []); // [] asegura que se ejecuta una sola vez al montar el componente

  // Genera una nueva lista filtrada de centros de trabajo que coincidan
  // con el valor que el usuario está escribiendo en el campo 'claveCT'
  const opcionesFiltradas = centrosTrabajo.filter(
    (ct) =>
      // Convierte la clave del centro de trabajo a minúsculas y revisa si empieza con el texto ingresado por el usuario
      ct.claveCct
        .toLowerCase()
        .startsWith((formData.claveCT || "").toLowerCase()) // Si no hay texto aún, usa cadena vacía para evitar errores
  );

  useEffect(() => {
    if (centrosTrabajo.length > 0) {
      const datos = datosPersonalesRef.current;
      const nombreCompleto = `${datos?.nombre} ${datos?.primerApellido} ${datos?.segundoApellido}`;
      const tipo = formData.hasNombramiento ? "docente" : "administrativo";
      actualizarCampos(tipo, nombreCompleto);
    }
  }, [centrosTrabajo]);

  const fetchOrden = async () => {
    setIsLoading(true);
    const dataOrden = await ordenPresentacionService.getOrden(
      RFC,
      personaData.tramiteId
    );
    const docs = await DocumentService.getDocumentsByIdTramite(
      personaData.idEmpleado,
      personaData.tramiteId
    );
    const doc = docs.find(
      (d) => d.tipoDocumentoId === 17 || d.tipoDocumentoId === 18
    );

    if (doc) {
      if (doc.tipoDocumentoId === 17) {
        setNombreTipo("Orden de Presentación Con Nombramiento");
      } else if (doc.tipoDocumentoId === 18) {
        setNombreTipo("Orden de Presentación Sin Nombramiento");
      }
      fetchDoc(doc);
    } else {
      if (dataOrden && Object.keys(dataOrden).length > 0) {
        handleDeleteOrden();
      }
      setDoc(null);
    }

    setIsLoading(false);
  };

  const fetchDoc = async (doc) => {
    const file = await DocumentService.getDocumentById(doc.id);
    setDoc({ ...doc, file });
  };

  const inicializarFormData = (campos) => {
    setFormData((prevFormData) => {
      const nuevoFormData = { ...prevFormData };
      campos.forEach((campo) => {
        if (!(campo.name in nuevoFormData)) {
          nuevoFormData[campo.name] = campo.defaultValue || "";
        }
        if (campo.name === "fechaRegistro")
          nuevoFormData[campo.name] = campo.defaultValue;
      });

      return nuevoFormData;
    });
  };

  // Función que se ejecuta cada vez que hay un cambio en algún campo del formulario
  const handleChange = (objData) => {
    // Actualiza el estado formData con los nuevos valores
    setFormData((prev) => {
      // Crea una copia del estado anterior y lo combina con los datos nuevos
      const updatedForm = {
        ...prev,
        ...objData,
      };

      // Si el objeto de datos contiene una claveCT (es decir, si el campo "Nuevo Centro de Trabajo" fue modificado)
      if (objData.claveCT) {
        // Busca dentro de la lista de centros de trabajo el que tenga la clave que coincide exactamente
        const ct = centrosTrabajo.find((ct) => ct.claveCct === objData.claveCT);

        // Si encuentra un centro de trabajo válido, actualiza también el campo "nombreNuevoCT" con su nombre
        if (ct) {
          updatedForm.nombreNuevoCT = ct.nombre;
          updatedForm.region = ct.serreg;
          updatedForm.zona = ct.zonaEscolar;
          updatedForm.localidad = ct.localidad;
          updatedForm.municipio = ct.municipio;
        }
      }

      // Devuelve el nuevo estado del formulario
      return updatedForm;
    });
  };

  const handleOpenModal = () => {
    let strgData = JSON.parse(localStorage.getItem("personaData"));
    let datos = strgData.filiacion ? strgData.filiacion : strgData;

    if (datos.filiacion === undefined) {
      datos = {
        filiacion: { ...datos },
      };
    }

    const DATOS_ORDEN = {
      fechaRegistro: formatDateWithWords(formData.fechaRegistro),
      presente: `C. ${nombreCompleto}`,
      derivadoDel: formData.derivadoDel,
      forma: formData.forma,
      categoria: formData.categoria,
      autoridadSuperior: formData.autoridadSuperior,
      proceso: formData.proceso,
      clavePresupuestal: formData.clavePresupuestal,
      centroTrabajoProcedencia: formData.centroTrabajoProcedencia,
      nombreNuevoCT: formData.nombreNuevoCT,
      efectos: `Desde el ${formatDateWithWords(formData.efectoDesde)} ${
        formData.efectoHasta
          ? `hasta el ${formatDateWithWords(formData.efectoHasta)}`
          : ""
      }`,
      region: formData.region,
      zona: formData.zona,
      claveCT: formData.claveCT,
      localidad: formData.localidad,
      municipio: formData.municipio,
      recurso: formData.recurso,
      motivo1: formData.motivoRecurso,
      sustituye: formData.sustituyeA,
      motivo2: formData.motivoSustitucion,
      hasNombramiento: false,
      observaciones: formData.observaciones,
      nivel: formData.nivel,
      rfc: datos?.rfc,
    };

    const DATOS_NOMBRAMIENTO = {
      hasNombramiento: true,
      nivel: formData.nivel,
      fundamento: formData.fundamento,
      nombramiento: formData.nombramiento,
      cicloEscolar: formData.cicloEscolar,
      motivo: formData.motivo,
      nombreFavor: `${nombreCompleto}`,
      convocatoria: formData.convocatoria,
      origenVacante: formData.origenVacante,
      titularVacante: formData.titularVacante,
      rfc: datos?.rfc,
      textoEncabezado:
        formData.modelo == "EMSYS"
          ? "signado por la Dirección de Educación Media y Superior. Asi mismo y de conformidad en el articulo 61 fracciones I, III, IV y XI del mismo ordenamiento y articulo 26-A de la Ley de Coordinación Fiscal, se extiende la presente:"
          : "signado por la Dirección de Educación Básica Estatal. Así mismo y de conformidad con el artículo 61 fracciones I, III, IV, XI del mismo ordenamiento y artículo 26-A fracción V de la Ley de Coordinación Fiscal, se extiende la presente:",
    };
    console.log(DATOS_ORDEN);
    setDatosOrden(formData.hasNombramiento ? DATOS_NOMBRAMIENTO : DATOS_ORDEN);
    setIsModalOpen(true);
  };

  const handleConfirmSubmit = async () => {
    setIsLoading(true);
    try {
      console.log("✅ Iniciando guardado de orden de presentación...");

      let datos = datosPersonalesRef.current;
      let strgData = JSON.parse(localStorage.getItem("personaData"));
      datos = strgData.filiacion ? strgData.filiacion : strgData.persona;

      const { ...formDataSinCategoria } = datosOrden;
      const formDataConFechasFormateadas = {};

      for (const key in formDataSinCategoria) {
        if (formDataSinCategoria.hasOwnProperty(key)) {
          const field = fields.find((f) => f.name === key);
          if (
            field &&
            field.type === "date" &&
            formDataSinCategoria[key] &&
            field.name !== "fechaRegistro"
          ) {
            formDataConFechasFormateadas[key] = formatDateWithWords(
              formDataSinCategoria[key]
            );
          } else {
            formDataConFechasFormateadas[key] = formDataSinCategoria[key];
          }
        }
      }

      const formDataConRfc = {
        ...formDataConFechasFormateadas,
        rfc: datos?.rfc,
        categoria: formData.hasNombramiento ? "docente" : "administrativo",
        idTramiteEmpleado: strgData.tramiteId,
      };

      if (isEditing) {
        console.log(formDataConRfc);
        await ordenPresentacionService.editOrden(formDataConRfc);
        await fetchOrden();
      } else {
        await ordenPresentacionService.createOrden(formDataConRfc);
        await fetchOrden();
      }

      setIsModalOpen(false);
      setShowForm(false);
      setIsLoading(false);
      Swal.fire({
        title: "Orden de Presentación creada",
        icon: "success",
        showConfirmButton: false,
        timer: 2000,
      });
    } catch (err) {
      console.error(
        "❌ Error al crear o actualizar la orden de presentación:",
        err
      );
      setIsLoading(false);
      Swal.fire({
        title: "Error",
        text: "No se pudo guardar la orden. Verifica los datos o intenta más tarde.",
        icon: "error",
      });
    }
  };

  const actualizarCampos = (categoria, nombre) => {
    let nuevosCampos = [];

    if (categoria === "docente") {
      nuevosCampos = [
        {
          name: "modelo",
          label: "Modelo",
          type: "select",
          options: [
            { value: "Basico", label: "Básico" },
            { value: "EMSYS", label: "EMSYS" },
          ],
          required: true,
        },
        {
          name: "fundamento",
          label: "Fundamento/Derivado de",
          type: "text",
          required: true,
        },
        {
          name: "nombramiento",
          label: "Nombramiento",
          type: "text",
          required: true,
        },
        {
          name: "nivel",
          label: "Nivel Educativo",
          type: "text",
          required: true,
        },
        {
          name: "cicloEscolar",
          label: "Ciclo Escolar",
          type: "text",
          required: true,
        },
        {
          name: "motivo",
          label: "Motivo del Nombramiento",
          type: "text",
          required: true,
        },
        {
          name: "convocatoria",
          label: "Convocatoria",
          type: "text",
          required: false,
        },
        {
          name: "origenVacante",
          label: "Origen de la Vacante",
          type: "text",
          required: false,
        },
      ];
    } else {
      nuevosCampos = [
        [
          {
            name: "fechaRegistro",
            label: "Fecha de Emisión",
            type: "date",
            required: true,
            defaultValue: currentDate,
            disabled: true,
          },
          {
            name: "derivadoDel",
            label: "Fundamento/Derivado del:",
            type: "text",
            required: true,
          },
          {
            name: "forma",
            label: "Temporalidad",
            type: "text",
            required: true,
          },
          {
            name: "categoria",
            label: "Categoría",
            type: "text",
            required: true,
          },
          {
            name: "autoridadSuperior",
            label: "Autoriad Superior Inmediata",
            type: "text",
            required: true,
          },
          { name: "proceso", label: "Proceso", type: "text", required: true },
          {
            name: "clavePresupuestal",
            label: "Clave Presupuestal",
            type: "text",
            required: true,
          },
          {
            name: "centroTrabajoProcedencia",
            label: "C.T. de Procedencia",
            type: "text",
            autoComplete: "off",
            maxLength: 10,
            suggestions: centrosTrabajo.map((ct) => ct.claveCct),
          },
          {
            name: "claveCT",
            label: "Nuevo Centro de Trabajo",
            type: "text",
            required: true,
            autoComplete: "off",
            maxLength: 10,
            // Lista de sugerencias que puede usar el componente CustomForm para autocompletar
            suggestions: centrosTrabajo.map((ct) => ct.claveCct),
          },
          {
            name: "efectoDesde",
            label: "Efectos a partir del",
            type: "date",
            required: true,
          },
          {
            name: "efectoHasta",
            label: "Efectos hasta el",
            type: "date",
          },

          { name: "region", label: "Región", type: "text", required: true },
          { name: "zona", label: "Zona", type: "text", required: true },
          {
            name: "nombreNuevoCT",
            label: "Nombre del C.T.",
            type: "text",
            required: true,
          },
          {
            name: "localidad",
            label: "Localidad",
            type: "text",
            required: true,
          },
          {
            name: "municipio",
            label: "Municipio",
            type: "text",
            required: true,
          },
          { name: "recurso", label: "Recurso", type: "text", required: true },
          {
            name: "motivoRecurso",
            label: "Motivo del Recurso",
            type: "text",
            required: true,
          },
          {
            name: "sustituyeA",
            label: "Sustituye a",
            type: "text",
            required: false,
          },
          {
            name: "motivoSustitucion",
            label: "Motivo de la Sustitución",
            type: "text",
            required: false,
          },
          {
            name: "observaciones",
            label: "Observaciones",
            type: "textarea",
            required: false,
          },
        ],
      ];
    }

    setFields(nuevosCampos.flat());
    inicializarFormData(nuevosCampos.flat());
  };

  const handleDeleteOrden = async () => {
    setIsLoading(true);
    await ordenPresentacionService.deleteOrden(RFC, personaData.tramiteId);
    await fetchOrden();
    setFormData({});
    setIsLoading(false);
  };

  return (
    <Card title="Orden de presentación">
      {doc && can("Ver Documento Orden de Presentacion") ? (
        <div className="d-flex flex-column align-items-center">
          <h6>Documento Cargado</h6>
          <FileCard
            file={doc}
            documentType={nombreTipo}
            replaceLabel="Editar"
            // onReplace={() => handleEditData()}
            onDelete={async () => handleDeleteOrden()}
            onValidate={async () => fetchOrden()}
            // onReject={() => handleReject()}
            withoutReplaceButton={true}
            withoutRejectButton={true}
          />
        </div>
      ) : (
        can("Registrar Orden de Presentacion") && (
          <div className={showForm ? "" : styles.hidden}>
            <div className={`${styles.selectContainer} mb-4`}>
              <label>¿El trabajador cuenta con nombramiento?</label>
              <Form.Select
                value={formData.hasNombramiento}
                onChange={(e) =>
                  handleChange({ hasNombramiento: e.target.value === "true" })
                }
              >
                <option value="false">No</option>
                <option value="true">Sí</option>
              </Form.Select>
            </div>

            <CustomForm
              fields={fields}
              formData={formData}
              onSubmit={handleOpenModal}
              onChange={handleChange}
              buttonText={"Visualizar datos"}
            />
          </div>
        )
      )}

      <ModuloModal
        isOpen={isModalOpen}
        onClose={() => setIsModalOpen(false)}
        confirmText="Generar PDF"
        onConfirm={handleConfirmSubmit}
      >
        {datosOrden ? (
          formData.hasNombramiento ? (
            <OrdenDePresentacion57 {...datosOrden} />
          ) : (
            <OrdenDePresentacion14 {...datosOrden} />
          )
        ) : null}
      </ModuloModal>
    </Card>
  );
}
