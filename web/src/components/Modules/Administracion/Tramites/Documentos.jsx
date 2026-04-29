import { useState, useRef, useEffect } from "react";
import {
  Row,
  Col,
  Alert,
  Button,
  Form,
  Spinner,
  ProgressBar,
} from "react-bootstrap";
import Swal from "sweetalert2";
import { loadHook as loadState } from "@utils/lattice-design";
import Card from "@utilitiesComponents/card/Card";
import FormField from "@common/FormField";
import FileInput from "@common/FileInput";
import FileCard from "@common/FileCard";
import NoteSection from "@common/NoteSection";
import DocumentService from "@services/document.service";
import NoteService from "@services/note.service";
import { usePermission } from "@hooks/usePermission";
import ParametrosService from "@services/parametros.service";
import { usePermissionScreens } from "@hooks/usePermissionScreens";
import { PANTALLAS } from "@utils/constantes-sistema/pantallas";
import { MdInfoOutline } from "react-icons/md";
import { IoDocumentTextOutline } from "react-icons/io5";
import {
  FaArrowDown,
  FaCircleCheck,
  FaTrash,
} from "react-icons/fa6";
import {
  FaCheckCircle,
  FaExclamationTriangle,
} from "react-icons/fa";
import {
  BsCheckCircleFill,
  BsCloudCheck,
  BsCloudCheckFill,
} from "react-icons/bs";
import { Divider } from "@mui/material";
import { IoIosArrowDown } from "react-icons/io";

