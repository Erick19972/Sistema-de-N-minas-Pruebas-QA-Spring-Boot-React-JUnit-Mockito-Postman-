import React, { useState } from "react";
import { Document, Page, pdfjs } from "react-pdf";
import styles from "./moduloModal.module.css";

pdfjs.GlobalWorkerOptions.workerSrc = `https://cdnjs.cloudflare.com/ajax/libs/pdf.js/${pdfjs.version}/pdf.worker.min.js`;

const ModuloModal = ({
  isOpen,
  onClose,
  title,
  pdfFile, // Ahora contendrá la referencia importada del PDF
  onConfirm,
  confirmText = "Confirmar",
  cancelText = "Cancelar",
  children, // Agregamos children aquí
}) => {
  const [numPages, setNumPages] = useState(null);

  if (!isOpen) return null;

  return (
    <div className={styles.modalOverlay}>
      <div className={styles.modalContent}>
        {title && (
          <div className={styles.modalTitle}>
            <h2>{title}</h2>
          </div>
        )}
        <div className={styles.modalBody} style={{ width: "100%", height: "500px", overflow: "auto" }}>
          {/* {pdfFile ? (
            <Document file={pdfFile} onLoadSuccess={({ numPages }) => setNumPages(numPages)}>
              {Array.from(new Array(numPages), (_, index) => (
                <Page key={`page_${index + 1}`} pageNumber={index + 1} width={600} />
              ))}
            </Document>
          ) : (
            <p>No se encontró el documento</p>
          )} */}
          {children} {/* Aquí es donde se renderiza el contenido de children */}
        </div>
        <div className={styles.modalButtonContainer}>
          {onConfirm && (
            <button className={styles.modalButton} onClick={onConfirm}>
              {confirmText}
            </button>
          )}
          <button className={styles.modalButton} onClick={onClose}>
            {cancelText}
          </button>
        </div>
      </div>
    </div>
  );
};

export default ModuloModal;
