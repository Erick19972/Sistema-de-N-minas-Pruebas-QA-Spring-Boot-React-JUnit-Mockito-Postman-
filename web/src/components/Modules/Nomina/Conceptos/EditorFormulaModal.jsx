import React from "react";
import { Modal, Button } from "react-bootstrap";
import CodeEditor from "../../../ui/CodeEditor";

const EditorFormulaModal = ({ show, title, code, onClose, onCodeChange }) => {
  return (
    <Modal
      show={show}
      onHide={onClose}
      dialogClassName="modal-xl-custom"
      centered
    >
      <Modal.Header closeButton>
        <Modal.Title>{title}</Modal.Title>
      </Modal.Header>
      <Modal.Body>
        <CodeEditor
          value={code}
          onChange={onCodeChange}
          height="65vh"
        />
      </Modal.Body>
      <Modal.Footer>
        <Button variant="primary" onClick={onClose}>
          Cerrar Editor
        </Button>
      </Modal.Footer>
    </Modal>
  );
};

export default EditorFormulaModal;
