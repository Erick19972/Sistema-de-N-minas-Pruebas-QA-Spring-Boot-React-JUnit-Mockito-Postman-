import { useState, useEffect } from "react";
import {
  Container,
  Row,
  Col,
  Form,
  Button,
  Table,
  Modal,
  Spinner,
} from "react-bootstrap";
import Card from "@utilitiesComponents/card/Card";
import { axiosInstance } from "@utils/axios.config";

const GUINDA = "#4b0f0f";
const GUINDA_LIGHT = "#5b1717";

const TIPO_AUTORIZACION_MAP = { Manual: 1, Actualización: 2, Electrónica: 3 };
const TIPO_CARGA_MAP = { Individual: 1, Masiva: 2 };

export default function DocumentosPorTramite() {
  const [tramites, setTramites] = useState([]);
  const [tramiteSeleccionado, setTramiteSeleccionado] = useState(null);
  const [docs, setDocs] = useState([]);
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState(null);


  const [showModal, setShowModal] = useState(false);
  const [modoEdicion, setModoEdicion] = useState(false);
  const [docAEditar, setDocAEditar] = useState(null);


  const [nuevoDoc, setNuevoDoc] = useState("");
  const [tipoAutorizacion, setTipoAutorizacion] = useState("Manual");
  const [numeroFirmantes, setNumeroFirmantes] = useState("");
  const [archivoActualizacion, setArchivoActualizacion] = useState(null);
  const [tipoTramiteModal, setTipoTramiteModal] = useState(null);
  const [tipoCarga, setTipoCarga] = useState("Individual");


  const [showMasivo, setShowMasivo] = useState(false);
  const [masivoModo, setMasivoModo] = useState("lista");
  const [textoMasivo, setTextoMasivo] = useState("");
  const [isLoadingMasivo, setIsLoadingMasivo] = useState(false);
  const [errorMasivo, setErrorMasivo] = useState(null);
  const [archivoMasivo, setArchivoMasivo] = useState(null);


  const handleMasivoModo = (modo) => {
    setMasivoModo(modo);
    if (modo === "archivo") {
      setTextoMasivo("");
    }
    if (modo === "lista") {
      setArchivoMasivo(null);
    }
  };


  useEffect(() => {
    const fetchTramites = async () => {
      try {
        const { data } = await axiosInstance.get(
          "/recursos_humanos/api/tipo-tramite?habilitado=true"
        );
        setTramites(data);
        if (data.length > 0) {
          setTramiteSeleccionado(data[0]);
          setTipoTramiteModal(data[0].id);
        }
      } catch (error) {
        console.error("Error cargando trámites", error);
        setError("No se pudieron cargar los tipos de trámite.");
      }
    };
    fetchTramites();
  }, []);


  useEffect(() => {
    if (!tramiteSeleccionado) return;

    const fetchDocs = async () => {
      setIsLoading(true);
      setError(null);
      try {
        const { data } = await axiosInstance.get(
          `/recursos_humanos/tipo_documentos?tipoTramiteId=${tramiteSeleccionado.id}`
        );
        setDocs(data);
      } catch (error) {
        console.error("Error cargando documentos", error);
        setError("No se pudieron cargar los documentos para este trámite.");
        setDocs([]);
      } finally {
        setIsLoading(false);
      }
    };
    fetchDocs();
  }, [tramiteSeleccionado]);

  
  // --- MANEJO DEL MODAL (individual) ---
  const abrirModalAgregar = () => {
    setModoEdicion(false);
    setDocAEditar(null);
    setNuevoDoc("");
    setTipoAutorizacion("Manual");
    setNumeroFirmantes("");
    setArchivoActualizacion(null);
    setTipoTramiteModal(tramiteSeleccionado?.id ?? null);
    setTipoCarga("Individual");
    setShowModal(true);
  };

  const abrirModalEdicion = (doc) => {
    setModoEdicion(true);
    setDocAEditar(doc);
    setNuevoDoc(doc.nombreDocumento);
    setTipoTramiteModal(doc.tipoTramiteId);
    setTipoCarga(doc.tipoCargaId === 1 ? "Individual" : "Masiva");
    const authType =
      doc.tipoAutorizacionId === 1
        ? "Manual"
        : doc.tipoAutorizacionId === 2
        ? "Actualización"
        : "Electrónica";
    setTipoAutorizacion(authType);
    setNumeroFirmantes(doc.numFirmasRequeridas || "");
    setShowModal(true);
  };

  const closeModal = () => {
    setShowModal(false);
    setModoEdicion(false);
    setDocAEditar(null);
  };

  // --- OPERACIONES CRUD (individual) ---

  const agregarDocumento = async () => {
    try {
      const body = {
        nombreDocumento: nuevoDoc.trim(),
        descripcion: "",
        tipoTramiteId: tipoTramiteModal,
        tipoAutorizacionId: TIPO_AUTORIZACION_MAP[tipoAutorizacion],
        habilitado: true,
        tipoCargaId: TIPO_CARGA_MAP[tipoCarga],
        numFirmasRequeridas:
          tipoAutorizacion === "Electrónica" ? Number(numeroFirmantes) : null,
      };

      const { data: nuevoDocumentoCreado } = await axiosInstance.post(
        "/recursos_humanos/tipo_documentos",
        body
      );
      setDocs((prevDocs) => [...prevDocs, nuevoDocumentoCreado]);
      closeModal();
    } catch (error) {
      console.error("Error agregando documento", error);
    }
  };

  const modificarDocumento = async () => {
    if (!docAEditar) return;
    try {
      const body = {
        id: docAEditar.id,
        nombreDocumento: nuevoDoc.trim(),
        descripcion: docAEditar.descripcion,
        tipoTramiteId: tipoTramiteModal,
        tipoAutorizacionId: TIPO_AUTORIZACION_MAP[tipoAutorizacion],
        habilitado: docAEditar.habilitado,
        tipoCargaId: TIPO_CARGA_MAP[tipoCarga],
        numFirmasRequeridas:
          tipoAutorizacion === "Electrónica" ? Number(numeroFirmantes) : null,
      };

      await axiosInstance.put(
        `/recursos_humanos/tipo_documentos/${docAEditar.id}`,
        body
      );
      setDocs((prevDocs) =>
        prevDocs.map((d) => (d.id === docAEditar.id ? { ...d, ...body } : d))
      );
      closeModal();
    } catch (error) {
      console.error("Error modificando documento", error);
    }
  };

  const toggleDoc = async (doc) => {
    try {
      const updatedDoc = { ...doc, habilitado: !doc.habilitado };
      await axiosInstance.put(
        `/recursos_humanos/tipo_documentos/${doc.id}`,
        updatedDoc
      );
      setDocs((prev) =>
        prev.map((d) =>
          d.id === doc.id ? { ...d, habilitado: !d.habilitado } : d
        )
      );
    } catch (error) {
      console.error("Error actualizando documento", error);
    }
  };

  const canGuardar =
    nuevoDoc.trim() &&
    (tipoAutorizacion !== "Electrónica" || !!numeroFirmantes) &&
    (tipoAutorizacion !== "Actualización" || !!archivoActualizacion);


    const guardarMasivo = async () => {
    setIsLoadingMasivo(true);
    setErrorMasivo(null);

    try {
      let documentosAguardar = [];

      if (masivoModo === "lista") {
        const nombresDocumentos = textoMasivo
          .split("\n")
          .map((line) => line.trim())
          .filter((line) => line !== "");

        if (nombresDocumentos.length === 0) {
          setErrorMasivo("La lista no puede estar vacía.");
          setIsLoadingMasivo(false);
          return;
        }

        documentosAguardar = nombresDocumentos.map((nombre) => ({
          nombreDocumento: nombre,
          descripcion: "",
          tipoTramiteId: tramiteSeleccionado.id,
          tipoAutorizacionId: TIPO_AUTORIZACION_MAP.Manual,
          habilitado: true,
          tipoCargaId: 1,
          numFirmasRequeridas: null,
        }));
      } else if (masivoModo === "archivo") {
        setErrorMasivo("La carga por archivo aún no está implementada.");
        setIsLoadingMasivo(false);
        return;
      }

      await axiosInstance.post(
        "/recursos_humanos/tipo_documentos/list",
        documentosAguardar
      );

      const { data: nuevosDocs } = await axiosInstance.get(
        `/recursos_humanos/tipo_documentos?tipoTramiteId=${tramiteSeleccionado.id}`
      );
      setDocs(nuevosDocs);

      setShowMasivo(false);
      setTextoMasivo("");
      setArchivoMasivo(null);
      setErrorMasivo(null);
      setMasivoModo("lista");
    } catch (err) {
      console.error("Error al guardar en masa:", err);
      setErrorMasivo(
        "Ocurrió un error al guardar los documentos. Inténtalo de nuevo."
      );
    } finally {
      setIsLoadingMasivo(false);
    }
  };

  return (
    <Container fluid className="py-4">
      <style>{`
        .btn-guinda{ background:${GUINDA}; border-color:${GUINDA}; }
        .btn-guinda:hover{ background:${GUINDA_LIGHT}; border-color:${GUINDA_LIGHT}; }
        .siapsez-select{ border-color:${GUINDA}; }
        .siapsez-switch .form-check-input:checked{ background-color:${GUINDA}; border-color:${GUINDA}; }
      `}</style>

      <Row className="justify-content-center">
        <Col xs={12} md={10} lg={8} xl={7} xxl={6} className="mx-auto">
          <div className="mb-3">
            <div className="small text-muted mb-2">Trámite</div>
            <Form.Select
              className="siapsez-select"
              style={{ maxWidth: 520 }}
              value={tramiteSeleccionado?.id || ""}
              onChange={(e) => {
                const selected = tramites.find(
                  (t) => t.id === Number(e.target.value)
                );
                setTramiteSeleccionado(selected);
              }}
            >
              {tramites.map((t) => (
                <option key={t.id} value={t.id}>
                  {t.nombre}
                </option>
              ))}
            </Form.Select>
          </div>

          {tramiteSeleccionado && (
            <h5 className="text-center fw-semibold mb-3">
              {tramiteSeleccionado.nombre}
            </h5>
          )}

          <div className="d-flex flex-column flex-md-row gap-4 mb-3">
            <Button
              className="btn-guinda py-2 flex-fill"
              onClick={abrirModalAgregar}
            >
              Agregar nuevo Tipo de Documento
            </Button>

            <Button
              variant="outline-secondary"
              className="py-2 flex-fill"
              onClick={() => setShowMasivo(true)}
            >
              Carga masiva de documentos
            </Button>
          </div>

          <Card title="Configuración de Documentos" className="mb-4 w-100">
            {isLoading ? (
              <div className="text-center p-4">
                <Spinner animation="border" style={{ color: GUINDA }} />
              </div>
            ) : error ? (
              <div className="text-center p-4 text-danger">{error}</div>
            ) : (
              <div className="table-responsive">
                <Table hover className="align-middle mb-0 text-start">
                  <thead>
                    <tr>
                      <th className="text-start">Documento</th>
                      <th className="text-end">Acciones</th>
                    </tr>
                  </thead>
                  <tbody>
                    {docs.length === 0 ? (
                      <tr>
                        <td colSpan={2} className="text-center text-muted py-4">
                          No hay documentos configurados para este trámite.
                        </td>
                      </tr>
                    ) : (
                      docs.map((d) => (
                        <tr key={d.id}>
                          <td className="text-start">{d.nombreDocumento}</td>
                          <td className="text-end d-flex justify-content-end align-items-center">
                            <Button
                              variant="outline-secondary"
                              size="sm"
                              className="me-2"
                              onClick={() => abrirModalEdicion(d)}
                            >
                              Modificar
                            </Button>
                            <Form.Check
                              type="switch"
                              id={`switch-${d.id}`}
                              className="siapsez-switch"
                              checked={d.habilitado}
                              onChange={() => toggleDoc(d)}
                            />
                          </td>
                        </tr>
                      ))
                    )}
                  </tbody>
                </Table>
              </div>
            )}
          </Card>
        </Col>
      </Row>

      {/* Modal Individual */}
      <Modal show={showModal} onHide={closeModal} centered>
        <Modal.Header closeButton>
          <Modal.Title>
            {modoEdicion
              ? "Modificar Tipo de Documento"
              : "Agregar nuevo Tipo de Documento"}
          </Modal.Title>
        </Modal.Header>
        <Modal.Body>
          <Form.Group className="mb-3">
            <Form.Label>Nombre del documento</Form.Label>
            <Form.Control
              value={nuevoDoc}
              onChange={(e) => setNuevoDoc(e.target.value)}
              placeholder="Ej. Constancia de Situación Fiscal"
              autoFocus
            />
          </Form.Group>

          <Form.Group className="mb-3">
            <Form.Label>Tipo de autorización</Form.Label>
            <Form.Select
              value={tipoAutorizacion}
              onChange={(e) => {
                const v = e.target.value;
                setTipoAutorizacion(v);
                if (v !== "Electrónica") setNumeroFirmantes("");
                if (v !== "Actualización") setArchivoActualizacion(null);
              }}
            >
              <option>Manual</option>
              <option>Actualización</option>
              <option>Electrónica</option>
            </Form.Select>
          </Form.Group>

          {tipoAutorizacion === "Electrónica" && (
            <Form.Group className="mb-3">
              <Form.Label>Número de firmantes</Form.Label>
              <Form.Select
                value={numeroFirmantes}
                onChange={(e) => setNumeroFirmantes(e.target.value)}
              >
                <option value="">Selecciona…</option>
                {[1, 2, 3, 4, 5, 6].map((n) => (
                  <option key={n} value={n}>
                    {n}
                  </option>
                ))}
              </Form.Select>
            </Form.Group>
          )}

          {tipoAutorizacion === "Actualización" && (
            <Form.Group className="mb-3">
              <Form.Label>
                Archivo de actualización (funcionalidad pendiente)
              </Form.Label>
              <Form.Control
                type="file"
                onChange={(e) =>
                  setArchivoActualizacion(e.target.files?.[0] ?? null)
                }
                accept=".pdf,.doc,.docx,.png,.jpg,.jpeg"
              />
            </Form.Group>
          )}

          <Form.Group className="mb-3">
            <Form.Label>Tipo de Trámite</Form.Label>
            <Form.Select
              value={tipoTramiteModal || ""}
              onChange={(e) => setTipoTramiteModal(Number(e.target.value))}
            >
              {tramites.map((t) => (
                <option key={t.id} value={t.id}>
                  {t.nombre}
                </option>
              ))}
            </Form.Select>
          </Form.Group>

          <Form.Group>
            <Form.Label>Tipo de Carga</Form.Label>
            <Form.Select
              value={tipoCarga}
              onChange={(e) => setTipoCarga(e.target.value)}
            >
              <option>Individual</option>
              <option>Masiva</option>
            </Form.Select>
          </Form.Group>
        </Modal.Body>
        <Modal.Footer>
          <Button variant="secondary" onClick={closeModal}>
            Cancelar
          </Button>
          <Button
            className="btn-guinda"
            onClick={modoEdicion ? modificarDocumento : agregarDocumento}
            disabled={!canGuardar}
          >
            {modoEdicion ? "Guardar Cambios" : "Agregar"}
          </Button>
        </Modal.Footer>
      </Modal>

      {/* Modal de Carga Masiva */}
      <Modal
        show={showMasivo}
        onHide={() => {
          setShowMasivo(false);
          setErrorMasivo(null);
          setTextoMasivo("");
          setArchivoMasivo(null);
          setMasivoModo("lista");
        }}
        centered
        size="lg"
      >
        <div className="bg-light px-4 py-3 border-bottom">
          <h4 className="m-0 fw-bold">{tramiteSeleccionado?.nombre || "—"}</h4>
        </div>

        <Modal.Body className="px-4">
          <Row>
            <Col md={6} className="pe-md-4">
              <div className="d-flex flex-column gap-3 mb-3">
                <Form.Check
                  type="radio"
                  id="masivo-lista"
                  name="masivo-modo"
                  label={<span className="fw-semibold">Pegar lista</span>}
                  checked={masivoModo === "lista"}
                  onChange={() => handleMasivoModo("lista")}
                  style={{ accentColor: "#4b0f0f" }}
                />
                <Form.Check
                  type="radio"
                  id="masivo-archivo"
                  name="masivo-modo"
                  label={
                    <span className="fw-semibold">
                      Subir archivo (XLSX/CSV)
                    </span>
                  }
                  checked={masivoModo === "archivo"}
                  onChange={() => handleMasivoModo("archivo")}
                  style={{ accentColor: "#4b0f0f" }}
                />
              </div>

              {masivoModo === "lista" && (
                <Form.Control
                  as="textarea"
                  rows={5}
                  className="mt-3"
                  placeholder={`Pega aquí los nombres, uno por línea...\nActa de nacimiento\nComprobante de domicilio\nIdentificación oficial`}
                  value={textoMasivo}
                  onChange={(e) => setTextoMasivo(e.target.value)}
                />
              )}

              {masivoModo === "archivo" && (
                <div
                  className="bg-light rounded-3 d-flex flex-column align-items-center justify-content-center text-center"
                  style={{
                    border: "2px dashed #ced4da",
                    height: 180,
                    cursor: "pointer",
                  }}
                  onClick={() => document.getElementById("archivo-input").click()}
                >
                  <svg width="40" height="40" viewBox="0 0 24 24" fill="none">
                    <path
                      d="M12 3v10m0-10l-4 4m4-4l4 4"
                      stroke="#6c757d"
                      strokeWidth="2"
                      strokeLinecap="round"
                      strokeLinejoin="round"
                    />
                    <path
                      d="M5 17a4 4 0 0 0 4 4h6a4 4 0 0 0 0-8h-1"
                      stroke="#6c757d"
                      strokeWidth="2"
                      strokeLinecap="round"
                      strokeLinejoin="round"
                    />
                  </svg>
                  <div className="mt-3 text-muted">
                    {archivoMasivo
                      ? archivoMasivo.name
                      : "Arrastra aquí el archivo o haz clic para seleccionar"}
                  </div>
                  <Form.Control
                    type="file"
                    id="archivo-input"
                    style={{ display: "none" }}
                    onChange={(e) => setArchivoMasivo(e.target.files?.[0] || null)}
                    accept=".csv,.xlsx"
                  />
                </div>
              )}
            </Col>

            <Col md={6} className="ps-md-4 mt-4 mt-md-0 border-start">
              <div className="fw-semibold mb-2">
                Vista previa (
                {
                  textoMasivo
                    .split("\n")
                    .filter((line) => line.trim() !== "").length
                }{" "}
                documentos)
              </div>
              <div
                className="bg-light rounded-3 p-3"
                style={{ maxHeight: 260, overflowY: "auto" }}
              >
                <ul className="mb-0 ps-3">
                  {textoMasivo
                    .split("\n")
                    .filter((line) => line.trim() !== "")
                    .map((item, idx) => (
                      <li key={idx} className="mb-1">
                        {item.trim()}
                      </li>
                    ))}
                </ul>
              </div>
            </Col>
          </Row>
          {errorMasivo && (
            <div className="mt-3 text-danger text-center">{errorMasivo}</div>
          )}
        </Modal.Body>

        <Modal.Footer className="px-4">
          <Button
            variant="outline-secondary"
            onClick={() => {
              setShowMasivo(false);
              setErrorMasivo(null);
            }}
          >
            Cancelar
          </Button>
          <Button
            className="btn-guinda"
            onClick={guardarMasivo}
            disabled={isLoadingMasivo || (masivoModo === "lista" && textoMasivo.trim() === "")}
          >
            {isLoadingMasivo ? (
              <Spinner animation="border" size="sm" />
            ) : (
              "Guardar"
            )}
          </Button>
        </Modal.Footer>
      </Modal>
    </Container>
  );
}