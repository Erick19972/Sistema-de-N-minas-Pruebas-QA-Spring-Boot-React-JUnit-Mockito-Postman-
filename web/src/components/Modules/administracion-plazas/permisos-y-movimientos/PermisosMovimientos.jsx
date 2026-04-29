import React, { useState } from "react";
import Card from "../../../utilities/card/Card";
import "./permisosMov.css";

const MovimientosFormulario = () => {
  const [formData, setFormData] = useState({
    nombre: "",
    numeroEmpleado: "",
    puesto: "",
    tipoMovimiento: "",
    fechaAplicacion: "",
    justificacion: "",
    archivo: null,
  });

  const [errors, setErrors] = useState({});

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData((prev) => ({ ...prev, [name]: value }));
  };

  const handleFileChange = (e) => {
    const file = e.target.files[0];
    if (file && file.type === "application/pdf") {
      setFormData((prev) => ({ ...prev, archivo: file }));
    } else {
      setErrors((prev) => ({ ...prev, archivo: "Solo se permite PDF." }));
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (validateForm()) {
      try {
        const response = await axiosInstance.post("/api/movimientos", formData);

        if (response.data && response.data.success) {
          alert("Movimiento registrado con éxito");
        } else {
          alert("Hubo un error al registrar el movimiento");
        }
      } catch (error) {
        console.error("Error en la petición:", error.response || error);
        alert("Error en la conexión o al procesar la solicitud");
      }
    }
  };

  const validateForm = () => {
    let newErrors = {};
    let isValid = true;

    if (
      !formData.nombre ||
      !formData.numeroEmpleado ||
      !formData.puesto ||
      !formData.tipoMovimiento ||
      !formData.fechaAplicacion
    ) {
      newErrors.fields = "Todos los campos son obligatorios";
      isValid = false;
    }

    setErrors(newErrors);
    return isValid;
  };

  return (
    <div className="container">
      <Card title="Permisos y Movimientos">
        <form onSubmit={handleSubmit} className="movimientos-form">
          <input
            type="text"
            name="nombre"
            value={formData.nombre}
            onChange={handleChange}
            placeholder="Nombre del empleado"
          />
          <input
            type="text"
            name="numeroEmpleado"
            value={formData.numeroEmpleado}
            onChange={handleChange}
            placeholder="Número de empleado"
          />
          <input
            type="text"
            name="puesto"
            value={formData.puesto}
            onChange={handleChange}
            placeholder="Puesto actual"
          />
          <select
            name="tipoMovimiento"
            value={formData.tipoMovimiento}
            onChange={handleChange}
          >
            <option value="">Selecciona tipo de movimiento</option>
            <option value="alta">Alta</option>
            <option value="cambio">Cambio</option>
            <option value="baja">Baja</option>
            <option value="promocion">Promoción</option>
          </select>
          <input
            type="date"
            name="fechaAplicacion"
            value={formData.fechaAplicacion}
            onChange={handleChange}
          />
          <textarea
            name="justificacion"
            value={formData.justificacion}
            onChange={handleChange}
            placeholder="Justificación (opcional)"
          />
          <input type="file" onChange={handleFileChange} />
          {errors.archivo && <span className="error">{errors.archivo}</span>}
          <button className="btn btn-custom-primary" type="submit">
            Registrar Movimiento
          </button>
          {errors.fields && <span className="error">{errors.fields}</span>}
        </form>
      </Card>
    </div>
  );
};

export default MovimientosFormulario;
