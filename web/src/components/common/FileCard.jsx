import { useEffect, useState } from "react";
import {
  OverlayTrigger,
  Tooltip,
  Button,
} from "react-bootstrap";
import {
  BsFileEarmarkText,
  BsFileEarmarkCheckFill,
  BsFileEarmarkXFill,
  BsTrashFill,
  BsCheckCircleFill,
} from "react-icons/bs";
import { TbReplaceFilled } from "react-icons/tb";
import { Document, Page } from "react-pdf";
import { loadHook as loadState } from "@utils/lattice-design";
import DocumentService from "@services/document.service";
import UserService from "@services/user.service";
import Swal from "sweetalert2";
import ModuloModal from "@utilitiesComponents/modal/ModuloModal";
import { usePermission } from "@hooks/usePermission";
import { FaRegEye } from "react-icons/fa";
import { PANTALLAS } from "@utils/constantes-sistema/pantallas";
import { usePermissionScreens } from "@hooks/usePermissionScreens";
import { axiosInstance } from "@utils/axios.config";

const fetchPdfBlob = async (url) => {
  try {
    const response = await axiosInstance.get(url, {
      responseType: "blob",
    });
    return URL.createObjectURL(response.data);
  } catch (error) {
    console.error("Error fetching PDF:", error);
    return null;
  }
};

