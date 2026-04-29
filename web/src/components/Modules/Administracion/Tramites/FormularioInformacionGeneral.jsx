import FormField from "@common/FormField";
import CustomForm from "@utilitiesComponents/form/CustomForm";
import { useState, useMemo, useEffect } from "react";

const FormularioInformacionGeneral = ({ data }) => {
  const [formData, setFormData] = useState();

  useEffect(() => {
    setFormData({ ...data, ...data.persona });
  }, []);
  const datosForm = [
    { type: "divider", label: "Identidad" },
    {
      name: "nombre",
      label: "Nombre (s)",
      type: "text",
      placeholder: "Ingresa el nombre",
      required: true,
      maxLength: 100,
      value: formData?.nombre || "",
    },
    {
      name: "primerApellido",
      label: "Primer apellido",
      type: "text",
      placeholder: "Ingresa el primer apellido",
      required: true,
      maxLength: 50,
      value: formData?.primerApellido || "",
    },
    {
      name: "segundoApellido",
      label: "Segundo apellido",
      type: "text",
      placeholder: "Ingresa el segundo apellido",
      maxLength: 50,
      value: formData?.segundoApellido || "",
    },
    {
      name: "rfc",
      label: "RFC",
      type: "rfc",
      placeholder: "Ingresa el RFC",
      required: true,
      maxLength: 13,
      value: formData?.rfc || "",
    },
    {
      name: "curp",
      label: "CURP",
      type: "curp",
      placeholder: "Ingresa el CURP",
      required: true,
      maxLength: 18,
      value: formData?.curp || "",
    },
    {
      name: "nss",
      label: "Número de seguridad social",
      type: "nss",
      placeholder: "Ingresa el número de seguridad social",
      required: true,
      value: formData?.nss || "",
    },
    {
      name: "email",
      label: "Correo electrónico",
      type: "email",
      placeholder: "Ingresa el correo electrónico",
      required: true,
      value: formData?.email || "",
    },
    {
      name: "telefono",
      label: "Teléfono",
      type: "tel",
      placeholder: "Ingresa el teléfono",
      required: true,
      value: formData?.telefono || "",
    },
  ];
  const handleFormChange = (data) => {
    // Usar una función de actualización de estado que no dependa del estado anterior
    // para evitar cierres léxicos (closures) que pueden causar problemas de rendimiento
    setFormData((prevData) => {
      // Crear una copia profunda para evitar mutaciones de estado
      const newData = { ...prevData };

      // Solo actualizar los campos que han cambiado
      Object.keys(data).forEach((key) => {
        newData[key] = data[key];
      });

      return newData;
    });
  };
  return (
    <>
      <CustomForm
        fields={datosForm}
        formData={formData}
        onChange={handleFormChange}
      />
    </>
  );
};

export default FormularioInformacionGeneral;
