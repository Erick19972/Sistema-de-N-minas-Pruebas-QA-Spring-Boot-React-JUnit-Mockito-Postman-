import { Dropdown, Form, Button } from "react-bootstrap";
import { useRef, useState } from "react";
import { FiFilter } from "react-icons/fi";

const FiltrosHistorialIncidencias = ({ filtros, setFiltros, onBuscar }) => {
  const dropdownRef = useRef(null);
  const [showDropdown, setShowDropdown] = useState(false);

  const handleBuscar = () => {
    onBuscar();
    setShowDropdown(false);
  };

  const filtrosActivos = Object.entries(filtros)
    .filter(([_, val]) => val !== "")
    .map(([key, val]) => {
      const labelMap = {
        rfc: "RFC",
        nombreEmpleado: "Nombre del Empleado",
        tipoAsistenciaId: "Tipo de Asistencia",
      };
      if (key == "tipoAsistenciaId") {
        switch (val) {
          case "6":
            return `${labelMap[key]}: RETARDO "A"`;
          case "7":
            return `${labelMap[key]}: RETARDO "B"`;
          case "8":
            return `${labelMap[key]}: ENTRADA`;
        }
      } else {
        return `${labelMap[key]}: ${val}`;
      }
    });

  const filtrosLabel =
    filtrosActivos.length > 0 ? filtrosActivos.join(" | ") : "Filtros";

  return (
    <div className="mb-4 d-flex justify-content-start">
      <Dropdown
        align="start"
        show={showDropdown}
        onToggle={(isOpen) => setShowDropdown(isOpen)}
        ref={dropdownRef}
      >
        <Dropdown.Toggle id="dropdown-filtros">
          <FiFilter className="me-2" />
          {filtrosLabel}
        </Dropdown.Toggle>

        <Dropdown.Menu
          className="p-4 shadow"
          style={{ minWidth: "80vw", maxWidth: "80vw" }}
        >
          <Form>
            <div className="row mb-3">
              <div className="col-md-4">
                <Form.Group controlId="filtroRfc">
                  <Form.Label>RFC</Form.Label>
                  <Form.Control
                    type="text"
                    value={filtros.rfc}
                    maxLength={13}
                    onChange={(e) =>
                      setFiltros({
                        ...filtros,
                        rfc: e.target.value.toUpperCase(),
                      })
                    }
                    placeholder="X0X0X0X0X0X0X"
                    autoComplete="off"
                  />
                </Form.Group>
              </div>
              <div className="col-md-6">
                <Form.Group controlId="filtroNombreEmpleado">
                  <Form.Label>Nombre del Empleado</Form.Label>
                  <Form.Control
                    type="text"
                    value={filtros.nombreEmpleado}
                    maxLength={255}
                    onChange={(e) =>
                      setFiltros({ ...filtros, nombreEmpleado: e.target.value })
                    }
                    placeholder="Pedrito De La Garza Lopez"
                    autoComplete="off"
                  />
                </Form.Group>
              </div>
            </div>

            <div className="row mb-4">
              <div className="col-md-4">
                <Form.Group controlId="filtroTipoAsistencia">
                  <Form.Label>Tipo Asistencia</Form.Label>
                  <Form.Select
                    value={filtros.tipoAsistenciaId}
                    onChange={(e) =>
                      setFiltros({
                        ...filtros,
                        tipoAsistenciaId: e.target.value,
                      })
                    }
                  >
                    <option value="">Seleccionar...</option>
                    <option value="6">RETARDO "A"</option>
                    <option value="7">RETARDO "B"</option>
                    <option value="8">ENTRADA</option>
                  </Form.Select>
                </Form.Group>
              </div>
            </div>
filtros por status en lista de totales
            <div className="d-flex justify-content-end gap-3">
              <Button
                onClick={() => {
                  setFiltros({
                    rfc: "",
                    tipoAsistenciaId: "",
                    nombreEmpleado: "",
                  });
                }}
              >
                Limpiar
              </Button>
              <Button onClick={handleBuscar}>Buscar</Button>
            </div>
          </Form>
        </Dropdown.Menu>
      </Dropdown>
    </div>
  );
};

export default FiltrosHistorialIncidencias;