const Documentos = ({
  tiposDeDocumentos,
  title,
  tipoNotaId,
}) => {
  const { can, isReady } = usePermission();
  const [verDocumento, setVerDocumento] = useState(false);
  const [upload, setUpload] = useState(false);
  const [selectedOption, setSelectedOption] =
    useState(null);
  const [selectOptions, setSelectOptions] = useState([]);
  const [documents, setDocuments] = useState([]);
  const [currentFile, setCurrentFile] = useState(null);
  const fileInputRef = useRef(null);
  const [notes, setNotes] = useState([]);
  const [usuarioSIAPSEZ] = loadState("useUsuario");
  const [isLoading, setIsLoading] = loadState("useLoader");
  const rfc = localStorage.getItem("currentRfc");
  const personaData = JSON.parse(
    localStorage.getItem("personaData")
  );
  const [uploadType, setUploadType] = useState("documento");
  const [selectedFiles, setSelectedFiles] = useState(null);
  const [uploadProgress, setUploadProgress] = useState({
    overall: null,
    limit: null,
  });
  const [invalidFiles, setInvalidFiles] = useState(null);

  usePermissionScreens([
    PANTALLAS.CARGAR_DOCUMENTO_FILIACION,
    PANTALLAS.CARGAR_DOCUMENTO_FUP,
  ]);

  const fetchData = async () => {
    setIsLoading(true);
    const docs =
      await DocumentService.getDocumentsByIdTramite(
        personaData.idEmpleado,
        personaData.tramiteId
      );
    const notes = await NoteService.getFiltredNotes(
      personaData.idEmpleado,
      personaData.tramiteId,
      tipoNotaId
    );
    const tipoDocumentoIds = tiposDeDocumentos.map(
      (td) => td.id
    );
    const docsFiltered = docs.filter((doc) =>
      tipoDocumentoIds.includes(doc.tipoDocumentoId)
    );
    const docsWithFiles = await Promise.all(
      docsFiltered.map(async (doc) => {
        try {
          const file = await getDocument(doc.id);
          return { ...doc, file, tipoNotaId: tipoNotaId };
        } catch (e) {
          console.error(
            `Error al cargar archivo de doc ${doc.id}`,
            e
          );
          return { ...doc, file: null };
        }
      })
    );

    const docTypesUsed = docsWithFiles.map(
      (doc) => doc.tipoDocumentoId
    );
    const availableOptions = tiposDeDocumentos.filter(
      (tipo) => !docTypesUsed.includes(tipo.id)
    );
    console.log("availableOptions", availableOptions);
    const selectOptions = availableOptions.map((d) => ({
      value: d.id,
      label: d.nombreDocumento,
    }));
    setNotes(notes);
    setSelectOptions(selectOptions);
    setDocuments(docsWithFiles);
    setSelectedOption(null);
    setCurrentFile(null);
    setIsLoading(false);
  };

  const handleSaveDocument = async (file) => {
    const sizeParam =
      await ParametrosService.getParametroById(15);
    const maxFileSize =
      parseFloat(sizeParam.valor_parametro) * 1024 * 1024;

    if (file.size > maxFileSize) {
      await Swal.fire({
        title: "Archivo demasiado grande",
        text: `El archivo debe pesar menos de ${sizeParam.valor_parametro}MB.`,
        icon: "warning",
        confirmButtonText: "Aceptar",
      });
      return;
    }

    const result = await Swal.fire({
      title: "¿Guardar documento?",
      text: "Verifica que la información sea correcta antes de guardar.",
      icon: "question",
      showCancelButton: true,
      confirmButtonText: "Guardar",
      cancelButtonText: "Cancelar",
      confirmButtonColor: "#007bff",
      cancelButtonColor: "#6c757d",
    });

    if (result.isConfirmed) {
      try {
        const formData = new FormData();
        console.log(personaData);
        formData.append("file", file);
        formData.append("rfc", rfc);
        formData.append(
          "id_tramite_empleado",
          personaData.tramiteId
        );
        formData.append(
          "tipo_documento_id",
          selectedOption
        );
        formData.append(
          "id_registro_empleado",
          personaData.idEmpleado
        );

        await DocumentService.saveDocument(formData);
        await fetchData();
        setSelectedOption(null);
        setCurrentFile(null);
        await Swal.fire({
          title: "Guardado",
          text: "El documento se ha guardado correctamente.",
          icon: "success",
          confirmButtonText: "Aceptar",
        });
      } catch (error) {
        await Swal.fire({
          title: "Error",
          text: "Ocurrió un error al guardar el documento.",
          icon: "error",
          confirmButtonText: "Aceptar",
        });
      }
    }
  };

  const handleEditDocument = async (file) => {
    const sizeParam =
      await ParametrosService.getParametroById(15);
    const maxFileSize =
      parseFloat(sizeParam.valor_parametro) * 1024 * 1024;

    if (file.size > maxFileSize) {
      await Swal.fire({
        title: "Archivo demasiado grande",
        text: `El archivo debe pesar menos de ${sizeParam.valor_parametro}MB.`,
        icon: "warning",
        confirmButtonText: "Aceptar",
      });
      return;
    }

    const result = await Swal.fire({
      title: "¿Editar documento?",
      text: "Los cambios se aplicarán inmediatamente.",
      icon: "question",
      showCancelButton: true,
      confirmButtonText: "Editar",
      cancelButtonText: "Cancelar",
      confirmButtonColor: "#ffc107",
      cancelButtonColor: "#6c757d",
    });

    if (result.isConfirmed) {
      try {
        const formData = new FormData();
        formData.append("file", file);
        formData.append("rfc", rfc);

        await DocumentService.editDocument(
          personaData.idEmpleado,
          personaData.tramiteId,
          selectedOption,
          formData
        );
        await fetchData();
        await Swal.fire({
          title: "Editado",
          text: "El documento se ha editado correctamente.",
          icon: "success",
          confirmButtonText: "Aceptar",
        });
      } catch (error) {
        await Swal.fire({
          title: "Error",
          text: "No se pudo editar el documento.",
          icon: "error",
          confirmButtonText: "Aceptar",
        });
      }
    }
  };

  const handleReplaceDocument = (idTipoDocumento, file) => {
    const docType = tiposDeDocumentos.find(
      (d) => d.id === idTipoDocumento
    );
    setSelectOptions((prevData) => [
      ...prevData,
      { value: docType.id, label: docType.nombreDocumento },
    ]);
    setSelectedOption(idTipoDocumento);
    setCurrentFile(file);
    setDocuments((prevData) =>
      prevData.filter((item) => item.id !== file.id)
    );
    // setReplaceIndex(index);
    // fileInputRef.current.click();
  };

  const handleRejectDocument = async (
    idEmpleado,
    idTramite,
    idTipoDocumento,
    tipoDocumentoNombre
  ) => {
    const firstConfirmation = await Swal.fire({
      title: "¿Rechazar documento?",
      text: "Esta acción eliminará el documento y requerirá un nuevo archivo.",
      icon: "warning",
      showCancelButton: true,
      confirmButtonText: "Sí, rechazar",
      cancelButtonText: "Cancelar",
    });

    if (!firstConfirmation.isConfirmed) return;

    const reasonPrompt = await Swal.fire({
      title: "Motivo del rechazo",
      input: "text",
      inputLabel: "Por favor, indica el motivo del rechazo",
      inputPlaceholder: "Escribe el motivo aquí...",
      showCancelButton: true,
      confirmButtonText: "Rechazar",
      cancelButtonText: "Cancelar",
      inputAttributes: {
        autocomplete: "off",
      },
      didOpen: () => {
        const input = Swal.getInput();
        input.addEventListener("input", (e) => {
          e.target.value = e.target.value.replace(/:/g, "");
        });
      },
      inputValidator: (value) => {
        if (!value) return "Debes escribir un motivo.";
        if (value.includes(":"))
          return "No se permite el uso de dos puntos (:)";
      },
    });

    if (!reasonPrompt.isConfirmed) return;
    let reason =
      tipoDocumentoNombre +
      " Rechazado: " +
      reasonPrompt.value;

    await DocumentService.deleteDocument(
      idEmpleado,
      idTramite,
      idTipoDocumento
    );

    const noteResponse = await NoteService.createNote({
      tipoNotaId: tipoNotaId,
      tramiteEmpleadoId: idTramite,
      descripcion: reason,
      usuarioCreacionId: usuarioSIAPSEZ.id,
      revisada: false,
      usuarioRevisionId: null,
    });

    await fetchData();

    Swal.fire({
      title: "Documento rechazado",
      text: "El documento fue rechazado correctamente.",
      icon: "success",
      timer: 2000,
      showConfirmButton: false,
    });
  };

  const getDocument = async (id) => {
    const file = await DocumentService.getDocumentById(id);
    return file;
  };

  useEffect(() => {
    fetchData();
  }, []);

  useEffect(() => {
    // if (isReady) {
    if (tipoNotaId == 1) {
      can("Ver Documento Filiacion")
        ? setVerDocumento(true)
        : setVerDocumento(false);
      can("Cargar Documento Filiacion")
        ? setUpload(true)
        : setUpload(false);
    } else {
      can("Ver Documento Tramites")
        ? setVerDocumento(true)
        : setVerDocumento(false);
      can("Cargar Documento Tramites")
        ? setUpload(true)
        : setUpload(false);
    }
    // }
  }, [can, tipoNotaId]);

  const handleFolderSelection = (e) => {
    const files = e.target.files;
    const filesArr = [];
    const invalidFiles = [];
    console.log(files);

    if (files && files.length > 0) {
      for (let i = 0; i < files.length; i++) {
        let docType = null;
        const fileName = files[i].name;
        const fileNumber =
          Number(fileName.split("_")[0]) || false;
        // console.log(
        //   "fileInfo",
        //   fileNumber,
        //   fileName,
        //   typeof fileNumber,
        //   // selectOptions
        // );
        if (
          typeof fileNumber !== "number" ||
          !fileName.includes(".pdf")
        ) {
          invalidFiles.push({
            fileName,
            reason: "No es un archivo PDF",
            file: files[i],
          });
          continue;
          // console.log("Invalid file", fileName);
        } else {
          docType = selectOptions.find(
            (doc) => doc.value === fileNumber
          );
          if (!docType) {
            invalidFiles.push({
              fileName,
              reason: "No es un tipo de documento válido",
              file: files[i],
            });
            continue;
          }
        }
        // console.log("docType", docType.label);
        // console.log("docType", selectOptions);

        const fileObj = {
          name: fileName,
          uploaded: null,
          file: files[i],
          docLabel: docType.label,
          docType: docType.value,
        };
        filesArr.push(fileObj);
        // console.log(fileObj);
      }
      setSelectedFiles(filesArr);
      setInvalidFiles(invalidFiles);
    }
  };

  const handleUploadFolder = async (
    uploadedFiles,
    limit
  ) => {
    // console.log("limit", limit);
    setUploadProgress({
      limit: limit,
      overall: 0,
    });
    setSelectedFiles(uploadedFiles);

    console.log("uploadedFiles", uploadedFiles);

    let payload = uploadedFiles.map((file) => {
      const formData = new FormData();
      formData.append("file", file.file);
      formData.append("rfc", rfc);
      formData.append(
        "id_tramite_empleado",
        personaData.tramiteId
      );
      formData.append("tipo_documento_id", file.docType);
      formData.append(
        "id_registro_empleado",
        personaData.idEmpleado
      );
      console.log("doctype on upload folder", file.docType);
      return formData;
    });
    console.log("Payload", payload);
    // return;
    const batch = payload.map((formData, idx) => {
      return DocumentService.saveDocument(formData).then(
        (response) => {
          // return response;
          let updatedFile = uploadedFiles[idx];
          updatedFile.uploaded = true;
          uploadedFiles[idx] = updatedFile;
          setSelectedFiles(uploadedFiles);

          const overall = (100 / limit) * (idx + 1);
          setUploadProgress({
            ...uploadProgress,
            overall: overall,
          });
          console.log("Promise Response", response);
        }
      );
    });
    Promise.all(batch).then((responses) => {
      console.log("All Responses", responses);
      setUploadProgress({
        ...uploadProgress,
        overall: 99,
      });
      setTimeout(() => {
        setUploadProgress({
          ...uploadProgress,
          overall: 100,
        });
        fetchData();
      }, 500);
    });
    console.log("payload", payload);
  };

  return (
    <>
      <Card title={title}>
        <div className="w-90 mt-3 mx-auto">
          {selectOptions && (
            <InfoView documentos={selectOptions} />
          )}

          <div
            className="d-grid gap-5 w-100 my-5"
            style={{ gridTemplateColumns: "1fr 1fr" }}
          >
            <div>
              <UploadToggler
                uploadType={uploadType}
                setUploadType={setUploadType}
              />

              {upload && uploadType === "documento" && (
                <div className="d-flex flex-column align-items-start w-100">
                  <div className="w-100">
                    <p className="mb-2 text-start">
                      {"Tipo de documento:"}
                    </p>
                    <FormField
                      type="select"
                      // placeholder="Selecciona un documento"
                      options={selectOptions}
                      // label="Subir Documento"
                      className="w-100"
                      value={selectedOption || ""}
                      onChange={(e) =>
                        setSelectedOption(e.target.value)
                      }
                    />
                  </div>

                  {selectedOption && (
                    <div className="w-100">
                      <FileInput
                        className="w-100"
                        currentFile={currentFile}
                        onSave={(file) => {
                          currentFile
                            ? handleEditDocument(file)
                            : handleSaveDocument(file);
                        }}
                        onCancel={() => {
                          setSelectedOption(null);
                          setCurrentFile(null);
                          fetchData();
                        }}
                      />
                    </div>
                  )}

                  <input
                    type="file"
                    ref={fileInputRef}
                    style={{ display: "none" }}
                    onChange={(e) => {
                      if (e.target.files.length > 0) {
                        handleSaveDocument(
                          e.target.files[0]
                        );
                      }
                    }}
                  />
                </div>
              )}

              {upload && uploadType === "carpeta" && (
                <FolderUploader
                  handleFolderSelection={
                    handleFolderSelection
                  }
                  handleUploadFolder={handleUploadFolder}
                  selectedFiles={selectedFiles}
                  setSelectedFiles={setSelectedFiles}
                  uploadProgress={uploadProgress}
                  setUploadProgress={setUploadProgress}
                  documentos={selectOptions}
                  invalidFiles={invalidFiles}
                />
              )}
            </div>

            <NoteSection
              notes={notes}
              setNotes={setNotes}
              tipoNotaId={tipoNotaId}
            />
          </div>

          {documents.length > 0 && verDocumento && (
            <>
              <CustomDivider />
              <div>
                <p className="fs-4 fw-bold">
                  {"Documentos Guardados"}
                </p>
                {!documents ||
                  (documents.length === 0 && (
                    <div className="my-4">
                      <p className="text-muted fs-9">
                        {"Aún no hay documentos guardados"}
                      </p>
                    </div>
                  ))}
              </div>
              <div className="mt-5 mb-4 w-100">
                <Row className="g-3">
                  {Array.from({
                    length: Math.max(3, documents.length),
                  }).map((_, idx) => {
                    const doc = documents[idx];
                    if (doc) {
                      const docType =
                        tiposDeDocumentos.find(
                          (e) =>
                            e.id === doc.tipoDocumentoId
                        );
                      return (
                        <Col
                          key={idx}
                          md={6}
                          xl={4}
                        >
                          <FileCard
                            file={doc}
                            documentType={
                              docType?.nombreDocumento || ""
                            }
                            onReplace={() =>
                              handleReplaceDocument(
                                doc.tipoDocumentoId,
                                doc
                              )
                            }
                            onDelete={async () =>
                              fetchData()
                            }
                            onValidate={async () =>
                              fetchData()
                            }
                            onReject={() => {
                              handleRejectDocument(
                                doc.idRegistroEmpleado,
                                doc.idTramiteEmpleado,
                                doc.tipoDocumentoId,
                                docType.nombreDocumento
                              );
                            }}
                          />
                        </Col>
                      );
                    } else {
                      return (
                        <Col
                          key={idx}
                          md={6}
                          xl={4}
                        >
                          <div style={{ height: "100%" }} />
                        </Col>
                      );
                    }
                  })}
                </Row>
              </div>
            </>
          )}
        </div>
      </Card>
    </>
  );
};

