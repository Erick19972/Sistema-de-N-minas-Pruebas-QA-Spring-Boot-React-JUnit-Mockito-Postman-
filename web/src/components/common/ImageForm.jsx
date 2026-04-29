import { useEffect, useState } from "react";
import { Button, Form, Image, Modal } from "react-bootstrap";
import ImagenesService from "@services/imagenesSistema.service";
import FormField from "@common/FormField";
import { loadHook as loadState } from "@utils/lattice-design";
import Swal from "sweetalert2";

const ImageForm = ({ show, handleClose, rollo, setRollo, titulo, refresh }) => {
  const [usuarioSIAPSEZ] = loadState("useUsuario");
  const [tiposUso, setTiposUso] = useState([]);
  const [isSubmitting, setIsSubmitting] = useState(false);
  const [previewUrl, setPreviewUrl] = useState(null);
  const [formData, setFormData] = useState({
    tipoUsoId: "",
    file: null,
    titulo: "",
    descripcion: "",
    esLink: false,
    urlLink: "",
  });

  useEffect(() => {
    if (show) {
      const fetchTiposUso = async () => {
        try {
          const tipos = await ImagenesService.getTiposUsoImagenes();
          const tiposFormatted = tipos.map((t) => ({
            label: t.usoDescripcion,
            value: t.id,
          }));
          setTiposUso(tiposFormatted);
        } catch (error) {
          console.error("Error al cargar los tipos de uso", error);
        }
      };

      fetchTiposUso();
      if (rollo) {
        setFormData({
          tipoUsoId: rollo.tipoUsoId || "",
          file: null,
          titulo: rollo.titulo || "",
          descripcion: rollo.descripcion || "",
          esLink: rollo.esLink || false,
          urlLink: rollo.urlLink || "",
        });
        setPreviewUrl(null);
      } else {
        setFormData({
          tipoUsoId: "", file: null, titulo: "", descripcion: "", esLink: false, urlLink: ""
        });
        setPreviewUrl(null);
      }
    }
  }, [show, rollo]);

  const handleInputChange = (e) => {
    const { name, value, type, checked, files } = e.target;
    if (type === "file") {
      const selectedFile = files[0];
      setFormData((prev) => ({ ...prev, file: selectedFile }));
      if (selectedFile) {
        setPreviewUrl(URL.createObjectURL(selectedFile));
      } else {
        setPreviewUrl(null); 
      }
    } else if (type === "checkbox") {
      setFormData((prev) => ({ ...prev, [name]: checked }));
    } else {
      setFormData((prev) => ({ ...prev, [name]: value }));
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setIsSubmitting(true);

    try {
      if (rollo && rollo.id) {
        if (!formData.tipoUsoId) {
          throw new Error("Por favor, selecciona un tipo de uso.");
        }
        if (!formData.file) {
          throw new Error("Por favor, selecciona una nueva imagen para reemplazar la anterior.");
        }

        await ImagenesService.updateImagenSistema(rollo.id, formData);
        await Swal.fire({ icon: "success", title: "¡Actualizado!", text: "La imagen ha sido actualizada correctamente." });

      } else {
        if (!formData.file || !formData.tipoUsoId) {
          throw new Error("Por favor, selecciona un tipo de uso y un archivo de imagen.");
        }

        const dataToCreate = {
          ...formData,
          usuarioId: usuarioSIAPSEZ.id,
        };
        
        await ImagenesService.createImagenSistema(dataToCreate);
        await Swal.fire({ icon: "success", title: "¡Guardado!", text: "La imagen ha sido creada correctamente." });
      }

      if (refresh) {
        refresh();
      }
      handleClose();

    } catch (err) {
      console.error("Error al procesar la imagen:", err);
      const errorMessage = err.response?.data?.message || err.message || "No se pudo procesar la imagen.";
      Swal.fire("Error", errorMessage, "error");
    } finally {
      setIsSubmitting(false);
    }
  };

  return (
    <Modal show={show} onHide={handleClose} dialogClassName="modal-xl-custom" centered backdrop="static">
      <Modal.Header closeButton>
        <Modal.Title>{titulo}</Modal.Title>
      </Modal.Header>
      <Form onSubmit={handleSubmit}>
        <Modal.Body className="p-4">
          <div className="d-flex flex-column gap-3">
            <FormField label="Tipo de Uso" type="select" name="tipoUsoId" value={formData.tipoUsoId} onChange={handleInputChange} options={tiposUso} required />
            <Form.Group>
              <Form.Label style={{ fontWeight: "700" }}>
                {rollo ? "Reemplazar Imagen (obligatorio)" : "Imagen"}
              </Form.Label>
              <Form.Control type="file" name="file" onChange={handleInputChange} accept="image/*" />
            </Form.Group>
            {previewUrl && (<div className="text-center"><Image src={previewUrl} thumbnail fluid style={{ maxHeight: "200px" }} /></div>)}
            <Form.Group>
              <Form.Label style={{ fontWeight: "700" }}>Título</Form.Label>
              <Form.Control type="text" placeholder="Título de la imagen" name="titulo" value={formData.titulo} onChange={handleInputChange} />
            </Form.Group>
            <Form.Group>
              <Form.Label style={{ fontWeight: "700" }}>Descripción</Form.Label>
              <Form.Control as="textarea" rows={3} placeholder="Descripción..." name="descripcion" value={formData.descripcion} onChange={handleInputChange} />
            </Form.Group>
            <Form.Group className="border rounded p-3">
              <Form.Check type="checkbox" id="esLink-checkbox" label="Es un link?" name="esLink" checked={formData.esLink} onChange={handleInputChange} />
              <Form.Control className="mt-2" type="text" placeholder="http://..." name="urlLink" value={formData.urlLink} onChange={handleInputChange} disabled={!formData.esLink} />
            </Form.Group>
          </div>
        </Modal.Body>
        <Modal.Footer>
          <Button variant="secondary" onClick={handleClose}>Cancelar</Button>
          <Button type="submit" variant="primary" disabled={isSubmitting}>
            {isSubmitting ? "Guardando..." : "Guardar"}
          </Button>
        </Modal.Footer>
      </Form>
    </Modal>
  );
};

export default ImageForm;
