import { axiosInstance } from "@utils/axios.config";

const getConceptos = async (page = 0, size = 10, filtros = {}) => {
  return axiosInstance
    .get("recursos_humanos/api/nomina-motor/conceptos", {
      params: {
        cveEstatal: filtros.cveEstatal,
        cveFederal: filtros.cveFederal,
        descripcion: filtros.descripcion,
        tipoConcepto: filtros.tipoConcepto,
        tipo: filtros.tipo,
        page,
        size,
      },
    })
    .then((response) => {
      return response.data;
    })
    .catch((err) => {
      console.error("Error al obtener conceptos:", err);
      return { content: [] };
    });
};

const getConceptosParaOficios = async (cveFederal, cveEstatal, descripcion) => {
  const params = {};

  if (cveFederal) params.claveFederal = cveFederal;
  if (cveEstatal) params.claveEstatal = cveEstatal;
  if (descripcion) params.descripcion = descripcion;

  try {
    const response = await axiosInstance.get(
      "recursos_humanos/api/nomina-motor/conceptos/por-oficio",
      { params }
    );
    return response.data;
  } catch (err) {
    console.error(err);
    return [];
  }
};

const getConceptoById = async (id) => {
  return axiosInstance
    .get(`recursos_humanos/api/nomina-motor/conceptos/${id}`)
    .then((response) => {
      return response.data;
    })
    .catch((error) => {
      console.error("Error fetching concepto by ID:", error);
      return null;
    });
};

const createConcepto = async (data) => {
  return axiosInstance
    .post("recursos_humanos/api/nomina-motor/conceptos", data)
    .then((response) => {
      return response.data;
    })
    .catch((error) => {
      console.error("Error creating concepto:", error);
      throw error;
    });
};

const updateConcepto = async (id, data) => {
  return axiosInstance
    .put(`recursos_humanos/api/nomina-motor/conceptos`, data)
    .then((response) => {
      return response.data;
    })
    .catch((error) => {
      console.error("Error updating concepto:", error);
      throw error;
    });
};

const deleteConcepto = async (id) => {
  return axiosInstance.delete(
    `recursos_humanos/api/nomina-motor/conceptos/${id}`
  );
};

/**
 * Sube el payload + archivo al endpoint de tipo tabulador.
 * - Normaliza campos (idéntico a Postman).
 * - Envía `payload` como STRING (no Blob) y `file` como binario.
 * @param {Object} payload - { tipoId, nombre, desde, hasta, isActivo, descripcion } + (se añade usuarioIdCreacion)
 * @param {File|Blob} file - Archivo a subir (.xlsx, .csv, etc.)
 * @param {number|string} userId - ID del usuario autenticado (se envía como Integer)
 * @param {(pct:number)=>void} [onProgress]
 * @returns {Promise<Object>} Respuesta del backend (mensaje, tipoTabuladorId, procesoId, …)
 */
const uploadTipoTabulador = async (payload, file, userId, onProgress) => {
  // --- Helpers de normalización ---
  const toIntOrNull = (v) => {
    if (v === "" || v === null || v === undefined) return null;
    const n = Number(v);
    return Number.isFinite(n) && Number.isInteger(n) ? n : null; // solo enteros "normales"
  };

  const toUserIdIntOrNull = (v) => {
    if (v === "" || v === null || v === undefined) return null;
    const s = String(v).trim();
    return /^\d+$/.test(s) ? Number(s) : null; // sólo dígitos
  };

  const toStringOrNull = (v) => {
    if (v === "" || v === null || v === undefined) return null;
    const s = String(v).trim();
    return s.length ? s : null;
  };

  // --- SOLO los campos que acepta el backend, como INTEGER/STRING/BOOLEAN ---
  const payloadToSend = {
    tipoId: toIntOrNull(payload?.tipoId),
    nombre: toStringOrNull(payload?.nombre),
    desde: toIntOrNull(payload?.desde), // INTEGER
    hasta: toIntOrNull(payload?.hasta), // INTEGER
    isActivo: payload?.isActivo == null ? null : !!payload.isActivo,
    descripcion: toStringOrNull(payload?.descripcion),
    usuarioIdCreacion: toUserIdIntOrNull(userId), // INTEGER (del usuario autenticado)
  };

  // --- Construcción de FormData (payload como STRING + file) ---
  const formData = new FormData();
  formData.append("payload", JSON.stringify(payloadToSend)); // << STRING, no Blob
  if (file) formData.append("file", file);

  // ---- LOGS: inspección de FormData (clave => valor / tipo) ----
  try {
    console.groupCollapsed("[uploadTipoTabulador] FormData preview");
    for (const [k, v] of formData.entries()) {
      if (v instanceof Blob) {
        console.log(
          `- ${k}: Blob(${v.type || "application/octet-stream"}, size=${
            v.size
          })`
        );
      } else {
        console.log(`- ${k}:`, v);
      }
    }
    console.log("[uploadTipoTabulador] JSON payload (final):", payloadToSend);
    console.groupEnd();
  } catch (_) {}

  // URL EXACTA de tu @PostMapping("/tipo-tabulador/upload")
  const url = "recursos_humanos/api/tipo-tabuladores/tipo-tabulador/upload";

  try {
    const { data, status, headers } = await axiosInstance.post(url, formData, {
      headers: { "Content-Type": "multipart/form-data" }, // axios añade boundary
      onUploadProgress: (evt) => {
        if (onProgress && evt.total) {
          onProgress(Math.round((evt.loaded * 100) / evt.total));
        }
      },
      timeout: 120000,
    });

    // Logs de respuesta
    console.groupCollapsed("[uploadTipoTabulador] Respuesta");
    console.log("HTTP status:", status);
    console.log("headers:", headers);
    console.log("data:", data);
    console.groupEnd();

    return data;
  } catch (error) {
    console.group("[uploadTipoTabulador] ❌ ERROR");
    console.error("status:", error?.response?.status);
    console.error("headers:", error?.response?.headers);
    console.error("data:", error?.response?.data);
    console.error("message:", error?.message);
    console.groupEnd();
    throw error;
  }
};

