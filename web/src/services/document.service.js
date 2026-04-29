import { axiosInstance } from "@utils/axios.config";

const getDocumentTypes = async (tipoTramiteId = 1) => {
  return axiosInstance
    .get(
      `recursos_humanos/tipo_documentos?tipoTramiteId=${tipoTramiteId}&tipoCargaId=1`
    )
    .then((response) => {
      return response.data;
    })
    .catch((err) => {
      console.error(err);
      return [];
    });
};

const getDocumentosHabilitados = async () => {
  return axiosInstance 
  .get("/recursos_humanos/api/tipo-tramite?habilitado=true")
  .then((response) =>{
    return response.data;
  })
  .catch((err) => {
    console.error(err)
    return[]
  })
}

const getDocumentById = async (id) => {
  return axiosInstance
    .get(`recursos_humanos/documentos/${id}`, { responseType: "blob" })
    .then((response) => {
      return response.data;
    })
    .catch((err) => {
      console.error(err);
      return null;
    });
};

const getDocumentsByIdEmpleado = async (idEmpleado) => {
  return axiosInstance
    .get(`recursos_humanos/documentos/empleado/${idEmpleado}`)
    .then((response) => {
      return response.data;
    })
    .catch((err) => {
      console.error(err);
      return [];
    });
};

const getDocumentsByIdTramite = async (idEmpleado, idTramite) => {
  return axiosInstance
    .get(
      `recursos_humanos/documentos/empleado/${idEmpleado}/tramite/${idTramite}`
    )
    .then((response) => {
      return response.data;
    })
    .catch((err) => {
      console.error(err);
      return [];
    });
};

const getDocumentsByTipoDocumento = async (
  idEmpleado,
  idTramite,
  idTipoDocumento
) => {
  return axiosInstance
    .get(
      `recursos_humanos/documentos/empleado/${idEmpleado}/tramite/${idTramite}/tipo_documento/${idTipoDocumento}`
    )
    .then((response) => {
      return response.data;
    })
    .catch((err) => {
      console.error(err);
      return null;
    });
};

const getFiliacion = async (idEmpleado, idTramite) => {
  return axiosInstance
    .get(
      `recursos_humanos/documentos/empleado/${idEmpleado}/tramite/${idTramite}/tipo_documento/16`
    )
    .then((response) => {
      return response.data;
    })
    .catch((err) => {
      console.error(err);
      return null;
    });
};

const saveDocument = async (data) => {
  return axiosInstance
    .post("recursos_humanos/documentos", data, {
      headers: {
        "Content-Type": "multipart/form-data",
      },
    })
    .then((response) => {
      console.log(response.data);
      return response.data;
    });
};

const validateDocument = async (
  idEmpleado,
  idTramite,
  idTipoDocumento,
  idUser
) => {
  const formData = new FormData();

  formData.append("usuarioId", idUser);

  return axiosInstance
    .put(
      `recursos_humanos/documentos/empleado/${idEmpleado}/tramite/${idTramite}/tipo_documento/${idTipoDocumento}/validar`,
      formData
    )
    .then((response) => {
      return response.data;
    })
    .catch((err) => {
      console.error(err);
      return null;
    });
};
const rejectDocument = async (
  idEmpleado,
  idTramite,
  idTipoDocumento,
  idUser
) => {
  const formData = new FormData();

  formData.append("usuarioId", idUser);

  return axiosInstance
    .put(
      `recursos_humanos/documentos/empleado/${idEmpleado}/tramite/${idTramite}/tipo_documento/${idTipoDocumento}/rechazar`,
      formData
    )
    .then((response) => {
      return response.data;
    })
    .catch((err) => {
      console.error(err);
      return null;
    });
};

const editDocument = async (idEmpleado, idTramite, idTipoDocumento, data) => {
  return axiosInstance
    .put(
      `recursos_humanos/documentos/empleado/${idEmpleado}/tramite/${idTramite}/tipo_documento/${idTipoDocumento}/file
`,
      data
    )
    .then((response) => {
      return response.data;
    })
    .catch((err) => {
      console.error(err);
      return null;
    });
};

const deleteDocument = async (idEmpleado, idTramite, idTipoDocumento) => {
  return axiosInstance
    .delete(
      `recursos_humanos/documentos/empleado/${idEmpleado}/tramite/${idTramite}/tipo_documento/${idTipoDocumento}`
    )
    .then((response) => {
      return response.data;
    })
    .catch((err) => {
      console.error(err);
      return null;
    });
};

// ------ Genera constancia de No Adeudo (URL DEMO absoluta) ------
const generateNoAdeudoPdfDemo = async (
  empleadoSelected,
  formData,
  cuentaConConvenio
) => {
  if (!empleadoSelected) throw new Error("Falta empleado seleccionado");

  const getMotivoFromEmpleado = () => {
    const list = empleadoSelected?.historicoPlazas ?? [];
    // busca el primer motivo no vacío y distinto de "-"
    const found = list
      .map((p) => p?.motivo?.toString().trim())
      .find((m) => m && m !== "-");
    return found || null;
  };

  const payload = {
    filiacion: empleadoSelected?.numeroEmpleado ?? formData?.filiacion ?? "",
    nombre: `${empleadoSelected?.persona?.nombre ?? ""} ${
      empleadoSelected?.persona?.primerApellido ?? ""
    } ${empleadoSelected?.persona?.segundoApellido ?? ""}`.trim(),
    cct: empleadoSelected?.ct ?? formData?.cct ?? "",
    // 👇 prioridad al motivo del empleado; si no hay, usa el del form
    motivo: getMotivoFromEmpleado() ?? formData?.motivo ?? "",
    region: empleadoSelected?.region ?? formData?.region ?? "",
    integro:
      typeof formData?.integro === "string"
        ? formData.integro
        : formData?.integro
        ? "Si"
        : "No",
    convenio: !!cuentaConConvenio,
  };

  try {
    const res = await axiosInstance.post(
      "/recursos_humanos/reportes-pagos/pdfNoAdeudoPago",
      payload,
      {
        responseType: "arraybuffer",
        headers: { Accept: "application/pdf" },
        validateStatus: () => true,
      }
    );

    const ct = (res.headers?.["content-type"] || "").toLowerCase();
    if (
      res.status >= 200 &&
      res.status < 300 &&
      ct.includes("application/pdf")
    ) {
      return new Blob([res.data], { type: "application/pdf" });
    }

    let errorText = "";
    try {
      const decoded = new TextDecoder("utf-8").decode(res.data);
      errorText = decoded;
      try {
        const json = JSON.parse(decoded);
        if (json?.message) errorText = json.message;
      } catch {}
    } catch {}

    throw new Error(
      `HTTP ${res.status} - Respuesta no es PDF. ${
        errorText ? "Detalle: " + errorText : ""
      }`
    );
  } catch (err) {
    throw new Error(err?.message || "Fallo al generar constancia");
  }
};

const DocumentService = {
  getDocumentTypes,
  getDocumentById,
  getDocumentsByIdEmpleado,
  getDocumentsByIdTramite,
  getDocumentsByTipoDocumento,
  getFiliacion,
  saveDocument,
  validateDocument,
  rejectDocument,
  editDocument,
  deleteDocument,
  generateNoAdeudoPdfDemo,
  getDocumentosHabilitados,
};

export default DocumentService;
