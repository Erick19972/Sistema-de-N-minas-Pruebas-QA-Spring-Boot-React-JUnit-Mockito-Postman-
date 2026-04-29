import { useEffect, useState, useRef } from "react";
import FormField from "@common/FormField";
import ConceptosService from "@services/nominas/conceptos.service";
import Card from "@utilitiesComponents/card/Card";
import { Button, Modal, Form } from "react-bootstrap";
import ConceptoDetalle from "../Conceptos/ConceptoDetalle";

import { useSearchParams } from "react-router-dom";
import { useNavigate } from "react-router-dom";
import Swal from "sweetalert2";
import { javascript } from "@codemirror/lang-javascript";


import { usePermission } from "@hooks/usePermission";
import { usePermissionScreens } from "@hooks/usePermissionScreens";
import { PANTALLAS } from "@utils/constantes-sistema/pantallas";
import { use } from "react";
import { axiosInstance } from "@utils/axios.config";

const FormularioTipoNomina = () => {
  const lastKeyTimeRef = useRef(Date.now());
  const optionRefs = useRef([]);
  const { can } = usePermission();
  usePermissionScreens(PANTALLAS.DETALLE_TIPO_NOMINA);
  const [conceptos, setConceptos] = useState([]);
  const [conceptosFiltrados, setConceptosFiltrados] = useState([]);
  const [conceptosAgregados, setConceptosAgregados] = useState([]);
  const [formData, setFormData] = useState({
    id: "",
    tipo: "",
    descripcion: "",
    habilitado: null,
    tomarIncidencias: false,
    tomarTodosConceptos: false,
    seleccionarConceptos: false,

    cicloNomina: "",
    claveInterna: "",
    cicloCalculo: "",
    fechaInicio: "",
    fechaFin: "",
    estatus: 1
  });


  const [busqueda, setBusqueda] = useState("");
  const [highlightedIndex, setHighlightedIndex] = useState(-1);
  const [showModal, setShowModal] = useState(false);
  const [conceptoSeleccionado, setConceptoSeleccionado] = useState(null);
  const [isSearching, setIsSearching] = useState(false);
  const debounceTimeoutRef = useRef(null);
  const [searchParams] = useSearchParams();
  const id = searchParams.get("id");
  const navigate = useNavigate();

  useEffect(() => {
    const fetchTipoNominaPorId = async () => {
      if (!id) return;

      try {
        const response = await axiosInstance.get(
          `/recursos_humanos/api/nomina/tipos-nomina/${id}`
        );

        const data = response.data;
        console.log("✅ Datos obtenidos desde el backend:", data);

        const tipoNominaData = Array.isArray(data) ? data[0] : data;

        const tipoValor =
          tipoNominaData.tipoNomina.tipoNomina === "ORDINARIA" ? "1" : "2";

        setFormData({
          id: tipoNominaData.tipoNomina.id,
          tipo: tipoValor,
          descripcion: tipoNominaData.tipoNomina.descripcion,
          habilitado: tipoNominaData.tipoNomina.habilitado,

          cicloNomina: tipoNominaData.tipoNomina.cicloNomina,
          claveInterna: tipoNominaData.tipoNomina.claveInterna,
          cicloCalculo: tipoNominaData.tipoNomina.cicloCalculo,
          fechaInicio: tipoNominaData.tipoNomina.fechaInicio,
          fechaFin: tipoNominaData.tipoNomina.fechaFin,
          estatus: tipoNominaData.tipoNomina.estatus,

          tomarIncidencias: tipoNominaData.tipoNomina.tomarIncidencias || false,
          tomarTodosConceptos: tipoNominaData.tipoNomina.tomarTodosConceptos || false,
          seleccionarConceptos: tipoNominaData.tipoNomina.seleccionarConceptos || false,
        });


        if (tipoNominaData.percepcionId) {
          setConceptosAgregados([tipoNominaData.percepcionId]);
        }
      } catch (error) {
        console.error("❌ Error al cargar tipo de nómina:", error);
      }
    };

    fetchTipoNominaPorId();
  }, [id]);

  useEffect(() => {
    clearTimeout(debounceTimeoutRef.current);
    const searchTerm = busqueda.trim();
    if (searchTerm === "") {
      setConceptosFiltrados([]);
      setIsSearching(false);
      return;
    }
    setIsSearching(true);
    debounceTimeoutRef.current = setTimeout(async () => {
      try {
        const searchByDescription = ConceptosService.getConceptos(0, 10, {
          descripcion: searchTerm,
        });
        const searchByStateCode = ConceptosService.getConceptos(0, 10, {
          cveEstatal: searchTerm,
        });
        const searchByFederalCode = ConceptosService.getConceptos(0, 10, {
          cveFederal: searchTerm,
        });
        const responses = await Promise.all([
          searchByDescription,
          searchByStateCode,
          searchByFederalCode,
        ]);
        const allConcepts = responses.flatMap(
          (response) => response.content || []
        );
        const uniqueConceptsMap = new Map();
        allConcepts.forEach((concepto) => {
          uniqueConceptsMap.set(concepto.id, concepto);
        });
        const uniqueConcepts = Array.from(uniqueConceptsMap.values());
        const sortedConceptos = uniqueConcepts.sort((a, b) => {
          if (a.tipoConcepto < b.tipoConcepto) return -1;
          if (a.tipoConcepto > b.tipoConcepto) return 1;
          if (a.codigoEstatal < b.codigoEstatal) return -1;
          if (a.codigoEstatal > b.codigoEstatal) return 1;
          return 0;
        });

        setConceptosFiltrados(sortedConceptos);
      } catch (error) {
        console.error("Error al realizar búsquedas en paralelo:", error);
        setConceptosFiltrados([]);
      } finally {
        setIsSearching(false);
      }
    }, 350);

    return () => clearTimeout(debounceTimeoutRef.current);
  }, [busqueda]);

  const handleGuardarTipoNomina = async () => {
    if (!formData.tipo || !formData.descripcion.trim()) {
      Swal.fire({
        icon: "warning",
        title: "Campos incompletos",
        text: "Por favor, completa la descripción y selecciona el tipo de nómina.",
      });
      return;
    }

    const TIPO_NOMINA_MAP = {
      1: "ORDINARIA",
      2: "EXTRAORDINARIA",
    };

    const ID_NOMINA_BACKEND = {
      1: 4, // ORDINARIO
      2: 5, // EXTRAORDINARIO
    };


    const tipoNominaTexto = TIPO_NOMINA_MAP[formData.tipo];

    if (!tipoNominaTexto) {
      Swal.fire({
        icon: "error",
        title: "Tipo inválido",
        text: "Selecciona un tipo de nómina válido.",
      });
      return;
    }

    const tipoNominaObject = {
      id: formData.id || null,
      idNomina: ID_NOMINA_BACKEND[formData.tipo],
      tipo: "QUINCENAL",
      descripcion: formData.descripcion,
      habilitado: 1,
      tipoNomina: tipoNominaTexto,

      cicloNomina: formData.cicloNomina,
      claveInterna: formData.claveInterna,
      cicloCalculo: formData.cicloCalculo,
      fechaInicio: formData.fechaInicio,
      fechaFin: formData.fechaFin,
      estatus: formData.estatus,

      tomarIncidencias: formData.tomarIncidencias,
      tomarTodosConceptos: formData.tomarTodosConceptos,
      seleccionarConceptos: formData.seleccionarConceptos,
    };



    let percepcionIds = [];
    if (formData.seleccionarConceptos) {
      percepcionIds = conceptosAgregados.map((c) => c.id);
    }

    /* --------------   👇👇 IMPRIMIR EN CONSOLA 👇👇   ---------------- */

    console.log("📦 OBJETO QUE SE ENVÍA AL BACKEND:");
    console.log("👉 tipoNominaObject:", tipoNominaObject);
    console.log("👉 percepcionIds:", percepcionIds);
    console.log("👉 ID en modo edición (si existe):", id);

    /* --------------   👆👆 IMPRIMIR EN CONSOLA 👆👆   ---------------- */


    try {
      if (id) {
        await axiosInstance.put(
          "/recursos_humanos/api/nomina/tipos-nomina/actualizar-conceptos",
          {
            tipoNomina: tipoNominaObject,
            percepcionIds: percepcionIds,
          }
        );

        await Swal.fire({
          icon: "success",
          title: "Actualizado",
          text: "Tipo de nómina actualizado correctamente.",
          confirmButtonText: "Aceptar",
        });

        navigate("/nomina/configuracion-de-nomina/tipos-nomina");
      } else {
        const response = await axiosInstance.post(
          "/recursos_humanos/api/nomina/tipos-nomina",
          tipoNominaObject
        );

        const nuevoTipoNominaId = response.data.id;

        if (percepcionIds.length > 0) {
          await axiosInstance.post(
            "/recursos_humanos/api/nomina/tipos-nomina/conceptos",
            {
              tipoNominaId: nuevoTipoNominaId,
              percepcionIds: percepcionIds,
            }
          );

          // ⬇️ AQUI AGREGAS EL LOG QUE QUIERES
          console.log("📌 Conceptos guardados en BD:");
          console.log({
            tipoNominaId: nuevoTipoNominaId,
            percepcionIds: percepcionIds,
          });
        }

        await Swal.fire({
          icon: "success",
          title: "Creado",
          text: `Tipo de nómina creado correctamente.`,
          confirmButtonText: "Aceptar",
        });

        navigate("/nomina/configuracion-de-nomina/tipos-nomina");
      }

      setFormData({
        id: "",
        tipo: "",
        descripcion: "",
        habilitado: null,
      });
      setConceptosAgregados([]);
    } catch (error) {
      Swal.fire({
        icon: "error",
        title: "Error",
        text: error.message || "Ocurrió un error al guardar.",
      });
      console.error("Error al guardar/actualizar tipo de nómina:", error);
    }
  };

  const handleChange = async (key, value) => {
    if (
      key === "seleccionarConceptos" &&
      value === false &&
      conceptosAgregados.length > 0
    ) {
      const result = await Swal.fire({
        title: "¿Estás seguro?",
        text: "Al deseleccionar esta opción, se eliminarán todos los conceptos que has agregado. ¿Deseas continuar?",
        icon: "warning",
        showCancelButton: true,
        confirmButtonColor: "#3085d6",
        cancelButtonColor: "#d33",
        confirmButtonText: "Sí, eliminar conceptos",
        cancelButtonText: "Cancelar",
      });
      if (result.isConfirmed) {
        setFormData((prev) => ({
          ...prev,
          seleccionarConceptos: false,
          tomarTodosConceptos: false,
        }));
        setConceptosAgregados([]);
        setBusqueda("");
      }
      return;
    }
    setFormData((prev) => {
      const newState = { ...prev, [key]: value };
      if (key === "tomarTodosConceptos" && value === true) {
        newState.seleccionarConceptos = false;
      }
      if (key === "seleccionarConceptos" && value === true) {
        newState.tomarTodosConceptos = false;
      }
      return newState;
    });
    if (key === "seleccionarConceptos" && value === false) {
      setConceptosAgregados([]);
      setBusqueda("");
    }
  };

  const handleBusquedaChange = (e) => {
    const value = e.target.value;
    setBusqueda(value);
    setHighlightedIndex(0);
  };

  const handleAgregarConcepto = (concepto) => {
    if (concepto && !conceptosAgregados.some((c) => c.id === concepto.id)) {
      setConceptosAgregados((prev) => [...prev, concepto]);
    }

    setBusqueda("");
    setConceptosFiltrados([]);
    setHighlightedIndex(-1);
  };

  const handleBusquedaKeyDown = (e) => {
    lastKeyTimeRef.current = Date.now();

    if (e.key === "ArrowDown") {
      e.preventDefault();
      setHighlightedIndex((prev) =>
        prev < conceptosFiltrados.length - 1 ? prev + 1 : prev
      );
    } else if (e.key === "ArrowUp") {
      e.preventDefault();
      setHighlightedIndex((prev) => (prev > 0 ? prev - 1 : 0));
    } else if (e.key === "Enter") {
      e.preventDefault();
      if (
        highlightedIndex >= 0 &&
        highlightedIndex < conceptosFiltrados.length
      ) {
        handleAgregarConcepto(conceptosFiltrados[highlightedIndex]);
      }
    }
  };

  const handleEliminarConcepto = (id) => {
    setConceptosAgregados((prev) => prev.filter((c) => c.id !== id));
  };

  const handleSubmit = () => {
    const payload = {
      ...formData,
      conceptos: conceptosAgregados,
    };
    console.log("Payload enviado:", payload);
  };

  const handleVerMas = (concepto) => {
    setConceptoSeleccionado(concepto);
    setShowModal(true);
  };

  const handleCloseModal = () => {
    setShowModal(false);
    setConceptoSeleccionado(null);
  };

  useEffect(() => {
    if (highlightedIndex >= 0 && optionRefs.current[highlightedIndex]) {
      const now = Date.now();
      const diff = now - lastKeyTimeRef.current;
      lastKeyTimeRef.current = now;

      optionRefs.current[highlightedIndex].scrollIntoView({
        block: "nearest",
        behavior: diff > 100 ? "smooth" : "auto",
      });
    }
  }, [highlightedIndex]);

  return (
    <>
      <Card title="Tipo Nómina">
        <FormField
          label="Tipo"
          placeholder="Selecciona un tipo de nómina"
          type="select"
          options={[
            { label: "Ordinario", value: 1 },
            { label: "Extraordinario", value: 2 },
          ]}
          value={formData.tipo}
          onChange={(e) => handleChange("tipo", e.target.value)}
        />
        <FormField
          label="Descripción"
          placeholder="Ingresa una descripción para el tipo de Nómina"
          value={formData.descripcion}
          onChange={(e) => handleChange("descripcion", e.target.value)}
        />
        <div className="col-12 mb-4 mt-3">
          <Form.Group className="border p-3 rounded bg-light">
            <Form.Check
              type="checkbox"
              label="Tomar en cuenta incidencias"
              checked={formData.tomarIncidencias}
              onChange={(e) =>
                handleChange("tomarIncidencias", e.target.checked)
              }
            />
            <Form.Check
              type="checkbox"
              label="Tomar en cuenta todos los Conceptos Tabulares"
              checked={formData.tomarTodosConceptos}
              onChange={(e) =>
                handleChange("tomarTodosConceptos", e.target.checked)
              }
              disabled={formData.seleccionarConceptos}
            />
            <Form.Check
              type="checkbox"
              label="Seleccionar Conceptos Tabulares"
              checked={formData.seleccionarConceptos}
              onChange={(e) =>
                handleChange("seleccionarConceptos", e.target.checked)
              }
              disabled={formData.tomarTodosConceptos}
            />
          </Form.Group>
        </div>
        {formData.seleccionarConceptos && (
          <Form.Group className="mb-3">
            <Form.Label className="fw-bold" style={{ color: "black" }}>
              Buscar Concepto:
            </Form.Label>
            <Form.Control
              type="text"
              placeholder="Buscar por clave o descripción"
              value={busqueda}
              onChange={handleBusquedaChange}
              onKeyDown={handleBusquedaKeyDown}
            />
            {busqueda && (
              <div
                style={{
                  maxHeight: 150,
                  overflowY: "auto",
                  border: "1px solid #ccc",
                  marginTop: 4,
                }}
              >
                {isSearching && (
                  <div className="px-2 py-1 text-muted">Buscando...</div>
                )}

                {!isSearching &&
                  conceptosFiltrados.length === 0 &&
                  busqueda.length > 1 && (
                    <div className="px-2 py-1 text-muted">
                      No se encontraron resultados.
                    </div>
                  )}

                {conceptosFiltrados.map((c, index) => (
                  <div
                    key={c.id}
                    ref={(el) => (optionRefs.current[index] = el)}
                    className={`px-2 py-1 ${highlightedIndex === index ? "highlighted" : ""
                      }`}
                    style={{
                      cursor: "pointer",
                      borderBottom: "1px solid #eee",
                      backgroundColor:
                        highlightedIndex === index ? "#b19896" : "white",
                    }}
                    onClick={() => handleAgregarConcepto(c)}
                  >
                    <strong>{`${c.tipoConcepto}-${c.codigoEstatal}${c.codigoFederal ? `-${c.codigoFederal}` : ""
                      }`}</strong>{" "}
                    - {c.descripcion}
                  </div>
                ))}
              </div>
            )}
          </Form.Group>
        )}

        {conceptosAgregados.length > 0 && (
          <div style={{ marginTop: "1rem" }}>
            <Card title="Conceptos Agregados">
              {conceptosAgregados.map((c) => (
                <div
                  key={c.id}
                  className="d-flex justify-content-between align-items-center px-3 py-2 border-bottom"
                >
                  <div style={{ flex: 1 }}>
                    <strong>{`${c.tipoConcepto}-${c.codigoEstatal}${c.codigoFederal ? `-${c.codigoFederal}` : ""
                      }`}</strong>{" "}
                    <div style={{ fontSize: "0.85rem", color: "#666" }}>
                      {c.descripcion}
                    </div>
                  </div>
                  <div className="d-flex gap-2">
                    <Button
                      variant="outline-secondary"
                      size="sm"
                      onClick={() => handleVerMas(c)}
                    >
                      Ver más
                    </Button>
                    <Button
                      variant="outline-danger"
                      size="sm"
                      onClick={() => handleEliminarConcepto(c.id)}
                    >
                      Eliminar
                    </Button>
                  </div>
                </div>
              ))}
            </Card>
          </div>
        )}

        <hr />
        {can("Agregar Tipo Nómina") && (
          <Button
            onClick={handleGuardarTipoNomina}
            variant="primary"
            style={{ marginTop: "1rem" }}
          >
            Enviar
          </Button>
        )}
      </Card>

      <Modal
        show={showModal}
        onHide={handleCloseModal}
        dialogClassName="modal-xl-custom"
        centered
      >
        <Modal.Header closeButton>
          <Modal.Title>Detalle del Concepto</Modal.Title>
        </Modal.Header>
        <Modal.Body>
          <ConceptoDetalle concepto={conceptoSeleccionado} />
        </Modal.Body>
        <Modal.Footer>
          <Button onClick={handleCloseModal}>Cerrar</Button>
        </Modal.Footer>
      </Modal>
    </>
  );
};

export default FormularioTipoNomina;
