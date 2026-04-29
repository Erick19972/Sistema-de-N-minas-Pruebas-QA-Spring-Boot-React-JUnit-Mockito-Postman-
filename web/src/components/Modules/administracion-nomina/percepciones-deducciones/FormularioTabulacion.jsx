import React, { useEffect, useState } from "react";
import { Button, Form, Row, Col, Spinner, Alert } from "react-bootstrap";
import Swal from "sweetalert2";
import Card from "@utilitiesComponents/card/Card";
import { useParams, useNavigate } from "react-router-dom";
import TabuladoresService from "@services/nominas/tabuladores.service";
import { loadHook as loadState } from "@utils/lattice-design";
import ConceptosService from "@services/nominas/conceptos.service";

export default function FormularioTabulacion() {
  const { id } = useParams();
  const navigate = useNavigate();
  const isEditMode = !!id;

  const [usuarioSIAPSEZ] = loadState("useUsuario");
  const [formData, setFormData] = useState({
    nombre: "",
    descripcion: "",
    desde: new Date().getFullYear() * 100 + 1,
    hasta: 999999,
    isActivo: true,
    usuarioIdCreacion: usuarioSIAPSEZ.id,
  });

  const [files, setFiles] = useState({
    fileConPlan: null,
    fileSinPlan: null,
    fileInterinos: null,
  });

  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  const handleInputChange = (e) => {
    const { name, value, type, checked } = e.target;
    setFormData({
      ...formData,
      [name]: type === "checkbox" ? checked : value,
    });
  };

  const handleFileChange = (e) => {
    const { name, files: selectedFiles } = e.target;
    setFiles((prev) => ({
      ...prev,
      [name]: selectedFiles[0] || null,
    }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError("");

    const loadedFiles = Object.values(files).filter((f) => f !== null);
    if (
      isEditMode &&
      loadedFiles.length === 0 &&
      !formData.nombre &&
      !formData.descripcion
    ) {
      setError(
        "Debe modificar los datos del formulario o cargar al menos un archivo."
      );
      return;
    }
    if (!isEditMode && loadedFiles.length === 0) {
      setError("Debe cargar al menos un archivo de tabulador.");
      return;
    }
    if (!formData.nombre || !formData.descripcion) {
      setError("El nombre y la descripción son obligatorios.");
      return;
    }

    setLoading(true);

    const data = new FormData();
    const payload = {
      ...formData,
      tipoId: 1,
      desde: parseInt(formData.desde, 10),
      hasta: parseInt(formData.hasta, 10),
    };

    if (isEditMode) {
      payload.id = id;
    }

    const tipoTabuladorBlob = new Blob([JSON.stringify(payload)], {
      type: "application/json",
    });
    data.append("tipoTabulador", tipoTabuladorBlob);

    if (files.fileConPlan) data.append("fileConPlan", files.fileConPlan);
    if (files.fileSinPlan) data.append("fileSinPlan", files.fileSinPlan);
    if (files.fileInterinos) data.append("fileInterinos", files.fileInterinos);

    try {
      let responseData;

      if (isEditMode) {
        const response = await TabuladoresService.updateTabuladoresMasivo(data);
        responseData = response.data;
        Swal.fire({
          icon: "success",
          title: "¡Actualización Exitosa!",
          html: `
            Registros Procesados: ${responseData.totalProcesados} <br/>
            <b>Actualizados: ${responseData.totalActualizados}</b> <br/>
            <b>Insertados: ${responseData.totalInsertados}</b> <br/>
            Omitidos/Errores: ${responseData.totalOmitidos}
          `,
        });
      } else {
        const response = await TabuladoresService.createTabuladoresMasivo(data);
        responseData = response.data;
        Swal.fire({
          icon: "success",
          title: "¡Carga Exitosa!",
          text: `Registros insertados: ${responseData.totalInsertados}. Errores/Omitidos: ${responseData.totalOmitidos}.`,
        });
      }

      navigate("/nomina/configuracion-de-nomina/tabuladores");
    } catch (err) {
      const errorMessage =
        err.response?.data?.message || err.message || "Ocurrió un error.";
      setError(`Error al enviar los datos: ${errorMessage}`);
      Swal.fire({
        icon: "error",
        title: "Error en la Carga",
        text: errorMessage,
      });
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    if (!isEditMode) return;

    const load = async () => {
      setLoading(true);
      try {
        let item = null;
        if (typeof ConceptosService.getTipoTabuladorById === "function") {
          const r = await ConceptosService.getTipoTabuladorById(id);
          item = r?.data ?? r ?? null;
        }
        if (!item) {
          const lista = await ConceptosService.getTiposTabulador();
          item = Array.isArray(lista)
            ? lista.find((x) => Number(x.id) === Number(id))
            : null;
        }
        if (!item) {
          console.warn(`No se encontró tabulador con id=${id}`);
          return;
        }

        if (item) {
          setFormData({
            nombre: item.nombre ?? "",
            descripcion: item.descripcion ?? "",
            desde: item.desde ?? "",
            hasta: item.hasta ?? "",
            isActivo: item.isActivo ?? false,
            usuarioIdCreacion: item.usuarioIdCreacion,
          });
        } else {
          setError(`No se encontró el registro con ID ${id} para editar.`);
        }
      } catch (error) {
        console.error("Error cargando tabulador por id:", error);
        setError("Error al cargar los datos para la edición.");
      } finally {
        setLoading(false);
      }
    };

    load();
  }, [id, isEditMode]);

  return (
    <Card
      title={
        isEditMode
          ? "Editar Carga Masiva de Tabuladores"
          : "Carga Masiva de Tabuladores"
      }
    >
      <Form onSubmit={handleSubmit}>
        <h5>Datos del Tipo de Tabulador</h5>
        <Row className="mb-3">
          <Form.Group as={Col} md="6">
            <Form.Label>Nombre del Tabulador</Form.Label>
            <Form.Control
              type="text"
              name="nombre"
              value={formData.nombre}
              onChange={handleInputChange}
              required
              disabled={loading}
            />
          </Form.Group>
          <Form.Group as={Col} md="6">
            <Form.Label>Descripción</Form.Label>
            <Form.Control
              type="text"
              name="descripcion"
              value={formData.descripcion}
              onChange={handleInputChange}
              required
              disabled={loading}
            />
          </Form.Group>
        </Row>
        <Row className="mb-4">
          <Form.Group as={Col} md="4">
            <Form.Label>Vigencia Desde (Quincena)</Form.Label>
            <Form.Control
              type="number"
              name="desde"
              value={formData.desde}
              onChange={handleInputChange}
              disabled={loading}
            />
          </Form.Group>
          <Form.Group as={Col} md="4">
            <Form.Label>Vigencia Hasta (Quincena)</Form.Label>
            <Form.Control
              type="number"
              name="hasta"
              value={formData.hasta}
              onChange={handleInputChange}
              disabled={loading}
            />
          </Form.Group>
          <Form.Group as={Col} md="4" className="d-flex align-items-end">
            <Form.Check
              type="switch"
              id="isActivo-switch"
              label="Activo"
              name="isActivo"
              checked={formData.isActivo}
              onChange={handleInputChange}
              disabled={loading}
            />
          </Form.Group>
        </Row>
        <hr />
        <h5>Archivos de Tabuladores</h5>
        <p className="text-muted small">
          {isEditMode
            ? "Al subir nuevos archivos, se compararán con los datos existentes para actualizar, insertar u omitir registros según corresponda."
            : "Cargue los archivos que conformarán el nuevo tabulador."}
        </p>
        <Form.Group className="mb-3">
          <Form.Label>Tabulador "Con Plan"</Form.Label>
          <Form.Control
            id="file-input-conPlan"
            name="fileConPlan"
            type="file"
            onChange={handleFileChange}
            accept=".xlsx,.xls"
            disabled={loading}
          />
          {files.fileConPlan && (
            <Form.Text className="text-success">
              {files.fileConPlan.name}
            </Form.Text>
          )}
        </Form.Group>
        <Form.Group className="mb-3">
          <Form.Label>Tabulador "Sin Plan"</Form.Label>
          <Form.Control
            id="file-input-sinPlan"
            name="fileSinPlan"
            type="file"
            onChange={handleFileChange}
            accept=".xlsx,.xls"
            disabled={loading}
          />
          {files.fileSinPlan && (
            <Form.Text className="text-success">
              {files.fileSinPlan.name}
            </Form.Text>
          )}
        </Form.Group>
        <Form.Group className="mb-3">
          <Form.Label>Tabulador "Interinos"</Form.Label>
          <Form.Control
            id="file-input-interinos"
            name="fileInterinos"
            type="file"
            onChange={handleFileChange}
            accept=".xlsx,.xls"
            disabled={loading}
          />
          {files.fileInterinos && (
            <Form.Text className="text-success">
              {files.fileInterinos.name}
            </Form.Text>
          )}
        </Form.Group>
        {error && (
          <Alert variant="danger" className="mt-3">
            {error}
          </Alert>
        )}
        <div className="d-flex justify-content-end mt-4">
          <Button variant="primary" type="submit" disabled={loading}>
            {loading ? (
              <>
                <Spinner
                  as="span"
                  animation="border"
                  size="sm"
                  role="status"
                  aria-hidden="true"
                />{" "}
                Procesando...
              </>
            ) : isEditMode ? (
              "Actualizar Carga Masiva"
            ) : (
              "Guardar y Cargar Tabuladores"
            )}
          </Button>
        </div>
      </Form>
    </Card>
  );
}
