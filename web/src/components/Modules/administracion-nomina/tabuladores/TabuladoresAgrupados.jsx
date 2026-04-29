import TableContainer from "@common/TableContainer";
import { axiosInstance } from "@utils/axios.config";
import React, { useState, useEffect, useMemo } from "react";
import FiltroTabuladores from "./FiltroTabuladores";
import { Button, Modal } from "react-bootstrap";
import TabuladorAgrupadoDetalle from "./TabuladorAgrupadoDetalle";
import { useNavigate } from "react-router-dom";

export default function TabuladoresAgrupados({ tab, onChangeView = () => {} }) {
  const navigate = useNavigate();
  const [loading, setLoading] = useState(true);
  const [selectedRow, setSelectedRow] = useState(null);
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [error, setError] = useState(null);
  const [totalElements, setTotalElements] = useState(0);
  const [datos, setDatos] = useState({ headers: [], filas: [] });
  const [filtros, setFiltros] = useState({
    cveFedId: "",
    puestoId: "",
    categoriaId: "",
    tipoTabuladorId: "",
  });
  const [page, setPage] = useState(0);
  const [rowsPerPage, setRowsPerPage] = useState(10);

  useEffect(() => {
    if (!tab.tabId) {
      setLoading(false);
      setError("No se ha proporcionado un ID de tabulador.");
      return;
    }
    fetchData();
  }, [tab.tabId]);

  useEffect(() => {
    if (!filtros.cveFedId && !filtros.tipoTabuladorId) {
      fetchData();
    }
  }, [filtros.cveFedId, filtros.tipoTabuladorId]);

  const handleChangePage = (event, newPage) => {
    setPage(newPage);
  };

  const handleChangeRowsPerPage = (event) => {
    setRowsPerPage(parseInt(event.target.value, 10));
    setPage(0);
  };

  const handleBuscar = () => {
    setPage(0);
    fetchData();
  };

  const handleRowClick = (rowData) => {
    console.log("Fila seleccionada:", JSON.stringify(rowData));
    setSelectedRow(rowData);
    setIsModalOpen(true);
  };

  const fetchData = async () => {
    setLoading(true);
    setError(null);
    setTotalElements(0);
    try {
      const response = await axiosInstance.get(
        `/recursos_humanos/api/nomina-motor/tabuladores/vista-tabla/${tab.tabId}`,
        {
          params: {
            cveFedId: filtros.cveFedId,
            puestoId: filtros.puestoId,
            categoriaId: filtros.categoriaId,
            tipoTabulador: filtros.tipoTabuladorId,
          },
        }
      );
      setDatos(response.data);
      setTotalElements(response.data.filas.length);
    } catch (err) {
      setError(
        err.response?.data?.message ||
          err.message ||
          "Ocurrió un error al cargar los datos."
      );
      setDatos({ headers: [], filas: [] });
      console.error("Error fetching data:", err);
    } finally {
      setLoading(false);
    }
  };

  const sortedDynamicHeaders = useMemo(
    () => [...datos.headers].sort(),
    [datos.headers]
  );

  const tableHeads = [
    "Tipo Tabulador",
    "Clave Federal",
    "Puesto",
    "Categoría",
    ...sortedDynamicHeaders,
  ];

  const paginatedRows = datos.filas.slice(
    page * rowsPerPage,
    page * rowsPerPage + rowsPerPage
  );

  const renderTableBody = () => {
    if (loading) {
      return (
        <tr>
          <td colSpan={tableHeads.length} className="text-center p-5">
            <div className="spinner-border" role="status">
              <span className="visually-hidden">Loading...</span>
            </div>
            <span className="ms-3">Cargando datos...</span>
          </td>
        </tr>
      );
    }

    if (error) {
      return (
        <tr>
          <td colSpan={tableHeads.length} className="text-center">
            <div className="alert alert-danger m-3" role="alert">
              <strong>Error:</strong> {error}
            </div>
          </td>
        </tr>
      );
    }

    if (datos.filas.length === 0) {
      return (
        <tr>
          <td colSpan={tableHeads.length} className="text-center">
            <div className="alert alert-info m-3">
              No se encontraron datos para los filtros seleccionados.
            </div>
          </td>
        </tr>
      );
    }

    return paginatedRows.map((fila, index) => (
      <tr
        key={`${fila.cveFed}-${fila.puesto}-${fila.categoria}-${fila.tipoTabuladorId}-${index}`}
        className="text-center"
        onClick={() => handleRowClick(fila)}
        style={{ cursor: "pointer" }}
      >
        <td>{fila.tipoTabuladorNombre}</td>
        <td>{fila.cveFed}</td>
        <td>{fila.puesto}</td>
        <td>{fila.categoria || "-"}</td>
        {sortedDynamicHeaders.map((header) => (
          <td key={header}>
            {fila.percepciones[header]?.toLocaleString("es-MX", {
              style: "currency",
              currency: "MXN",
            }) || "$0.00"}
          </td>
        ))}
      </tr>
    ));
  };

  return (
    <>
      <TableContainer
        title={`${tab.nombre} - ${tab.descripcion}`}
        tableHeads={tableHeads}
        actionButtonClick={() =>
          navigate("crear-tabulador", {
            state: {
              nombreTabId: tab.tabId,
            },
          })
        }
        actionButtonTitle="Crear Tabulador"
        secondActionButtonClick={() => onChangeView()}
        secondActionButtonTitle="Desglosados"
        customFiltro={
          <FiltroTabuladores
            filtros={filtros}
            setFiltros={setFiltros}
            onSearch={handleBuscar}
            withTipoTabulador
          />
        }
        paginationConfig={{
          type: "md",
          total: totalElements,
          page: page,
          rowsPerPage: rowsPerPage,
          handleChangePage: handleChangePage,
          handleChangeRowsPerPage: handleChangeRowsPerPage,
        }}
      >
        {renderTableBody()}
      </TableContainer>
      <Modal
        show={isModalOpen}
        onHide={() => setIsModalOpen(false)}
        dialogClassName="modal-xl-custom"
        centered
      >
        <Modal.Header closeButton>
          <Modal.Title>Detalles del Tabulador Agrupado</Modal.Title>
        </Modal.Header>
        <Modal.Body>
          <TabuladorAgrupadoDetalle tabulador={selectedRow} />
        </Modal.Body>
        <Modal.Footer>
          <Button onClick={() => setIsModalOpen(false)}>Cerrar</Button>
        </Modal.Footer>
      </Modal>
    </>
  );
}
