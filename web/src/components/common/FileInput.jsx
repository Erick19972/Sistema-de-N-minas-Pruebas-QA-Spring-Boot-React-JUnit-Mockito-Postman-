import { CgArrowsExchangeAltV } from "react-icons/cg";
import { BsXLg } from "react-icons/bs";
import { useState, useRef } from "react";
import { Form } from "react-bootstrap";
import { loadHook as loadState } from "@utils/lattice-design";

const FileInput = ({
  currentFile,
  onSave,
  onCancel,
  saveText = "Guardar Documento",
  withoutRemoveButton = false,
  accept = "application/pdf",
  viewDocument = true,
}) => {
  const [theme] = loadState("useTheme");
  const [file, setFile] = useState(null);
  const fileInputRef = useRef();

  const handleButtonClick = () => {
    fileInputRef.current?.click();
  };

  const handleFileChange = (e) => {
    setFile(e.target.files[0]);
  };

  const handleUploadFile = () => {
    if (file && onSave) {
      onSave(file);
    }
  };

  const handleRemoveFile = () => {
    setFile(null);
    fileInputRef.current.value = "";
    if (onCancel) {
      onCancel();
    }
  };

  const handleChangeFile = () => {
    fileInputRef.current?.click();
  };

  const handleViewFile = () => {
    if (file) {
      const fileURL = URL.createObjectURL(file);
      window.open(fileURL, "_blank");
    }
  };
  return (
    <div className="d-flex">
      {/* Línea de Botones principales */}
      <div className="d-flex align-items-center">
        {/* Botón SUBIR DOCUMENTO */}
        <div
          onClick={file ? handleUploadFile : handleButtonClick}
          className={`rounded-0 rounded-start px-3 py-2 text-white bg-${theme}`}
          style={{
            cursor: "pointer",
            whiteSpace: "nowrap",
          }}
        >
          {file
            ? saveText
            : currentFile
            ? "Reemplazar Documento"
            : "Subir Documento"}
        </div>

        {/* Input que muestra nombre del archivo */}
        <Form.Control
          type="text"
          readOnly
          accept="pdf"
          value={
            file
              ? file.name
              : currentFile
              ? currentFile.rutaDocumento.split("/").pop()
              : ""
          }
          placeholder="Selecciona un documento"
          className="border-start-0 rounded-0 rounded-end"
          onClick={viewDocument && handleViewFile}
        />

        {file && (
          <div
            onClick={handleChangeFile}
            className="ms-2"
            style={{
              cursor: "pointer",
              fontSize: "1.5rem",
              lineHeight: "1",
              userSelect: "none",
            }}
          >
            <CgArrowsExchangeAltV />
          </div>
        )}
        {(file || currentFile) && !withoutRemoveButton ? (
          <div
            onClick={handleRemoveFile}
            className="ms-2"
            style={{
              cursor: "pointer",
              fontSize: "1.5rem",
              lineHeight: "1",
              userSelect: "none",
            }}
          >
            <BsXLg />
          </div>
        ) : (
          ""
        )}
      </div>

      {/* Input file oculto */}
      <Form.Control
        type="file"
        ref={fileInputRef}
        onChange={handleFileChange}
        className="d-none"
        accept={accept}
      />
    </div>
  );
};

export default FileInput;
