import React, { useState, useContext, useEffect, useRef } from "react";
import { Form, Button, Spinner, Card } from "react-bootstrap";
import Swal from "sweetalert2";
import { VacanteContext } from "./NuevaVacante";
import { filiacionService } from "../../../../services/FiliacionService";
import ModuloModal from "@utilitiesComponents/modal/ModuloModal";
import { IconButton } from "@mui/material";
import EditIcon from "@mui/icons-material/Edit";
import DeleteIcon from "@mui/icons-material/Delete";
import { axiosInstance } from "@utils/axios.config";

export default function Paso3Documentos({ onNext, formWizardRef }) {
  const [files, setFiles] = useState({});
  const [loading, setLoading] = useState(false);
  const [rfc, setRfc] = useState("");
  const [docs, setDocs] = useState({});
  const [mostrarPdf, setMostrarPdf] = useState(false);

  const fileInputRef = useRef(null);

  // Acceder al contexto de manera segura
  const vacantCtx = useContext(VacanteContext) || {};
  const personaData = vacantCtx.personaData || {};

  // Debug de props
  useEffect(() => {
    console.log("Paso3Documentos - formWizardRef:", formWizardRef);
    console.log("Paso3Documentos - onNext:", typeof onNext);
  }, [formWizardRef, onNext]);

  // Obtener el RFC del localStorage o del contexto si está disponible
  useEffect(() => {
    const storedRfc = localStorage.getItem("currentRFC");
    console.log("Documents: currentRFC: " + storedRfc);
    const getDocuments = async () => {
      if (storedRfc) {
        setRfc(storedRfc);
        const documents = await filiacionService.getDocsByRFC(storedRfc);
        setDocs(documents);
        console.log("documentos actuales", docs);
      } else if (personaData && personaData.rfc) {
        setRfc(personaData.rfc);
      }
    };
    getDocuments();
  }, [personaData]);

  const handleFileChange = (e) => {
    const { name, files: uploadedFiles } = e.target;
    const docsActuales = { ...docs };
    if (uploadedFiles.length > 0) {
      setFiles((prev) => ({
        ...prev,
        [name]: uploadedFiles[0],
      }));
    }
    delete docsActuales[name];
    setDocs(docsActuales);
  };

  // Función mejorada para avanzar de manera forzada al siguiente paso
  const forceNextStep = () => {
    console.log("Forzando avance al siguiente paso", formWizardRef?.current);
    let success = false;

    // Método 1: Usar formWizardRef directamente
    if (
      formWizardRef &&
      formWizardRef.current &&
      typeof formWizardRef.current.nextTab === "function"
    ) {
      try {
        console.log("Método 1: Usando formWizardRef.current.nextTab()");
        formWizardRef.current.nextTab();
        success = true;
      } catch (err) {
        console.error("Error al usar formWizardRef.current.nextTab()", err);
      }
    }

    // Método 2: Usar onNext callback
    if (!success && typeof onNext === "function") {
      try {
        console.log("Método 2: Usando onNext callback");
        onNext();
        success = true;
      } catch (err) {
        console.error("Error al usar onNext callback", err);
      }
    }

    // Método 3: Buscar y hacer clic en el botón siguiente
    if (!success) {
      try {
        const buttons = document.querySelectorAll("button");
        console.log("Botones encontrados:", buttons.length);

        const nextButtons = Array.from(buttons).filter((btn) => {
          const text = btn.textContent.toLowerCase();
          return (
            text.includes("siguiente") ||
            text.includes("next") ||
            btn.classList.contains("wizard-btn-next")
          );
        });

        console.log("Botones de siguiente encontrados:", nextButtons.length);

        if (nextButtons.length > 0) {
          console.log("Método 3: Forzando click en botón siguiente");
          nextButtons[0].click();
          success = true;
        }
      } catch (err) {
        console.error("Error al forzar click en botón siguiente", err);
      }
    }

    // Método 4: Intentar acceder al FormWizard y llamar a nextTab si existe
    if (!success && window.formWizardInstance) {
      try {
        console.log("Método 4: Usando window.formWizardInstance.nextTab()");
        window.formWizardInstance.nextTab();
        success = true;
      } catch (err) {
        console.error("Error al usar window.formWizardInstance.nextTab()", err);
      }
    }

    // Método 5: Enviar evento personalizado para avanzar
    if (!success) {
      try {
        console.log("Método 5: Enviando evento personalizado 'wizard:next'");
        const event = new CustomEvent("wizard:next");
        document.dispatchEvent(event);
        success = true;
      } catch (err) {
        console.error("Error al enviar evento personalizado", err);
      }
    }

    if (success) {
      console.log("¡Avance exitoso al siguiente paso!");
      return true;
    } else {
      console.warn("No se pudo avanzar al siguiente paso automáticamente");
      return false;
    }
  };

  // Función para mostrar un mensaje de éxito y avanzar
  const showSuccessAndAdvance = async () => {
    // Mostrar mensaje de éxito
    await Swal.fire({
      title: "Éxito",
      text: "Documentos subidos correctamente. Avanzando al siguiente paso...",
      icon: "success",
      timer: 2000,
      timerProgressBar: true,
      showConfirmButton: false,
      didOpen: () => {
        Swal.showLoading();
      },
    });

    // Esperar un momento para que el usuario vea el mensaje
    setTimeout(() => {
      // Intentar avanzar al siguiente paso
      const advanced = forceNextStep();

      // Si no se pudo avanzar automáticamente, mostrar un botón para continuar manualmente
      if (!advanced) {
        Swal.fire({
          title: "Continuar",
          text: "Haga clic en Continuar para avanzar al siguiente paso",
          icon: "info",
          confirmButtonText: "Continuar",
          confirmButtonColor: "#6e1b10",
          allowOutsideClick: false,
        }).then(() => {
          // Intentar avanzar nuevamente cuando el usuario haga clic en Continuar
          if (!forceNextStep()) {
            // Si aún falla, redirigir manualmente a la siguiente URL
            try {
              const currentUrl = window.location.href;
              const nextUrl = currentUrl.replace(/\/paso-\d+/, "/paso-4");
              window.location.href = nextUrl;
            } catch (err) {
              console.error("Error al redirigir:", err);
            }
          }
        });
      }
    }, 2200);
  };

  const handleSubmit = async (e) => {
    e.preventDefault();

    if (!rfc) {
      Swal.fire({
        title: "Error",
        text: "No se ha encontrado el RFC. Intente nuevamente desde el inicio.",
        icon: "error",
        confirmButtonColor: "#6e1b10",
      });
      return;
    }

    setLoading(true);

    try {
      const formData = new FormData();
      formData.append("rfc", rfc);
      Object.entries(files).forEach(([key, file]) => {
        formData.append(key, file);
      });

      const response = await axiosInstance.post(
        `/recursos_humanos/filiacion/saveMultipleDocsFiliacionByRFC`,
        formData
      );
      await showSuccessAndAdvance();
    } catch (error) {
      console.error("Error al subir documentos:", error);
      Swal.fire({
        title: "Error",
        text:
          error.response?.data ||
          "Error al subir los documentos. Intente nuevamente.",
        icon: "error",
        confirmButtonColor: "#6e1b10",
      });
    } finally {
      setLoading(false);
    }
  };

  const handleFile = (fileName) => {
    console.log("Mostrando Imagen");
    const pdfFiliacionURL = `/recursos_humanos/documentos/descargar/${fileName}`;
    const pdfFiliacionResponse = axiosInstance
      .get(pdfFiliacionURL, {
        responseType: "blob",
      })
      .then((response) => {
        // Crear un objeto Blob con el contenido del PDF
        const blob = new Blob([response.data], { type: "application/pdf" });

        // Crear una URL de objeto para el Blob
        const pdfUrl = URL.createObjectURL(blob);

        const result = Swal.fire({
          title: "Filiación guardada exitosamente",
          html: `
          <div>
            <p>Se ha generado la hoja de filiación correctamente.</p>
            <iframe src="${pdfUrl}" style="width: 100%; height: 65vh;"></iframe>
          </div>
        `,
          width: "65vw",
          showCancelButton: true,
          confirmButtonText: "Descargar y continuar",
          cancelButtonText: "Solo continuar",
          allowOutsideClick: false,
        });

        // Si el usuario quiere descargar el PDF
        if (result.isConfirmed) {
          const a = document.createElement("a");
          a.href = pdfUrl;
          a.download = `filiacion_${apiData.rfc}.pdf`;
          document.body.appendChild(a);
          a.click();
          document.body.removeChild(a);
        }

        // Liberar la URL del objeto
        URL.revokeObjectURL(pdfUrl);
      })
      .catch((error) => {
        console.error("Error al obtener el PDF:", error);
      });
  };

  const handleButtonClick = () => {
    fileInputRef.current.click();
  };

  console.log("files:", files);

  return (
    <div className="mt-3">
      {/* Mostrar información de la persona desde el contexto si está disponible */}
      {personaData && personaData.rfc && (
        <Card className="mb-4 shadow-sm border-0">
          <Card.Body className="bg-light">
            <Card.Title className="text-primary border-bottom pb-2 mb-3">
              Información del empleado
            </Card.Title>
            <div className="row">
              <div className="col-md-6">
                <p>
                  <strong>RFC:</strong> {personaData.rfc || "-"}
                </p>
                <p>
                  <strong>Nombre:</strong> {personaData.nombre || "-"}
                </p>
              </div>
              <div className="col-md-6">
                <p>
                  <strong>Teléfono:</strong>{" "}
                  {personaData.contacto?.movil || personaData.telefono || "-"}
                </p>
                <p>
                  <strong>Correo:</strong>{" "}
                  {personaData.contacto?.email ||
                    personaData.correoElectronico ||
                    "-"}
                </p>
              </div>
            </div>
          </Card.Body>
        </Card>
      )}

      <h2 className="text-center mb-3" style={{ color: "#6e1b10" }}>
        Documentos Requeridos
      </h2>
      <p className="text-muted mb-4 text-center">
        Por favor, carga los siguientes documentos en formato PDF. Estos
        documentos son necesarios para completar el proceso de filiación.
      </p>

      <Form onSubmit={handleSubmit}>
        <div className="document-grid mb-4">
          <div className="document-item p-3 mb-3 border rounded shadow-sm d-flex justify-content-between align-items-center">
            <div>
              {!docs.ine ? (
                <Form.Group controlId="docIdentificacion">
                  <Form.Label className="fw-bold mb-2">
                    1. Identificación oficial (INE/IFE, pasaporte, cartilla
                    militar)
                  </Form.Label>
                  {!files.ine ? (
                    <Form.Control
                      type="file"
                      name="ine"
                      onChange={handleFileChange}
                      accept=".pdf,.jpg,.jpeg,.png"
                    />
                  ) : null}

                  {files.ine && (
                    <div
                      className="text-success mt-2 small"
                      disabled={docs.ine}
                    >
                      <Form.Text muted>{files.ine.name}</Form.Text>
                      <i className="fas fa-check-circle"></i> Archivo
                      seleccionado
                    </div>
                  )}
                </Form.Group>
              ) : (
                <>
                  <p className="mb-1">
                    1. Identificación oficial (INE/IFE, pasaporte, cartilla
                    militar)
                  </p>
                  <p className="mb-1">
                    Documento actual: <span>{docs.ine}</span>
                  </p>
                  <p
                    style={{ cursor: "pointer" }}
                    onClick={() => handleFile(docs.ine)}
                  >
                    Mostrar
                  </p>
                </>
              )}
            </div>
            {docs.ine && (
              <div>
                <input
                  id="upload-ine"
                  type="file"
                  name="ine"
                  accept=".pdf,.doc,.docx,.png,.jpg"
                  style={{ display: "none" }}
                  ref={fileInputRef}
                  onChange={handleFileChange}
                />
                <label htmlFor="upload-ine">
                  <IconButton
                    aria-label="editar"
                    color="secondary"
                    size="small"
                    className="me-2"
                    component="span"
                  >
                    <EditIcon />
                  </IconButton>
                </label>

                <IconButton
                  aria-label="borrar"
                  color="error"
                  size="small"
                  onClick={() => handleDelete("ine")}
                >
                  <DeleteIcon />
                </IconButton>
              </div>
            )}
          </div>

          <div className="document-item p-3 mb-3 border rounded shadow-sm d-flex justify-content-between align-items-center">
            <div>
              {!docs.precartilla ? (
                <Form.Group controlId="docPrecartilla">
                  <Form.Label className="fw-bold mb-2">
                    2.-Pre-cartilla militar
                  </Form.Label>
                  {!files.precartilla ? (
                    <Form.Control
                      type="file"
                      name="precartilla"
                      onChange={handleFileChange}
                      accept=".pdf,.jpg,.jpeg,.png"
                    />
                  ) : null}

                  {files.precartilla && (
                    <div className="text-success mt-2 small">
                      <Form.Text muted>{files.precartilla.name}</Form.Text>
                      <i className="fas fa-check-circle"></i> Archivo
                      seleccionado
                    </div>
                  )}
                </Form.Group>
              ) : (
                <>
                  <p className="mb-1">Pre-cartilla militar</p>
                  <p className="mb-1">
                    Documento actual: <span>{docs.precartilla}</span>
                  </p>
                  <p
                    style={{ cursor: "pointer" }}
                    onClick={() => handleFile(docs.precartilla)}
                  >
                    Mostrar
                  </p>
                </>
              )}
            </div>
            {docs.precartilla && (
              <div>
                <input
                  id="upload-precartilla"
                  type="file"
                  name="precartilla"
                  accept=".pdf,.doc,.docx,.png,.jpg"
                  style={{ display: "none" }}
                  ref={fileInputRef}
                  onChange={handleFileChange}
                />
                <label htmlFor="upload-precartilla">
                  <IconButton
                    aria-label="editar"
                    color="secondary"
                    size="small"
                    className="me-2"
                    component="span"
                  >
                    <EditIcon />
                  </IconButton>
                </label>
                <IconButton
                  aria-label="borrar"
                  color="error"
                  size="small"
                  onClick={() => handleDelete("precartilla")}
                >
                  <DeleteIcon />
                </IconButton>
              </div>
            )}
          </div>

          <div className="document-item p-3 mb-3 border rounded shadow-sm d-flex justify-content-between align-items-center">
            <div>
              {!docs.cv ? (
                <Form.Group controlId="docCV">
                  <Form.Label className="fw-bold mb-2">
                    3. Solicitud de Empleo
                  </Form.Label>

                  {!files.cv ? (
                    <Form.Control
                      type="file"
                      name="cv"
                      onChange={handleFileChange}
                      accept=".pdf,.jpg,.jpeg,.png"
                    />
                  ) : null}

                  {files.cv && (
                    <div className="text-success mt-2 small" disabled={docs.cv}>
                      <Form.Text muted>{files.cv.name}</Form.Text>
                      <i className="fas fa-check-circle"></i> Archivo
                      seleccionado
                    </div>
                  )}
                </Form.Group>
              ) : (
                <>
                  <p className="mb-1">
                    3. Currículum Vitae o Solicitud de Empleo
                  </p>
                  <p className="mb-1">
                    Documento actual: <span>{docs.cv}</span>
                  </p>
                  <p
                    style={{ cursor: "pointer" }}
                    onClick={() => handleFile(docs.cv)}
                  >
                    Mostrar
                  </p>
                </>
              )}
            </div>
            {docs.cv && (
              <div>
                <input
                  id="upload-cv"
                  type="file"
                  name="cv"
                  accept=".pdf,.doc,.docx,.png,.jpg"
                  style={{ display: "none" }}
                  ref={fileInputRef}
                  onChange={handleFileChange}
                />
                <label htmlFor="upload-cv">
                  <IconButton
                    aria-label="editar"
                    color="secondary"
                    size="small"
                    className="me-2"
                    component="span"
                  >
                    <EditIcon />
                  </IconButton>
                </label>
                <IconButton
                  aria-label="borrar"
                  color="error"
                  size="small"
                  onClick={() => handleDelete("cv")}
                >
                  <DeleteIcon />
                </IconButton>
              </div>
            )}
          </div>

          <div className="document-item p-3 mb-3 border rounded shadow-sm d-flex justify-content-between align-items-center">
            <div>
              {!docs.acta ? (
                <Form.Group controlId="docActaNacimiento">
                  <Form.Label className="fw-bold mb-2">
                    4. Acta de nacimiento del empleado
                  </Form.Label>
                  {!files.acta ? (
                    <Form.Control
                      type="file"
                      name="acta"
                      onChange={handleFileChange}
                      accept=".pdf,.jpg,.jpeg,.png"
                    />
                  ) : null}

                  {files.acta && (
                    <div
                      className="text-success mt-2 small"
                      disabled={docs.acta}
                    >
                      <Form.Text muted>{files.acta.name}</Form.Text>
                      <i className="fas fa-check-circle"></i> Archivo
                      seleccionado
                    </div>
                  )}
                </Form.Group>
              ) : (
                <>
                  <p className="mb-1">4. Acta de nacimiento del empleado</p>
                  <p className="mb-1">
                    Documento actual: <span>{docs.acta}</span>
                  </p>
                  <p
                    style={{ cursor: "pointer" }}
                    onClick={() => handleFile(docs.acta)}
                  >
                    Mostrar
                  </p>
                </>
              )}
            </div>
            {docs.acta && (
              <div>
                <input
                  id="upload-acta"
                  type="file"
                  name="acta"
                  accept=".pdf,.doc,.docx,.png,.jpg"
                  style={{ display: "none" }}
                  ref={fileInputRef}
                  onChange={handleFileChange}
                />
                <label htmlFor="upload-acta">
                  <IconButton
                    aria-label="editar"
                    color="secondary"
                    size="small"
                    className="me-2"
                    component="span"
                  >
                    <EditIcon />
                  </IconButton>
                </label>
                <IconButton
                  aria-label="borrar"
                  color="error"
                  size="small"
                  onClick={() => handleDelete("acta")}
                >
                  <DeleteIcon />
                </IconButton>
              </div>
            )}
          </div>

          <div className="document-item p-3 mb-3 border rounded shadow-sm d-flex justify-content-between align-items-center">
            <div>
              {!docs.curp ? (
                <Form.Group controlId="docCURP">
                  <Form.Label className="fw-bold mb-2">
                    5. CURP del empleado
                  </Form.Label>
                  {!files.curp ? (
                    <Form.Control
                      type="file"
                      name="curp"
                      onChange={handleFileChange}
                      accept=".pdf,.jpg,.jpeg,.png"
                    />
                  ) : null}

                  {files.curp && (
                    <div
                      className="text-success mt-2 small"
                      disabled={docs.curp}
                    >
                      <Form.Text muted>{files.curp.name}</Form.Text>
                      <i className="fas fa-check-circle"></i> Archivo
                      seleccionado
                    </div>
                  )}
                </Form.Group>
              ) : (
                <>
                  <p className="mb-1">5. CURP del empleado</p>
                  <p className="mb-1">
                    Documento actual: <span>{docs.curp}</span>
                  </p>
                  <p
                    style={{ cursor: "pointer" }}
                    onClick={() => handleFile(docs.curp)}
                  >
                    Mostrar
                  </p>
                </>
              )}
            </div>
            {docs.curp && (
              <div>
                <input
                  id="upload-curp"
                  type="file"
                  name="curp"
                  accept=".pdf,.doc,.docx,.png,.jpg"
                  style={{ display: "none" }}
                  ref={fileInputRef}
                  onChange={handleFileChange}
                />
                <label htmlFor="upload-curp">
                  <IconButton
                    aria-label="editar"
                    color="secondary"
                    size="small"
                    className="me-2"
                    component="span"
                  >
                    <EditIcon />
                  </IconButton>
                </label>
                <IconButton
                  aria-label="borrar"
                  color="error"
                  size="small"
                  onClick={() => handleDelete("curp")}
                >
                  <DeleteIcon />
                </IconButton>
              </div>
            )}
          </div>

          <div className="document-item p-3 mb-3 border rounded shadow-sm d-flex justify-content-between align-items-center">
            <div>
              {!docs.constancia ? (
                <Form.Group controlId="docConstanciaFiscal">
                  <Form.Label className="fw-bold mb-2">
                    6. Constancia de Situación Fiscal (SAT, antigüedad &lt;= 6
                    meses)
                  </Form.Label>
                  {!files.constancia ? (
                    <Form.Control
                      type="file"
                      name="constancia"
                      onChange={handleFileChange}
                      accept=".pdf,.jpg,.jpeg,.png"
                    />
                  ) : null}
                  {files.constancia && (
                    <div className="text-success mt-2 small">
                      <i className="fas fa-check-circle"></i> Archivo
                      seleccionado
                    </div>
                  )}
                </Form.Group>
              ) : (
                <>
                  <p className="mb-1">
                    6. Constancia de Situación Fiscal (SAT, antigüedad &lt;= 6
                    meses)
                  </p>
                  <p className="mb-1">
                    Documento actual: <span>{docs.constancia}</span>
                  </p>
                  <p
                    style={{ cursor: "pointer" }}
                    onClick={() => handleFile(docs.constancia)}
                  >
                    Mostrar
                  </p>
                </>
              )}
            </div>
            {docs.constancia && (
              <div>
                <input
                  id="upload-constancia"
                  type="file"
                  name="constancia"
                  accept=".pdf,.doc,.docx,.png,.jpg"
                  style={{ display: "none" }}
                  ref={fileInputRef}
                  onChange={handleFileChange}
                />
                <label htmlFor="upload-constancia">
                  <IconButton
                    aria-label="editar"
                    color="secondary"
                    size="small"
                    className="me-2"
                    component="span"
                  >
                    <EditIcon />
                  </IconButton>
                </label>
                <IconButton
                  aria-label="borrar"
                  color="error"
                  size="small"
                  onClick={() => handleDelete("constancia")}
                >
                  <DeleteIcon />
                </IconButton>
              </div>
            )}
          </div>

          <div className="document-item p-3 mb-3 border rounded shadow-sm d-flex justify-content-between align-items-center">
            <div>
              {!docs.nss ? (
                <Form.Group controlId="docIMSS">
                  <Form.Label className="fw-bold mb-2">
                    7. Número de afiliación ante el IMSS
                  </Form.Label>
                  {!files.nss ? (
                    <Form.Control
                      type="file"
                      name="nss"
                      onChange={handleFileChange}
                      accept=".pdf,.jpg,.jpeg,.png"
                      ref={fileInputRef}
                    />
                  ) : null}
                  {files.nss && (
                    <div className="text-success mt-2 small">
                      <Form.Text muted>{files.nss.name}</Form.Text>
                      <i className="fas fa-check-circle"></i> Archivo
                      seleccionado
                    </div>
                  )}
                </Form.Group>
              ) : (
                <>
                  <p className="mb-1">7. Número de afiliación ante el IMSS </p>
                  <p className="mb-1">
                    Documento actual: <span>{docs.nss}</span>
                  </p>
                  <p
                    style={{ cursor: "pointer" }}
                    onClick={() => handleFile(docs.nss)}
                  >
                    Mostrar
                  </p>
                </>
              )}
            </div>
            {docs.nss && (
              <div>
                <input
                  id="upload-nss"
                  type="file"
                  name="nss"
                  accept=".pdf,.doc,.docx,.png,.jpg"
                  style={{ display: "none" }}
                  ref={fileInputRef}
                  onChange={handleFileChange}
                />
                <label htmlFor="upload-nss">
                  <IconButton
                    aria-label="editar"
                    color="secondary"
                    size="small"
                    className="me-2"
                    component="span"
                  >
                    <EditIcon />
                  </IconButton>
                </label>
                <IconButton
                  aria-label="borrar"
                  color="error"
                  size="small"
                  onClick={() => handleDelete("nss")}
                >
                  <DeleteIcon />
                </IconButton>
              </div>
            )}
          </div>

          <div className="document-item p-3 mb-3 border rounded shadow-sm d-flex justify-content-between align-items-center">
            <div>
              {!docs.domicilio ? (
                <Form.Group controlId="docDomicilio">
                  <Form.Label className="fw-bold mb-2">
                    8. Comprobante de domicilio reciente
                  </Form.Label>
                  {!files.domicilio ? (
                    <Form.Control
                      type="file"
                      name="domicilio"
                      onChange={handleFileChange}
                      accept=".pdf,.jpg,.jpeg,.png"
                      ref={fileInputRef}
                    />
                  ) : null}
                  {files.domicilio && (
                    <div className="text-success mt-2 small">
                      <Form.Text muted>{files.domicilio.name}</Form.Text>
                      <i className="fas fa-check-circle"></i> Archivo
                      seleccionado
                    </div>
                  )}
                </Form.Group>
              ) : (
                <>
                  <p className="mb-1">8. Comprobante de domicilio reciente</p>
                  <p className="mb-1">
                    Documento actual: <span>{docs.domicilio}</span>
                  </p>
                  <p
                    style={{ cursor: "pointer" }}
                    onClick={() => handleFile(docs.domicilio)}
                  >
                    Mostrar
                  </p>
                </>
              )}
            </div>
            {docs.domicilio && (
              <div>
                <input
                  id="upload-domicilio"
                  type="file"
                  name="domicilio"
                  accept=".pdf,.doc,.docx,.png,.jpg"
                  style={{ display: "none" }}
                  ref={fileInputRef}
                  onChange={handleFileChange}
                />
                <label htmlFor="upload-domicilio">
                  <IconButton
                    aria-label="editar"
                    color="secondary"
                    size="small"
                    className="me-2"
                    component="span"
                  >
                    <EditIcon />
                  </IconButton>
                </label>
                <IconButton
                  aria-label="borrar"
                  color="error"
                  size="small"
                  onClick={() => handleDelete("domicilio")}
                >
                  <DeleteIcon />
                </IconButton>
              </div>
            )}
          </div>

          <div className="document-item p-3 mb-3 border rounded shadow-sm d-flex justify-content-between align-items-center">
            <div>
              {!docs.referencia ? (
                <Form.Group controlId="docReferencia">
                  <Form.Label className="fw-bold mb-2">
                    9. Carta de referencia laboral o personal
                  </Form.Label>
                  {!files.referencia ? (
                    <Form.Control
                      type="file"
                      name="referencia"
                      onChange={handleFileChange}
                      accept=".pdf,.jpg,.jpeg,.png"
                    />
                  ) : null}
                  {files.referencia && (
                    <div
                      className="text-success mt-2 small"
                      disabled={docs.referencia}
                    >
                      <Form.Text muted>{files.referencia.name}</Form.Text>
                      <i className="fas fa-check-circle"></i> Archivo
                      seleccionado
                    </div>
                  )}
                </Form.Group>
              ) : (
                <>
                  <p className="mb-1">
                    9. Carta de referencia laboral o personal
                  </p>
                  <p className="mb-1">
                    Documento actual: <span>{docs.referencia}</span>
                  </p>
                  <p
                    style={{ cursor: "pointer" }}
                    onClick={() => handleFile(docs.referencia)}
                  >
                    Mostrar
                  </p>
                </>
              )}
            </div>
            {docs.referencia && (
              <div>
                <input
                  id="upload-referencia"
                  type="file"
                  name="referencia"
                  accept=".pdf,.doc,.docx,.png,.jpg"
                  style={{ display: "none" }}
                  ref={fileInputRef}
                  onChange={handleFileChange}
                />
                <label htmlFor="upload-referencia">
                  <IconButton
                    aria-label="editar"
                    color="secondary"
                    size="small"
                    className="me-2"
                    component="span"
                  >
                    <EditIcon />
                  </IconButton>
                </label>
                <IconButton
                  aria-label="borrar"
                  color="error"
                  size="small"
                  onClick={() => handleDelete("referencia")}
                >
                  <DeleteIcon />
                </IconButton>
              </div>
            )}
          </div>

          <div className="document-item p-3 mb-3 border rounded shadow-sm d-flex justify-content-between align-items-center">
            <div>
              {!docs.rfc ? (
                <Form.Group controlId="docRFC">
                  <Form.Label className="fw-bold mb-2">
                    10. Registro Federal de Contribuyentes (docRFC)
                  </Form.Label>
                  {!files.docRFC ? (
                    <Form.Control
                      type="file"
                      name="docRFC"
                      onChange={handleFileChange}
                      accept=".pdf,.jpg,.jpeg,.png"
                    />
                  ) : null}
                  {files.docRFC && (
                    <div
                      className="text-success mt-2 small"
                      disabled={docs.rfc}
                    >
                      <Form.Text muted>{files.docRFC.name}</Form.Text>
                      <i className="fas fa-check-circle"></i> Archivo
                      seleccionado
                    </div>
                  )}
                </Form.Group>
              ) : (
                <>
                  <p className="mb-1">
                    10. Registro Federal de Contribuyentes (RFC)
                  </p>
                  <p className="mb-1">
                    Documento actual: <span>{docs.rfc}</span>
                  </p>
                  <p
                    style={{ cursor: "pointer" }}
                    onClick={() => handleFile(docs.rfc)}
                  >
                    Mostrar
                  </p>
                </>
              )}
            </div>
            {docs.rfc && (
              <div>
                <input
                  id="upload-rfc"
                  type="file"
                  name="docRFC"
                  accept=".pdf,.doc,.docx,.png,.jpg"
                  style={{ display: "none" }}
                  ref={fileInputRef}
                  onChange={handleFileChange}
                />
                <label htmlFor="upload-rfc">
                  <IconButton
                    aria-label="editar"
                    color="secondary"
                    size="small"
                    className="me-2"
                    component="span"
                  >
                    <EditIcon />
                  </IconButton>
                </label>
                <IconButton
                  aria-label="borrar"
                  color="error"
                  size="small"
                  onClick={() => handleDelete("rfc")}
                >
                  <DeleteIcon />
                </IconButton>
              </div>
            )}
          </div>

          <div className="document-item p-3 mb-3 border rounded shadow-sm d-flex justify-content-between align-items-center">
            <div>
              {!docs.banco ? (
                <Form.Group controlId="docBanco">
                  <Form.Label className="fw-bold mb-2">
                    11. Comprobante de cuenta bancaria (Estado de cuenta o
                    tarjeta)
                  </Form.Label>
                  {!files.banco ? (
                    <Form.Control
                      type="file"
                      name="banco"
                      onChange={handleFileChange}
                      accept=".pdf,.jpg,.jpeg,.png"
                    />
                  ) : null}
                  {files.banco && (
                    <div
                      className="text-success mt-2 small"
                      disabled={docs.banco}
                    >
                      <Form.Text muted>{files.banco.name}</Form.Text>
                      <i className="fas fa-check-circle"></i> Archivo
                      seleccionado
                    </div>
                  )}
                </Form.Group>
              ) : (
                <>
                  <p className="mb-1">
                    11. Comprobante de cuenta bancaria (Estado de cuenta o
                    tarjeta)
                  </p>
                  <p className="mb-1">
                    Documento actual: <span>{docs.banco}</span>
                  </p>
                  <p
                    style={{ cursor: "pointer" }}
                    onClick={() => handleFile(docs.banco)}
                  >
                    Mostrar
                  </p>
                </>
              )}
            </div>
            {docs.banco && (
              <div>
                <input
                  id="upload-banco"
                  type="file"
                  name="banco"
                  accept=".pdf,.doc,.docx,.png,.jpg"
                  style={{ display: "none" }}
                  ref={fileInputRef}
                  onChange={handleFileChange}
                />
                <label htmlFor="upload-banco">
                  <IconButton
                    aria-label="editar"
                    color="secondary"
                    size="small"
                    className="me-2"
                    component="span"
                  >
                    <EditIcon />
                  </IconButton>
                </label>
                <IconButton
                  aria-label="borrar"
                  color="error"
                  size="small"
                  onClick={() => handleDelete("banco")}
                >
                  <DeleteIcon />
                </IconButton>
              </div>
            )}
          </div>
        </div>

        <div className="d-flex justify-content-end mt-4 mb-5">
          <div
            style={{
              border: "1px solid #D1D5DB",
              borderRadius: "0.375rem",
              padding: "1rem",
              maxHeight: "12rem",
              overflowY: "auto",
              alignSelf: "flex-start",
            }}
          >
            {Object.entries(files).map(([key, file]) => (
              <p
                key={key}
                style={{ marginBottom: "0.5rem", wordBreak: "break-word" }}
              >
                <span style={{ fontWeight: "600" }}>{key.toUpperCase()}:</span>{" "}
                {file.name}
              </p>
            ))}
          </div>

          <Button
            variant="primary"
            type="submit"
            onClick={handleSubmit}
            disabled={loading}
            className="px-4 btn-custom-primary shadow"
            style={{ backgroundColor: "#6e1b10", borderColor: "#6e1b10" }}
          >
            {loading ? (
              <>
                <Spinner
                  as="span"
                  animation="border"
                  size="sm"
                  role="status"
                  aria-hidden="true"
                  className="me-2"
                />
                Subiendo...
              </>
            ) : (
              "Subir Documentos y Continuar"
            )}
          </Button>
        </div>
      </Form>
      <style jsx>{`
        .document-grid {
          display: grid;
          grid-template-columns: repeat(auto-fill, minmax(350px, 1fr));
          gap: 20px;
        }

        .document-item {
          background-color: #fcfcfc;
          transition: all 0.3s ease;
          border-color: #e0e0e0;
        }

        .document-item:hover {
          background-color: #f9f9f9;
          box-shadow: 0 0.5rem 1rem rgba(0, 0, 0, 0.15) !important;
          border-color: #d0d0d0;
        }

        .document-item .form-control {
          border-color: #ced4da;
          transition: border-color 0.3s;
        }

        .document-item .form-control:focus {
          border-color: #6e1b10;
          box-shadow: 0 0 0 0.25rem rgba(110, 27, 16, 0.25);
        }

        .document-item .form-label {
          color: #333;
        }

        .btn-custom-primary {
          background-color: #6e1b10 !important;
          border-color: #6e1b10 !important;
          transition: all 0.3s ease;
        }

        .btn-custom-primary:hover {
          background-color: #8a2213 !important;
          border-color: #8a2213 !important;
          transform: translateY(-2px);
        }
      `}</style>

      {/* <ModuloModal
        isOpen={mostrarPdf}
        onClose={() => setMostrarPdf(false)}
        confirmText="Descargar PDF"
        pdfPath={"../../../../../api/recursos_humanos/src/AAHF000928NB7_INE.pdf"} // Pasamos la ruta pública del archivo
      /> */}
    </div>
  );
}