function InfoView() {
  return (
    <Alert
      variant="warning"
      className="mb-5 w-75 m-auto"
    >
      <div className="d-flex justify-content-center">
        <MdInfoOutline
          style={{
            fontSize: "1.5rem",
          }}
        />
        <p className="text-muted m-0">
          {"Por favor, carga los siguientes documentos en "}
          <b>{"formato PDF"}</b>.
          {
            " Estos documentos son necesarios para completar este proceso."
          }
        </p>
      </div>
    </Alert>
  );
}

function UploadToggler({ uploadType, setUploadType }) {
  const [theme] = loadState("useTheme");

  return (
    <div
      className="d-flex justify-content-between border border-2 rounded mb-4"
      style={{
        width: "28rem",
        borderColor: `var(--${theme}) !important`,
      }}
    >
      <div
        className={`m-0 fw-bold py-1 px-3 w-100 ${
          uploadType === "documento"
            ? `bg-${theme} text-white`
            : ""
        }`}
        style={{
          cursor: "pointer",
          transition: "all 0.3s ease",
        }}
        onClick={() => {
          setUploadType("documento");
        }}
      >
        {"Subir documento"}
      </div>
      <div
        className={`m-0 fw-bold py-1 px-3 w-100 ${
          uploadType === "carpeta"
            ? `bg-${theme} text-white`
            : ""
        }`}
        style={{
          cursor: "pointer",
          transition: "all 0.3s ease",
        }}
        onClick={() => {
          setUploadType("carpeta");
        }}
      >
        {"Subir carpeta"}
      </div>
    </div>
  );
}

