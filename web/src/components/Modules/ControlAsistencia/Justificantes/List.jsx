import React, { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import { Button } from "react-bootstrap";
import { loadHook } from "@utils/lattice-design";
import { JustificanteService } from "@services/control-asistencia/justificantes.service";
import TableContainer from "@common/TableContainer";
import dayjs from "dayjs";
import StatusChip from "@common/StatusChip";
import { TableRow, TableCell, CircularProgress, Box } from "@mui/material";
import fupService from "@services/fupService";

export default function JustificantesList() {
  const navigate = useNavigate();
  const [usuario] = loadHook("useUsuario");

  const [justificantes, setJustificantes] = useState([]);
  const [loading, setLoading] = useState(true);
  const [page, setPage] = useState(0);
  const [rowsPerPage, setRowsPerPage] = useState(10);
  const [totalElements, setTotalElements] = useState(0);

  useEffect(() => {
    const fetchData = async () => {
      const { content } = await fupService.getEmpleadoPorRFC(usuario.rfc);
      const empleado = content[0];
      if (empleado?.idNumeroEmpleado) {
        setLoading(true);
        JustificanteService.getByEmpleadoId(
          empleado.idNumeroEmpleado,
          page,
          rowsPerPage
        )
          .then((response) => {
            const { content, totalElements } = response.data;
            setJustificantes(content);
            setTotalElements(totalElements);
          })
          .catch((error) => {
            console.error("Error al cargar los justificantes:", error);
          })
          .finally(() => {
            setLoading(false);
          });
      }
    };

    fetchData();
  }, [usuario, page, rowsPerPage]); // Se ejecuta cuando cambia el usuario, la página o las filas por página

  // --- DEFINICIÓN DE ENCABEZADOS PARA TU TableContainer ---
  const tableHeads = [
    "Tipo de Justificante",
    "Fecha de Inicio",
    "Fecha de Fin",
    "Motivo",
    "Estatus",
  ];

  // --- MANEJADORES PARA LA PAGINACIÓN DE MUI ---
  const handleChangePage = (event, newPage) => {
    setPage(newPage);
  };

  const handleChangeRowsPerPage = (event) => {
    setRowsPerPage(parseInt(event.target.value, 10));
    setPage(0); // Resetea a la primera página cuando cambia el tamaño
  };

  const handleCrearClick = () => {
    navigate("/portal-empleado/justificantes/crear-justificante");
  };

  return (
    <TableContainer
      title="Mis Justificantes"
      tableHeads={tableHeads}
      actionButtonTitle="+ Crear Justificante"
      actionButtonClick={handleCrearClick}
      // --- CONFIGURACIÓN DE PAGINACIÓN PARA TU COMPONENTE ---
      paginationConfig={{
        type: "lg", // Usamos la paginación completa de MUI
        total: totalElements,
        page: page,
        rowsPerPage: rowsPerPage,
        handleChangePage: handleChangePage,
        handleChangeRowsPerPage: handleChangeRowsPerPage,
      }}
    >
      {/* --- RENDERIZADO DEL CUERPO DE LA TABLA COMO CHILDREN --- */}
      {!loading &&
        justificantes.map((justificante) => (
          <TableRow key={justificante.id} hover>
            <TableCell>{justificante.tipoJustificanteNombre}</TableCell>
            <TableCell align="center">
              {dayjs(justificante.fechaInicio).format("DD/MM/YYYY")}
            </TableCell>
            <TableCell align="center">
              {dayjs(justificante.fechaFin).format("DD/MM/YYYY")}
            </TableCell>
            <TableCell>{justificante.motivo}</TableCell>
            <TableCell align="center">
              <StatusChip status={justificante.estatus} />
            </TableCell>
          </TableRow>
        ))}

      {/* --- Muestra un loader mientras se cargan los datos --- */}
      {loading && (
        <TableRow>
          <TableCell colSpan={tableHeads.length} align="center">
            <Box sx={{ display: "flex", justifyContent: "center", my: 4 }}>
              <CircularProgress />
            </Box>
          </TableCell>
        </TableRow>
      )}

      {/* --- Muestra un mensaje si no hay datos --- */}
      {!loading && justificantes.length === 0 && (
        <TableRow>
          <TableCell colSpan={tableHeads.length} align="center">
            No se encontraron justificantes registrados.
          </TableCell>
        </TableRow>
      )}
    </TableContainer>
  );
}
