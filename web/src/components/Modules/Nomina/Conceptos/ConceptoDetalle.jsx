import { Card } from "react-bootstrap";
import CodeEditor from "../../../ui/CodeEditor";

const ConceptoDetalle = ({ concepto, w = "initial" }) => {
    if (!concepto) return null;

    const {
        codigoEstatal,
        codigoFederal,
        descripcion,
        tipoConcepto,
        tipo,
        formulaDescription,
        ordenEjecucion,
        idRegla,
        tipoRegla,
        contenidoRegla,
        isrExento,
        isrGravable,
        isrParcial,
        isrPersonalizado,
        esAgrupado,
        idReglaIsrPersonalizado,
        tipoReglaIsrPersonalizado,
        isrPersonalizadoFormulaDescription,
        isrPersonalizadoFormula,
        valorParcialIsr,
        tipoTablaIsr,
        valorReferenciaEconomica,
        sdiIntegra,
        sdi_no_integra,
        sdiParcial,
        valorParcialSdi,
        esPiramidal,
        tipoTabulador,
        periodicidad,
        isstezac,
        visibleRecibo,
        descuentoTerceros,
    } = concepto;

    const renderISR = () => {
        if (isrPersonalizado) {
            return (
                <span className="badge bg-primary me-2">
                    ISR: Personalizado
                </span>
            );
        } else if (isrGravable) {
            return (
                <>
                    <span className="badge bg-success me-2">
                        ISR: Gravable
                    </span>
                    {tipoTablaIsr && (
                        <div>
                            <strong>Tipo Tabla ISR:</strong>{" "}
                            {{
                                1: "QUINCENAL",
                                2: "MENSUAL",
                                3: "ANUAL",
                            }[tipoTablaIsr] ||
                                "No especificado"}
                        </div>
                    )}
                </>
            );
        } else if (isrParcial) {
            return (
                <>
                    <span className="badge bg-warning text-dark me-2">
                        ISR: Parcial
                    </span>
                    <div>
                        <strong>Valor parcial ISR:</strong>{" "}
                        {valorParcialIsr}
                    </div>
                    <div>
                        <strong>
                            Valor de referencia económica:
                        </strong>{" "}
                        {valorReferenciaEconomica}
                    </div>
                </>
            );
        } else if (isrExento) {
            return (
                <span className="badge bg-info text-dark">
                    ISR: Exento
                </span>
            );
        } else {
            return (
                <span className="badge bg-secondary">
                    ISR: No aplica
                </span>
            );
        }
    };

    return (
        <Card style={{ width: w }}>
            <Card.Body>
                <div className="row mb-3 w-100">
                    <div className="col-md-6">
                        <strong>Código Estatal:</strong>{" "}
                        {codigoEstatal}
                    </div>
                    <div className="col-md-6">
                        <strong>Código Federal:</strong>{" "}
                        {codigoFederal}
                    </div>
                </div>

                <div className="mb-3">
                    <strong>Descripción:</strong>
                    <div className="border rounded p-2 bg-light">
                        {descripcion}
                    </div>
                </div>

                <div className="row mb-3">
                    <div className="col-md-6">
                        <strong>Tipo de Concepto:</strong>{" "}
                        {tipoConcepto === "P"
                            ? "Percepción"
                            : "Deducción"}
                    </div>
                    {tipo && (
                        <div className="col-md-6">
                            <strong>Tipo:</strong> {tipo}
                        </div>
                    )}
                </div>

                {formulaDescription && (
                    <div className="mb-3">
                        <strong>
                            Descripción Fórmula:
                        </strong>
                        <div className="border rounded p-2 bg-light">
                            {formulaDescription ||
                                "No especificada"}
                        </div>
                    </div>
                )}
                {idRegla ? (
                    <>
                        <div className="row mb-3 w-100">
                            <div className="col-md-6">
                                <strong>
                                    Tipo de regla:
                                </strong>{" "}
                                {tipoRegla ?? "N/A"}
                            </div>
                            <div className="col-md-6">
                                <strong>
                                    Orden de ejecución:
                                </strong>{" "}
                                {ordenEjecucion ?? "N/A"}
                            </div>
                        </div>
                        <div
                            className="mb-3 w-100"
                            style={{
                                width: "100%",
                                overflowX: "auto",
                            }}
                        >
                            <strong>Fórmula:</strong>
                            <CodeEditor
                                value={contenidoRegla}
                                height="30vh"
                                readOnly={true}
                            />
                        </div>
                    </>
                ) : null}
                <div className="mb-3">{renderISR()}</div>
                {isrPersonalizado &&
                idReglaIsrPersonalizado ? (
                    <>
                        <div className="row mb-3">
                            <div className="col-md-6">
                                <strong>
                                    Tipo de Regla ISR:
                                </strong>{" "}
                                {tipoReglaIsrPersonalizado ??
                                    "N/A"}
                            </div>
                            <div className="col-md-6">
                                <strong>
                                    Agrupar para cálculo de
                                    ISR:
                                </strong>{" "}
                                {esAgrupado ? "Sí" : "No"}
                            </div>
                        </div>

                        {isrPersonalizadoFormulaDescription && (
                            <div className="mb-3">
                                <strong>
                                    Descripción Fórmula ISR:
                                </strong>
                                <div className="border rounded p-2 bg-light">
                                    {
                                        isrPersonalizadoFormulaDescription
                                    }
                                </div>
                            </div>
                        )}

                        <div className="mb-3">
                            <strong>
                                Fórmula ISR Personalizado:
                            </strong>
                            <CodeEditor
                                value={
                                    isrPersonalizadoFormula
                                }
                                height="30vh"
                                readOnly={true}
                            />
                        </div>
                    </>
                ) : null}
                {/* SDI - Comentado pero ordenado por si se activa luego */}
                {/* <div className="mb-3">
          <strong>SDI:</strong>{" "}
          {sdiIntegra
            ? "Integra"
            : sdi_no_integra
            ? "No integra"
            : sdiParcial
            ? "Parcial"
            : "No aplica"}
        </div>
        {sdiParcial && valorParcialSdi && (
          <div className="mb-3">
            <strong>Valor parcial SDI:</strong> {valorParcialSdi}
          </div>
        )} */}

                <div className="row mb-4">
                    <div className="col-md-6">
                        <strong>¿Es piramidal?:</strong>{" "}
                        {esPiramidal === true
                            ? "Sí"
                            : esPiramidal === false
                            ? "No"
                            : "N/A"}
                    </div>
                    <div className="col-md-6">
                        <strong>Tipo Tabulador:</strong>{" "}
                        {tipoTabulador == 1
                            ? "CON PLAN"
                            : tipoTabulador == 2
                            ? "SIN PLAN"
                            : "N/A"}
                    </div>
                </div>

                <div className="row">
                    <div className="col-md-6 mb-3">
                        <strong>
                            Periodicidad de pago:
                        </strong>{" "}
                        {periodicidad}
                    </div>
                    <div className="col-md-6 mb-3">
                        <strong>¿Aplica ISSTEZAC?:</strong>{" "}
                        {isstezac ? "Sí" : "No"}
                    </div>
                    <div className="col-md-6 mb-3">
                        <strong>
                            ¿Descuento de terceros?:
                        </strong>{" "}
                        {descuentoTerceros ? "Sí" : "No"}
                    </div>
                    <div className="col-md-6 mb-3">
                        <strong>
                            ¿Visible en recibo?:
                        </strong>{" "}
                        {visibleRecibo ? "Sí" : "No"}
                    </div>
                </div>
            </Card.Body>
        </Card>
    );
};

export default ConceptoDetalle;