function FolderUploader({
  handleFolderSelection,
  selectedFiles,
  setSelectedFiles,
  handleUploadFolder,
  uploadProgress,
  setUploadProgress,
  documentos,
  invalidFiles,
}) {
  const fileInputRef = useRef(null);
  const handleSelectFolder = () => {
    fileInputRef.current?.click();
  };
  const [showInvalidFiles, setShowInvalidFiles] =
    useState(false);

  useEffect(() => {
    if (selectedFiles == null) {
      setUploadProgress({
        overall: null,
        limit: null,
      });
    }
  }, [selectedFiles]);

  const onUploadFolder = async () => {
    let count = 0;
    let limit = selectedFiles.length;
    let uploadedFiles = selectedFiles.map((file) => ({
      ...file,
      uploaded: false,
    }));
    await handleUploadFolder(uploadedFiles, count, limit);
    return;

    const intervalId = setInterval(() => {
      // let count = 0;
      let updatedFile = uploadedFiles[count];
      updatedFile.uploaded = true;
      uploadedFiles[count] = updatedFile;
      setSelectedFiles(uploadedFiles);

      const overall = (100 / limit) * (count + 1);
      setUploadProgress({
        ...uploadProgress,
        overall: overall,
      });

      if (count + 1 >= limit) {
        clearInterval(intervalId);
        setUploadProgress({
          ...uploadProgress,
          overall: 99,
        });
        setTimeout(() => {
          setUploadProgress({
            ...uploadProgress,
            overall: 100,
          });
        }, 500);
      }
      count++;
      console.log(count);
    }, 500);
  };

  return (
    <div className="d-flex flex-column gap-2 align-items-start">
      {!selectedFiles && (
        <div className="w-100 mb-2 d-flex flex-column align-items-start">
          <Button
            onClick={handleSelectFolder}
            className="w-100 mb-3"
          >
            {"Seleccionar carpeta"}
          </Button>
          <Form.Control
            className="d-none"
            ref={fileInputRef}
            type="file"
            webkitdirectory="true"
            directory="true"
            onChange={handleFolderSelection}
          />

          <p className="text-start fs-9 text-decoration-underline">
            {
              "Para subir tus documentos agrega el numero de documnento al principio del nombre del archivo, seguido de un guión bajo de la siguiente forma:"
            }
          </p>
        </div>
      )}

      {!selectedFiles && documentos && (
        <div>
          <div
            className="d-grid gap-2 mb-5"
            style={{ gridTemplateColumns: "1fr" }}
          >
            {documentos &&
              documentos.map((doc) => (
                <div key={doc.label}>
                  <p className="mb-0 fs-9 text-start">
                    <b>{`${doc.value}_(...).pdf`}</b>
                    {" - "} {doc.label}
                  </p>
                </div>
              ))}
          </div>
        </div>
      )}

      {selectedFiles && (
        <>
          <div className="d-flex align-items-center justify-content-between w-100 gap-2 mb-2">
            <p className="mb-0">
              {"Documentos seleccionados:"}
            </p>

            <FaTrash
              onClick={() => setSelectedFiles(null)}
              style={{ cursor: "pointer" }}
            />
          </div>

          <div className="d-flex flex-column gap-2 align-items-start w-100">
            {selectedFiles.map((file) => (
              <DocumentInfo
                key={file.name}
                document={file}
              />
            ))}
          </div>

          {invalidFiles && (
            <div className="mb-3">
              <div
                className="d-flex align-items-center gap-2"
                onClick={() =>
                  setShowInvalidFiles(!showInvalidFiles)
                }
                style={{ cursor: "pointer" }}
              >
                <span
                  style={{
                    transform: showInvalidFiles
                      ? "rotate(180deg)"
                      : "rotate(0deg)",
                    marginTop: showInvalidFiles
                      ? "-0.1rem"
                      : "-0.3rem",
                  }}
                >
                  <IoIosArrowDown />
                </span>
                <p className="text-start mb-1 fw-bold">
                  {invalidFiles.length}
                  {" archivos inválidos:"}
                </p>
              </div>
              {showInvalidFiles &&
                invalidFiles.map((file) => (
                  <p
                    className="text-start text-danger fs-9 mb-1"
                    key={file}
                  >
                    {file.fileName}{" "}
                    <span className="text-muted fs-9">
                      ({file.reason})
                    </span>
                  </p>
                ))}
            </div>
          )}

          {uploadProgress.overall != null &&
            uploadProgress.overall < 100 && (
              <div className="w-100">
                <ProgressBar
                  style={{
                    height: "1.5rem",
                  }}
                  striped={uploadProgress.overall < 100}
                  variant={
                    uploadProgress.overall < 90
                      ? "primary"
                      : "success"
                  }
                  animated={uploadProgress.overall < 100}
                  now={uploadProgress.overall}
                  max={100}
                />
              </div>
            )}

          {uploadProgress.overall == 100 && (
            <div className="d-flex flex-column gap-2 align-items-center w-100">
              <div className="w-100 d-flex justify-content-center align-items-center gap-2">
                <BsCheckCircleFill className="text-success fs-5 fw-bold my-2 text-center" />
                <p className="text-success fs-6 fw-bold my-2 text-center">
                  {"Documentos subidos correctamente"}
                </p>
              </div>
              <Button
                size="sm"
                className="my-1"
                onClick={() => setSelectedFiles(null)}
              >
                {"Comenzar de nuevo"}
              </Button>
            </div>
          )}

          {uploadProgress.overall == null && (
            <Button
              // className="py-2"
              onClick={onUploadFolder}
            >
              {"Subir documentos"}
            </Button>
          )}
        </>
      )}
    </div>
  );
}