const FileCard = ({
  file,
  fileNameText,
  documentType,
  onReplace,
  onValidate,
  onReject,
  onDelete,
  deleteFunction,
  replaceLabel = "Reemplazar",
  withoutReplaceButton = false,
  withoutRejectButton = false,
  withoutValidateButton = false,
  withoutButtons = false,
  preview = false,
}) => {
  const { can } = usePermission();
  const [theme] = loadState("useTheme");
  const [usuarioSIAPSEZ] = loadState("useUsuario");
  const personaData = JSON.parse(
    localStorage.getItem("personaData")
  );
  const [validatorName, setValidatorName] = useState(null);
  const [showButtons, setShowButtons] = useState(
    !withoutButtons
  );
  const [replace, setReplace] = useState(false);
  const [validate, setValidate] = useState(false);
  const [reject, setReject] = useState(false);
  const [erase, setErase] = useState(false);
  const fileName =
    fileNameText || file.rutaDocumento.split("/").pop();
  const blob = new Blob([file.file], {
    type: "application/pdf",
  });
  const fileUrl = URL.createObjectURL(blob);
  const [pdfUrl, setPdfURL] = useState(null);
  usePermissionScreens([
    PANTALLAS.CARGAR_DOCUMENTO_FILIACION,
    PANTALLAS.SUBIR_DOCUMENTO_FILIACION_FIRMADA,
    PANTALLAS.LLENAR_ORDEN_DE_PRESENTACION,
    PANTALLAS.CARGAR_DOCUMENTO_FUP,
    PANTALLAS.FUP_FILIACION,
  ]);

  const handleDeleteDocument = async () => {
    const result = await Swal.fire({
      title: "¿Eliminar documento?",
      text: "Esta acción no se puede deshacer. ¿Deseas continuar?",
      icon: "warning",
      showCancelButton: true,
      confirmButtonText: "Sí, eliminar",
      cancelButtonText: "Cancelar",
    });

    if (result.isConfirmed) {
      if (deleteFunction) {
        deleteFunction();
      } else {
        await DocumentService.deleteDocument(
          file.idRegistroEmpleado,
          file.idTramiteEmpleado,
          file.tipoDocumentoId
        ).then(() => {
          onDelete();
          Swal.fire({
            title: "¡Documento eliminado!",
            text: "El documento ha sido eliminado correctamente.",
            icon: "success",
            timer: 2000,
            showConfirmButton: false,
          });
        });
      }
    }
  };

  const handleValidateDocument = async () => {
    const result = await Swal.fire({
      title: "¿Validar documento?",
      text: "El documento será marcado como válido.",
      icon: "question",
      showCancelButton: true,
      confirmButtonText: "Sí, validar",
      cancelButtonText: "Cancelar",
    });

    if (result.isConfirmed) {
      await DocumentService.validateDocument(
        file.idRegistroEmpleado,
        file.idTramiteEmpleado,
        file.tipoDocumentoId,
        usuarioSIAPSEZ.id
      );
      await onValidate();
      Swal.fire({
        title: "Documento validado",
        text: "El documento ha sido validado correctamente.",
        icon: "success",
        timer: 2000,
        showConfirmButton: false,
      });
    }
  };

  const handleViewDocument = () => {
    Swal.fire({
      title: `Nombre del archivo: ${fileName}`,
      html: `
        <div>
          <p>${documentType}</p>
          <iframe src="${
            preview ? pdfUrl : fileUrl
          }" style="width: 100%; height: 65vh;" frameborder="0"></iframe>
        </div>
      `,
      width: "65vw",
      showCancelButton: true,
      confirmButtonText: "Descargar",
      cancelButtonText: "Cerrar",
      allowOutsideClick: false,
    }).then((result) => {
      if (result.isConfirmed) {
        const link = document.createElement("a");
        link.href = preview ? pdfUrl : fileUrl;
        link.download = fileName;
        document.body.appendChild(link);
        link.click();
        document.body.removeChild(link);

        Swal.fire({
          icon: "success",
          title: "Documento descargado",
          text: `${documentType} descargado correctamente`,
          timer: 3000,
          showConfirmButton: false,
        });
      }
    });
  };

  useEffect(() => {
    if (preview) {
      fetchPdfBlob(file.fileURL).then((url) => {
        setPdfURL(url);
      });
    }
    // console.log(file);
    const fetchUser = async () => {
      const userValidator = await UserService.getUserById(
        file.usuarioId
      );
      setValidatorName(userValidator.nombre);
    };

    if (file.validado && file.usuarioId) {
      fetchUser();
    }

    let canReplace = false;
    let canValidate = false;
    let canReject = false;
    let canErase = false;

    if (file.tipoDocumentoId === 16) {
      canReplace = can(
        "Reemplazar Documento Filiacion Firmado"
      );
      canValidate = can(
        "Validar Documento Filiacion Firmado"
      );
    } else if ([17, 18].includes(file.tipoDocumentoId)) {
      canValidate = can(
        "Validar Documento Orden de Presentacion"
      );
      canReject = can(
        "Rechazar Documento Orden de Presentacion"
      );
      canErase = can(
        "Borrar Documento Orden de Presentacion"
      );
    } else if (file.tipoNotaId === 1) {
      canReplace = can("Cargar Documento Filiacion");
      canValidate = can("Validar Documento Filiacion");
      canReject = can("Rechazar Documento Filiacion");
      canErase = can("Borrar Documento Filiacion");
    } else {
      canReplace = can("Cargar Documento Tramites");
      canValidate = can("Validar Documento Tramites");
      canReject = can("Rechazar Documento Tramites");
      canErase = can("Borrar Documento Tramites");
    }
    setReplace(canReplace);
    setValidate(canValidate);
    setReject(canReject);
    setErase(canErase);
    if (withoutButtons) {
      setShowButtons(false);
    } else {
      setShowButtons(
        canReplace || canValidate || canReject || canErase
      );
    }
  }, []);

  return (
    <div className="w-100">
      <div
        className={`d-flex position-relative align-items-center justify-content-between border border-main rounded-top ${
          !showButtons ? "rounded-bottom" : ""
        } px-3 py-2`}
        style={{ cursor: "pointer" }}
        onClick={() => handleViewDocument()}
      >
        <CardTitle
          fileName={fileName}
          documentType={documentType}
        />

        {file.validado && <ValidIcon />}
      </div>
      {showButtons && (
        <div className="border border-main rounded-bottom px-3 py-2 border-top-0">
          <FileActions
            file={file}
            preview={preview}
            withoutReplaceButton={withoutReplaceButton}
            replace={replace}
            replaceLabel={replaceLabel}
            onReplace={onReplace}
            erase={erase}
            handleDeleteDocument={handleDeleteDocument}
            validate={validate}
            withoutValidateButton={withoutValidateButton}
            handleValidateDocument={handleValidateDocument}
            withoutRejectButton={withoutRejectButton}
            reject={reject}
            onReject={onReject}
            validatorName={validatorName}
            handleViewDocument={handleViewDocument}
          />
        </div>
      )}
    </div>
  );
};