const getTiposTabulador = async () => {
  const url = "recursos_humanos/api/tipo-tabuladores/tipo-tabulador";

  try {
    const response = await axiosInstance.get(url);
    return response.data;
  } catch (error) {
    console.error("Error fetching tipos de tabulador:", error);
    return [];
  }
};

const getTabuladoresPorTipoNomina = async (tipoNominaId) => {
  const url = `recursos_humanos/api/tipo-tabuladores/tabulador/tipo-nomina/${tipoNominaId}`;
  try {
    const response = await axiosInstance.get(url);
    return response.data;
  } catch (error) {
    console.error(
      `Error fetching tabuladores para tipo de nómina ${tipoNominaId}:`,
      error
    );
    return [];
  }
};

/* ===================== NUEVOS MÉTODOS (endpoint pedido) ===================== */

/** GET: http://localhost:8082/recursos_humanos/api/tipo-tabuladores */
const getTiposTabuladoresAPI = async () => {
  const url = "recursos_humanos/api/tipo-tabuladores";
  try {
    const { data } = await axiosInstance.get(url);
    return data; // => List<TipoTabuladorEntity>
  } catch (error) {
    console.error("Error fetching tipo-tabuladores (API):", error);
    return [];
  }
};

/* ===================== TIPO TABULADOR: CREATE (JSON @RequestBody) ===================== */
/**
 * POST JSON a /tipo-tabuladores/tipo-tabulador (sin archivo).
 * Backend: @PostMapping("/tipo-tabulador") con @RequestBody TipoTabuladorRequest
 */
// POST JSON a /tipo-tabuladores/tipo-tabulador (con ID)
// conceptos.service.js
const createTipoTabulador = async (payload) => {
  const toIntOrNull = (v) => {
    if (v === "" || v === null || v === undefined) return null;
    const n = typeof v === "number" ? v : Number(String(v).trim());
    return Number.isFinite(n) ? Math.trunc(n) : null;
  };
  const toStringOrNull = (v) => {
    if (v === "" || v === null || v === undefined) return null;
    const s = String(v).trim();
    return s.length ? s : null;
  };

  // 👈 ¡NO LO OLVIDES!
  const body = {
    id: null,
    tipoId: toIntOrNull(payload?.tipoId),
    nombre: toStringOrNull(payload?.nombre),
    desde: toIntOrNull(payload?.desde),
    hasta: toIntOrNull(payload?.hasta),
    isActivo: payload?.isActivo == null ? null : !!payload.isActivo,
    descripcion: toStringOrNull(payload?.descripcion),
    usuarioIdCreacion: toIntOrNull(payload?.usuarioIdCreacion), // ← AQUI ESTABA FALTANDO
    // fechaCarga: la pone el backend
  };

  console.groupCollapsed("[createTipoTabulador] Request body (FINAL)");
  console.log(
    "body.usuarioIdCreacion:",
    body.usuarioIdCreacion,
    "type:",
    typeof body.usuarioIdCreacion
  );
  console.log("body.desde:", body.desde, "type:", typeof body.desde);
  console.log("body.hasta:", body.hasta, "type:", typeof body.hasta);
  console.table?.(body);
  console.groupEnd();

  const url = "recursos_humanos/api/tipo-tabuladores/tipo-tabulador";
  const res = await axiosInstance.post(url, body, {
    headers: { "Content-Type": "application/json", Accept: "application/json" },
    timeout: 60000,
  });

  console.groupCollapsed("[createTipoTabulador] Respuesta");
  console.log("HTTP status:", res.status);
  console.log("headers:", res.headers);
  console.log("data:", res.data);
  console.groupEnd();

  return res;
};

// Filtra tabuladores por tipo: "Plan" | "Sin Plan" | "Interino"
// Opcionalmente puedes mandar page/size si tu endpoint los soporta.
const filtrarTabuladores = async ({ tipo, page, size }) => {
  const url = "recursos_humanos/api/tipo-tabuladores/Filtrartabuladores";
  const params = {
    ...(tipo ? { tipo } : {}), // ej. "Plan", "Sin Plan", "Interino"
    ...(page != null ? { page } : {}), // 0-based (si el backend lo usa)
    ...(size != null ? { size } : {}), // tamaño de página
  };

  try {
    const { data } = await axiosInstance.get(url, { params });
    return data; // Puede ser List<> o Page<>; maneja abajo en el componente
  } catch (error) {
    console.error("Error filtrando tabuladores:", error);
    return [];
  }
};

const ConceptosService = {
  getConceptos,
  getConceptosParaOficios,
  getConceptoById,
  createConcepto,
  updateConcepto,
  deleteConcepto,
  uploadTipoTabulador,

  createTipoTabulador,

  filtrarTabuladores,

  getTiposTabulador,
  getTabuladoresPorTipoNomina, // <-- aquí lo exportas
  // nuevos (controlador /api/tipo-tabuladores)
  getTiposTabuladoresAPI,
};

export default ConceptosService;
