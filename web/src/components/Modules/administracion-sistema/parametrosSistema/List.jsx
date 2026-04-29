import TableContainer from "@common/TableContainer";
import { useEffect, useState } from "react";
import { Modal, Button, Dropdown } from "react-bootstrap";
import { loadHook as loadState } from "@utils/lattice-design";
import ParametrosService from "@services/parametros.service";
import { BsThreeDotsVertical } from "react-icons/bs";

const ListaParametros = () => {
  const [parametros, setParametros] = useState([]);
  const [isLoading, setIsLoading] = loadState("useLoader");
  const [editRowId, setEditRowId] = useState(null);
  const [editData, setEditData] = useState({});
  const [showModal, setShowModal] = useState(false);
  const [newData, setNewData] = useState({
    pantalla: "",
    nombre_parametro: "",
    valor_parametro: "",
  });

  const fetchData = async () => {
    setIsLoading(true);
    const params = await ParametrosService.getParmetros();
    setParametros(params);
    setIsLoading(false);
  };

  useEffect(() => {
    fetchData();
  }, []);

  const handleEditClick = (parametro) => {
    setEditRowId(parametro.id);
    setEditData({
      id: parametro.id,
      pantalla: parametro.pantalla,
      nombre_parametro: parametro.nombre_parametro,
      valor_parametro: parametro.valor_parametro,
    });
  };

  const handleInputChange = (e) => {
    setEditData({ ...editData, [e.target.name]: e.target.value });
  };

  const handleUpdate = async () => {
    setIsLoading(true);
    try {
      await ParametrosService.editParametro(editData);
      setEditRowId(null);
      fetchData();
    } catch (error) {
      console.error("Error al actualizar:", error);
    }
    setIsLoading(false);
  };

  const handleCancel = () => {
    setEditRowId(null);
    setEditData({});
  };

  const handleNewChange = (e) => {
    setNewData({ ...newData, [e.target.name]: e.target.value });
  };

  const handleCreate = async () => {
    setIsLoading(true);
    try {
      await ParametrosService.createParametro(newData);
      setShowModal(false);
      setNewData({ pantalla: "", nombre_parametro: "", valor_parametro: "" });
      fetchData();
    } catch (error) {
      console.error("Error al crear:", error);
    }
    setIsLoading(false);
  };

  return (
    <>
      <TableContainer
        title="Lista de Parámetros"
        tableHeads={["ID", "Pantalla", "Nombre", "Valor", "Acciones"]}
        actionButtonTitle="Añadir Parámetros"
        actionButtonClick={() => setShowModal(true)}
      >
        {parametros.map((p) => (
          <tr key={p.id}>
            <td>{p.id}</td>
            <td>
              {editRowId === p.id ? (
                <input
                  name="pantalla"
                  value={editData.pantalla}
                  onChange={handleInputChange}
                  className="form-control"
                />
              ) : (
                p.pantalla
              )}
            </td>
            <td>
              {editRowId === p.id ? (
                <input
                  name="nombre_parametro"
                  value={editData.nombre_parametro}
                  onChange={handleInputChange}
                  className="form-control"
                />
              ) : (
                p.nombre_parametro
              )}
            </td>
            <td>
              {editRowId === p.id ? (
                <input
                  name="valor_parametro"
                  value={editData.valor_parametro}
                  onChange={handleInputChange}
                  className="form-control"
                />
              ) : (
                p.valor_parametro
              )}
            </td>
            <td>
              <Dropdown align="end">
                <Dropdown.Toggle
                  as="div"
                  className="bg-red-500 text-white rounded-circle d-flex align-items-center justify-content-center"
                  style={{
                    width: "36px",
                    height: "36px",
                    cursor: "pointer",
                  }}
                >
                  <BsThreeDotsVertical size={20} />
                </Dropdown.Toggle>

                <Dropdown.Menu>
                  {editRowId === p.id ? (
                    <>
                      <Dropdown.Item onClick={handleUpdate}>
                        Actualizar
                      </Dropdown.Item>
                      <Dropdown.Item onClick={handleCancel}>
                        Cancelar
                      </Dropdown.Item>
                    </>
                  ) : (
                    <>
                      <Dropdown.Item onClick={() => handleEditClick(p)}>
                        Editar
                      </Dropdown.Item>
                      <Dropdown.Item onClick={() => handleDelete(p.id)}>
                        Eliminar
                      </Dropdown.Item>
                    </>
                  )}
                </Dropdown.Menu>
              </Dropdown>
            </td>
          </tr>
        ))}
      </TableContainer>

      {/* MODAL PARA CREAR NUEVO PARÁMETRO */}
      <Modal
        show={showModal}
        onHide={() => setShowModal(false)}
        size="lg"
        centered
      >
        <Modal.Header closeButton>
          <Modal.Title>Crear Parámetro</Modal.Title>
        </Modal.Header>
        <Modal.Body>
          <div className="mb-3">
            <label className="form-label">Pantalla</label>
            <input
              type="text"
              name="pantalla"
              className="form-control"
              value={newData.pantalla}
              onChange={handleNewChange}
            />
          </div>
          <div className="mb-3">
            <label className="form-label">Nombre del Parámetro</label>
            <input
              type="text"
              name="nombre_parametro"
              className="form-control"
              value={newData.nombre_parametro}
              onChange={handleNewChange}
            />
          </div>
          <div className="mb-3">
            <label className="form-label">Valor del Parámetro</label>
            <input
              type="text"
              name="valor_parametro"
              className="form-control"
              value={newData.valor_parametro}
              onChange={handleNewChange}
            />
          </div>
        </Modal.Body>
        <Modal.Footer>
          <Button variant="secondary" onClick={() => setShowModal(false)}>
            Cancelar
          </Button>
          <Button variant="primary" onClick={handleCreate}>
            Guardar
          </Button>
        </Modal.Footer>
      </Modal>
    </>
  );
};

export default ListaParametros;
