import { useState, useEffect } from "react";
import FormField from "@common/FormField";
import fupService from "@services/fupService";
import IncidenciasService from "@services/control-asistencia/incidencias";
import { Button, Card } from "react-bootstrap";

export default function BuscadorPlazas({  searchCriteria, 
  onSearchChange, 
  onSearchSubmit, 
  statusOptions = []  }) {

  const [catalogos, setCatalogos] = useState({
    clavesFed: [],
    centrosTrabajo: [],
  });
  const [puestoOptions, setPuestoOptions] = useState([]);
  const [categoriaOptions, setCategoriaOptions] = useState([]);

  useEffect(() => {
    const loadInitialData = async () => {
      try {
        const [clavesFedData, centrosTrabajoData] = await Promise.all([
          fupService.getClavesFederalesDesdeCatPuestos(),
          IncidenciasService.getAllCentrosDeTrabajo(),
        ]);
        setCatalogos({
          clavesFed: clavesFedData || [],
          centrosTrabajo: centrosTrabajoData || [],
        });
      } catch (error) {
        console.error("Error al cargar catálogos para el buscador:", error);
      }
    };
    loadInitialData();
  }, []);

  useEffect(() => {
    const fetchPuestos = async () => {
      const { claveFederal } = searchCriteria;
      if (!claveFederal) {
        setPuestoOptions([]);
        return;
      }
      try {
        const result = await fupService.getPuestosPorClaveFederal(claveFederal);
        setPuestoOptions(result || []);
      } catch (error) {
        setPuestoOptions([]);
      }
    };
    fetchPuestos();
  }, [searchCriteria.claveFederal]);

  useEffect(() => {
    const fetchCategorias = async () => {
      const { puesto, claveFederal } = searchCriteria;
      if (!puesto || !claveFederal) {
        setCategoriaOptions([]);
        return;
      }
      const puestoSeleccionado = puestoOptions.find(
        (p) => p.puestoName === puesto
      );
      if (!puestoSeleccionado?.puestoId) {
        setCategoriaOptions([]);
        return;
      }
      try {
        const result = await fupService.getCategoriasPorClaveYPuesto(
          claveFederal,
          puestoSeleccionado.puestoId
        );
        setCategoriaOptions(result || []);
      } catch (error) {
        setCategoriaOptions([]);
      }
    };
    fetchCategorias();
  }, [searchCriteria.puesto, searchCriteria.claveFederal, puestoOptions]);

    const handleChange = ({ target: { name, value } }) => {
    onSearchChange({ ...searchCriteria, [name]: value });
  };

  const handleSearch = () => {
    onSearchSubmit(); 
  };

  return (
    <Card className="mb-4">
      <Card.Body>
        <div className="mb-4">
        <Card.Title>Buscador de Plazas</Card.Title>
        </div>
        <div className="row gx-4 justify-content-center mb-4 d-flex">
          <div className="col-md-2">
            <FormField
              label="Centro de Trabajo"
              name="centroTrabajo"
              value={searchCriteria.centroTrabajo}
              onChange={handleChange}
              suggestions={catalogos.centrosTrabajo.map((ct) => ct.claveCct)}
            />
          </div>
          <div className="col-md-2">
            <FormField
              label="Clave Federal"
              name="claveFederal"
              value={searchCriteria.claveFederal}
              onChange={handleChange}
              suggestions={catalogos.clavesFed.map((cf) => cf.cvefed)}
            />
          </div>
          <div className="col-md-2">
            <FormField
              label="Puesto"
              name="puesto"
              value={searchCriteria.puesto}
              onChange={handleChange}
              suggestions={puestoOptions.map((p) => p.puestoName)}
            />
          </div>
          <div className="col-md-2">
            <FormField
              label="Categoría"
              name="categoria"
              value={searchCriteria.categoria}
              onChange={handleChange}
              suggestions={categoriaOptions.map((c) => c.categoriaName)}
            />
          </div>
          <div className="col-md-2">
            <FormField
              type = "select"
              label="Estado"
              name="estatus"
              value={searchCriteria.estatus}
              onChange={handleChange}
              options = {[
              { label: "Todos", value: "" },
              ...statusOptions.map((opt)=>({
                label: opt.title,
                value: opt.value,
              }))
              ]}
            >
            </FormField>
          </div>
        </div>
        <div className="d-flex justify-content-center mt-3">
          <Button variant="primary" className="col-md-4" onClick={handleSearch}>
            Buscar Plazas
          </Button>
        </div>
      </Card.Body>
    </Card>
  );
}
