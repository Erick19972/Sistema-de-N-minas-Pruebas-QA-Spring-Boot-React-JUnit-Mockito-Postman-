import React, { useEffect, useRef, useState } from "react";
import { Button, Form } from "react-bootstrap";
import EditIcon from "@mui/icons-material/Edit";
import DeleteIcon from "@mui/icons-material/Delete";
import { filiacionService } from "../../../../services/FiliacionService";
import { axiosInstance } from "@utils/axios.config";
import Swal from "sweetalert2";
import FileInput from "../../../common/FileInput";
import DocumentService from "@services/document.service";
import FileCard from "@common/FileCard";
import Card from "@utilitiesComponents/card/Card";
import { loadHook as loadState } from "@utils/lattice-design";
import { usePermission } from "@hooks/usePermission";
import PermisosServices from "@services/permisos.service";
import { PANTALLAS } from "@utils/constantes-sistema/pantallas";
import { usePermissionScreens } from "@hooks/usePermissionScreens";

export default function Paso3Filiacion() {
  const { can } = usePermission();
  usePermissionScreens(PANTALLAS.SUBIR_DOCUMENTO_FILIACION_FIRMADA);
  const [usuarioSIAPSEZ] = loadState("usuarioSIAPSEZ");
  const [, setPermisos] = loadState("usePermisos");
  const [file, setFile] = useState();
  const [pdfCargado, setPdfCargado] = useState(false);
  const fileInputRef = useRef();
  const personaData = JSON.parse(localStorage.getItem("personaData"));
  const [isLoading, setIsLoading] = loadState("useLoader");
  const rfc = localStorage.getItem("currentRfc");

  const buscaPdfCargado = async () => {
    setIsLoading(true);
    try {
      const filiacionDocData =
        await DocumentService.getDocumentsByTipoDocumento(
          personaData.idEmpleado,
          personaData.tramiteId,
          16
        );
      if (filiacionDocData.length === 1) {
        const data = filiacionDocData[0];
        const doc = await DocumentService.getDocumentById(data.id);
        console.log(data);
        setFile({ ...data, file: doc });
        setPdfCargado(true);
      }
    } catch (error) {
      console.log("No hay documento cargado aún");
    }
    setIsLoading(false);
  };

  const handleEditDocument = async (file) => {
    const result = await Swal.fire({
      title: "¿Subir documento firmado?",
      text: "Los cambios se aplicarán inmediatamente.",
      icon: "question",
      showCancelButton: true,
      confirmButtonText: "Subir",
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
          16,
          formData
        );
        await buscaPdfCargado();
        await Swal.fire({
          title: "Subido",
          text: "El documento firmado se ha subido correctamente.",
          icon: "success",
          confirmButtonText: "Aceptar",
        });
      } catch (error) {
        await Swal.fire({
          title: "Error",
          text: "No se pudo subir el documento.",
          icon: "error",
          confirmButtonText: "Aceptar",
        });
      }
    }
  };

  useEffect(() => {
    buscaPdfCargado();
  }, []);

  return (
    <Card title="Filiación">
      <div className="d-flex flex-column align-items-center">
        {file ? (
          <>
            {file.fechaActualizacion ? (
              <h6>Documento firmado subido correctamente.</h6>
            ) : (
              <h6>Cargar documento firmado.</h6>
            )}
            <div className="mt-4">
              {file.fechaActualizacion != null ? (
                <FileCard
                  file={file}
                  documentType="Documento de Filiacion"
                  onReplace={() => setPdfCargado(false)}
                  onDelete={() => buscaPdfCargado()}
                  onValidate={() => buscaPdfCargado()}
                  withoutRejectButton={true}
                />
              ) : (
                can("Reemplazar Documento Filiacion Firmado") && (
                  <FileInput
                    currentFile={file}
                    onCancel={() => setPdfCargado(true)}
                    onSave={(file) => handleEditDocument(file)}
                    withoutRemoveButton
                  />
                )
              )}
            </div>
          </>
        ) : (
          ""
        )}
        {/* Input de carga (oculto si ya hay PDF cargado) */}
        {/* {!pdfCargado && (
          <>
          <Form.Control
          type="file"
          onChange={handleFileChange}
          className="mb-3"
          />
          <Button variant="primary" onClick={handleSubmit}>
          <i className="me-1"></i> Cargar documento
          </Button>
          </>
          )} */}

        {/* Acciones si hay PDF cargado */}
        {/* {pdfCargado && (
          <div className="d-flex gap-2">
          <Button variant="outline-primary" onClick={fetchPdf}>
          Ver documento
          </Button>
          
          <Button variant="outline-secondary" onClick={handleEdit}>
          <EditIcon className="me-1" />
          Reemplazar
          </Button>
          
          <Button variant="outline-danger" onClick={handleDelete}>
          <DeleteIcon className="me-1" />
          Eliminar
          </Button>
          <input
          ref={fileInputRef}
          type="file"
          style={{ display: "none" }}
          onChange={(e) => {
            handleFileChange(e);
              }}
              />
              {file ? (
                <>
                <p>{file.name}</p>
                <Button onClick={handleSubmit}>Cargar nuevo documento</Button>
                </>
                ) : null}
                </div>
                )} */}
      </div>
    </Card>
    //   </div>
    // </div>
  );
}
