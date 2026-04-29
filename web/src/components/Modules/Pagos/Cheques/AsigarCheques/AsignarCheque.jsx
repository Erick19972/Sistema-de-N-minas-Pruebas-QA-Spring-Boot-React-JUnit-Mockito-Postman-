import React, { useEffect, useState, useCallback } from "react";
import { useParams } from "react-router-dom";
import { Form, Button } from "react-bootstrap";
import Card from "@utilitiesComponents/card/Card";
import { IoMdArrowRoundBack } from "react-icons/io";
import { useNavigate } from "react-router-dom";
import Swal from "sweetalert2";
import { loadHook as loadState } from "@utils/lattice-design";

import LoaderFullWidth from "@common/LoaderFullWidth";
import { ChequeService } from "@services/nominas/cheques.service";
import TablaJobs from "../Asignar/TablaJobs";
import { axiosInstance } from "@utils/axios.config";

const loteURL = `/recursos_humanos/api/nomina/totales/reportes/tabla-presentacion/job`;

const AsignarCheque = () => {
  const navigate = useNavigate();
  const { id } = useParams();

  const [detalleNomina, setDetalleNomina] = useState(null);
  const [cargando, setCargando] = useState(true);
  const [error, setError] = useState(null);

  const [searchTerm, setSearchTerm] = useState("");

  const [folios, setFolios] = useState({});

  const [usuarioSIAPSEZ, setUsuarioSIAPSEZ] = loadState("useUsuario");

  useEffect(() => {
    fetchData();
  }, [id]);

  const fetchData = async () => {
    if (id) {
      setCargando(true);
      setDetalleNomina(null);
      setError(null);
      axiosInstance
        .get(`${loteURL}/${id}`)
        .then((response) => {
          setDetalleNomina(response.data);
        })
        .catch((err) => {
          console.error("Error al obtener los detalles del lote:", err);
          setError("Hubo un problema al cargar los datos.");
        })
        .finally(() => {
          setCargando(false);
        });
    }
  };

  const handleFolioChange = useCallback((numeroEmpleado, folio) => {
    setFolios((prevFolios) => ({
      ...prevFolios,
      [numeroEmpleado]: folio,
    }));
  }, []);

  const handleAsignarFolio = useCallback(
    (empleado) => {
      console.log(empleado);
      console.log(folios);
      const folio = folios[empleado.numeroEmpleado];
      if (!folio || folio.trim() === "") {
        Swal.fire({
          icon: "error",
          title: "Campo Vacío",
          text: "Por favor, ingrese un folio antes de asignar.",
        });
        return;
      }
      const data = {
        numeroCheque: folio,
        monto: empleado.totalNeto,
        fecha: new Date().toISOString().split("T")[0],
        jobStatusId: empleado.jobId,
        usuarioId: usuarioSIAPSEZ.id,
        jobEmpleadoId: empleado.id,
      };
      console.log(
        `Asignando folio '${folio}' al empleado ${empleado.numeroEmpleado}`
      );
      Swal.fire({
        title: "Asignando cheque...",
        text: `Se asignará el cheque con folio ${folio} al empleado ${empleado.nombre} ${empleado.primerApellido}.`,
        showCancelButton: true,
        confirmButtonText: "Asignar",
        cancelButtonText: "Cancelar",
        showLoaderOnConfirm: true,
        preConfirm: async () => {
          await ChequeService.asignarCheque(data)
            .then((response) => {
              console.log(response.data);
              return response.data;
            })
            .catch((error) => {
              Swal.showValidationMessage(
                `Error: ${error.response?.data?.message || error.message}`
              );
            });
        },
        allowOutsideClick: () => !Swal.isLoading(),
      }).then((result) => {
        if (result.isConfirmed) {
          Swal.fire({
            icon: "success",
            title: "¡Asignado!",
            text: `Folio '${folio}' asignado correctamente.`,
            timer: 2000,
            showConfirmButton: false,
          }).then(() => {
            fetchData();
          });
        }
      });
    },
    [folios]
  );

  if (cargando) {
    return <LoaderFullWidth msg={"Cargando detalles de la nómina..."} />;
  }

  if (error) {
    return (
      <div className="alert alert-danger">
        <h4>Error</h4>
        <p>{error}</p>
      </div>
    );
  }

  if (!detalleNomina) {
    return (
      <div className="alert alert-info">
        No se encontraron datos para este lote.
      </div>
    );
  }

  return (
    <Card title="Asignar Cheque">
      <div className="d-flex justify-content-between align-items-center mb-4">
        <Form.Control
          type="text"
          placeholder="Buscar"
          value={searchTerm}
          onChange={(e) => setSearchTerm(e.target.value)}
          style={{ maxWidth: "40%" }}
        />
        <Button
          variant="outline-secondary"
          onClick={() => navigate("/pagos/cheques/asignar-cheques")}
        >
          <IoMdArrowRoundBack size={20} className="me-2" />
          Regresar
        </Button>
      </div>
      <TablaJobs
        empleados={detalleNomina.empleados || []}
        searchTerm={searchTerm}
        onFolioChange={handleFolioChange}
        onAsignarFolio={handleAsignarFolio}
        folios={folios}
      />
    </Card>
  );
};

export default AsignarCheque;
