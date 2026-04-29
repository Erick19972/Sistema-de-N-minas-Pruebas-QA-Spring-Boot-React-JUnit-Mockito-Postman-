import React, { useEffect, useState, useMemo } from "react";
import { useLocation, useNavigate } from "react-router-dom";
import { axiosInstance } from "@utils/axios.config";
import Card from "@utilitiesComponents/card/Card";
import TableContainer from "@common/TableContainer";
import { FaArrowLeft } from "react-icons/fa";

const HistoricosPorPlaza = () => {
  const location = useLocation();
  const navigate = useNavigate();
  const plazaId = location.state?.plazaId || null;

  const [plaza, setPlaza] = useState(null);
  const [empleadoActual, setEmpleadoActual] = useState(null);
  const [empleadosHistoricos, setEmpleadosHistoricos] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  const handleGoBack = () => {
    navigate("/gestion-plazas/reporte-inventario-plazas");
  };

  const fetchData = async () => {
    setLoading(true);
    setError(null);
    try {
      const response = await axiosInstance.get(
        `/recursos_humanos/api/plazas/${plazaId}/empleados/historicos`
      );
      const data = response.data;
      setPlaza(data.plaza);
      setEmpleadoActual(data.empleadoActual[0] || null);
      setEmpleadosHistoricos(data.empleados_historicos);
    } catch (err) {
      setError(
        "No se pudo cargar la información histórica. Por favor, intente de nuevo."
      );
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    if (plazaId) {
      fetchData();
    } else {
      setLoading(false);
      setError("No se ha proporcionado un ID de plaza.");
    }
  }, [plazaId]);

  const columns = useMemo(
    () => [
      {
        Header: "Nombre Completo",
        accessor: (row) =>
          `${row.nombre} ${row.primerApellido} ${row.segundoApellido}`,
        id: "nombreCompleto",
      },
      { Header: "RFC", accessor: "rfc" },
      { Header: "CURP", accessor: "curp" },
      { Header: "No. Empleado", accessor: "numeroEmpleado" },
      {
        Header: "Periodo en la Plaza",
        accessor: (row) => `${row.desde} al ${row.hasta}`,
        id: "periodo",
      },
    ],
    []
  );

  const tableHeads = columns.map((col) => col.Header);

  let tableBody;
  if (empleadosHistoricos.length === 0) {
    tableBody = (
      <tr>
        <td colSpan={columns.length} className="text-center text-muted p-5">
          No se encontraron registros de empleados históricos para esta plaza.
        </td>
      </tr>
    );
  } else {
    tableBody = empleadosHistoricos.map((empleado) => (
      <tr key={empleado.filiacionId || empleado.rfc} className="text-center">
        {columns.map((col) => {
          const cellValue =
            typeof col.accessor === "function"
              ? col.accessor(empleado)
              : empleado[col.accessor];
          return <td key={col.id || col.accessor}>{cellValue || "N/A"}</td>;
        })}
      </tr>
    ));
  }

  if (loading) {
    return (
      <Card title="Cargando Históricos">
        <div className="d-flex justify-content-center align-items-center p-5">
          <p className="text-muted">Obteniendo información...</p>
        </div>
      </Card>
    );
  }

  if (error) {
    return (
      <Card title="Error">
        <div className="d-flex justify-content-center align-items-center p-5">
          <p className="text-danger">{error}</p>
        </div>
      </Card>
    );
  }

  return (
    <div>
      <div className="d-flex justify-content-end mb-3">
        <button
          onClick={handleGoBack}
          className="btn btn-outline-secondary d-flex align-items-center"
        >
          <FaArrowLeft className="me-2" />
          <span>Regresar</span>
        </button>
      </div>

      <Card title={`Histórico de la Plaza: ${plaza?.puesto || ""}`}>
        {plaza && (
          <div className="mb-4 p-4 border rounded-3 shadow-sm bg-light">
            <h3 className="fs-5 fw-semibold border-bottom pb-3 mb-3">
              Información de la Plaza
            </h3>
            <div className="row g-3">
              <div className="col-12 col-sm-6 col-lg-4">
                <strong className="text-muted d-block">Puesto:</strong>
                <span>{plaza.puesto}</span>
              </div>
              <div className="col-12 col-sm-6 col-lg-4">
                <strong className="text-muted d-block">Clave Federal:</strong>
                <span>{plaza.claveFederal}</span>
              </div>
              <div className="col-12 col-sm-6 col-lg-4">
                <strong className="text-muted d-block">Categoría:</strong>
                <span>{plaza.categoria}</span>
              </div>
              <div className="col-12 col-lg-8">
                <strong className="text-muted d-block">
                  Centro de Trabajo:
                </strong>
                <span>
                  {plaza.nombreCct} ({plaza.claveCct})
                </span>
              </div>
              <div className="col-12 col-sm-6 col-lg-4">
                <strong className="text-muted d-block">Código de Pago:</strong>
                <span>{plaza.codigoPago}</span>
              </div>
            </div>
          </div>
        )}

        {empleadoActual && (
          <div className="mb-4 p-4 border border-info-subtle rounded-3 shadow-sm bg-info-subtle">
            <h3 className="fs-5 fw-semibold text-info-emphasis border-bottom border-info-subtle pb-3 mb-3">
              Empleado Actual
            </h3>
            <div className="row g-3">
              <div className="col-12 col-lg-8">
                <strong className="text-muted d-block">Nombre:</strong>
                <span className="fw-medium">{`${empleadoActual.nombre} ${empleadoActual.primerApellido} ${empleadoActual.segundoApellido}`}</span>
              </div>
              <div className="col-12 col-sm-6 col-lg-4">
                <strong className="text-muted d-block">No. Empleado:</strong>
                <span>{empleadoActual.numeroEmpleado}</span>
              </div>
              <div className="col-12 col-sm-6 col-lg-4">
                <strong className="text-muted d-block">RFC:</strong>
                <span>{empleadoActual.rfc}</span>
              </div>
              <div className="col-12 col-sm-6 col-lg-4">
                <strong className="text-muted d-block">CURP:</strong>
                <span>{empleadoActual.curp}</span>
              </div>
              <div className="col-12 col-sm-6 col-lg-4">
                <strong className="text-muted d-block">Ocupando Desde:</strong>
                <span>{empleadoActual.desde}</span>
              </div>
            </div>
          </div>
        )}

        <TableContainer
          title="Empleados Históricos"
          tableHeads={tableHeads}
          paginationConfig={{
            type: "lg",
            total: empleadosHistoricos.length,
            page: 0,
            rowsPerPage: 10,
            handleChangePage: () => {},
            handleChangeRowsPerPage: () => {},
          }}
        >
          {tableBody}
        </TableContainer>
      </Card>
    </div>
  );
};

export default HistoricosPorPlaza;
