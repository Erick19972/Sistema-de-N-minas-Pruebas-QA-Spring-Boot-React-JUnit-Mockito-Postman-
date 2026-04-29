import FormField from "@common/FormField";
import { useState } from "react";
import { Button } from "react-bootstrap";

const FormularioPermisos = () => {
  const optionsGroup = [
    { value: 1, label: "Documentos" },
    { value: 2, label: "Usuarios" },
    { value: 3, label: "Tramites" },
  ];
  const [formData, setFormData] = useState({});

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData((prevData) => ({
      ...prevData,
      [name]: value,
    }));
  };

  return (
    <>
      <div>
        <FormField
          name="view"
          type="select"
          options={optionsGroup}
          label="Vista"
          placeholder="Selecciona una vista"
          value={formData.view}
          onChange={(e) => handleChange(e)}
        />
        <FormField
          name="name"
          type="text"
          label="Nombre"
          placeholder="Ingresa el nombre del permiso CON '-' POR ESPACIOS"
          value={formData.name}
          onChange={(e) => handleChange(e)}
        />
        <FormField
          name="description"
          type="text"
          label="Descripcion"
          placeholder="Ingrese una breve descripcion del permiso"
          value={formData.description}
          onChange={(e) => handleChange(e)}
        />
        <div className="d-flex justify-content-end pt-3">

        <Button>Guardar</Button>
        </div>
      </div>
    </>
  );
};

export default FormularioPermisos;
