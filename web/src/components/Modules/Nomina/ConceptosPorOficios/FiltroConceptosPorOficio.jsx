import { Dropdown, Form, Button } from "react-bootstrap";
import { useRef, useState } from "react";
import { FiFilter } from "react-icons/fi";

const FiltrosConceptoPorOficio = ({ filtros, setFiltros, onBuscar }) => {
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
        nombre: "Nombre",
        cveEstatal: "Clave Estatal",
        numeroEmpleado:"Num. Empleado",
        descripcion: "Concepto",
        desde: "Desde",
        hasta: "Hasta",
      };
      return `${labelMap[key]}: ${val}`;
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
                    onChange={(e) =>
                      setFiltros({ ...filtros, rfc: e.target.value })
                    }
                    placeholder="RFC"
                    autoComplete="off"
                  />
                </Form.Group>
              </div>
              <div className="col-md-6">
                <Form.Group controlId="filtroNombre">
                  <Form.Label>Nombre</Form.Label>
                  <Form.Control
                    type="text"
                    value={filtros.nombre}
                    onChange={(e) =>
                      setFiltros({ ...filtros, nombre: e.target.value })
                    }
                    placeholder="Nombre"
                    autoComplete="off"
                  />
                </Form.Group>
              </div>
            </div>

            <div className="row mb-3">
              <div className="col-md-2">
                <Form.Group controlId="filtroEmpleadoID">
                  <Form.Label>Número de Empleado</Form.Label>
                  <Form.Control
                    type="text"
                    value={filtros.numeroEmpleado}
                    onChange={(e) =>
                      setFiltros({ ...filtros, numeroEmpleado: e.target.value })
                    }
                    placeholder="Número de Empleado"
                    autoComplete="off"
                  />
                </Form.Group>
              </div>
              <div className="col-md-2">
                <Form.Group controlId="filtroCveEstatal">
                  <Form.Label>Clave Estatal</Form.Label>
                  <Form.Control
                    type="text"
                    value={filtros.cveEstatal}
                    onChange={(e) =>
                      setFiltros({ ...filtros, cveEstatal: e.target.value })
                    }
                    placeholder="Clave Estatal"
                    autoComplete="off"
                  />
                </Form.Group>
              </div>
              <div className="col-md-6">
                <Form.Group controlId="filtroConcepto">
                  <Form.Label>Concepto</Form.Label>
                  <Form.Control
                    type="text"
                    value={filtros.descripcion}
                    onChange={(e) =>
                      setFiltros({ ...filtros, descripcion: e.target.value })
                    }
                    placeholder="Concepto"
                    autoComplete="off"
                  />
                </Form.Group>
              </div>
            </div>
            <div className="row mb-3">
              <div className="col-md-4">
                <Form.Group controlId="filtroDesde">
                  <Form.Label>Desde</Form.Label>
                  <Form.Control
                    type="number"
                    value={filtros.desde}
                    onChange={(e) =>
                      setFiltros({
                        ...filtros,
                        desde: e.target.value.slice(0, 6),
                      })
                    }
                    placeholder="Desde"
                  />
                </Form.Group>
              </div>
              <div className="col-md-4">
                <Form.Group controlId="filtroHasta">
                  <Form.Label>Hasta</Form.Label>
                  <Form.Control
                    type="number"
                    value={filtros.hasta}
                    onChange={(e) =>
                      setFiltros({
                        ...filtros,
                        hasta: e.target.value.slice(0, 6),
                      })
                    }
                    placeholder="Hasta"
                  />
                </Form.Group>
              </div>
            </div>

            <div className="d-flex justify-content-end gap-3">
              <Button
                onClick={() =>
                  setFiltros({
                    nombre: "",
                    rfc: "",
                    descripcion: "",
                    desde: "",
                    hasta: "",
                  })
                }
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

export default FiltrosConceptoPorOficio;