function CardTitle({ fileName, documentType }) {
  const [theme] = loadState("useTheme");
  return (
    <div className="d-flex w-100">
      <div className="d-flex align-items-center">
        <BsFileEarmarkText
          style={{ fontSize: "45px" }}
          className={`text-${theme}`}
        />
      </div>

      <div className="ps-3 my-2" style={{ minWidth: "0" }}>
        <OverlayTrigger
          placement="top"
          overlay={<Tooltip>{fileName}</Tooltip>}
        >
          <h6
            className={`mb-1 text-${theme} file-card-text`}
            style={{
              boxSizing: "border-box",
              overflow: "hidden",
              textOverflow: "ellipsis",
              whiteSpace: "nowrap",
              cursor: "pointer",
              textDecoration: "underline",
            }}
          >
            {fileName}
          </h6>
        </OverlayTrigger>

        <div className="d-flex justify-content-start">
          <small className="text-muted">
            {documentType}
          </small>
        </div>
      </div>
    </div>
  );
}

function ValidIcon() {
  return (
    <div
      className="d-flex align-items-center h-100"
      style={{
        position: "absolute",
        top: "0",
        right: "1rem",
      }}
    >
      <BsCheckCircleFill
        className="text-success"
        style={{
          // borderRadius: "100rem",
          backgroundColor: "white",
          fontSize: "2.1rem",
          // filter: "drop-shadow(0 0 2px rgba(0,0,0,0.5))",
          // zIndex: 1,
        }}
      />
    </div>
  );
}

function FileActions({
  file,
  preview,
  withoutReplaceButton,
  replace,
  replaceLabel,
  onReplace,
  erase,
  handleDeleteDocument,
  validate,
  withoutValidateButton,
  handleValidateDocument,
  withoutRejectButton,
  reject,
  onReject,
  validatorName,
  handleViewDocument,
}) {
  const [theme] = loadState("useTheme");
  return (
    <div className="d-flex justify-content-around">
      {/* <p>{"TESTING"}</p> */}
      {!file.validado && !preview && (
        <>
          {!withoutReplaceButton && replace && (
            <OverlayTrigger
              placement="bottom"
              overlay={<Tooltip>{replaceLabel}</Tooltip>}
            >
              <Button
                onClick={onReplace}
                className="p-2"
              >
                <TbReplaceFilled className="fs-5" />
              </Button>
            </OverlayTrigger>
          )}
          {erase && (
            <OverlayTrigger
              placement="bottom"
              overlay={<Tooltip>Eliminar</Tooltip>}
            >
              <Button
                onClick={handleDeleteDocument}
                className="p-2"
              >
                <BsTrashFill className="fs-5" />
              </Button>
            </OverlayTrigger>
          )}
          {validate && !withoutValidateButton && (
            <OverlayTrigger
              placement="bottom"
              overlay={<Tooltip>Validar</Tooltip>}
            >
              <Button
                onClick={handleValidateDocument}
                className="p-2"
                disabled={file.validado}
              >
                <BsFileEarmarkCheckFill className="fs-5" />
              </Button>
            </OverlayTrigger>
          )}
          {!withoutRejectButton && reject && (
            <OverlayTrigger
              placement="bottom"
              overlay={<Tooltip>Rechazar</Tooltip>}
            >
              <Button
                onClick={onReject}
                className="p-2"
              >
                <BsFileEarmarkXFill className="fs-5" />
              </Button>
            </OverlayTrigger>
          )}
        </>
      )}
      {file.validado && !preview && (
        <div className="py-2 d-flex w-100 justify-content-between px-4">
          <span className={`text-${theme}`}>
            <strong>Validó:</strong> {validatorName}
          </span>
          <span className={`text-${theme} ms-3`}>
            <strong>Fecha:</strong> {file.fechaValidacion}
          </span>
        </div>
      )}
      {preview && (
        <div className="my-2">
          <button
            className="py-2"
            onClick={handleViewDocument}
          >
            <div className="d-flex align-items-center">
              <span className="me-2">Abrir</span>
              <FaRegEye
                style={{
                  fontSize: "1.3rem",
                }}
              />
            </div>
          </button>
        </div>
      )}
    </div>
  );
}

export default FileCard;
