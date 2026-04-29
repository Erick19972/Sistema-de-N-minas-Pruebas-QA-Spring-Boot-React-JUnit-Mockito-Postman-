import React, { useEffect, useRef, useState, useContext } from "react";
import CustomForm from "../../../utilities/form/CustomForm";
import Card from "../../../utilities/card/Card";
import { Tabs, Modal } from "antd";
import usePostRequest from "../../../../hooks/usePostRequest";
import Swal from "sweetalert2";
import useGetRequest from "../../../../hooks/useGetRequest";
import { usePermission } from "../../../../hooks/usePermission";
import HojaDeFiliacion from "../../../utilities/pdf-templates/HojaDeFiliacion";
import ReactToPrint from "react-to-print";
import ShadowComponent from "../../../utilities/pdf-templates/ShadowComponent";
import "./filiacion.css";
import { VacanteContext } from "../../../Modules/Administracion/Tramites/NuevaVacante";
import descargarPdf from "@utils/descargar.pdf";
import { filiacionService } from "@services/FiliacionService";
import { loadHook as loadState } from "@utils/lattice-design";
import {
  bocaCatalogo,
  cejasCatalogo,
  extranjeroCatalogo,
  frenteCatalogo,
  narizCatalogo,
  ojosCatalogo,
  peloCatalogo,
  pigmentacionCatalogo,
  tipoCentrosCatalogo,
  tipoPersonaCatalogo,
} from "./catalogos";
import DocumentService from "@services/document.service";
import { PANTALLAS } from "@utils/constantes-sistema/pantallas";
import { usePermissionScreens } from "@hooks/usePermissionScreens";
import HelpHint from "@common/Helphint";
import { axiosInstance } from "@utils/axios.config";

