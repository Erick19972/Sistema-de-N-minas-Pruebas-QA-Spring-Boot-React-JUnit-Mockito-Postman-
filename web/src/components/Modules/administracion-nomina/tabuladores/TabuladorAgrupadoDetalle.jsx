import React, { useEffect, useState, useMemo } from "react";
import { Card } from "react-bootstrap";
import TableContainer from "@common/TableContainer";
import ConceptosService from "@services/nominas/conceptos.service";

const TabuladorAgrupadoDetalle = ({ tabulador }) => {
  const [conceptos, setConceptos] = useState([]);
  const [isLoading, setIsLoading] = useState(true);

  useEffect(() => {
    const fetchData = async () => {
      setIsLoading(true);
      try {
        const conceptosData = await ConceptosService.getConceptosParaOficios();
        setConceptos(conceptosData || []);
      } catch (error) {
        console.error("Error al cargar los conceptos:", error);
      } finally {
        setIsLoading(false);
      }
    };
    fetchData();
  }, []);

  const percepcionesConDescripcion = useMemo(() => {
    if (!tabulador || !tabulador.percepciones || conceptos.length === 0) {
      return [];
    }

    const percepcionesArray = Object.entries(tabulador.percepciones).map(
      ([codigo, monto]) => ({
        codigo,
        monto,
      })
    );

    const merged = percepcionesArray.map(({ codigo, monto }) => {
      const conceptoMatch = conceptos.find(
        (c) => String(c.codigoEstatal) === String(codigo)
      );
      return {
        codigo,
        monto,
        descripcion: conceptoMatch
          ? conceptoMatch.descripcion
          : `Concepto ${codigo}`,
      };
    });

    return merged.sort((a, b) => Number(a.codigo) - Number(b.codigo));
  }, [tabulador, conceptos]);

  if (!tabulador) return null;

  const { cveFed, puesto, categoria, tipoTabuladorNombre } = tabulador;
  const tableHeads = ["Concepto", "Monto"];

  return (
    <Card>
      <Card.Body>
        <div className="row mb-3">
          <div className="col-md-6 mb-2">
            <strong>Clave Federal:</strong> {cveFed}
          </div>
          <div className="col-md-6 mb-2">
            <strong>Puesto:</strong> {puesto}
          </div>
          <div className="col-md-6 mb-2">
            <strong>Categoría:</strong> {categoria}
          </div>
          <div className="col-md-6 mb-2">
            <strong>Tipo de Tabulador:</strong>{" "}
            <span className="badge bg-info-lighten text-info">
              {tipoTabuladorNombre}
            </span>
          </div>
        </div>
        <TableContainer
          title="Percepciones"
          tableHeads={tableHeads}
          hideHeader={true}
        >
          {isLoading ? (
            <tr>
              <td colSpan="2" className="text-center">
                Cargando...
              </td>
            </tr>
          ) : (
            percepcionesConDescripcion.map(({ codigo, monto, descripcion }) => (
              <tr key={codigo}>
                <td>{descripcion}</td>
                <td>
                  {monto.toLocaleString("es-MX", {
                    style: "currency",
                    currency: "MXN",
                  })}
                </td>
              </tr>
            ))
          )}
        </TableContainer>
      </Card.Body>
    </Card>
  );
};

export default TabuladorAgrupadoDetalle;
