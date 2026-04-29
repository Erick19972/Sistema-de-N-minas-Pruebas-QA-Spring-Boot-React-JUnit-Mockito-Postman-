import React, { useState, useEffect } from "react";
import { Form, Button, Badge } from "react-bootstrap";
import { FaFilePdf, FaFileExcel } from "react-icons/fa";
import Card from "../../utilities/card/Card";
// import { permisosService } from "./services/permisosService";
import { permisosService } from "../administracion-empleado/services/permisosService";
import { useSelector } from "react-redux";
import { FaSearch } from "react-icons/fa";
import { loadHook } from "@utils/lattice-design";
import { axiosInstance } from "@utils/axios.config";

const historialLaboralURL = {
  prefix: `/recursos_humanos/empleados`,
  sufix: "plazas/historicos",
};

const HistorialLaboral = () => {
  const [usuario] = loadHook("useUsuario");
  const [permisos, setPermisos] = useState([]);
  const [tipoFiltro, setTipoFiltro] = useState("todos");
  const [fechaInicio, setFechaInicio] = useState("");
  const [fechaFin, setFechaFin] = useState("");
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);
  const [laboralActuales, setlaboralActuales] = useState(null);
  const [laboralHistoricos, setLaboralHistoricos] = useState(null);

  useEffect(() => {
    axiosInstance
      .get(`${historialLaboralURL.prefix}/116/${historialLaboralURL.sufix}`)
      .then((hlbResp) => {
        console.log(hlbResp.data);
        console.log([
          ...hlbResp.data.plazas_actuales,
          ...hlbResp.data.plazas_historicas,
        ]);
        setlaboralActuales(hlbResp.data.plazas_actuales);
        setLaboralHistoricos(hlbResp.data.plazas_historicas);
      });
    cargarPermisos();
  }, []);

  const cargarPermisos = async () => {
    try {
      setLoading(true);
      setError(null);
      const data = await permisosService.obtenerPermisos();
      setPermisos(data);
    } catch (err) {
      setError("Error al cargar los permisos");
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  const aplicarFiltros = async () => {
    try {
      setLoading(true);
      setError(null);
      const filtros = {
        tipo: tipoFiltro !== "todos" ? tipoFiltro : null,
        fechaInicio,
        fechaFin,
      };
      const data = await permisosService.filtrarPermisos(filtros);
      setPermisos(data);
    } catch (err) {
      setError("Error al filtrar los permisos");
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  const exportarPDF = async () => {
    try {
      await permisosService.exportarPDF(permisos);
    } catch (err) {
      setError("Error al exportar PDF");
      console.error(err);
    }
  };

  const exportarExcel = async () => {
    try {
      await permisosService.exportarExcel(permisos);
    } catch (err) {
      setError("Error al exportar Excel");
      console.error(err);
    }
  };

  return (
    <div>
      {/* <div className="mb-4">
        <Form.Control
          className="w-25"
          placeholder="Ingresa R.F.C."
          type="text"
          aria-describedby="buscar"
        />
      </div> */}
      {usuario && (
        <>
          {/* Buscar empleado por RFC  */}
          <div className="row g-3 mb-4 align-items-center">
            <div className="col-md-2 me-2">
              <Form.Control
                placeholder="Ingresa R.F.C."
                type="text"
                aria-describedby="buscar"
              />
            </div>

            <Button
              variant="outline-success"
              onClick={exportarExcel}
              disabled={loading}
              className="px-4"
              style={{ width: "initial" }}
            >
              <FaSearch />
            </Button>
          </div>

          <Card title="Historial Laboral">
            <div className="mb-4">
              {/* Resultado Resumen Empleado  */}
              <div className="row g-3 mb-4 px-2 pt-3 align-items-center">
                <img
                  style={{
                    width: "8rem",
                    borderRadius: "50%",
                  }}
                  src={`/img/perfil/${usuario.foto}`}
                />
                <div className="col-md-3">
                  <h2 className="mb-2">{usuario.nombre}</h2>
                  {/* <p>
                                        <b>Actual: </b> Escuela De Educacion
                                        Primaria
                                    </p> */}
                </div>
              </div>

              {/* Buscar en los resultados */}
              <div className="row g-3 mb-4">
                <div className="col-md-2">
                  <Form.Control
                    placeholder="Buscar"
                    type="text"
                    aria-describedby="buscar"
                  />
                </div>

                <div className="col-md-3 d-flex gap-2">
                  {/* <Button
                                        variant="outline-success"
                                        onClick={exportarExcel}
                                        disabled={loading}
                                        className="px-4"
                                    >
                                        <FaFileExcel className="me-2" />
                                        Excel
                                    </Button> */}
                  <Button
                    variant="outline-danger"
                    onClick={exportarPDF}
                    disabled={loading}
                    className="px-4"
                  >
                    <FaFilePdf className="me-2" />
                    PDF
                  </Button>
                </div>
              </div>

              {error && (
                <div className="alert alert-danger" role="alert">
                  {error}
                </div>
              )}

              {/* Tabla de Historial Laboral  */}
              <div className="table-responsive">
                <table className="table table-hover">
                  <thead>
                    <tr>
                      {/* <th>Puesto Ocupado</th>
                                            <th>CCT</th>
                                            <th>Dirección CCT</th>
                                            <th>Nivel</th>
                                            <th>Tiempo de Servicio</th>
                                            <th>Fecha Inicio</th>
                                            <th>Fecha Fin</th>
                                            <th>Salario Incial</th>
                                            <th>Salario Final</th>
                                            <th>Motivo del cambio</th> */}

                      {/* <th>Categoría Puesto</th>
                                            <th>Clave CCT</th>
                                            <th>Desde</th>
                                            <th>Hasta</th>
                                            <th>Plaza Concat.</th>
                                            <th>Clave Presupuestal</th>
                                            <th>Con Plaza</th>
                                            <th>Horas</th> */}

                      <th>Clave Federal</th>
                      <th>Puesto</th>
                      <th>Categoria</th>
                      <th>Desde</th>
                      <th>Hasta</th>
                      <th>Plaza Presupuestal</th>
                      <th>Consecutivo</th>
                    </tr>
                  </thead>
                  <tbody>
                    {laboralActuales &&
                      laboralActuales.map((la, idx) => {
                        return <DataExample key={idx} data={la} />;
                      })}
                    {laboralHistoricos &&
                      laboralHistoricos.map((la, idx) => {
                        return <DataExample key={idx} data={la} />;
                      })}
                  </tbody>
                </table>
              </div>
            </div>
          </Card>
        </>
      )}
    </div>
  );
};

function DataExample({ data }) {
  useEffect(() => {
    console.log(data);
  }, []);
  return (
    <tr>
      <td>{data.puesto.cvefed}</td>
      <td>{data.puesto.puestoName}</td>
      <td>{data.puesto.categoriaName}</td>
      <td>{data.desde ? data.desde : "N/A"}</td>
      <td>{data.hasta ? data.hasta : "N/A"}</td>
      <td>{data.plazaConcat}</td>
      <td>{data.conPlaza}</td>

      {/* <td>{data.categoriaPuesto}</td>
            <td>{data.claveCct}</td>
            <td>{data.desde}</td>
            <td>{data.hasta}</td>
            <td>{data.plazaConcat}</td>
            <td>{data.clavePresupuestal}</td>
            <td>{data.conPlaza}</td>
            <td>{data.horas}</td> */}
    </tr>
  );
}

export default HistorialLaboral;
