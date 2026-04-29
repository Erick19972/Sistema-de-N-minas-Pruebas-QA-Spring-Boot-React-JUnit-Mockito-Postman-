import { useEffect, useState, useCallback, useMemo } from "react";
import { useNavigate } from "react-router-dom";
import TableContainerFilter from "@common/TableContainerFilter";
import { Form, Row, Col, Button, Modal } from "react-bootstrap";
import Swal from "sweetalert2";
import ConfiguracionNominaService from "@services/nominas/configuracion.nomina";
import FormField from "@common/FormField";
import { usePermission } from "@hooks/usePermission";
import { usePermissionScreens } from "@hooks/usePermissionScreens";
import { PANTALLAS } from "@utils/constantes-sistema/pantallas";
import { set } from "date-fns";


const ListaIsr = () => {
  const navigate = useNavigate();
  const { can } = usePermission();
  usePermissionScreens(PANTALLAS.CONFIGURACION_ISR);
  const [tarifas, setTarifas] = useState([]);
  const [availableYears, setAvailableYears] = useState([]);
  const [filters, setFilters] = useState({
    anio: new Date().getFullYear().toString(),
    tipoTabla: 3,
  });
  const [isLoading, setIsLoading] = useState(true);
  const [editingRowId, setEditingRowId] = useState(null);
  const [editedData, setEditedData] = useState({});
  const [showModal, setShowModal] = useState(false);
  const [newTarifaData, setNewTarifaData] = useState({
    limiteInferior: "",
    limiteSuperior: "",
    cuotaFija: "",
    porcentaje: "",
    anioFiscal: filters.anio,
    tipoTablaIsr: filters.tipoTabla,
  });

  // useEffect(() => {
  //   const fetchPermisos = async () => {
  //     if (usuarioSIAPSEZ?.rolSistema.id) {
  //       try {
  //         const permisos = await PermisosServices.getPermisosByRolIdAndPantallaId(
  //           usuarioSIAPSEZ.rolSistema.id,
  //           PANTALLAS.CONFIGURACION_ISR 
  //         );
  //         setPermisos(permisos);
  //       } catch (error) {
  //         console.error("Error al obtener permisos:", error);
  //         setPermisos([]);
  //       }
  //     }
  //   };
  //   fetchPermisos();
  //   return () => {
  //     setPermisos([]);
  //   };
  // }, []);

  const loadYears = useCallback(async () => {
    try {
      const allData = await ConfiguracionNominaService.getIsrNomina();
      if (Array.isArray(allData)) {
        const years = [...new Set(allData.map((item) => item.anioFiscal))];
        setAvailableYears(years.sort((a, b) => b - a));
        return years;
      }
      return [new Date().getFullYear()];
    } catch (error) {
      console.error("Error al obtener los años disponibles:", error);
      setAvailableYears([new Date().getFullYear()]);
      return [new Date().getFullYear()];
    }
  }, []);

  useEffect(() => {
    loadYears();
  }, [loadYears]);

  const fetchFilteredData = useCallback(async () => {
    if (!filters.anio || !filters.tipoTabla) return;
    setIsLoading(true);
    try {
      const data = await ConfiguracionNominaService.getIsrNominaAnioTabla(
        filters.anio,
        filters.tipoTabla
      );
      setTarifas(Array.isArray(data) ? data : []);
    } catch (error) {
      console.error("Error al cargar datos de ISR:", error);
      setTarifas([]);
      Swal.fire(
        "Error",
        "No se pudieron cargar los datos de la tabla.",
        "error"
      );
    } finally {
      setIsLoading(false);
    }
  }, [filters]);

  useEffect(() => {
    fetchFilteredData();
  }, [fetchFilteredData]);

  const handleShowModal = () => {
    setNewTarifaData({
      limiteInferior: "",
      limiteSuperior: "",
      cuotaFija: "",
      porcentaje: "",
      anioFiscal: filters.anio,
      tipoTablaIsr: filters.tipoTabla,
    });
    setShowModal(true);
  };
  const handleCloseModal = () => setShowModal(false);

  const handleNewTarifaChange = (e) => {
    const { name, value } = e.target;
    setNewTarifaData((prev) => ({ ...prev, [name]: value }));
  };
  // CREAR NUEVA TARIFA ISR
  const handleCreateSubmit = async (e) => {
    e.preventDefault();
    const { limiteInferior, limiteSuperior, cuotaFija, porcentaje } =
      newTarifaData;
    if (!limiteInferior || !cuotaFija || !porcentaje) {
      return Swal.fire(
        "Campos incompletos",
        "Límite inferior, cuota fija y porcentaje son requeridos.",
        "warning"
      );
    }
    if (
      limiteSuperior &&
      parseFloat(limiteSuperior) <= parseFloat(limiteInferior)
    ) {
      return Swal.fire(
        "Error de lógica",
        "El límite superior debe ser mayor que el límite inferior.",
        "warning"
      );
    }
    if (parseFloat(porcentaje) < 0 || parseFloat(porcentaje) > 100) {
      return Swal.fire(
        "Valor incorrecto",
        "El porcentaje debe estar entre 0 y 100.",
        "warning"
      );
    }
    setIsLoading(true);
    try {
      await ConfiguracionNominaService.createIsrNomina(newTarifaData);
      await Swal.fire(
        "¡Creado!",
        "La nueva tarifa ISR ha sido guardada.",
        "success"
      );
      handleCloseModal();
      await loadYears();
      setFilters({
        anio: newTarifaData.anioFiscal,
        tipoTabla: newTarifaData.tipoTablaIsr,
      });
    } catch (error) {
      console.error("Error al crear la tarifa:", error);
      Swal.fire("Error", "No se pudo crear la nueva tarifa.", "error");
    } finally {
      setIsLoading(false);
    }
  };

  //MANEJO DE LA TABLA
  const handleFilterChange = (e) => {
    const { name, value } = e.target;
    setFilters((prev) => ({ ...prev, [name]: value }));
  };
  const handleEditClick = (tarifa) => {
    setEditingRowId(tarifa.id);
    setEditedData(tarifa);
  };
  const handleCancelClick = () => {
    setEditingRowId(null);
    setEditedData({});
  };
  const handleEditChange = (e) => {
    const { name, value } = e.target;
    setEditedData((prev) => ({ ...prev, [name]: value }));
  };

  //GUARDAR CAMBIOS
  const handleSaveClick = async (id) => {
    setIsLoading(true);
    try {
      await ConfiguracionNominaService.updateIsrNomina(id, editedData);
      setEditingRowId(null);
      Swal.fire("¡Guardado!", "La tarifa ha sido actualizada.", "success").then(
        () => {
          fetchFilteredData();
        }
      );
    } catch (error) {
      console.error("Error al guardar la tarifa:", error);
      Swal.fire("Error", "No se pudo guardar la información.", "error");
    } finally {
      setIsLoading(false);
    }
  };

  //ELIMINAR ISR
  const handleEliminar = (id) => {
    Swal.fire({
      title: "¿Estás seguro?",
      text: "Esta acción no se puede deshacer.",
      icon: "warning",
      showCancelButton: true,
      confirmButtonText: "Sí, eliminar",
      cancelButtonText: "Cancelar",
      confirmButtonColor: "#3085d6",
      cancelButtonColor: "#d33",
    }).then(async (result) => {
      if (result.isConfirmed) {
        try {
          await ConfiguracionNominaService.deleteIsrNomina(id);
          await Swal.fire(
            "¡Eliminado!",
            "La tarifa ha sido eliminada.",
            "success"
          );
          const updatedYears = await loadYears();
          if (!updatedYears.includes(parseInt(filters.anio))) {
            const mostRecentYear =
              updatedYears[0] || new Date().getFullYear().toString();
            setFilters((prevFilters) => ({
              ...prevFilters,
              anio: mostRecentYear.toString(),
            }));
          } else {
            fetchFilteredData();
          }
        } catch (error) {
          console.error("Error al eliminar la tarifa:", error);
          Swal.fire("Error", "No se pudo eliminar la tarifa.", "error");
        }
      }
    });
  };
  //TITULO DINAMICO DE LA TABLA
  const getTitle = useMemo(() => {
    let tipo = "Desconocido";
    if (filters.tipoTabla == "1") tipo = "Quincenal";
    if (filters.tipoTabla == "2") tipo = "Mensual";
    if (filters.tipoTabla == "3") tipo = "Anual";
    return `Tabla ISR ${filters.anio || ""} : ${tipo}`;
  }, [filters.anio, filters.tipoTabla]);
  //FORMATEO DE MONEDA
  const formatCurrency = (value) => {
    if (value === null || value === undefined) return "-";
    return new Intl.NumberFormat("es-MX", {
      style: "currency",
      currency: "MXN",
    }).format(value);
  };
  const permisoAcciones = can("Editar ISR") || can("Eliminar ISR");
  const tableHeads = [
    "Límite inferior",
    "Límite superior",
    "Cuota fija",
    "Porcentaje",
    ...(permisoAcciones ? ["Acciones"] : []),
  ];

  return (
    <>
      <TableContainerFilter
        title={getTitle}
        // actionButtonTitle="Crear Nueva Tabla"
        // actionButtonClick={() => navigate("crear-isr")}
        tableHeads={tableHeads}
        isLoading={isLoading}
        secondaryActions={
          <Row className="g-3 align-items-end">
            <Col xs="auto">
              <Form.Group>
                <Form.Label className="text-secondary fw-bold">
                  Buscar por año
                </Form.Label>
                <Form.Select
                  name="anio"
                  value={filters.anio}
                  onChange={handleFilterChange}
                >
                  {availableYears.map((year) => (
                    <option key={year} value={year}>
                      {year}
                    </option>
                  ))}
                </Form.Select>
              </Form.Group>
            </Col>
            <Col xs="auto">
              <Form.Group>
                <Form.Label className="text-secondary fw-bold">
                  Seleccione Tipo de tabla
                </Form.Label>
                <Form.Select
                  name="tipoTabla"
                  value={filters.tipoTabla}
                  onChange={handleFilterChange}
                >
                  <option value={1}>Quincenal</option>
                  <option value={2}>Mensual</option>
                  <option value={3}>Anual</option>
                </Form.Select>
              </Form.Group>
            </Col>
            {can("Agregar ISR") && (
            <Col xs="auto">
                <Button variant="primary" onClick={handleShowModal}>
                  Agregar ISR
                </Button>
              </Col>
            )}
          </Row>
        }
      >
        {!isLoading && tarifas.length === 0 ? (
          <tr>
            <td colSpan="5" className="text-center fst-italic text-muted">
              No se encontraron resultados para los filtros seleccionados.
            </td>
          </tr>
        ) : (
          tarifas.map((tarifa) => (
            <tr key={tarifa.id}>
              {editingRowId === tarifa.id ? (
                <>
                  <td>
                    <Form.Control
                      type="number"
                      step="0.01"
                      size="sm"
                      name="limiteInferior"
                      value={editedData.limiteInferior ?? ""}
                      onChange={handleEditChange}
                    />
                  </td>
                  <td>
                    <Form.Control
                      type="number"
                      step="0.01"
                      size="sm"
                      name="limiteSuperior"
                      value={editedData.limiteSuperior ?? ""}
                      onChange={handleEditChange}
                      placeholder="Vacío si es el último"
                    />
                  </td>
                  <td>
                    <Form.Control
                      type="number"
                      step="0.01"
                      size="sm"
                      name="cuota_fija"
                      value={editedData.cuotaFija}
                      onChange={handleEditChange}
                    />
                  </td>
                  <td>
                    <Form.Control
                      type="number"
                      step="0.01"
                      size="sm"
                      name="porcentaje"
                      value={editedData.porcentaje}
                      onChange={handleEditChange}
                    />
                  </td>
                  <td>
                    <Button
                      variant="success"
                      size="sm"
                      className="me-2"
                      onClick={() => handleSaveClick(tarifa.id)}
                    >
                      Guardar
                    </Button>
                    <Button
                      variant="secondary"
                      size="sm"
                      onClick={handleCancelClick}
                    >
                      Cancelar
                    </Button>
                  </td>
                </>
              ) : (
                <>
                  <td className="text-center">
                    {formatCurrency(tarifa.limiteInferior)}
                  </td>
                  <td className="text-center">
                    {formatCurrency(tarifa.limiteSuperior)}
                  </td>
                  <td className="text-center">
                    {formatCurrency(tarifa.cuotaFija)}
                  </td>
                  <td className="text-center">{tarifa.porcentaje}%</td>
                  {permisoAcciones && (
                    <td className="d-flex justify-content-center gap-3">
                      {can("Editar ISR") && (
                        <Button
                          className="btn"
                          size="sm"
                          onClick={() => handleEditClick(tarifa)}
                        >
                          Editar
                        </Button>
                      )}
                      {can("Eliminar ISR") && (
                        <Button
                          className="btn"
                          onClick={() => handleEliminar(tarifa.id)}
                        >
                          Eliminar
                        </Button>
                      )}
                    </td>
                  )}
                </>
              )}
            </tr>
          ))
        )}
      </TableContainerFilter>
      <Modal show={showModal} onHide={handleCloseModal} centered>
        <Modal.Header closeButton>
          <Modal.Title>Agregar Nueva Tarifa ISR</Modal.Title>
        </Modal.Header>
        <Form onSubmit={handleCreateSubmit}>
          <Modal.Body>
            <Row>
              <Col md={6}>
                <FormField
                  label="Año Fiscal"
                  name="anioFiscal"
                  type="number"
                  placeholder
                  value={newTarifaData.anioFiscal}
                  onChange={handleNewTarifaChange}
                  required
                />
              </Col>
              <Col md={6}>
                <FormField
                  label="Tipo de Tabla"
                  name="tipoTablaIsr"
                  type="select"
                  value={newTarifaData.tipoTablaIsr}
                  onChange={handleNewTarifaChange}
                  required
                  options={[
                    { value: 1, label: "Quincenal" },
                    { value: 2, label: "Mensual" },
                    { value: 3, label: "Anual" },
                  ]}
                />
              </Col>
            </Row>
            <FormField
              label="Límite Inferior"
              name="limiteInferior"
              type="number"
              placeholder="0.00"
              step="0.01"
              value={newTarifaData.limiteInferior}
              onChange={handleNewTarifaChange}
              required
            />
            <FormField
              label="Límite Superior"
              name="limiteSuperior"
              type="number"
              step="0.01"
              value={newTarifaData.limiteSuperior}
              onChange={handleNewTarifaChange}
              placeholder="0.00"
            />
            <FormField
              label="Cuota Fija"
              name="cuotaFija"
              type="number"
              placeholder="0.00"
              step="0.01"
              value={newTarifaData.cuotaFija}
              onChange={handleNewTarifaChange}
              required
            />
            <FormField
              label="Porcentaje"
              name="porcentaje"
              type="number"
              step="0.01"
              placeholder="0.00"
              value={newTarifaData.porcentaje}
              onChange={handleNewTarifaChange}
              required
            />
          </Modal.Body>
          <Modal.Footer>
            <Button variant="secondary" onClick={handleCloseModal}>
              Cancelar
            </Button>
            <Button variant="primary" type="submit" disabled={isLoading}>
              {isLoading ? "Guardando..." : "Guardar Tarifa"}
            </Button>
          </Modal.Footer>
        </Form>
      </Modal>
    </>
  );
};

export default ListaIsr;
