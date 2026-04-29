import ConceptoService from "@services/nominas/conceptos.service";
import React, { useState, useRef, useEffect } from "react";
import { Form, Button } from "react-bootstrap";

const BusquedaConcepto = ({ onConceptoSeleccionado }) => {
  const [busqueda, setBusqueda] = useState({
    descripcion: "",
    claveFederal: "",
    claveEstatal: "",
  });

  const [resultados, setResultados] = useState([]);
  const [highlightedIndex, setHighlightedIndex] = useState(-1);
  const optionRefs = useRef([]);

  const handleBuscar = async () => {
    const filtros = {
      descripcion: busqueda.descripcion.trim(),
      claveFederal: busqueda.claveFederal.trim(),
      claveEstatal: busqueda.claveEstatal.trim(),
    };

    const conceptos = await ConceptoService.getConceptosParaOficios(
      busqueda.claveFederal.trim(),
      busqueda.claveEstatal.trim(),
      busqueda.descripcion.trim()
    );
    console.log(conceptos);
    setResultados(conceptos);
    setHighlightedIndex(0);
  };

  const handleKeyDown = (e) => {
    if (e.key === "Enter") {
      e.preventDefault();
      handleBuscar();
    } else if (e.key === "ArrowDown") {
      setHighlightedIndex((prev) =>
        prev < resultados.length - 1 ? prev + 1 : prev
      );
    } else if (e.key === "ArrowUp") {
      setHighlightedIndex((prev) => (prev > 0 ? prev - 1 : 0));
    } else if (e.key === "Tab") {
      setResultados([]);
    }
  };

  const handleSeleccionar = (concepto) => {
    setResultados([]);
    onConceptoSeleccionado?.(concepto);
  };

  useEffect(() => {
    if (highlightedIndex >= 0 && optionRefs.current[highlightedIndex]) {
      optionRefs.current[highlightedIndex].scrollIntoView({
        behavior: "smooth",
        block: "nearest",
      });
    }
  }, [highlightedIndex]);

  return (
    <Form.Group className="mb-3">
      <Form.Label className="fw-bold">Buscar Concepto:</Form.Label>

      <div className="d-flex flex-wrap gap-2 align-items-center">
        <div className="col-2">
          <Form.Control
            type="text"
            placeholder="Cve Estatal"
            value={busqueda.claveEstatal}
            maxLength={2}
            onChange={(e) =>
              setBusqueda({
                ...busqueda,
                claveEstatal: e.target.value.toUpperCase(),
              })
            }
            onKeyDown={handleKeyDown}
          />
        </div>
        <div className="col-2">
          <Form.Control
            type="text"
            placeholder="Cve Federal"
            value={busqueda.claveFederal}
            maxLength={2}
            onChange={(e) =>
              setBusqueda({
                ...busqueda,
                claveFederal: e.target.value.toUpperCase(),
              })
            }
            onKeyDown={handleKeyDown}
          />
        </div>
        <div className="col-6">
          <Form.Control
            type="text"
            placeholder="Descripción"
            value={busqueda.descripcion}
            onChange={(e) =>
              setBusqueda({
                ...busqueda,
                descripcion: e.target.value.toUpperCase(),
              })
            }
            onKeyDown={handleKeyDown}
          />
        </div>
        <div>
          <Button variant="primary" onClick={handleBuscar}>
            Buscar
          </Button>
        </div>
      </div>

      {resultados.length > 0 && (
        <div
          style={{
            maxHeight: 150,
            overflowY: "auto",
            border: "1px solid #ccc",
            marginTop: 4,
          }}
        >
          {resultados.map((concepto, index) => (
            <div
              key={concepto.id}
              ref={(el) => (optionRefs.current[index] = el)}
              className={`px-2 py-1 ${
                highlightedIndex === index ? "bg-secondary text-white" : ""
              }`}
              style={{ cursor: "pointer", borderBottom: "1px solid #eee" }}
              onClick={() => handleSeleccionar(concepto)}
            >
              <strong>
                {concepto.codigoEstatal} -{concepto.codigoFederal} -{" "}
                {concepto.descripcion}
              </strong>
            </div>
          ))}
        </div>
      )}
    </Form.Group>
  );
};

export default BusquedaConcepto;
