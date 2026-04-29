import TableContainerFilter from "@common/TableContainerFilter";
import React, { useState, useMemo, useEffect } from "react";
import { Button, Form, Modal, Row, Col, Pagination } from "react-bootstrap";
import ConceptosPercepcionService from "@services/nominas/concepto.percepciones";
import { get } from "react-hook-form";
import { loadHook as loadState } from "@utils/lattice-design";
import Select from "react-select";
import AsyncSelect from "react-select/async";
import ConceptosService from "@services/nominas/conceptos.service";

export default function PercepcionesDeducciones() {
  const [isLoading, setIsLoading] = loadState("useLoader");
  const [percepciones, setPercepciones] = useState([]);
  const [catalogoClavesFed, setCatalogoClavesFed] = useState([]);
  const [catalogoConceptos, setCatalogoConceptos] = useState([]);

  const [selectedClave, setSelectedClave] = useState(null);
  const [selectedPuesto, setSelectedPuesto] = useState(null);
  const [selectedCategoria, setSelectedCategoria] = useState(null);
  const [selectedTipoTabulador, setSelectedTipoTabulador] = useState("");

  const [currentPage, setCurrentPage] = useState(1);
  const [itemsPerPage, setItemsPerPage] = useState(10);
  const [busquedaConcepto, setBusquedaConcepto] = useState("");
  const [conceptosSugeridos, setConceptosSugeridos] = useState([]);
  const [conceptoSeleccionadoBusqueda, setConceptoSeleccionadoBusqueda] = useState(null);

  const [showModal, setShowModal] = useState(false);
  const tipoTabuladorOptions = ["Con plan", "Sin plan"];

  useEffect(() => {
    const fetchData = async () => {
      setIsLoading(true);
      try {
        const [
          percepcionesData,
          catalogoClavesFedData,
          catalogoPuestosData,
          catalogoCategoriasData,
          catalogoConceptosData,
        ] = await Promise.all([
          ConceptosPercepcionService.getNominaPercepcion(),
          ConceptosPercepcionService.getNombreCveFed(),
          ConceptosPercepcionService.getNombrePuesto(),
          ConceptosPercepcionService.getNombreCategoria(),
          ConceptosService.getConceptos(),
        ]);
        setCatalogoClavesFed(catalogoClavesFedData);
        const conceptosArray = catalogoConceptosData?.content || [];
        setCatalogoConceptos(
          Array.isArray(conceptosArray) ? conceptosArray : []
        );
        const clavesFedMap = catalogoClavesFedData.reduce(
          (map, item) => ({ ...map, [item.id]: item.cvefed }),
          {}
        );
        const puestosMap = catalogoPuestosData.reduce(
          (map, item) => ({ ...map, [item.id]: item.name }),
          {}
        );
        const categoriasMap = catalogoCategoriasData.reduce(
          (map, item) => ({ ...map, [item.id]: item.name }),
          {}
        );
        const percepcionesEnriquecidas = (percepcionesData || []).map((p) => ({
          ...p,
          claveFederalNombre:
            clavesFedMap[p.claveFederal] || `ID: ${p.claveFederal}`,
          puestoNombre: puestosMap[p.puesto] || `ID: ${p.puesto}`,
          categoriaNombre: categoriasMap[p.categoria] || `ID: ${p.categoria}`,
        }));

        setPercepciones(percepcionesEnriquecidas);
      } catch (error) {
        console.error("Error al cargar y combinar datos:", error);
        setPercepciones([]);
      } finally {
        setIsLoading(false);
      }
    };

    fetchData();
  }, [setIsLoading]);

  useEffect(() => {
    if (busquedaConcepto && !conceptoSeleccionadoBusqueda) {
      const busquedaLower = busquedaConcepto.toLowerCase();
      const sugerencias = catalogoConceptos.filter(c =>
        (c.descripcion?.toLowerCase().includes(busquedaLower)) ||
        (String(c.id).toLowerCase().includes(busquedaLower)) ||
        (c.codigoEstatal?.toLowerCase().includes(busquedaLower)) ||
        (c.codigoFederal?.toLowerCase().includes(busquedaLower))
      );
      setConceptosSugeridos(sugerencias);
    } else {
      setConceptosSugeridos([]);
    }
  }, [busquedaConcepto, catalogoConceptos, conceptoSeleccionadoBusqueda]);

  const clavesFederalesParaDropdown = useMemo(() => {
    const idsEnPercepciones = new Set(
      percepciones.map((p) => String(p.claveFederal))
    );
    return catalogoClavesFed
      .filter((clave) => idsEnPercepciones.has(String(clave.id)))
      .map((clave) => ({ value: clave.id, label: clave.cvefed }));
  }, [percepciones, catalogoClavesFed]);

  const puestosParaDropdown = useMemo(() => {
    if (!selectedClave) return [];
    const puestosMap = new Map();
    percepciones
      .filter((p) => String(p.claveFederal) === String(selectedClave.value))
      .forEach((p) => {
        if (!puestosMap.has(p.puesto)) {
          puestosMap.set(p.puesto, p.puestoNombre);
        }
      });
    return Array.from(puestosMap, ([id, nombre]) => ({
      value: id,
      label: nombre,
    }));
  }, [selectedClave, percepciones]);

  const categoriasParaDropdown = useMemo(() => {
    if (!selectedPuesto) return [];
    const categoriasMap = new Map();
    percepciones
      .filter(
        (p) =>
          String(p.claveFederal) === String(selectedClave.value) &&
          String(p.puesto) === String(selectedPuesto.value)
      )
      .forEach((p) => {
        if (!categoriasMap.has(p.categoria)) {
          categoriasMap.set(p.categoria, p.categoriaNombre);
        }
      });

    return Array.from(categoriasMap, ([id, nombre]) => ({
      value: id,
      label: nombre,
    }));
  }, [selectedClave, selectedPuesto, percepciones]);

  const filteredData = useMemo(() => {
    setCurrentPage(1);
    return percepciones.filter((item) => {
      const claveMatch = !selectedClave || String(item.claveFederal) === String(selectedClave.value);
      const puestoMatch = !selectedPuesto || String(item.puesto) === String(selectedPuesto.value);
      const categoriaMatch = !selectedCategoria || String(item.categoria) === String(selectedCategoria.value);
      const tabuladorMatch = !selectedTipoTabulador || item.tipo === selectedTipoTabulador;
      const conceptoMatch = !conceptoSeleccionadoBusqueda || String(item.codigoEstatal) === String(conceptoSeleccionadoBusqueda.codigoEstatal);
      return claveMatch && puestoMatch && categoriaMatch && tabuladorMatch && conceptoMatch;
    });
  }, [
    percepciones,
    selectedClave,
    selectedPuesto,
    selectedCategoria,
    selectedTipoTabulador,
    conceptoSeleccionadoBusqueda
  ]);

  const paginatedData = useMemo(() => {
    const startIndex = (currentPage - 1) * itemsPerPage;
    const endIndex = startIndex + itemsPerPage;
    return filteredData.slice(startIndex, endIndex);
  }, [filteredData, currentPage, itemsPerPage]);

  const totalPages = Math.ceil(filteredData.length / itemsPerPage);

  const handleClearFilters = () => {
    setSelectedClave(null);
    setSelectedPuesto(null);
    setSelectedCategoria(null);
    setSelectedTipoTabulador("");
    setBusquedaConcepto("");
    setConceptoSeleccionadoBusqueda(null);
  };
  const handleClearConceptoSearch = () => {
    setBusquedaConcepto("");
    setConceptoSeleccionadoBusqueda(null);
  };
  const handleSelectConcepto = (concepto) => {
    setConceptoSeleccionadoBusqueda(concepto);
    setBusquedaConcepto(`${concepto.codigoEstatal || ''}${concepto.codigoFederal ? `-${concepto.codigoFederal}` : ''} - ${concepto.descripcion}`);
    setConceptosSugeridos([]);
  };
  const handleBusquedaChange = (e) => {
    if (conceptoSeleccionadoBusqueda) {
      setConceptoSeleccionadoBusqueda(null);
    }
    setBusquedaConcepto(e.target.value);
  }

  const loadClavesFederalesOptions = (inputValue, callback) => {
    setTimeout(() => {
      const filteredOptions = clavesFederalesParaDropdown.filter((option) =>
        option.label.toLowerCase().includes(inputValue.toLowerCase())
      );
      callback(filteredOptions);
    }, 300);
  };

  return (
    <>
      <TableContainerFilter
        title="Percepciones y Deducciones"
        tableHeads={tableHeads}
        secondaryActions={
          <div className="d-flex flex-column gap-3">
            <Row className="gx-6 gy-4 align-items-end">

              <Col xs="auto" style={{ width: "200px" }} className="d-flex align-items-end">

                {/* Botón alineado a la parte inferior del grupo
                      <Button variant="primary" onClick={handleFiltrar}>
                        Tabulaciones
                      </Button>
                      */}

                <Form.Group>

                  <Form.Label className="text-secondary fw-bold">
                    Tipo tabulador
                  </Form.Label>
                  <Form.Select
                    style={{ minWidth: "180px" }}
                    value={selectedTipoTabulador}
                    onChange={(e) => setSelectedTipoTabulador(e.target.value)}
                  >
                    <option value="">Todos</option>
                    {tipoTabuladorOptions.map((opcion, idx) => (
                      <option key={idx} value={opcion}>
                        {opcion}
                      </option>
                    ))}
                  </Form.Select>
                </Form.Group>


              </Col>

              <Col xs="auto" style={{ width: "240px" }}>
                <Form.Group>
                  <Form.Label style={{ minWidth: "180px" }} className="text-secondary fw-bold">
                    Clave Federal
                  </Form.Label>
                  <AsyncSelect
                    cacheOptions
                    defaultOptions={clavesFederalesParaDropdown}
                    loadOptions={loadClavesFederalesOptions}
                    value={selectedClave}
                    onChange={(selectedOption) => {
                      setSelectedClave(selectedOption);
                      setSelectedPuesto(null);
                      setSelectedCategoria(null);
                    }}
                    isClearable
                    placeholder="Escriba para buscar"
                  />
                </Form.Group>
              </Col>
              <Col xs="auto">
                <Form.Group>
                  <Form.Label className="text-secondary fw-bold">
                    Puesto
                  </Form.Label>
                  <Select
                    options={puestosParaDropdown}
                    value={selectedPuesto}
                    onChange={(selectedOption) => {
                      setSelectedPuesto(selectedOption);
                      setSelectedCategoria(null);
                    }}
                    isDisabled={!selectedClave}
                    isClearable
                    placeholder="Seleccione un puesto"
                  />
                </Form.Group>
              </Col>
              <Col xs="auto">
                <Form.Group>
                  <Form.Label className="text-secondary fw-bold">
                    Categoría
                  </Form.Label>
                  <Select
                    options={categoriasParaDropdown}
                    value={selectedCategoria}
                    onChange={setSelectedCategoria}
                    isDisabled={!selectedPuesto}
                    isClearable
                    placeholder="Seleccione una categoría"
                  />
                </Form.Group>
              </Col>
              <Col xs="auto" style={{ minWidth: "200px" }}>
                <Form.Group className="position-relative">
                  <Form.Label className="text-secondary fw-bold">
                    Buscar Concepto
                  </Form.Label>
                  <div className="position-relative">
                    <Form.Control
                      type="text"
                      placeholder="Buscar por codigo Estatal"
                      value={busquedaConcepto}
                      onChange={handleBusquedaChange}
                      style={{ paddingRight: "4.0rem" }}
                    />
                    {busquedaConcepto && (
                      <Button
                        onClick={handleClearConceptoSearch}
                        className="position-absolute end-0 top-50 translate-middle-y"
                        style={{
                          background: 'transparent',
                          cursor: 'pointer',
                          fontSize: '.5rem',
                          lineHeight: '.5',
                          padding: '0.75rem',
                          opacity: '0.6',
                          zIndex: 5,
                          transition: 'opacity 0.2s ease-in-out, color 0.2s ease-in-out'
                        }}
                        onMouseOver={e => {
                          e.currentTarget.style.opacity = '1';
                          e.currentTarget.style.color = '#333';
                        }}
                        onMouseOut={e => {
                          e.currentTarget.style.opacity = '0.6';
                          e.currentTarget.style.color = '#999';
                        }}
                        aria-label="Limpiar búsqueda"
                      >
                        &times;
                      </Button>
                    )}
                  </div>
                  {conceptosSugeridos.length > 0 && (
                    <div
                      className="border rounded mt-1 p-1"
                      style={{
                        maxHeight: 200,
                        overflowY: "auto",
                        position: "absolute",
                        backgroundColor: "white",
                        zIndex: 10,
                        width: "100%",
                      }}
                    >
                      {conceptosSugeridos.map((c) => (
                        <div
                          key={c.id}
                          className="p-2 border-bottom"
                          style={{ cursor: "pointer" }}
                          onClick={() => handleSelectConcepto(c)}
                        >
                          <small className="d-block">
                            <strong>{`${c.codigoEstatal}${c.codigoFederal ? `-${c.codigoFederal}` : ""
                              }`}</strong>
                          </small>
                          <small>{c.descripcion}</small>
                        </div>
                      ))}
                    </div>
                  )}
                </Form.Group>
              </Col>
              <Col>
                <div className="d-flex justify-content-end h-100">
                  <Button
                    variant="outline-secondary"
                    onClick={handleClearFilters}
                  >
                    Limpiar filtros
                  </Button>
                </div>
              </Col>
            </Row>
          </div>
        }
      >




        {isLoading ? (
          <tr>
            <td colSpan={tableHeads.length} className="text-center">
              Cargando datos...
            </td>
          </tr>
        ) : paginatedData.length === 0 ? (
          <tr>
            <td colSpan={tableHeads.length}>
              <div className="alert alert-warning text-center m-0">
                No se encontraron resultados.
              </div>
            </td>
          </tr>
        ) : (
          paginatedData.map((item, index) => (
            <tr key={item.id || index}>
              <td>{item.claveFederalNombre}</td>
              <td>{item.puestoNombre}</td>
              <td>{item.categoriaNombre}</td>
              <td>{item.codigoEstatal}</td>
              <td>{item.codigoFederal}</td>
              <td>{item.descripcion}</td>
              <td>{item.monto}</td>
              <td>{item.periodicidad}</td>
              <td>{item.tipo || "N/A"}</td>
              <td>{item.gravaISR ? "SI" : "NO"}</td>
            </tr>
          ))
        )}
      </TableContainerFilter>
      <PaginationControls
        currentPage={currentPage}
        totalPages={totalPages}
        onPageChange={setCurrentPage}
      />

      <Modal show={showModal} onHide={() => setShowModal(false)} centered>
        <Modal.Header closeButton>
          <Modal.Title>Editar percepción/deducción</Modal.Title>
        </Modal.Header>
        <Modal.Body>Aquí va URL</Modal.Body>
        <Modal.Footer>
          <Button variant="secondary" onClick={() => setShowModal(false)}>
            Cerrar
          </Button>
        </Modal.Footer>
      </Modal>
    </>
  );
}

function PaginationControls({ currentPage, totalPages, onPageChange }) {
  if (totalPages <= 1) return null;

  return (
    <div className="d-flex justify-content-end align-items-center mt-3">
      <span className="me-3 text-muted">
        Página {currentPage} de {totalPages}
      </span>
      <Pagination>
        <Pagination.Prev
          onClick={() => onPageChange(currentPage - 1)}
          disabled={currentPage === 1}
        />
        <Pagination.Next
          onClick={() => onPageChange(currentPage + 1)}
          disabled={currentPage === totalPages}
        />
      </Pagination>
    </div>
  );
}

const tableHeads = [
  "Clave Federal",
  "Puesto",
  "Categoría",
  "Código Estatal",
  "Código Federal",
  "Descripción",
  "Monto",
  "Periodicidad",
  "Tipo",
  "ISR",
];