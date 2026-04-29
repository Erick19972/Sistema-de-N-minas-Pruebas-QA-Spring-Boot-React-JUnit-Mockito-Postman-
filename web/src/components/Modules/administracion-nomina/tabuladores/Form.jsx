import React, { useState, useEffect, useMemo } from "react";
import { Form, Button, Row, Col } from "react-bootstrap";
import FormField from "@common/FormField";
import fupService from "@services/fupService";
import Card from "@utilitiesComponents/card/Card";
import { useLocation, useNavigate } from "react-router-dom";
import BusquedaConcepto from "@modulesComponents/Nomina/ConceptosPorOficios/BusquedaConcepto";
import TabuladoresService from "@services/nominas/tabuladores.service";
import Swal from "sweetalert2";

const initialFormData = {
  cveFedId: null,
  puestoId: null,
  categoriaId: null,
  percepcionId: null,
  tipoTabuladorId: "",
  tabuladorNombreId: null,
  ammount: "",
};

const initialInputValues = {
  cveFed: "",
  puesto: "",
  categoria: "",
};

const removeDuplicatesByKey = (arr, key) => {
  const seen = new Set();
  return arr.filter((item) => {
    const val = item[key];
    if (seen.has(val)) return false;
    seen.add(val);
    return true;
  });
};

