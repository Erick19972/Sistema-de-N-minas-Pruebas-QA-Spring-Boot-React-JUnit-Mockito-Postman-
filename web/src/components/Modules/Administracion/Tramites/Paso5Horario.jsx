import React, { useState, useEffect } from "react";
import Swal from "sweetalert2";
import DocumentService from "@services/document.service";
import FileInput from "@common/FileInput";
import FileCard from "@common/FileCard";
import Card from "@utilitiesComponents/card/Card";

export default function Paso5Horario({ onNext, formWizardRef }) {
  const personaData = JSON.parse(localStorage.getItem("personaData"));
  const rfc = localStorage.getItem("currentRfc");
  const [docs, setDocs] = useState([
    { id: 19, title: "Inicio de Labores", file: null, isEditing: false },
    { id: 20, title: "Horario de Labores", file: null, isEditing: false },
  ]);
  useEffect(() => {
    console.log("Paso5Horario - formWizardRef:", formWizardRef);
    console.log("Paso5Horario - onNext:", typeof onNext);
  }, [formWizardRef, onNext]);

  useEffect(() => {
    fetchDocs();
  }, []);

  const fetchDocs = async () => {
    try {
      const allDocs = await DocumentService.getDocumentsByIdTramite(
        personaData.idEmpleado,
        personaData.tramiteId
      );

      const filteredDocs = allDocs.filter((doc) =>
        [19, 20].includes(doc.tipoDocumentoId)
      );

      const docsWithFiles = await Promise.all(
        filteredDocs.map(async (doc) => {
          const file = await getDocument(doc.id);
          return { ...doc, file };
        })
      );

      setDocs(
        [19, 20].map((id) => {
          const found = docsWithFiles.find((d) => d.tipoDocumentoId === id);
          return {
            id,
            title: id === 19 ? "Inicio de Labores" : "Horario de Labores",
            file: found || null,
            isEditing: false,
          };
        })
      );
    } catch (error) {
      console.error("Error al cargar documentos previos:", error);
    }
  };

  const handleSaveDocument = async (file, tipoDocumentoId) => {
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

        formData.append("file", file);
        formData.append("rfc", rfc);
        formData.append("id_tramite_empleado", personaData.tramiteId);
        formData.append("tipo_documento_id", tipoDocumentoId);
        formData.append("id_registro_empleado", personaData.idEmpleado);

        await DocumentService.saveDocument(formData);
        await fetchDocs();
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

  const handleEditDocument = async (file, tipoDocumentoId) => {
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
          tipoDocumentoId,
          formData
        );
        await fetchDocs();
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

  const handleChangeIsEditingFile = (tipoDocumentoId) => {
    setDocs((prevDocs) =>
      prevDocs.map((d) =>
        d.id === tipoDocumentoId ? { ...d, isEditing: !d.isEditing } : d
      )
    );
  };

  const handleRejectDocument = async (file) => {
    const result = await Swal.fire({
      title: "¿Rechazar documento?",
      text: "Esta acción eliminará el documento y requerirá un nuevo archivo.",
      icon: "warning",
      showCancelButton: true,
      confirmButtonText: "Sí, rechazar",
      cancelButtonText: "Cancelar",
    });

    if (result.isConfirmed) {
      try {
        await DocumentService.deleteDocument(
          file.idRegistroEmpleado,
          file.idTramiteEmpleado,
          file.tipoDocumentoId
        );
        await fetchDocs();
        await Swal.fire({
          title: "Documento rechazado",
          text: "El documento fue rechazado correctamente.",
          icon: "success",
          timer: 2000,
          showConfirmButton: false,
        });
      } catch (err) {
        await Swal.fire({
          title: "Error",
          text: "No se pudo rechazar el documento.",
          icon: "error",
          confirmButtonText: "Aceptar",
        });
      }
    }
  };

  const getDocument = async (id) => {
    const file = await DocumentService.getDocumentById(id);
    return file;
  };

  const showDocs = (url, nombre) => {
    console.log("URL del pdf:", url);
    Swal.fire({
      title: `Documento de ${nombre} cargado`,
      html: `<iframe src="${url}" style="width: 100%; height: 65vh;"></iframe>`,
      width: "65vw",
      confirmButtonText: "Cerrar",
    });

    URL.revokeObjectURL(url);
  };

  return (
    <Card title="Inicio y Horario de Labores">
      <div className="d-flex flex-column align-items-center">
        <div className="w-75 d-flex flex-column my-3 mb-5 align-items-center">
          <p className="text-muted text-center mb-4">
            Por favor, carga los documentos escaneados que muestr en el inicio y
            fin de tus labores. Estos documentos son necesarios para completar
            el proceso.
          </p>

          <div className="document-container mx-auto p-4 col-12 col-sm-10 col-md-8 col-lg-7">
            {docs.map((doc) => (
              <React.Fragment key={doc.id}>
                <h6>{doc.title}:</h6>
                {doc.file && !doc.isEditing ? (
                  <div className="mb-3">
                    <FileCard
                      file={doc.file}
                      documentType={doc.title}
                      onReplace={() => handleChangeIsEditingFile(doc.id)}
                      onDelete={async () => fetchDocs()}
                      onValidate={async () => fetchDocs()}
                      onReject={() => handleRejectDocument(doc.file)}
                    />
                  </div>
                ) : (
                  <div className="mb-3">
                    <FileInput
                      currentFile={doc.file}
                      onSave={(file) =>
                        doc.file
                          ? handleEditDocument(file, doc.id)
                          : handleSaveDocument(file, doc.id)
                      }
                      onCancel={() => {
                        handleChangeIsEditingFile(doc.id);
                        fetchDocs();
                      }}
                    />
                  </div>
                )}
              </React.Fragment>
            ))}
          </div>
        </div>
      </div>
    </Card>
  );
}
