import { Dropdown, Form, Button } from "react-bootstrap";
import { useRef, useState } from "react";
import { FiFilter } from 'react-icons/fi';

const FiltrosConcepto = ({ filtros, setFiltros, onBuscar }) => {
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
        cveEstatal: "Clave Estatal",
        cveFederal: "Clave Federal",
        descripcion: "Descripción",
        tipoConcepto: "Tipo Concepto",
        tipo: "Tipo",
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
              <div className="col-md-3">
                <Form.Group controlId="filtroCveEstatal">
                  <Form.Label>Clave Estatal</Form.Label>
                  <Form.Control
                    type="text"
                    value={filtros.cveEstatal}
                    maxLength={2}
                    onChange={(e) =>
                      setFiltros({ ...filtros, cveEstatal: e.target.value })
                    }
                    placeholder="15"
                    autoComplete="off"
                  />
                </Form.Group>
              </div>
              <div className="col-md-3">
                <Form.Group controlId="filtroCveFederal">
                  <Form.Label>Clave Federal</Form.Label>
                  <Form.Control
                    type="text"
                    value={filtros.cveFederal}
                    maxLength={2}
                    onChange={(e) =>
                      setFiltros({ ...filtros, cveFederal: e.target.value })
                    }
                    placeholder="S3"
                    autoComplete="off"
                  />
                </Form.Group>
              </div>
              <div className="col-md-6">
                <Form.Group controlId="filtroDescripcion">
                  <Form.Label>Descripción</Form.Label>
                  <Form.Control
                    type="text"
                    value={filtros.descripcion}
                    onChange={(e) =>
                      setFiltros({ ...filtros, descripcion: e.target.value })
                    }
                    placeholder="Ej. SUELDO BASE"
                    autoComplete="off"
                  />
                </Form.Group>
              </div>
            </div>

            <div className="row mb-4">
              <div className="col-md-4">
                <Form.Group controlId="filtroTipoConcepto">
                  <Form.Label>Tipo Concepto</Form.Label>
                  <Form.Select
                    value={filtros.tipoConcepto}
                    onChange={(e) =>
                      setFiltros({ ...filtros, tipoConcepto: e.target.value })
                    }
                  >
                    <option value="">Seleccionar...</option>
                    <option value="P">Percepción</option>
                    <option value="D">Deducción</option>
                  </Form.Select>
                </Form.Group>
              </div>
              <div className="col-md-4">
                <Form.Group controlId="filtroTipo">
                  <Form.Label>Tipo</Form.Label>
                  <Form.Select
                    value={filtros.tipo}
                    onChange={(e) =>
                      setFiltros({ ...filtros, tipo: e.target.value })
                    }
                  >
                    <option value="">Seleccionar...</option>
                    <option value="CASOS">Casos</option>
                    <option value="CRITERIO">Criterio</option>
                    <option value="TABULAR">Tabular</option>
                  </Form.Select>
                </Form.Group>
              </div>
            </div>

            <div className="d-flex justify-content-end gap-3">
              <Button
                variant="outline-secondary"
                onClick={() =>
                  setFiltros({
                    cveEstatal: "",
                    cveFederal: "",
                    descripcion: "",
                    tipoConcepto: "",
                    tipo: "",
                  })
                }
              >
                Limpiar
              </Button>
              <Button variant="primary" onClick={handleBuscar}>
                Buscar
              </Button>
            </div>
          </Form>
        </Dropdown.Menu>
      </Dropdown>
    </div>
  );
};

export default FiltrosConcepto;