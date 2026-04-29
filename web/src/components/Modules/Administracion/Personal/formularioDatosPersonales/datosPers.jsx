import React, { useState } from "react";
import Card from "@utilitiesComponents/card/Card";
import "./datosPers.css"

const DatosPersonales = () => {
  const [formData, setFormData] = useState({
    domicilio: {
      calle: '',
      numero: '',
      colonia: '',
      ciudad: '',
      estado: '',
      codigoPostal: '',
    },
    contactoEmergencia: {
      nombre: '',
      relacion: '',
      telefono: '',
    },
    otrosDatos: '',
  });

  const [errors, setErrors] = useState({});
  const [message, setMessage] = useState('');

  const handleChange = (e) => {
    const { name, value } = e.target;
    const keys = name.split(".");

    if (keys.length > 1) {
      setFormData((prev) => ({
        ...prev,
        [keys[0]]: {
          ...prev[keys[0]],
          [keys[1]]: value,
        },
      }));
    } else {
      setFormData({
        ...formData,
        [name]: value,
      });
    }
  };

  const validateForm = () => {
    let newErrors = {};
    let isValid = true;

    if (!formData.domicilio.calle.trim()) {
      newErrors.calle = 'La calle es obligatoria';
      isValid = false;
    }
    if (!formData.domicilio.numero.trim()) {
      newErrors.numero = 'El número es obligatorio';
      isValid = false;
    }
    if (!/^\d{5}$/.test(formData.domicilio.codigoPostal)) {
      newErrors.codigoPostal = 'El código postal debe tener 5 dígitos';
      isValid = false;
    }
    if (!formData.contactoEmergencia.telefono.match(/^\d{10}$/)) {
      newErrors.telefono = 'El teléfono debe tener 10 dígitos';
      isValid = false;
    }

    setErrors(newErrors);
    return isValid;
  };

  const handleSubmit = async (e) => {
    e.preventDefault();

    if (validateForm()) {
      try {
        if (formData) {
          setMessage('Datos actualizados correctamente');
          console.log(formData);
        } else {
          setMessage('Error al actualizar los datos');
        }
      } catch (error) {
        setMessage('Error al conectar con el servidor');
      }
    }
  };

  return (
    <Card title="Actualizar Datos">
      <form onSubmit={handleSubmit}>
        <h3>Domicilio</h3>
        <div className="domicilio-container">
          <input
            type="text"
            name="domicilio.calle"
            placeholder="Calle"
            value={formData.domicilio.calle}
            onChange={handleChange}
          />
          {errors.calle && <span>{errors.calle}</span>}

          <input
            type="text"
            name="domicilio.numero"
            placeholder="Número"
            value={formData.domicilio.numero}
            onChange={handleChange}
          />
          {errors.numero && <span>{errors.numero}</span>}

          <input
            type="text"
            name="domicilio.colonia"
            placeholder="Colonia"
            value={formData.domicilio.colonia}
            onChange={handleChange}
          />

          <input
            type="text"
            name="domicilio.ciudad"
            placeholder="Ciudad"
            value={formData.domicilio.ciudad}
            onChange={handleChange}
          />

          <input
            type="text"
            name="domicilio.estado"
            placeholder="Estado"
            value={formData.domicilio.estado}
            onChange={handleChange}
          />

          <input
            type="text"
            name="domicilio.codigoPostal"
            placeholder="Código Postal"
            value={formData.domicilio.codigoPostal}
            onChange={handleChange}
          />
          {errors.codigoPostal && <span>{errors.codigoPostal}</span>}
        </div>
        <h3>Contacto de Emergencia</h3>
        <div className="domicilio-container">
        <input
          type="text"
          name="contactoEmergencia.nombre"
          placeholder="Nombre"
          value={formData.contactoEmergencia.nombre}
          onChange={handleChange}
        />

        <input
          type="text"
          name="contactoEmergencia.relacion"
          placeholder="Relación"
          value={formData.contactoEmergencia.relacion}
          onChange={handleChange}
        />

        <input
          type="text"
          name="contactoEmergencia.telefono"
          placeholder="Teléfono"
          value={formData.contactoEmergencia.telefono}
          onChange={handleChange}
        />
        {errors.telefono && <span>{errors.telefono}</span>}
        </div>

        <h3>Otros Datos</h3>
        <div className="domicilio-container">
        <textarea
          name="otrosDatos"
          placeholder="Otros datos relevantes"
          value={formData.otrosDatos}
          onChange={handleChange}
        />
        </div>

        <button
        className="btn btn-custom-primary" 
        type="submit">Guardar cambios
        </button>
      </form>

      {message && <p>{message}</p>}
      
    </Card>
  );
};

export default DatosPersonales;

