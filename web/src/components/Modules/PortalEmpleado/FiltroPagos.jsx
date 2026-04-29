import React from "react";
import { Form, Button, Row, Col, InputGroup, Card } from "react-bootstrap";
import { STATUS } from "@utils/constantes-sistema/statusPagos";

const operadoresDisponibles = [
  { value: "=", label: "=" },
  { value: "!=", label: "!=" },
  { value: ">", label: ">" },
  { value: "<", label: "<" },
  { value: ">=", label: ">=" },
  { value: "<=", label: "<=" },
];

const statusDisponibles = STATUS.filter(
  (status) => status.value !== "PRE_NOMINA"
);

const FiltrosPagos = ({ filtros, setFiltros, onBuscar, loading }) => {
  const handleLimpiar = () => {
    setFiltros({
      nombre: "",
      rfc: "",
      claveCct: "",
      numeroEmpleado: "",
      status: "",
      desde: { valor: "", operador: ">=" },
      hasta: { valor: "", operador: "<=" },
    });
  };

  return (
    <Card className="p-3 mb-4">
      <Form>
        <Row>
          <Col md={6}>
            <Form.Group controlId="filtroNombre">
              <Form.Label>Nombre Completo</Form.Label>
              <Form.Control
                type="text"
                value={filtros.nombre}
                onChange={(e) =>
                  setFiltros({ ...filtros, nombre: e.target.value })
                }
                placeholder="Buscar por nombre, primer o segundo apellido"
                autoComplete="off"
              />
            </Form.Group>
          </Col>
          <Col md={6}>
            <Form.Group controlId="filtroRfc">
              <Form.Label>RFC</Form.Label>
              <Form.Control
                type="text"
                value={filtros.rfc}
                onChange={(e) =>
                  setFiltros({ ...filtros, rfc: e.target.value })
                }
                placeholder="RFC del empleado"
                autoComplete="off"
              />
            </Form.Group>
          </Col>
        </Row>
        <Row className="mt-3">
          <Col md={6}>
            <Form.Group controlId="filtroCct">
              <Form.Label>Clave de Centro de Trabajo (CCT)</Form.Label>
              <Form.Control
                type="text"
                value={filtros.claveCct}
                onChange={(e) =>
                  setFiltros({ ...filtros, claveCct: e.target.value })
                }
                placeholder="Clave del centro de trabajo"
                autoComplete="off"
              />
            </Form.Group>
          </Col>
          <Col md={6}>
            <Form.Group controlId="filtroNumeroEmpleado">
              <Form.Label>Número de Empleado</Form.Label>
              <Form.Control
                type="text"
                value={filtros.numeroEmpleado}
                onChange={(e) =>
                  setFiltros({ ...filtros, numeroEmpleado: e.target.value })
                }
                placeholder="Número de empleado"
                autoComplete="off"
              />
            </Form.Group>
          </Col>
        </Row>
        <Row className="mt-3">
          <Col md={6}>
            <Form.Group controlId="filtroDesde">
              <Form.Label>Desde (Quincena)</Form.Label>
              <InputGroup>
                <Form.Select
                  value={filtros.desde.operador}
                  onChange={(e) =>
                    setFiltros({
                      ...filtros,
                      desde: { ...filtros.desde, operador: e.target.value },
                    })
                  }
                  style={{ maxWidth: "80px" }}
                >
                  {operadoresDisponibles.map((op) => (
                    <option key={op.value} value={op.value}>
                      {op.label}
                    </option>
                  ))}
                </Form.Select>
                <Form.Control
                  type="text"
                  value={filtros.desde.valor}
                  onChange={(e) =>
                    setFiltros({
                      ...filtros,
                      desde: { ...filtros.desde, valor: e.target.value },
                    })
                  }
                  placeholder="YYYYQQ"
                  maxLength={6}
                  autoComplete="off"
                />
              </InputGroup>
            </Form.Group>
          </Col>
          <Col md={6}>
            <Form.Group controlId="filtroHasta">
              <Form.Label>Hasta (Quincena)</Form.Label>
              <InputGroup>
                <Form.Select
                  value={filtros.hasta.operador}
                  onChange={(e) =>
                    setFiltros({
                      ...filtros,
                      hasta: { ...filtros.hasta, operador: e.target.value },
                    })
                  }
                  style={{ maxWidth: "80px" }}
                >
                  {operadoresDisponibles.map((op) => (
                    <option key={op.value} value={op.value}>
                      {op.label}
                    </option>
                  ))}
                </Form.Select>
                <Form.Control
                  type="text"
                  value={filtros.hasta.valor}
                  onChange={(e) =>
                    setFiltros({
                      ...filtros,
                      hasta: { ...filtros.hasta, valor: e.target.value },
                    })
                  }
                  placeholder="YYYYQQ"
                  maxLength={6}
                  autoComplete="off"
                />
              </InputGroup>
            </Form.Group>
          </Col>
        </Row>
        <Row className="mt-3">
          <Col md={6}>
            <Form.Group controlId="filtroStatus">
              <Form.Label>Estatus de Pago</Form.Label>
              <Form.Select
                value={filtros.status}
                onChange={(e) =>
                  setFiltros({ ...filtros, status: e.target.value })
                }
              >
                <option value="">TODOS</option>
                {statusDisponibles.map((s) => (
                  <option key={s.value} value={s.value}>
                    {s.label}
                  </option>
                ))}
              </Form.Select>
            </Form.Group>
          </Col>
        </Row>
        <div className="d-flex justify-content-end gap-2 mt-3">
          <Button variant="secondary" onClick={handleLimpiar}>
            Limpiar
          </Button>
          <Button variant="primary" onClick={onBuscar} disabled={loading}>
            {loading ? "Buscando..." : "Buscar"}
          </Button>
        </div>
      </Form>
    </Card>
  );
};

export default FiltrosPagos;
