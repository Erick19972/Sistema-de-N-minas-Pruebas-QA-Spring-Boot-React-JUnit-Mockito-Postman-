import React, { useState, useEffect, useMemo } from "react";
import { Row, Col, Button } from "react-bootstrap";
import FormField from "@common/FormField";
import fupService from "@services/fupService";

const removeDuplicatesByKey = (arr, key) => {
  const seen = new Set();
  return arr.filter((item) => {
    const val = item[key];
    if (seen.has(val)) return false;
    seen.add(val);
    return true;
  });
};

export default function FiltroTabuladores({
  filtros,
  setFiltros,
  onSearch,
  withTipoTabulador,
}) {
  const [isLoading, setIsLoading] = useState(true);
  const [clavesFederalesOptions, setClavesFederalesOptions] = useState([]);
  const [puestosOptions, setPuestosOptions] = useState([]);
  const [categoriasOptions, setCategoriasOptions] = useState([]);

  const tipoTabuladorOptions = [
    { value: 1, label: "CON PLAN" },
    { value: 2, label: "SIN PLAN" },
    { value: 3, label: "INTERINOS" },
  ];

  useEffect(() => {
    const fetchClaves = async () => {
      setIsLoading(true);
      try {
        const claves = await fupService.getClavesFederales();
        setClavesFederalesOptions(claves || []);
      } catch (err) {
        console.error("Error al cargar claves federales:", err);
      } finally {
        setIsLoading(false);
      }
    };
    fetchClaves();
  }, []);

  useEffect(() => {
    const fetchPuestos = async () => {
      if (filtros.cveFed) {
        const claveValida = clavesFederalesOptions.find(
          (c) => c.cvefed === filtros.cveFed
        );
        if (!claveValida) {
          setPuestosOptions([]);
          return;
        }
        try {
          const result = await fupService.getPuestosPorClaveFederal(
            filtros.cveFed
          );
          const cleaned = removeDuplicatesByKey(result, "puestoName");
          setPuestosOptions(cleaned);
        } catch (error) {
          console.error("Error al cargar puestos:", error);
          setPuestosOptions([]);
        }
      } else {
        setPuestosOptions([]);
      }
    };
    fetchPuestos();
  }, [filtros.cveFed, clavesFederalesOptions]);

  useEffect(() => {
    const fetchCategorias = async () => {
      const puestoObj = puestosOptions.find(
        (p) => p.puestoName === filtros.puesto
      );
      const puestoId = puestoObj?.puestoId;
      if (puestoId && filtros.cveFed) {
        try {
          const result = await fupService.getCategoriasPorClaveYPuesto(
            filtros.cveFed,
            puestoId
          );
          const cleaned = removeDuplicatesByKey(result, "categoriaName");
          setCategoriasOptions(cleaned);
        } catch (error) {
          console.error("Error al cargar categorías:", error);
          setCategoriasOptions([]);
        }
      } else {
        setCategoriasOptions([]);
      }
    };
    fetchCategorias();
  }, [filtros.puesto, filtros.cveFed, puestosOptions]);

  const cveFedSuggestions = useMemo(
    () => clavesFederalesOptions.map((cf) => cf.cvefed),
    [clavesFederalesOptions]
  );
  const puestosSuggestions = useMemo(
    () => puestosOptions.map((p) => p.puestoName),
    [puestosOptions]
  );
  const categoriasSuggestions = useMemo(
    () => categoriasOptions.map((c) => c.categoriaName),
    [categoriasOptions]
  );

  const handleInputChange = (e) => {
    const { name, value } = e.target;
    setFiltros((prev) => {
      const newFiltros = { ...prev, [name]: value };
      if (name === "cveFed") {
        newFiltros.puesto = "";
        newFiltros.categoria = "";
        newFiltros.puestoId = null;
        newFiltros.categoriaId = null;
      }
      if (name === "puesto") {
        newFiltros.categoria = "";
        newFiltros.categoriaId = null;
      }
      if (name === "tipoTabulador") {
        newFiltros.tipoTabuladorId = value ? parseInt(value, 10) : null;
      }
      return newFiltros;
    });
  };

  const handleSuggestionBlur = (e) => {
    const { name, value } = e.target;
    let foundId = null;
    const idField = `${name}Id`;

    if (name === "cveFed") {
      const match = clavesFederalesOptions.find((opt) => opt.cvefed === value);
      foundId = match ? match.id : null;
    } else if (name === "puesto") {
      const match = puestosOptions.find((opt) => opt.puestoName === value);
      foundId = match ? match.puestoId : null;
    } else if (name === "categoria") {
      const match = categoriasOptions.find(
        (opt) => opt.categoriaName === value
      );
      foundId = match ? match.categoriaId : null;
    }

    if (foundId) {
      setFiltros((prev) => ({ ...prev, [idField]: foundId }));
    } else if (value !== "") {
      setFiltros((prev) => ({ ...prev, [name]: "", [idField]: null }));
    }
  };

  const handleClear = () => {
    setFiltros({
      cveFed: "",
      puesto: "",
      categoria: "",
      tipoTabulador: "",
      cveFedId: null,
      puestoId: null,
      categoriaId: null,
      tipoTabuladorId: null,
    });
  };

  return (
    <Row className="g-3 align-items-center">
      <Col lg={2} md={6}>
        <FormField
          label="Clave Federal"
          name="cveFed"
          type="text"
          placeholder="Buscar clave..."
          value={filtros.cveFed}
          onChange={handleInputChange}
          onBlur={handleSuggestionBlur}
          suggestions={cveFedSuggestions}
          disabled={isLoading}
        />
      </Col>
      <Col lg={3} md={6}>
        <FormField
          label="Puesto"
          name="puesto"
          type="text"
          placeholder={
            !filtros.cveFed ? "Selecciona una clave" : "Buscar puesto..."
          }
          value={filtros.puesto}
          onChange={handleInputChange}
          onBlur={handleSuggestionBlur}
          suggestions={puestosSuggestions}
          disabled={!filtros.cveFed || puestosSuggestions.length === 0}
        />
      </Col>
      <Col lg={3} md={6}>
        <FormField
          label="Categoría"
          name="categoria"
          type="text"
          placeholder={
            !filtros.puesto ? "Selecciona un puesto" : "Buscar categoría..."
          }
          value={filtros.categoria}
          onChange={handleInputChange}
          onBlur={handleSuggestionBlur}
          suggestions={categoriasSuggestions}
          disabled={!filtros.puesto || categoriasSuggestions.length === 0}
        />
      </Col>
      {withTipoTabulador && (
        <Col lg={2} md={6}>
          <FormField
            label="Tipo de Tabulador"
            name="tipoTabulador"
            type="select"
            value={filtros.tipoTabulador}
            onChange={handleInputChange}
            options={tipoTabuladorOptions}
          />
        </Col>
      )}
      <Col lg={2} md={12} className="d-flex">
        <Button
          variant="outline-secondary"
          type="button"
          onClick={() => {
            handleClear();
            onSearch();
          }}
          className="me-2 w-100"
        >
          Limpiar
        </Button>
        <Button
          variant="primary"
          type="button"
          onClick={onSearch}
          className="w-100"
        >
          Buscar
        </Button>
      </Col>
    </Row>
  );
}
