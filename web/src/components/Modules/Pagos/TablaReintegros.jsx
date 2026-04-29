import React, { useState } from "react";
import TableContainer from "@common/TableContainer";
import { Form, Dropdown, Button, Modal } from "react-bootstrap";
import { BsThreeDots } from "react-icons/bs";
import Swal from "sweetalert2";
import pagosConceptosService from "@services/pagosConceptos.service";

const accionesDisponibles = [
  { label: "Reintegro Total (Cheque)", status: "CHEQUE_REINTEGRADO" },
  { label: "Reintegro Parcial (Cheque)", status: "CHEQUE_REINTEGRADO_PARCIAL" },
  { label: "Reintegro Total (Depósito)", status: "DEPOSITO_REINTEGREGADO"},
  {
    label: "Reintegro Parcial (Depósito)",
    status: "DEPOSITO_REINTEGREGADO_PARCIAL",
  },
];

const TablaReintegros = ({
  data = [],
  onReintegroExitoso,
  mostrarAcciones = true,
  titulo,
}) => {
  const [modalMessage, setModalMessage] = useState("");
  const [itemToConfirm, setItemToConfirm] = useState(null);
  const [showConfirmModal, setShowConfirmModal] = useState(false);
  const [statusToSet, setStatusToSet] = useState(null);

  const formatCurrency = (amount) => {
    const number = parseFloat(amount);
    return isNaN(number)
      ? "$0.00"
      : number.toLocaleString("es-MX", { style: "currency", currency: "MXN" });
  };

  const handleConfirmAction = async () => {
    if (itemToConfirm) {
      try {
        const response = await pagosConceptosService.actualizarStatusConcepto(
          itemToConfirm.id,
          statusToSet
        );
        if (Array.isArray(response) && response.length === 0) {
          throw new Error("La respuesta del servicio no fue exitosa.");
        }
        Swal.fire(
          "¡Éxito!",
          "El estatus del concepto ha sido actualizado.",
          "success"
        );
        if (onReintegroExitoso) {
          onReintegroExitoso();
        }
      } catch (error) {
        console.error("Error al confirmar la acción:", error);
        Swal.fire(
          "Error",
          "No se pudo actualizar el estatus del concepto. Revise la consola para más detalles.",
          "error"
        );
      }
    }
    setShowConfirmModal(false);
    setShowConfirmModal(false);
    setItemToConfirm(null);
  };

  const handleCancelAction = () => {
    setShowConfirmModal(false);
    setShowConfirmModal(false);
    setItemToConfirm(null);
  };

  const handleMarcarAccion = (concepto, accion) => {
    const message = `El concepto por ${formatCurrency(concepto.monto)}, se marcará como "${accion.label}". ¿Desea continuar?`;
    setModalMessage(message);
    setItemToConfirm(concepto);
    setStatusToSet(accion.status); 
    setShowConfirmModal(true);
  };

  return (
    <>
      <TableContainer
        title={titulo}
        tableHeads={[
          "ID",
          "CLAVE ESTATAL",
          "DESCRIPCIÓN",
          "CHEQUE",
          "ESTATUS",
          "MONTO",
          ...(mostrarAcciones ? ["ACCIONES"] : []),
        ]}
      >
        {data.length > 0 ? (
          data.map((concepto, index) => (
            <tr key={concepto.id || index}>
              <td className="text-center">{concepto.id || "-"}</td>
              <td className="text-center">{concepto.claveEstatal || "-"}</td>
              <td className="text-center">{concepto.descripcion || "-"}</td>
              <td className="text-center">{concepto.cheque || "-"}</td>
              <td className="text-center">{concepto.status || "-"}</td>
              <td className="text-center">{formatCurrency(concepto.monto)}</td>
              {mostrarAcciones && (
                <td className="celda-opciones-contenedor">
                  <Dropdown align="end" drop="end">
                    <Dropdown.Toggle
                      as="div"
                      className="bg-red-500 text-white rounded-circle d-flex align-items-center justify-content-center"
                      style={{
                        width: "36px",
                        height: "36px",
                        cursor: "pointer",
                      }}
                    >
                      <BsThreeDots size={20} />
                    </Dropdown.Toggle>
                    <Dropdown.Menu>
                      {accionesDisponibles.map((accion) => (
                        <Dropdown.Item
                          key={accion.status}
                          onClick={() => handleMarcarAccion(concepto, accion)}
                        >
                          {accion.label}
                        </Dropdown.Item>
                      ))}
                    </Dropdown.Menu>
                  </Dropdown>
                </td>
              )}
            </tr>
          ))
        ) : (
          <tr>
            <td colSpan="5" className="text-center">
              No se encontraron conceptos para este empleado.
            </td>
          </tr>
        )}
      </TableContainer>
      <Modal show={showConfirmModal} onHide={handleCancelAction} centered>
        <Modal.Header closeButton>
          <Modal.Title>Confirmar Acción</Modal.Title>
        </Modal.Header>
        <Modal.Body>{modalMessage}</Modal.Body>
        <Modal.Footer>
          <Button variant="secondary" onClick={handleCancelAction}>
            Cancelar
          </Button>
          <Button variant="primary" onClick={handleConfirmAction}>
            Aceptar
          </Button>
        </Modal.Footer>
      </Modal>
    </>
  );
};

export default TablaReintegros;
