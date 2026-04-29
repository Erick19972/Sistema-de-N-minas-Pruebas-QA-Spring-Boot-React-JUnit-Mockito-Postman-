import Card from "@utilitiesComponents/card/Card";
import FormField from "@common/FormField";
import { useState, useEffect, useRef } from "react";
import { useNavigate, useParams, useLocation } from "react-router-dom";
import Swal from "sweetalert2";
import ConceptosPercepcionService from "@services/nominas/concepto.percepciones";
import TableContainer from "@common/TableContainer";
import LoaderFullWidth from "@common/LoaderFullWidth";
import IncidenciasService from "@services/control-asistencia/incidencias";
import { loadHook as loadState } from "@utils/lattice-design";
import fupService from "@services/fupService";

const resumenTableHeads = [
  "Clave Federal",
  "Puesto",
  "Categoría",
  "Descripción",
  "Monto",
  "Periodicidad",
];

const useDebounce = (value, delay) => {
  const [debouncedValue, setDebouncedValue] = useState(value);
  useEffect(() => {
    const handler = setTimeout(() => {
      setDebouncedValue(value);
    }, delay);
    return () => {
      clearTimeout(handler);
    };
  }, [value, delay]);
  return debouncedValue;
};

const FormularioAltaPlaza = () => {
  const navigate = useNavigate();
  const [_, setIsInitialLoading] = loadState("useLoader");
  const [isLoading, setIsLoading] = useState(false);
  const [tabuladorData, setTabuladorData] = useState([]);
  const { id } = useParams();
  const { state } = useLocation();
  const plazaAEditar = state?.plazaData;

  const [percepciones, setPercepciones] = useState([]);
  const [catalogos, setCatalogos] = useState({
    clavesFed: [],
    puestos: [],
    categorias: [],
    centrosTrabajo: [],
  });

  const [formData, setFormData] = useState({
    centroTrabajo: "",
    claveFederal: "",
    puesto: "",
    categoria: "",
    codigoPago: "",
    unidad: "",
    subUnidad: "",
    horas: "",
    clavePresupuestal: "",
    consecutivo: "",
  });

  const [tableTitle, setTableTitle] = useState("Resumen del Tabulador");
  const [validationMessages, setValidationMessages] = useState({});
  const [isCreatingFromEdit, setIsCreatingFromEdit] = useState(false);
  const originalFormDataRef = useRef(null);

  const [puestoOptions, setPuestoOptions] = useState([]);
  const [categoriaOptions, setCategoriaOptions] = useState([]);

  const [areCatalogsLoaded, setAreCatalogsLoaded] = useState(false);
  const [currentPage, setCurrentPage] = useState(1);
  const [itemsPerPage, setItemsPerPage] = useState(10);

  const debouncedClaveFederal = useDebounce(formData.claveFederal, 300);
  const debouncedPuesto = useDebounce(formData.puesto, 300);

  useEffect(() => {
    const loadInitialData = async () => {
      setIsInitialLoading(true);
      try {
        const [clavesFedData, centrosTrabajoData, puestosData, categoriasData] =
          await Promise.all([
            fupService.getClavesFederalesDesdeCatPuestos(),
            IncidenciasService.getAllCentrosDeTrabajo(),
            ConceptosPercepcionService.getNombrePuesto(),
            ConceptosPercepcionService.getNombreCategoria(),
          ]);
        setCatalogos({
          clavesFed: clavesFedData || [],
          centrosTrabajo: centrosTrabajoData || [],
          puestos: puestosData || [],
          categorias: categoriasData || [],
        });
      } catch (error) {
        console.error("Error al cargar catálogos iniciales:", error);
      } finally {
        setIsInitialLoading(false);
        setAreCatalogsLoaded(true);
      }
    };
    loadInitialData();
  }, [setIsInitialLoading]);

  useEffect(() => {
    if (id && plazaAEditar) {
      const initialData = {
        centroTrabajo: plazaAEditar.claveCct ?? "",
        claveFederal: plazaAEditar.cvefed ?? "",
        puesto: plazaAEditar.puestoName ?? "",
        categoria: plazaAEditar.categoriaName ?? "",
        codigoPago: plazaAEditar.codigoPago ?? "",
        unidad: plazaAEditar.unidad ?? "",
        subUnidad: plazaAEditar.subUnidad ?? "",
        horas: plazaAEditar.hora ?? "",
        clavePresupuestal: plazaAEditar.clavePresupuestal ?? "",
        consecutivo: plazaAEditar.consecutivo ?? "",
      };
      setFormData(initialData);
      originalFormDataRef.current = initialData;
    }
  }, [id, plazaAEditar]);

  useEffect(() => {
    const fetchPuestos = async () => {
      if (!debouncedClaveFederal) {
        setPuestoOptions([]);
        return;
      }
      try {
        const result = await fupService.getPuestosPorClaveFederal(
          debouncedClaveFederal
        );
        setPuestoOptions(result || []);
      } catch (error) {
        setPuestoOptions([]);
      }
    };
    fetchPuestos();
  }, [debouncedClaveFederal]);

  useEffect(() => {
    const fetchCategorias = async () => {
      if (!debouncedPuesto || !debouncedClaveFederal) {
        setCategoriaOptions([]);
        return;
      }
      const puestoSeleccionado = puestoOptions.find(
        (p) => p.puestoName.toLowerCase() === debouncedPuesto.toLowerCase()
      );
      if (!puestoSeleccionado?.puestoId) {
        setCategoriaOptions([]);
        return;
      }
      try {
        const result = await fupService.getCategoriasPorClaveYPuesto(
          debouncedClaveFederal,
          puestoSeleccionado.puestoId
        );
        setCategoriaOptions(result || []);
      } catch (error) {
        setCategoriaOptions([]);
      }
    };
    fetchCategorias();
  }, [debouncedPuesto, debouncedClaveFederal, puestoOptions]);

  useEffect(() => {
    if (!areCatalogsLoaded) return;

    const newMessages = {};
    const { centroTrabajo, claveFederal, puesto, categoria } = formData;

    if (
      centroTrabajo.trim() &&
      !catalogos.centrosTrabajo.some(
        (ct) => ct.claveCct.toLowerCase() === centroTrabajo.trim().toLowerCase()
      )
    ) {
      newMessages.centroTrabajo = "Este Centro de Trabajo no existe.";
    }

    if (
      claveFederal.trim() &&
      !catalogos.clavesFed.some(
        (c) => c.cvefed.toLowerCase() === claveFederal.trim().toLowerCase()
      )
    ) {
      newMessages.claveFederal = "Esta Clave Federal no existe.";
    }

    if (
      puesto.trim() &&
      claveFederal.trim() &&
      puestoOptions.length > 0 &&
      !puestoOptions.some(
        (p) => p.puestoName.toLowerCase() === puesto.trim().toLowerCase()
      )
    ) {
      newMessages.puesto =
        "El Puesto no corresponde a la Clave Federal o es inexistente.";
    }

    if (
      categoria.trim() &&
      puesto.trim() &&
      categoriaOptions.length > 0 &&
      !categoriaOptions.some(
        (c) => c.categoriaName.toLowerCase() === categoria.trim().toLowerCase()
      )
    ) {
      newMessages.categoria =
        "La Categoría no corresponde al Puesto/Clave o es inexistente.";
    }

    setValidationMessages(newMessages);
  }, [formData, catalogos, puestoOptions, categoriaOptions, areCatalogsLoaded]);

  useEffect(() => {
    if (!id) return;
    const shouldCreate = Object.values(validationMessages).some(
      (message) => message && message.includes("no existe")
    );

    setIsCreatingFromEdit(shouldCreate);
  }, [validationMessages, id]);

  useEffect(() => {
    if (percepciones.length === 0) return;
    const { claveFederal, puesto, categoria } = formData;
    const claveTrimmed = claveFederal.trim().toLowerCase();
    const puestoTrimmed = puesto.trim().toLowerCase();
    const categoriaTrimmed = categoria.trim().toLowerCase();

    const titleParts = [claveFederal, puesto, categoria]
      .filter(Boolean)
      .join(" / ");
    setTableTitle(
      titleParts
        ? `Resumen del Tabulador para: ${titleParts}`
        : "Resumen del Tabulador"
    );

    const resultados = percepciones.filter((item) => {
      const claveMatch =
        !claveTrimmed ||
        item.claveFederalNombre.toLowerCase().includes(claveTrimmed);
      const puestoMatch =
        !puestoTrimmed ||
        item.puestoNombre.toLowerCase().includes(puestoTrimmed);
      const categoriaMatch =
        !categoriaTrimmed ||
        item.categoriaNombre.toLowerCase().includes(categoriaTrimmed);
      return claveMatch && puestoMatch && categoriaMatch;
    });
    setTabuladorData(resultados);
    setCurrentPage(1);
  }, [
    formData.claveFederal,
    formData.puesto,
    formData.categoria,
    percepciones,
  ]);

  const handleChange = ({ target: { name, value } }) => {
    setFormData((prev) => ({ ...prev, [name]: value }));
  };

  const handleBuscarTabulador = async () => {
    if (percepciones.length > 0) {
      Swal.fire(
        "Información",
        "El tabulador ya ha sido cargado. Filtre cambiando los campos de texto.",
        "info"
      );
      return;
    }
    const { claveFederal, puesto, categoria } = formData;
    if (!claveFederal.trim() && !puesto.trim() && !categoria.trim()) {
      return Swal.fire(
        "Atención",
        "Ingrese al menos un criterio de búsqueda.",
        "info"
      );
    }
    setIsLoading(true);
    try {
      const percepcionesData =
        await ConceptosPercepcionService.getNominaPercepcion();
      if (!percepcionesData)
        throw new Error("No se recibieron datos de percepciones.");

      const clavesFedMap = catalogos.clavesFed.reduce(
        (map, item) => ({ ...map, [item.id]: item.cvefed }),
        {}
      );
      const puestosMap = catalogos.puestos.reduce(
        (map, item) => ({ ...map, [item.id]: item.name }),
        {}
      );
      const categoriasMap = catalogos.categorias.reduce(
        (map, item) => ({ ...map, [item.id]: item.name }),
        {}
      );

      const percepcionesEnriquecidas = percepcionesData.map((p) => ({
        ...p,
        claveFederalNombre:
          clavesFedMap[p.claveFederal] || `ID: ${p.claveFederal}`,
        puestoNombre: puestosMap[p.puesto] || `ID: ${p.puesto}`,
        categoriaNombre: categoriasMap[p.categoria] || `ID: ${p.categoria}`,
      }));
      setPercepciones(percepcionesEnriquecidas);
    } catch (error) {
      console.error("Error en handleBuscarTabulador:", error);
      Swal.fire("Error", "No se pudieron cargar los tabuladores.", "error");
    } finally {
      setIsLoading(false);
    }
  };

  const handleSubmit = () => {
    if (
      Object.values(validationMessages).some(
        (msg) => msg && !msg.includes("no existe")
      )
    ) {
      Swal.fire(
        "Error de Validación",
        "Por favor, corrija los errores de correspondencia en el formulario.",
        "error"
      );
      return;
    }
    if (id && !isCreatingFromEdit) {
      console.log("ACTUALIZAR la plaza existente:", formData);
      Swal.fire(
        "Éxito",
        "Plaza actualizada correctamente (simulación).",
        "success"
      );
    } else {
      console.log(" CREAR nueva plaza:", formData);
      Swal.fire("Éxito", "Plaza creada correctamente (simulación).", "success");
    }
  };

  const indexOfLastItem = currentPage * itemsPerPage;
  const indexOfFirstItem = indexOfLastItem - itemsPerPage;
  const currentTableData = tabuladorData.slice(
    indexOfFirstItem,
    indexOfLastItem
  );
  const totalPages = Math.ceil(tabuladorData.length / itemsPerPage);

  return (
    <Card title={id ? "Editar Plaza" : "Alta de Plaza"}>
      <div className="row">
        <div className="col-md-4">
          <FormField
            label="Centro de Trabajo"
            name="centroTrabajo"
            value={formData.centroTrabajo}
            onChange={handleChange}
            suggestions={catalogos.centrosTrabajo.map((ct) => ct.claveCct)}
          />
          {validationMessages.centroTrabajo && (
            <small className="text-danger d-block mt-1">
              {validationMessages.centroTrabajo}
            </small>
          )}
        </div>
      </div>
      <div className="row g-3">
        <div className="col-md-4">
          <FormField
            label="Clave Federal"
            name="claveFederal"
            type="text"
            value={formData.claveFederal}
            onChange={handleChange}
            suggestions={catalogos.clavesFed.map((cf) => cf.cvefed)}
          />
          {validationMessages.claveFederal && (
            <small className="text-danger d-block mt-1">
              {validationMessages.claveFederal}
            </small>
          )}
        </div>
        <div className="col-md-4">
          <FormField
            label="Puesto"
            name="puesto"
            type="text"
            value={formData.puesto}
            onChange={handleChange}
            suggestions={puestoOptions.map((p) => p.puestoName)}
          />
          {validationMessages.puesto && (
            <small className="text-danger d-block mt-1">
              {validationMessages.puesto}
            </small>
          )}
        </div>
        <div className="col-md-4">
          <FormField
            label="Categoría"
            name="categoria"
            type="text"
            value={formData.categoria}
            onChange={handleChange}
            suggestions={categoriaOptions.map((c) => c.categoriaName)}
          />
          {validationMessages.categoria && (
            <small className="text-danger d-block mt-1">
              {validationMessages.categoria}
            </small>
          )}
        </div>
        <FormField
          label="Código de Pago"
          name="codigoPago"
          classContent="col-md-4"
          value={formData.codigoPago}
          onChange={handleChange}
        />
        <FormField
          label="Unidad"
          name="unidad"
          classContent="col-md-4"
          value={formData.unidad}
          onChange={handleChange}
        />
        <FormField
          label="Sub Unidad"
          name="subUnidad"
          classContent="col-md-4"
          value={formData.subUnidad}
          onChange={handleChange}
        />
        <FormField
          label="Horas"
          name="horas"
          type="number"
          classContent="col-md-4"
          value={formData.horas}
          onChange={handleChange}
        />
        <FormField
          label="Clave Presupuestal"
          name="clavePresupuestal"
          classContent="col-md-4"
          value={formData.clavePresupuestal}
          onChange={handleChange}
        />
        <FormField
          label="Consecutivo"
          name="consecutivo"
          classContent="col-md-4"
          value={formData.consecutivo}
          onChange={handleChange}
        />
      </div>
      <div className="d-grid gap-2 my-4">
        <button
          className="btn btn-primary"
          type="button"
          onClick={handleBuscarTabulador}
          disabled={isLoading}
        >
          {isLoading ? "Cargando Tabulador..." : "Buscar Tabulador"}
        </button>
      </div>
      <div className="mt-4">
        <TableContainer title={tableTitle} tableHeads={resumenTableHeads}>
          {isLoading ? (
            <tr>
              <td colSpan={resumenTableHeads.length}>
                <LoaderFullWidth msg="Cargando..." />
              </td>
            </tr>
          ) :  currentTableData.length > 0 ? (
            currentTableData.map((fila, index) => (
              <tr key={fila.id || index} className="text-center">
                <td>{fila.claveFederalNombre}</td>
                <td>{fila.puestoNombre}</td>
                <td>{fila.categoriaNombre}</td>
                <td>{fila.descripcion}</td>
                <td>
                  {Number(fila.monto).toLocaleString("es-MX", {
                    style: "currency",
                    currency: "MXN",
                  })}
                </td>
                <td>{fila.periodicidad}</td>
              </tr>
            ))
          ) : (
            <tr>
              <td
                colSpan={resumenTableHeads.length}
                className="text-center text-muted"
              >
                {percepciones.length > 0
                  ? "No se encontraron coincidencias para el filtro actual."
                  : "Realice una búsqueda para ver los resultados."}
              </td>
            </tr>
          )}
        </TableContainer>
        {tabuladorData.length > itemsPerPage && (
          <div className="d-flex justify-content-center align-items-center mt-3">
            <button
              className="btn btn-outline-secondary btn-sm"
              onClick={() => setCurrentPage((prev) => Math.max(prev - 1, 1))}
              disabled={currentPage === 1}
            >
              Anterior
            </button>
            <span className="mx-3">
              Página {currentPage} de {totalPages}
            </span>
            <button
              className="btn btn-outline-secondary btn-sm"
              onClick={() =>
                setCurrentPage((prev) => Math.min(prev + 1, totalPages))
              }
              disabled={currentPage >= totalPages}
            >
              Siguiente
            </button>
          </div>
        )}
      </div>
      <div className="d-flex justify-content-end mt-4">
        <button className="btn btn-secondary me-3" onClick={handleSubmit}>
          {id && !isCreatingFromEdit ? "Actualizar Plaza" : "Crear Plaza"}
        </button>
        <button
          className="btn btn-outline-secondary"
          onClick={() => navigate(-1)}
        >
          Cancelar
        </button>
      </div>
    </Card>
  );
};

export default FormularioAltaPlaza;