export const Filiacion = ({ onNext, formWizardRef, stateRFC, finalizado }) => {
  const { can } = usePermission();
  const vacanteContext = useContext(VacanteContext);
  const [existeFiliacion, setExisteFiliacion] = useState(false); //
  const [isEditing, setIsEditing] = useState(false);
  const [isDocValidated, setIsDocValidated] = useState(false);
  const [activeTab, setActiveTab] = useState("1");
  const [enabledTabs, setEnabledTabs] = useState(["1"]);
  const [formData, setFormData] = useState({});
  const [rfc, setRFC] = useState(stateRFC ? stateRFC : "");
  const [persona, setPersona] = useState("");
  const [rfcError, setRFCError] = useState("");
  const [errorMessage, setErrorMessage] = useState("");
  const [mostrarFormulario, setMostrarFormulario] = useState(false); //
  const [mostrarHojaDeFiliacion, setMostrarHojaDeFiliacion] = useState(false);
  const componentRef = useRef();
  const [showConfirmRegresar, setShowConfirmRegresar] = useState(false);
  const [catalogoEstadosNacimiento, setCatalogoEstadosNacimiento] = useState(
    []
  );
  const [opcionesMunicipiosNacimiento, setOpcionesMunicipiosNacimiento] =
    useState([]);
  const [opcionesColonias, setOpcionesColonias] = useState([]);
  const [catalogoGeneros, setCatalogoGeneros] = useState([]);
  const [catalogoEstadosCiviles, setCatalogoEstadosCiviles] = useState([]);
  const [catalogoNivelesEstudio, setCatalogoNivelesEstudio] = useState([]);
  const [formComplete, setFormComplete] = useState(false); //

  const [trabajador, setTrabajador] = loadState("useTrabajador");
  const [isLoading, setIsLoading] = loadState("useLoader");
  const [isNextEnabled, setIsNextEnabled] = loadState("useNextTabWizard");
  const [usuarioSIAPSEZ] = loadState("useUsuario");
  usePermissionScreens(PANTALLAS.LLENAR_FILIACION);
  const [catalogoEstadosDomicilio, setCatalogoEstadosDomicilio] = useState([]);

  // Usar directamente los catálogos en lugar de estados
  const tipoCentros = tipoCentrosCatalogo;
  //const estadosCivil = estadosCivilCatalogo;
  //const nivelDeEstudios = nivelesEstudioCatalogo;
  //const generos = generosCatalogo;

  const handleRegresar = () => {
    setShowConfirmRegresar(true);
  };
  const confirmRegresar = () => {
    // Limpia todo el proceso
    setRFC("");
    setRFCError("");
    setExisteFiliacion(false);
    setPersona("");
    setMostrarFormulario(false);
    setActiveTab("1");
    setEnabledTabs(["1"]);
    setFormData({});
    setMostrarHojaDeFiliacion(false);
    setShowConfirmRegresar(false);
  };

  const {
    getData: obtenerPersona,
    loading,
    error,
    response: responsePersonaObtenida,
  } = useGetRequest();

  const {
    postData: agregarFiliacion,
    response: responseFiliacionAgregada,
    loading: loadingFiliacionAgregada,
    error: errorFiliacionAgregada,
  } = usePostRequest();

  // Validación del RFC
  const rfcRegex =
    /^([A-ZÑ&]{3,4})(\d{2})(0[1-9]|1[0-2])(0[1-9]|[12]\d|3[01])([A-Z\d]{2})([A\d])$/;
  const validarRFC = (rfcValue) => {
    if (!rfcRegex.test(rfcValue)) {
      return "El RFC no tiene un formato válido.";
    }
    return "";
  };

  const fetchDataAddress = async (cp) => {
    let col = formData.colonia || "";
    let loc = formData.poblacion || "";
    try {
      // Llamar al servicio para obtener las colonias por código postal
      const colonias = await filiacionService.getColoniasPorCP(cp);
      if (colonias.length > 0) {
        const opciones = colonias.map((colonia) => ({
          label: colonia.nombre,
          value: colonia.nombre,
        }));

        setOpcionesColonias(opciones);

        // Buscar el nombre del estado usando idEstado
        const estadoEncontrado = catalogoEstadosDomicilio.find(
          (estado) => estado.value === colonias[0].idEstado
        );

        setFormData((prevData) => ({
          ...prevData,
          entidadFederativa: estadoEncontrado ? estadoEncontrado.value : "", // solo el ID si el componente usa select
          municipio: colonias[0].nombreMunicipio || "",
          poblacion: colonias[0].localidad || "",
          colonia: colonias.length === 1 ? colonias[0].nombre : "",
        }));
      }

      // Aqui el setLoading = FALSE para ocultar el spinner
    } catch (error) {
      //Aqui tambien el setLoading = FALSE para ocultar el spinner
      console.error("Error consultando colonias:", error);
    }
    setFormData((prevData) => ({ ...prevData, colonia: col, poblacion: loc }));
  };

  const handleCodigoPostalBlur = async (e) => {
    //Agregar un setLoading = TRUE para mostrar un spinner mientras se carga la información
    const cp = e.target.value;
    if (!cp || cp.length < 5) return;
    // Validar que el CP tenga 5 dígitos
    fetchDataAddress(cp);
  };

  const handleSubmitRFC = async (e) => {
    if (e) {
      e.preventDefault();
    }
    setIsLoading(true);
    setPersona(null);

    const mensajeError = validarRFC(rfc);
    setRFCError(mensajeError);
    if (mensajeError) {
      setIsLoading(false);
      return;
    }

    const persona = await filiacionService.getPersonaByRfc(rfc);
    if (persona != null) {
      const personaData = {
        ...persona,
        tipoPersona: "fisica", // Siempre será física
        contacto: {
          ...(persona.contacto || {}),
          movil: persona.contacto?.movil || persona.telefono || "",
          email: persona.contacto?.email || persona.correoElectronico || "",
        },
      };
      if (personaData.tramiteId != null) {
        const doc = await DocumentService.getDocumentsByTipoDocumento(
          personaData.idEmpleado,
          personaData.tramiteId,
          16
        );
        setIsDocValidated(doc[0].validado == true);
        setIsNextEnabled(true);
        setErrorMessage("");
        // Guardar datos en localStorage
        localStorage.setItem("personaData", JSON.stringify(personaData));
        // Guardar el RFC en localStorage para que los componentes de documentos puedan acceder a él
        localStorage.setItem("currentRfc", rfc);
      } else {
        console.log(personaData);
        setIsDocValidated(true);
        setIsNextEnabled(false);
        setErrorMessage(
          "Por favor, continua con un tramite en la seccion de Trámites"
        );
        localStorage.removeItem("personaData");
        localStorage.removeItem("currentRfc");
      }
      setPersona(personaData); //
      setTrabajador(personaData);
      setMostrarFormulario(false);
      setIsLoading(false);
      if(finalizado == false){
        Swal.fire({
          icon: "success",
          title: "RFC encontrado",
          text: "Avanzando al siguiente paso...",
          timer: 500,
          showConfirmButton: false,
        });
      }
    } else {
      setIsEditing(false);
      setIsLoading(false);
      setFormData({ rfc: rfc });
      setMostrarFormulario(true);
      setTrabajador({});
      setIsNextEnabled(false);
      Swal.fire({
        title: "RFC no registrado",
        text: "Revisa que el RFC sea correcto o comienza con el registro",
        icon: "error",
        timer: 2000,
        showConfirmButton: false,
      });
    }
  };

  const handleChangeRFC = (e) => {
    setRFC(e.target.value.toUpperCase());
  };

  const handleFormChange = (data) => {
    setFormData((prevData) => {
      const newData = { ...prevData };
      Object.keys(data).forEach((key) => {
        newData[key] = data[key];
      });
      return newData;
    });
  };

  const handleNextTab = (data) => {
    setFormData((prevData) => {
      const newData = { ...prevData };

      Object.keys(data).forEach((key) => {
        newData[key] = data[key];
      });

      return newData;
    });

    const nextTab = (parseInt(activeTab) + 1).toString();
    setActiveTab(nextTab);
    setEnabledTabs((prevTabs) => [...prevTabs, nextTab]);
  };

  const handleSave = async (data) => {
    try {
      const formDataRaw = { ...formData, ...data, rfc };

      const formDataClean = Object.entries(formDataRaw).reduce(
        (acc, [key, value]) => {
          if (
            key !== "undefined" &&
            value !== undefined &&
            value !== null &&
            value !== ""
          ) {
            if (typeof value === "string") {
              acc[key] = value.trim();
            } else {
              acc[key] = value;
            }
          }
          return acc;
        },
        {}
      );

      const validateFieldLimits = (data) => {
        const limits = {
          rfc: 13,
          curp: 18,
          primerNombre: 100,
          segundoNombre: 100,
          primerApellido: 50,
          segundoApellido: 50,
          numeroExterior: 10,
          numeroInterior: 10,
          colonia: 100,
          poblacion: 100,
          municipio: 100,
          codigoPostal: 5,
          calle: 100,
          estadoCivil: 20,
          nombreConyuge: 100,
          nombrePadre: 100,
          nombreMadre: 100,
          senasVisibles: 250,
          referAmi1: 100,
          referAmi2: 100,
          referPari1: 100,
          referPari2: 100,
          domAmi1: 200,
          domAmi2: 200,
          domiParo1: 200,
          domiParo2: 200,
          telefono: 15,
          correo: 100,
        };

        const errors = {};
        Object.entries(data).forEach(([key, value]) => {
          if (
            typeof value === "string" &&
            limits[key] &&
            value.length > limits[key]
          ) {
            errors[
              key
            ] = `El campo ${key} excede el límite de ${limits[key]} caracteres (actual: ${value.length})`;
          }
        });

        return errors;
      };

      const validationErrors = validateFieldLimits(formDataClean);
      if (Object.keys(validationErrors).length > 0) {
        const errorMessages = Object.values(validationErrors).join("\n");
        throw new Error(`Hay errores de validación:\n${errorMessages}`);
      }

      // Crear un objeto similar al ejemplo funcional de Postman
      const apiData = {
        //Campos Afiliado
        nombre: formDataClean.nombre || "",
        primerApellido: formDataClean.primerApellido || "",
        segundoApellido: formDataClean.segundoApellido || "",
        rfc: rfc || formDataClean.rfc,
        curp: formDataClean.curp || "",
        nss: formDataClean.nss || "",
        email: formDataClean.email || "",
        telefono: formDataClean.telefono || "",
        metodoPago: "Depósito bancario",
        cuentaClabe: formDataClean.cuentaClabe
          ? String(formDataClean.cuentaClabe)
          : "",
        codigoPostal: formDataClean.codigoPostal
          ? String(formDataClean.codigoPostal)
          : "",
        entidadFederativa: formDataClean.entidadFederativa || "",
        estado: formDataClean.entidadFederativa || "", //Mismo que Entidad Federativa
        municipio: formDataClean.municipio || "",
        colonia: formDataClean.colonia || "",
        poblacion: formDataClean.poblacion || "",
        ciudad: formDataClean.poblacion || "", //Mismo que poblacion
        calle: formDataClean.calle || "",
        numeroExterior: formDataClean.numeroExterior
          ? String(formDataClean.numeroExterior)
          : "",
        numeroInterior: formDataClean.numeroInterior
          ? String(formDataClean.numeroInterior)
          : "",
        cedula: formDataClean.cedula || "",
        anioEgreso: formDataClean.anioEgreso || "",
        nivelMaximoDeEstudiosId: formDataClean.nivelMaximoDeEstudiosId || "",
        escuelaEgreso: formDataClean.escuelaEgreso || "",
        nombrePadre: formDataClean.nombrePadre || "",
        padreFinado: false,
        nombreMadre: formDataClean.nombreMadre || "",
        madreFinado: false,
        estadoCivil: formDataClean.estadoCivil || "",
        estadoCivilId: formDataClean.estadoCivil || "",
        nombreConyuge: formDataClean.nombreConyuge || "",
        estadoNacimiento: formDataClean.estadoNacimiento
          ? Number(formDataClean.estadoNacimiento)
          : "",
        lugarNacimiento: formDataClean.poblacionNacimiento || "",
        lugar: formDataClean.poblacionNacimiento || "",
        poblacionNacimiento: formDataClean.poblacionNacimiento || "",
        municipioNacimiento: formDataClean.municipioNacimiento
          ? Number(formDataClean.municipioNacimiento)
          : "",
        fechaNacimiento: formDataClean.fechaNacimiento || null,
        actaNumero: formDataClean.actaNumero
          ? Number(formDataClean.actaNumero)
          : null,
        anoRegistro: formDataClean.anoRegistro
          ? Number(formDataClean.anoRegistro)
          : null,
        foja: formDataClean.foja ? Number(formDataClean.foja) : null,
        libro: formDataClean.libro ? Number(formDataClean.libro) : null,
        numeroCartilla: formDataClean.numeroCartilla || "",
        estatusCartilla: formDataClean.estatusCartilla
          ? formDataClean.estatusCartilla
          : "",
        generoId: formDataClean.generoId || "",
        estatura: formDataClean.estatura
          ? Number(formDataClean.estatura)
          : null,
        pigmentacion: formDataClean.pigmentacion || "",
        pelo: formDataClean.pelo || "",
        cejas: formDataClean.cejas || "",
        frente: formDataClean.frente || "",
        ojos: formDataClean.ojos ? formDataClean.ojos : "",
        boca: formDataClean.boca || "",
        nariz: formDataClean.nariz || "",
        senasVisibles: formDataClean.senasVisibles || "",
        calidadMigratoria: formDataClean.calidadMigratoria || "",
        //falta extranjero

        numeroDocumentoMigratorio:
          formDataClean.numeroDocumentoMigratorio || "",
        numeroExpediente: formDataClean.numeroExpediente || "",

        //Campos Referencias
        nombreConocido1: formDataClean.nombreConocido1 || "",
        domicilioConocido1: formDataClean.domicilioConocido1 || "",
        lugarConocido1: formDataClean.lugarConocido1 || "",
        telefonoConocido1: formDataClean.telefonoConocido1 || "",
        nombreConocido2: formDataClean.nombreConocido2 || "",
        domicilioConocido2: formDataClean.domicilioConocido2 || "",
        lugarConocido2: formDataClean.lugarConocido2 || "",
        telefonoConocido2: formDataClean.telefonoConocido2 || "",

        //Campos Parientes
        nombreFamiliar1: formDataClean.nombreFamiliar1 || "",
        domicilioFamiliar1: formDataClean.domicilioFamiliar1 || "",
        lugarFamiliar1: formDataClean.lugarFamiliar1 || "",
        telefonoFamiliar1: formDataClean.telefonoFamiliar1 || "",
        nombreFamiliar2: formDataClean.nombreFamiliar2 || "",
        domicilioFamiliar2: formDataClean.domicilioFamiliar2 || "",
        lugarFamiliar2: formDataClean.lugarFamiliar2 || "",
        telefonoFamiliar2: formDataClean.telefonoFamiliar2 || "",

        fechaRegistro: new Date().toISOString().split("T")[0],
        usuarioResponsableFiliacion: usuarioSIAPSEZ.nombre,
      };
      setIsLoading(true);
      try {
        if (!isEditing) {
          await axiosInstance.post(
            "/recursos_humanos/filiacion/guardarPorRFC",
            apiData
          );
        } else {
          await axiosInstance.put("/recursos_humanos/filiacion", apiData);
        }
      } catch (error) {
        setIsLoading(false);
        console.error(
          "Error en la petición:",
          error.response?.status,
          error.response?.data
        );
        throw new Error(
          `Error HTTP ${error.response?.status}: ${
            error.response?.data?.message || error.message
          }`
        );
      }

      const personaUrl = `/recursos_humanos/filiacion/obtenerPorRFC/${rfc}`;

      try {
        setIsLoading(true);
        await axiosInstance
          .get(personaUrl, {
            headers: {
              Accept: "application/json",
              "Content-Type": "application/json",
            },
          })
          .then((personaResponse) => {
            // Si encontramos la persona, guardar sus datos y avanzar a Orden de Presentación
            if (personaResponse.data) {
              const personaData = {
                ...personaResponse.data,
                tipoPersona: "fisica", // Siempre será física
                contacto: {
                  ...(personaResponse.data.contacto || {}),
                  movil:
                    personaResponse.data.contacto?.movil ||
                    personaResponse.data.telefono ||
                    "",
                  email:
                    personaResponse.data.contacto?.email ||
                    personaResponse.data.correoElectronico ||
                    "",
                },
              };

              setPersona(personaData);
              setTrabajador(personaData);
              setIsEditing(false);
              setMostrarFormulario(false);
              setIsLoading(false);
              setIsNextEnabled(true);

              // Guardar datos en localStorage
              localStorage.setItem("personaData", JSON.stringify(personaData));
              Swal.close();

              localStorage.setItem("currentRfc", rfc);
              mostrarPDFAction(personaData);
            }
          });
      } catch (e) {
        setIsLoading(false);
        console.error(e);
      }
    } catch (error) {
      console.error("Error al guardar la filiación:", error);

      // Mostrar error detallado
      let errorMessage = "Hubo un error al guardar la filiación.";

      if (error.message) {
        errorMessage = error.message;
      }

      // Cerrar modal de carga si está abierto
      Swal.close();

      // Mostrar mensaje de error
      Swal.fire({
        icon: "error",
        title: "Error",
        text: errorMessage,
      });
    }
  };

  const mostrarPDFAction = async (p) => {
    setIsLoading(true);
    const pdfTipoFiliacionURL = `/recursos_humanos/documentos/empleado/${p.idEmpleado}/tramite/${p.tramiteId}/tipo_documento/16`;

    const tipoFiliacionResponse = await axiosInstance.get(pdfTipoFiliacionURL, {
      headers: {
        Accept: "application/json",
        "Content-Type": "application/json",
      },
    });

    const pdfFiliacionURL = `/recursos_humanos/documentos/${tipoFiliacionResponse.data[0].id}`;

    await axiosInstance
      .get(pdfFiliacionURL, {
        responseType: "blob",
      })
      .then((response) => {
        setIsLoading(false);
        const blob = new Blob([response.data], { type: "application/pdf" });
        const pdfUrl = URL.createObjectURL(blob);

        Swal.fire({
          title: isEditing
            ? "Filiación guardada exitosamente"
            : "Se ha generado la hoja de filiación correctamente.",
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
          if (result.isConfirmed) {
            const a = document.createElement("a");
            a.href = pdfUrl;
            a.download = `filiacion_${p?.filiacion.rfc}.pdf`;
            document.body.appendChild(a);
            a.click();
            document.body.removeChild(a);
          }
          URL.revokeObjectURL(pdfUrl);
        });
      })
      .catch((error) => {
        setIsLoading(false);
        console.error("Error al obtener el PDF:", error);
      });
  };

  const camposAfiliado = [
    { type: "divider", label: "Identidad" },
    {
      name: "nombre",
      label: "Nombre (s)",
      type: "text",
      placeholder: "Ingresa el nombre",
      required: true,
      upperCase: true,
      maxLength: 100,
    },
    // {
    //   name: "segundoNombre",
    //   label: "Segundo nombre",
    //   type: "text",
    //   placeholder: "Ingresa el nombre",
    //   maxLength: 50,
    // },
    {
      name: "primerApellido",
      label: "Primer apellido",
      type: "text",
      placeholder: "Ingresa el primer apellido",
      upperCase: true,
      required: true,
      maxLength: 50,
    },
    {
      name: "segundoApellido",
      label: "Segundo apellido",
      type: "text",
      placeholder: "Ingresa el segundo apellido",
      upperCase: true,
      maxLength: 50,
    },
    {
      name: "rfc",
      label: "RFC",
      type: "rfc",
      placeholder: "Ingresa el RFC",
      required: true,
      maxLength: 13,
      value: rfc,
      upperCase: true,
      disabled: true,
    },
    {
      name: "curp",
      label: "CURP",
      type: "curp",
      placeholder: "Ingresa el CURP",
      required: true,
      upperCase: true,
      maxLength: 18,
    },
    {
      name: "nss",
      label: "Número de seguridad social",
      type: "nss",
      placeholder: "Ingresa el número de seguridad social",
      required: true,
    },
    {
      name: "email",
      label: "Correo electrónico",
      type: "email",
      placeholder: "Ingresa el correo electrónico",
      required: true,
    },
    {
      name: "telefono",
      label: "Teléfono",
      type: "tel",
      placeholder: "Ingresa el teléfono",
      required: true,
    },
    {
      name: "cuentaClabe",
      label: "Cuenta CLABE",
      type: "text",
      placeholder:
        "Ingresa la cuenta CLABE (18 dígitos) o tarjeta (16 dígitos)",
      required: true,
      maxLength: 18,
      pattern: "^[0-9]{16,18}$",
      validate: (value) => {
        if (!value) return "La cuenta CLABE es obligatoria";
        // Eliminar cualquier caracter no numérico
        const cleanValue = value.replace(/\D/g, "");
        if (cleanValue.length !== 18 && cleanValue.length !== 16) {
          return "La cuenta debe tener 18 dígitos (CLABE) o 16 dígitos (tarjeta bancaria)";
        }
        return true;
      },

      // Procesar el valor durante la entrada para eliminar caracteres no numéricos
      onChange: (e) => {
        const value = e.target.value;
        e.target.value = value.replace(/\D/g, "");
        return e;
      },
    },
    { type: "divider", label: "Domicilio" },
    {
      name: "codigoPostal",
      label: "Código Postal",
      type: "number",
      placeholder: "Ingresa el código postal",
      required: true,
      maxLength: 5,
      onBlur: handleCodigoPostalBlur, // Cambiado a onBlur
    },
    {
      name: "entidadFederativa",
      label: "Estado",
      type: "select",
      options: catalogoEstadosDomicilio, // ← nuevo estado local
      placeholder: "Selecciona un estado",
      required: true,
      disabled: true,
    },
    {
      name: "municipio",
      label: "Municipio",
      type: "text",
      placeholder: "Ingresa el nombre del municipio",
      required: true,
      maxLength: 100,
      disabled: true,
    },
    {
      name: "colonia",
      label: "Colonia",
      type: "select",
      options: opcionesColonias, // ← dinámico desde el estado
      placeholder: "Selecciona una colonia",
      required: true,
    },
    {
      name: "poblacion",
      label: "Localidad",
      type: "text",
      placeholder: "Ingresa el nombre de la localidad",
      required: true,
      upperCase: true,
      maxLength: 100,
      // disabled: true, // <--- AÑADIR ESTO
    },
    {
      name: "calle",
      label: "Calle",
      type: "text",
      placeholder: "Ingresa la calle",
      required: true,
      upperCase: true,
      maxLength: 100,
    },
    {
      name: "numeroExterior",
      label: "Número exterior",
      type: "text",
      placeholder: "Ingresa el número exterior",
      required: true,
      upperCase: true,
      maxLength: 5,
    },
    {
      name: "numeroInterior",
      label: "Número interior",
      type: "text",
      placeholder: "Ingresa el número interior",
      maxLength: 5,
      upperCase: true,
    },
    { type: "divider", label: "Educación" },
    {
      name: "cedula",
      label: "Cedula",
      type: "text",
      placeholder: "Ingresa la cedula",
      required: false,
      upperCase: true,
    },
    {
      name: "anioEgreso",
      label: "Año de egreso",
      type: "year",
      placeholder: "Ingresa el año de egreso",
      required: true,
    },
    {
      name: "nivelMaximoDeEstudiosId",
      label: "Nivel máximo de estudios",
      type: "select",
      options: catalogoNivelesEstudio, // ← setCatalogoNivelesEstudio
      placeholder: "Selecciona un nivel de estudios",
      required: true,
    },
    {
      name: "escuelaEgreso",
      label: "Escuela de egreso",
      type: "text",
      placeholder: "Ingresa la escuela de egreso",
      required: true,
      upperCase: true,
    },
    { type: "divider", label: "Padres" },
    {
      name: "nombrePadre",
      label: "Nombre del padre",
      type: "text",
      placeholder: "Ingresa el nombre del padre",
      required: true,
      upperCase: true,
      maxLength: 50,
    },
    {
      name: "nombreMadre",
      label: "Nombre de la madre",
      type: "text",
      placeholder: "Ingresa el nombre de la madre",
      required: true,
      upperCase: true,
      maxLength: 50,
    },

    { type: "divider", label: "Estado civil" },
    {
      name: "estadoCivil",
      label: "Estado civil",
      type: "select",
      options: catalogoEstadosCiviles, // ← aquí ya viene de setCatalogoEstadosCiviles
      placeholder: "Selecciona un estado",
      required: true,
    },
    {
      name: "nombreConyuge",
      label: "Nombre del conyuge",
      type: "text",
      placeholder: "Ingresa el nombre del conyuge",
      upperCase: true,
    },

    { type: "divider", label: "Datos de Nacimiento" },
    {
      name: "estadoNacimiento",
      label: "Estado de nacimiento",
      type: "select",
      options: catalogoEstadosNacimiento,
      placeholder: "Selecciona el estado de nacimiento",
      required: true,
    },
    {
      name: "poblacionNacimiento",
      label: "Población de nacimiento",
      type: "text",
      placeholder: "Ingresa la población de nacimiento",
      required: true,
      upperCase: true,
    },
    {
      name: "municipioNacimiento",
      label: "Municipio de nacimiento",
      type: "select",
      options: opcionesMunicipiosNacimiento,
      placeholder: "Selecciona el municipio",
      required: true,
      validate: (value) => {
        if (!value) return "El municipio de nacimiento es obligatorio";
        return true;
      },
    },
    {
      name: "fechaNacimiento",
      label: "Fecha de nacimiento",
      type: "date",
      placeholder: "Ingresa la fecha de nacimiento",
      required: true,
    },
    {
      name: "actaNumero",
      label: "Número de acta",
      type: "number",
      placeholder: "Ingresa el número de la acta",
      required: true,
    },
    {
      name: "anoRegistro",
      label: "Año de registro",
      type: "number",
      placeholder: "Ingresa el año de registro",
      required: true,
    },
    {
      name: "foja",
      label: "FOJA",
      type: "number",
      placeholder: "Ingresa el FOJA",
      required: true,
    },
    {
      name: "libro",
      label: "Libro",
      type: "number",
      placeholder: "Ingresa el libro",
      required: true,
    },
    // {
    //   name: "numeroRegistro",
    //   label: "Número de registro",
    //   type: "text",
    //   placeholder: "Ingresa el número de registro",
    //   required: true,
    //   upperCase: true,
    // },

    { type: "divider", label: "Características físicas" },
    {
      name: "generoId",
      label: "Género",
      type: "select",
      options: catalogoGeneros, // ← setCatalogoGeneros
      placeholder: "Selecciona el género",
      required: true,
    },
    {
      name: "estatura",
      label: "Estatura (cm)",
      type: "number",
      placeholder: "Ingresa la estatura en centímetros",
      required: true,
    },
    {
      name: "pigmentacion",
      label: "Pigmentación",
      type: "select",
      options: pigmentacionCatalogo,
      placeholder: "Selecciona la pigmentación",
      required: true,
      maxLength: 20,
    },
    {
      name: "pelo",
      label: "Pelo",
      type: "select",
      options: peloCatalogo,
      placeholder: "Selecciona el tipo de pelo",
      required: true,
      maxLength: 20,
    },
    {
      name: "cejas",
      label: "Cejas",
      type: "select",
      options: cejasCatalogo,
      placeholder: "Selecciona el tipo de cejas",
      required: true,
      maxLength: 20,
    },
    {
      name: "frente",
      label: "Frente",
      type: "select",
      options: frenteCatalogo,
      placeholder: "Selecciona el tipo de frente",
      required: true,
      maxLength: 20,
    },
    {
      name: "ojos",
      label: "Ojos",
      type: "select",
      options: ojosCatalogo,
      placeholder: "Selecciona el color de ojos",
      required: true,
      maxLength: 20,
    },
    {
      name: "boca",
      label: "Boca",
      type: "select",
      options: bocaCatalogo,
      placeholder: "Selecciona el tipo de boca",
      required: true,
      maxLength: 20,
    },
    {
      name: "nariz",
      label: "Nariz",
      type: "select",
      options: narizCatalogo,
      placeholder: "Selecciona el tipo de nariz",
      required: true,
      maxLength: 20,
    },
    {
      name: "senasVisibles",
      label: "Señas particulares visibles",
      type: "text",
      placeholder: "Ingresa las señas particulares visibles",
      upperCase: true,
    },
    { type: "divider", label: "Cartilla militar" },
    {
      name: "numeroCartilla",
      label: "Número de cartilla",
      type: "text",
      placeholder: "Ingresa el número de cartilla",
      upperCase: true,
    },
    {
      name: "estatusCartilla",
      label: "Estatus de cartilla",
      type: "select",
      options: [
        { value: "liberada", label: "Liberada" },
        { value: "enProceso", label: "En Proceso de Liberación" },
        { value: "NA", label: "NA" },
      ],
      placeholder: "Selecciona el estatus de la cartilla",
    },
    //--------------------------------- Extranjero --------------------------------------
    {
      type: "divider",
      label: "Nacionalidad",
      questionLabel: "¿Es extranjero?",
    },
    {
      name: "calidadMigratoria",
      type: "select",
      label: "Calidad Migratoria",
      placeholder: "Selecciona una opción",
      options: extranjeroCatalogo,
    },
  ];

  const camposReferencias = [
    { type: "divider", label: "Referencia 1" },
    {
      name: "nombreConocido1",
      label: "Nombre",
      type: "text",
      placeholder: "Ingresa el nombre",
      required: true,
      upperCase: true,
    },
    {
      name: "domicilioConocido1",
      label: "Domicilio",
      type: "text",
      placeholder: "Ingresa el domicilio",
      required: true,
      upperCase: true,
    },
    {
      name: "lugarConocido1",
      label: "Lugar",
      type: "text",
      placeholder: "Ingresa el lugar",
      required: true,
      upperCase: true,
    },
    {
      name: "telefonoConocido1",
      label: "Teléfono",
      type: "tel",
      placeholder: "Ingresa el teléfono",
      required: true,
      upperCase: true,
    },
    { type: "divider", label: "Referencia 2" },
    {
      name: "nombreConocido2",
      label: "Nombre",
      type: "text",
      placeholder: "Ingresa el nombre",
      required: true,
      upperCase: true,
    },
    {
      name: "domicilioConocido2",
      label: "Domicilio",
      type: "text",
      placeholder: "Ingresa el domicilio",
      required: true,
      upperCase: true,
    },
    {
      name: "lugarConocido2",
      label: "Lugar",
      type: "text",
      placeholder: "Ingresa el lugar",
      required: true,
      upperCase: true,
    },
    {
      name: "telefonoConocido2",
      label: "Teléfono",
      type: "tel",
      placeholder: "Ingresa el teléfono",
      required: true,
      upperCase: true,
    },
  ];

  const camposParientes = [
    { type: "divider", label: "Pariente 1" },
    {
      name: "nombreFamiliar1",
      label: "Nombre",
      type: "text",
      placeholder: "Ingresa el nombre",
      required: true,
      upperCase: true,
    },
    {
      name: "domicilioFamiliar1",
      label: "Domicilio",
      type: "text",
      placeholder: "Ingresa el domicilio",
      required: true,
      upperCase: true,
    },
    {
      name: "lugarFamiliar1",
      label: "Lugar",
      type: "text",
      placeholder: "Ingresa el lugar",
      required: true,
      upperCase: true,
    },
    {
      name: "telefonoFamiliar1",
      label: "Teléfono",
      type: "tel",
      placeholder: "Ingresa el teléfono",
      required: true,
      upperCase: true,
    },

    { type: "divider", label: "Pariente 2" },
    {
      name: "nombreFamiliar2",
      label: "Nombre",
      type: "text",
      placeholder: "Ingresa el nombre",
      required: true,
      upperCase: true,
    },
    {
      name: "domicilioFamiliar2",
      label: "Domicilio",
      type: "text",
      placeholder: "Ingresa el domicilio",
      required: true,
      upperCase: true,
    },
    {
      name: "lugarFamiliar2",
      label: "Lugar",
      type: "text",
      placeholder: "Ingresa el lugar",
      required: true,
      upperCase: true,
    },
    {
      name: "telefonoFamiliar2",
      label: "Teléfono",
      type: "tel",
      placeholder: "Ingresa el teléfono",
      required: true,
      upperCase: true,
    },
  ];

  const items = [
    {
      key: "1",
      label: "Datos del afiliado",
      children: (
        <CustomForm
          fields={camposAfiliado}
          formData={formData}
          onSubmit={handleNextTab}
          onChange={handleFormChange}
          buttonText="Siguiente"
        />
      ),
      disabled: !enabledTabs.includes("1"),
    },
    {
      key: "2",
      label: "Referencias",
      children: (
        <CustomForm
          fields={camposReferencias}
          formData={formData}
          onSubmit={handleNextTab}
          onChange={handleFormChange}
          buttonText="Siguiente"
        />
      ),
      disabled: !enabledTabs.includes("2") && !formComplete,
    },
    {
      key: "3",
      label: "Parientes",
      children: (
        <CustomForm
          fields={camposParientes}
          formData={formData}
          onSubmit={handleSave}
          onChange={handleFormChange}
          buttonText={isEditing ? "Actualizar" : "Registrar"}
        />
      ),
      disabled: !enabledTabs.includes("3") && !formComplete,
    },
  ];

  const handleEditFiliacion = () => {
    setMostrarFormulario(true);
    setFormData(persona.filiacion);
    setFormComplete(true);
    setIsEditing(true);
    setActiveTab("1");
    setIsNextEnabled(false);
  };
  const handleEdit = () => {};

  useEffect(() => {
    const cargarMunicipiosNacimiento = async () => {
      if (!formData.estadoNacimiento) return;

      try {
        const municipios = await filiacionService.getMunicipiosPorEstado(
          formData.estadoNacimiento
        );
        const opciones = municipios.map((mun) => ({
          label: mun.nombre,
          value: mun.id,
        }));
        setOpcionesMunicipiosNacimiento(opciones);
      } catch (error) {
        console.error("Error al cargar municipios:", error);
      }
    };

    cargarMunicipiosNacimiento();
  }, [formData.estadoNacimiento]);

  useEffect(() => {
    if (formData.codigoPostal?.length == 5) {
      fetchDataAddress(formData.codigoPostal);
    }
  }, [formData.codigoPostal]);

  useEffect(() => {
    if (formData.generoId == 6) {
      setFormData((prevData) => ({
        ...prevData,
        estatusCartilla: "NA",
      }));
    }
  }, [formData.generoId]);

  useEffect(() => {
    if (responseFiliacionAgregada != null) {
      Swal.fire({
        title: "Se guardó la filiación correctamente",
        icon: "success",
        confirmButtonText: "Aceptar",
      });
      setActiveTab("1");
      setEnabledTabs(["1"]);
      setMostrarFormulario(false);
      setMostrarHojaDeFiliacion(true);
    } else if (errorFiliacionAgregada) {
      Swal.fire({
        title: "Hubo un error al guardar la filiación",
        icon: "error",
        confirmButtonText: "Cerrar",
      });
    }
  }, [responseFiliacionAgregada, errorFiliacionAgregada]);

  useEffect(() => {
    const cargarDatosIniciales = async () => {
      try {
        const [
          generos,
          estadosCiviles,
          nivelesEstudio,
          estadosNacimiento,
          estadosDomicilio,
          // permisos,
        ] = await Promise.all([
          filiacionService.getCatalogoGeneros(),
          filiacionService.getCatalogoEstadosCiviles(),
          filiacionService.getCatalogoNivelMaximoEstudios(),
          filiacionService.getCatalogoEstados(),
          filiacionService.getCatalogoEstados(),
          // PermisosServices.getPermisosByRolIdAndPantallaId(
          //   usuarioSIAPSEZ.rolSistema.id,
          //   PANTALLAS.LLENAR_FILIACION
          // ),
        ]);

        const estadosMap = (est) => ({
          value: est.id,
          label: est.estado,
        });

        setCatalogoGeneros(
          generos.map((g) => ({ value: g.id, label: g.tipo }))
        );
        setCatalogoEstadosCiviles(
          estadosCiviles.map((ec) => ({ value: ec.id, label: ec.descripcion }))
        );
        setCatalogoNivelesEstudio(
          nivelesEstudio.map((n) => ({ value: n.codigo, label: n.estudios }))
        );
        setCatalogoEstadosNacimiento(estadosNacimiento.map(estadosMap));
        setCatalogoEstadosDomicilio(estadosDomicilio.map(estadosMap));
        // setPermisos(permisos);
      } catch (error) {
        console.error("Error al cargar los catálogos:", error);
      }
    };

    cargarDatosIniciales();

    if (rfc) {
      handleSubmitRFC(null);
    }

    return () => {
      setFormData({});
      // setPermisos({});
    };
  }, []);

  return (
    <>
      <Card title="Validar RFC">
        <div className="row">
          <div className="col-sm-12 col-md-3 p-3 right-line">
            <div className="d-flex flex-column align-items-center justify-content-center">
              <form onSubmit={handleSubmitRFC} className="form-empleado">
                <div className="d-flex align-items-start justify-content-center">
                  <input
                    type="text"
                    placeholder="Ingrese el RFC"
                    value={rfc}
                    onChange={handleChangeRFC}
                    className={`input-buscar-rfc ${
                      rfcError ? "input-error" : ""
                    }`}
                    maxLength={13}
                  />
                  <div className="ms-3 d-flex align-items-start">
                    <HelpHint trigger="hover" title="Validación del RFC">
                      <p>
                        Ingrese el RFC completo del trabajador (13 caracteres,
                        sin guiones ni espacios).
                        <br />
                        El sistema verificará si el RFC ya se encuentra
                        registrado o si puede proceder con el alta.
                      </p>
                    </HelpHint>
                  </div>
                </div>

                {rfcError && <p className="error-text">{rfcError}</p>}
                {can("Verificar RFC") && (
                  <div className="text-center">
                    <button className="btn btn-custom-primary w-100">
                      Verificar
                    </button>
                  </div>
                )}

                <div className="text-center"></div>
              </form>
            </div>
          </div>

          {persona && persona.filiacion && persona.filiacion.rfc && (
            <>
              <div className="col-sm-12 col-md-9 mb-3">
                <h5>Datos Generales</h5>
                <p className="m-0">
                  <strong>RFC:</strong> {persona?.filiacion.rfc || "-"}
                </p>
                <p className="m-0">
                  <strong>Nombre Completo:</strong>{" "}
                  {`${persona?.filiacion.primerApellido || ""} ${
                    persona?.filiacion.segundoApellido || ""
                  } ${persona?.filiacion.nombre || ""}`}
                </p>
                <p className="m-0">
                  <strong>Tipo de persona:</strong> Física
                </p>
                <p className="m-0">
                  <strong>CURP:</strong> {persona?.filiacion.curp || "-"}
                </p>
                <p className="m-0">
                  <strong>Fecha de Nacimiento:</strong>{" "}
                  {persona?.filiacion.fechaNacimiento
                    ? new Date(
                        persona.filiacion.fechaNacimiento
                      ).toLocaleDateString()
                    : "-"}
                </p>
                <p className="m-0">
                  <strong>Lugar de Nacimiento:</strong>{" "}
                  {persona?.filiacion.lugarNacimiento || "-"}
                </p>
                {errorMessage && <p className="error-text">{errorMessage}</p>}
                <div class="d-flex flex-wrap justify-content-center mt-3 gap-3">
                  {can("Ver PDF Filiacion") && persona.tramiteId != null && (
                    <button
                      class="btn"
                      onClick={() => mostrarPDFAction(persona)}
                    >
                      Mostrar PDF
                    </button>
                  )}
                  {can("Editar Datos Filiacion") && !isDocValidated && (
                    <button class="btn" onClick={() => handleEditFiliacion()}>
                      Editar datos de Filiación
                    </button>
                  )}
                </div>
              </div>
            </>
          )}
        </div>
      </Card>

      {mostrarFormulario && can("Registrar Filiacion") && (
        <Card title="Filiación">
          <Tabs activeKey={activeTab} onChange={setActiveTab} items={items} />
          <div className="mt-3">
            <button className="btn btn-warning" onClick={handleRegresar}>
              Cancelar
            </button>
          </div>
        </Card>
      )}

      {mostrarHojaDeFiliacion && (
        <Card title="Hoja de filiación">
          <div className="center-card">
            <link rel="stylesheet" href="/css/Filiacion.css" />
            <div>
              <ReactToPrint
                trigger={() => (
                  <button className="btn btn-custom-primary mx-3">
                    Descargar
                  </button>
                )}
                content={() => componentRef.current}
              />
              <ShadowComponent>
                <HojaDeFiliacion
                  dataFiliacion={formData}
                  persona={persona}
                  ref={componentRef}
                />
              </ShadowComponent>
            </div>
          </div>
        </Card>
      )}

      <Modal
        open={showConfirmRegresar}
        onCancel={() => setShowConfirmRegresar(false)}
        footer={null}
      >
        <h4>Confirmar</h4>
        <p>
          Si regresas, se borrará todo tu proceso actual. ¿Deseas continuar?
        </p>
        <div className="d-flex gap-2 justify-content-end mt-3">
          <button
            className="btn btn-secondary"
            onClick={() => setShowConfirmRegresar(false)}
          >
            Cancelar
          </button>
          <button className="btn btn-danger" onClick={confirmRegresar}>
            Sí, descartar
          </button>
        </div>
      </Modal>
    </>
  );
};