function DocumentInfo({ document }) {
  return (
    <div className="d-flex align-items-center justify-content-between w-100 gap-2 mb-2 rounded border border-2 p-2 border-primary">
      <div className="d-flex w-100 align-items-center gap-2">
        <IoDocumentTextOutline
          style={{
            fontSize: "1.2rem",
          }}
        />
        <div className="d-flex flex-column gap-1 align-items-start">
          <p className="m-0 fs-9">{document.name}</p>
          <p className="m-0 fs-8 text-start text-success fw-bold">
            {document.docLabel}
          </p>
        </div>
      </div>

      {document.uploaded == false && (
        <div className="d-flex align-items-center gap-3">
          <span className="text-muted fs-9">
            {"Subiendo... "}
          </span>
          <Spinner
            size="sm"
            variant="primary"
          />
        </div>
      )}

      {document.uploaded == true && (
        <span
          style={{
            lineHeight: "1",
            fontSize: "1.3rem",
            color: "green",
          }}
        >
          <FaCircleCheck />
        </span>
      )}
    </div>
  );
}

function CustomDivider() {
  return (
    <div
      className="w-100 my-5 mx-auto"
      style={{
        height: "1px",
        backgroundColor: "black",
        opacity: 0.6,
      }}
    />
  );
}

export default Documentos;
