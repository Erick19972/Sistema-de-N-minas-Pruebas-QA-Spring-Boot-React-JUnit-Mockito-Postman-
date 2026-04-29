import { Modal, Form, Row, Col, Button } from "react-bootstrap";

const ModalPermisos = ({
  permisos,
  show,
  selectedPermisos = [],
  setSelectedPermisos,
  withCheck = false,
  handleClose,
}) => {
  const handleCheckboxChange = (id) => {
    setSelectedPermisos((prevSelected) =>
      prevSelected.includes(id)
        ? prevSelected.filter((itemId) => itemId !== id)
        : [...prevSelected, id]
    );
  };

  const permisosAgrupados = permisos.reduce((acc, permiso) => {
    const pantallaId = permiso.pantalla.id;
    const nombrePantalla = permiso.pantalla.nombrePantalla;

    if (!acc[pantallaId]) {
      acc[pantallaId] = {
        nombrePantalla,
        permisos: [],
      };
    }

    acc[pantallaId].permisos.push(permiso);
    return acc;
  }, {});

  return (
    <Modal
      show={show}
      onHide={handleClose}
      dialogClassName="modal-xl-custom"
      centered
    >
      <Modal.Header closeButton>
        <h4 className="m-0">Permisos</h4>
      </Modal.Header>
      <Modal.Body className="p-4">
        {Object.entries(permisosAgrupados).length > 0 ? (
          Object.entries(permisosAgrupados).map(
            ([pantallaId, { nombrePantalla, permisos }]) => (
              <div key={pantallaId} className="mb-4">
                <h5 className="mb-3">{nombrePantalla}</h5>
                <Row className="px-3">
                  {permisos.map((permiso) => (
                    <Col
                      key={permiso.id}
                      xs={12}
                      sm={6}
                      lg={4}
                      className="mb-2"
                    >
                      <Form.Check
                        type="checkbox"
                        label={permiso.nombrePermiso}
                        id={`permiso-${permiso.id}`}
                        checked={selectedPermisos.includes(permiso.id)}
                        onChange={() => handleCheckboxChange(permiso.id)}
                        // disabled={!withCheck}
                      />
                    </Col>
                  ))}
                </Row>
                <hr />
              </div>
            )
          )
        ) : (
          <p>No hay permisos disponibles.</p>
        )}
      </Modal.Body>
      <Modal.Footer>
        <Button variant="primary" onClick={handleClose}>
          Continuar
        </Button>
      </Modal.Footer>
    </Modal>
  );
};

export default ModalPermisos;
