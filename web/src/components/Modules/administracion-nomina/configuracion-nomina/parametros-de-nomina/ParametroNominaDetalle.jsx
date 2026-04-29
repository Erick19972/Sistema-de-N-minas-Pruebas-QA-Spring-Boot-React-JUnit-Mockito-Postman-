import { Card, Badge, Row, Col } from 'react-bootstrap';

const ParametroNominaDetalle = ({ parametro }) => {
    if (!parametro) return null;

    const {
        id,
        clave,
        descripcion,
        desde,
        hasta,
        tipodato,
        valor,
        salarioMinimo, 
        salarioMinimoMensual,
        valorUmaMensual, 
        estatus
    } = parametro;

    const formatCurrency = (value) => {
        if (value === null || value === undefined || isNaN(value)) return "No disponible";
        return new Intl.NumberFormat("es-MX", {
            style: "currency",
            currency: "MXN",
        }).format(value);
    };

    return (
        <Card border="light">
            <Card.Body>
                <h5 className="mb-3">Información General</h5>
                <Row className="mb-2">
                    <Col md={4}>
                        <strong className="me-2">ID:</strong>
                        {id}
                    </Col>
                    <Col md={8}>
                        <strong className="me-2">Clave:</strong>
                        {clave}
                    </Col>
                </Row>
                <div className="mb-3">
                    <strong>Descripción:</strong>
                    <div className="border rounded p-2 bg-light mt-1">
                        {descripcion || "No disponible"}
                    </div>
                </div>

                <hr />

                <h5 className="mb-3">Reglas y Valores</h5>
                <Row className="mb-2">
                    <Col md={4}>
                        <strong className="me-2">Tipo de Dato:</strong>
                        <Badge bg="info">{tipodato || "N/A"}</Badge>
                    </Col>
                    <Col md={4}>
                        <strong className="me-2">Desde:</strong>
                        {desde ?? "No disponible"}
                    </Col>
                    <Col md={4}>
                        <strong className="me-2">Hasta:</strong>
                        {hasta ?? "No disponible"}
                    </Col>
                </Row>
                 <div className="text-md-center my-3">
                    <strong className="text-dark fs-6 d-block">Valor:</strong>
                    <span className="fs-4 fw-bold text-success">
                      {tipodato === 'NUMERICO' ? formatCurrency(valor) : (valor || "No disponible")}
                    </span>
                </div>

                <hr />
                
                <h5 className="mb-3">Valores Adicionales</h5>
                <Row>
                    <Col md={4}>
                        <strong className="me-2">Salario Mínimo:</strong>
                        {formatCurrency(salarioMinimo)}
                    </Col>
                    <Col md={4}>
                        <strong className="me-2">Salario Mínimo Mensual:</strong>
                        {formatCurrency(salarioMinimoMensual)}
                    </Col>
                    <Col md={4}>
                        <strong className="me-2">Valor UMA Mensual:</strong>
                        {formatCurrency(valorUmaMensual)}
                    </Col>
                </Row>
                 <Row className="mt-3">
                     <Col>
                         <strong className="me-2">Estatus:</strong>
                         <Badge bg={estatus === 1 ? "success" : "danger"}>
                             {estatus === 1 ? "Activo" : "Inactivo"}
                         </Badge>
                     </Col>
                 </Row>

            </Card.Body>
        </Card>
    );
};

export default ParametroNominaDetalle;