export default function TabuladoresForm() {
  const location = useLocation();
  const navigate = useNavigate();
  const nombreTabId = location.state?.nombreTabId;
  const tabId = location.state?.tabId;

  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState(null);

  const [formData, setFormData] = useState(initialFormData);
  const [inputValues, setInputValues] = useState(initialInputValues);
  const [conceptoSelected, setConceptoSelected] = useState("");

  const [clavesFederalesOptions, setClavesFederalesOptions] = useState([]);
  const [puestosOptions, setPuestosOptions] = useState([]);
  const [categoriasOptions, setCategoriasOptions] = useState([]);

  useEffect(() => {
    if (nombreTabId) {
      setFormData((prev) => ({ ...prev, tabuladorNombreId: nombreTabId }));
    }
  }, [nombreTabId]);

  useEffect(() => {
    const fetchClaves = async () => {
      try {
        const claves = await fupService.getClavesFederales();
        setClavesFederalesOptions(claves || []);
      } catch (err) {
        console.error("Error al cargar claves federales:", err);
        setError("No se pudieron cargar las claves federales.");
      } finally {
        setIsLoading(false);
      }
    };
    fetchClaves();
  }, []);

  useEffect(() => {
    const fetchTabulador = async () => {
      try {
        const tabulador = await TabuladoresService.getTabuladorById(tabId);

        if (tabulador) {
          setFormData({
            cveFedId: tabulador.cveFed.id,
            puestoId: tabulador.puesto.id,
            categoriaId: tabulador.categoria.id,
            percepcionId: tabulador.percepcion.id,
            tipoTabuladorId: tabulador.pk.tipoTabuladorId.toString(),
            tabuladorNombreId: tabulador.tabuladorNombre.id,
            ammount: tabulador.ammount,
          });

          setInputValues({
            cveFed: tabulador.cveFed.cvefed,
            puesto: tabulador.puesto.name,
            categoria: tabulador.categoria.name,
          });

          setConceptoSelected(
            `${tabulador.percepcion.codigoEstatal} - ${tabulador.percepcion.codigoFederal} - ${tabulador.percepcion.descripcion}`
          );
        }
      } catch (err) {
        console.error("Error al cargar el tabulador:", err);
        setError("No se pudo cargar la información del tabulador.");
      }
    };

    if (tabId) {
      fetchTabulador();
    }
  }, [tabId]);

  useEffect(() => {
    const fetchPuestos = async () => {
      if (inputValues.cveFed) {
        const claveValida = clavesFederalesOptions.find(
          (c) => c.cvefed === inputValues.cveFed
        );
        if (!claveValida) {
          setPuestosOptions([]);
          return;
        }

        try {
          const result = await fupService.getPuestosPorClaveFederal(
            inputValues.cveFed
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
  }, [inputValues.cveFed, clavesFederalesOptions]);

  useEffect(() => {
    const fetchCategorias = async () => {
      const puestoObj = puestosOptions.find(
        (p) => p.puestoName === inputValues.puesto
      );
      const puestoId = puestoObj?.puestoId;

      if (puestoId && inputValues.cveFed) {
        try {
          const result = await fupService.getCategoriasPorClaveYPuesto(
            inputValues.cveFed,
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
  }, [inputValues.puesto, inputValues.cveFed, puestosOptions]);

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

  const isFormValid = useMemo(() => {
    return (
      formData.cveFedId &&
      formData.puestoId &&
      formData.categoriaId &&
      formData.percepcionId &&
      formData.tipoTabuladorId &&
      formData.ammount &&
      Number(formData.ammount) > 0
    );
  }, [formData]);

  const handleInputChange = (e) => {
    const { name, value } = e.target;
    setInputValues((prev) => ({ ...prev, [name]: value }));
    if (name === "cveFed") {
      setInputValues((prev) => ({ ...prev, puesto: "", categoria: "" }));
      setFormData((prev) => ({ ...prev, puestoId: null, categoriaId: null }));
    }
    if (name === "puesto") {
      setInputValues((prev) => ({ ...prev, categoria: "" }));
      setFormData((prev) => ({ ...prev, categoriaId: null }));
    }
  };

  const handleSuggestionBlur = (e) => {
    const { name, value } = e.target;
    let foundId = null;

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

    const idField = `${name}Id`;
    if (foundId) {
      setFormData((prev) => ({ ...prev, [idField]: foundId }));
    } else if (value !== "") {
      setInputValues((prev) => ({ ...prev, [name]: "" }));
      setFormData((prev) => ({ ...prev, [idField]: null }));
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!isFormValid) {
      Swal.fire({
        icon: "warning",
        title: "Campos incompletos",
        text: "Por favor, asegúrate de llenar todos los campos requeridos.",
      });
      return;
    }
    if (tabId) {
      try {
        await TabuladoresService.updateTabulador(tabId, formData);
        Swal.fire({
          icon: "success",
          title: "¡Actualizado!",
          text: "El tabulador se ha actualizado correctamente.",
          timer: 2000,
          showConfirmButton: false,
        });
        setFormData({ ...initialFormData, tabuladorNombreId: nombreTabId });
        setInputValues(initialInputValues);
        setConceptoSelected("");
      } catch (err) {
        console.error("Error al actualizar:", err);
        Swal.fire({
          icon: "error",
          title: "Error al guardar",
          text: `Ocurrió un problema al enviar los datos. ${err.message || ""}`,
        });
      }
    } else {
      try {
        await TabuladoresService.createTabulador(formData);
        Swal.fire({
          icon: "success",
          title: "¡Guardado!",
          text: "El tabulador se ha creado correctamente.",
          timer: 2000,
          showConfirmButton: false,
        });
        setFormData({ ...initialFormData, tabuladorNombreId: nombreTabId });
        setInputValues(initialInputValues);
        setConceptoSelected("");
      } catch (err) {
        console.error("Error al guardar:", err);
        Swal.fire({
          icon: "error",
          title: "Error al guardar",
          text: `Ocurrió un problema al enviar los datos. ${err.message || ""}`,
        });
      }
    }
  };

  if (isLoading) {
    return (
      <Card title="Cargando...">
        <p>Cargando catálogos iniciales...</p>
      </Card>
    );
  }

  if (error) {
    return (
      <Card title="Error">
        <div className="alert alert-danger">{error}</div>
      </Card>
    );
  }

  return (
    <Card title={tabId ? "Editar Tabulador" : "Crear Tabulador"}>
      <Form onSubmit={handleSubmit}>
        <Row className="g-3">
          <Col lg={3}>
            <FormField
              label="Clave Federal"
              name="cveFed"
              type="text"
              placeholder="Escribe para buscar..."
              value={inputValues.cveFed}
              onChange={handleInputChange}
              onBlur={handleSuggestionBlur}
              suggestions={cveFedSuggestions}
            />
          </Col>
          <Col lg={6}>
            <FormField
              label="Puesto"
              name="puesto"
              type="text"
              placeholder={
                !inputValues.cveFed
                  ? "Selecciona una clave federal"
                  : "Escribe para buscar..."
              }
              value={inputValues.puesto}
              onChange={handleInputChange}
              onBlur={handleSuggestionBlur}
              suggestions={puestosSuggestions}
              disabled={!inputValues.cveFed || puestosSuggestions.length === 0}
            />
          </Col>
          <Col lg={3}>
            <FormField
              label="Categoría"
              name="categoria"
              type="text"
              placeholder={
                !inputValues.puesto
                  ? "Selecciona un puesto"
                  : "Escribe para buscar..."
              }
              value={inputValues.categoria}
              onChange={handleInputChange}
              onBlur={handleSuggestionBlur}
              suggestions={categoriasSuggestions}
              disabled={
                !inputValues.puesto || categoriasSuggestions.length === 0
              }
            />
          </Col>
        </Row>
        <Row>
          <BusquedaConcepto
            onConceptoSeleccionado={(concepto) => {
              setFormData((prev) => ({
                ...prev,
                percepcionId: concepto.id,
              }));
              setConceptoSelected(
                `${concepto.codigoEstatal} - ${concepto.codigoFederal} - ${concepto.descripcion}`
              );
            }}
          />
        </Row>
        <Row>
          <FormField
            label="Concepto Seleccionado"
            value={conceptoSelected}
            placeholder="Busca y selecciona un Concepto"
            disabled
          />
        </Row>
        <Row>
          <Col md={4}>
            <FormField
              label="Tipo Tabulador"
              type="select"
              name="tipoTabuladorId"
              options={[
                { value: "1", label: "CON PLAN" },
                { value: "2", label: "SIN PLAN" },
                { value: "3", label: "INTERINO" },
              ]}
              value={formData.tipoTabuladorId}
              onChange={(e) =>
                setFormData({ ...formData, tipoTabuladorId: e.target.value })
              }
            />
          </Col>
          <Col md={4}>
            <FormField
              label="Monto"
              type="number"
              name="ammount"
              min={0}
              value={formData.ammount}
              onChange={(e) =>
                setFormData({ ...formData, ammount: e.target.value })
              }
            />
          </Col>
        </Row>

        <div className="d-flex gap-3 justify-content-end mt-4">
          <Button variant="outline-secondary" onClick={() => navigate(-1)}>
            Cancelar
          </Button>
          <Button variant="primary" type="submit" disabled={!isFormValid}>
            {tabId ? "Actualizar" : "Guardar"}
          </Button>
        </div>
      </Form>
    </Card>
  );
}
