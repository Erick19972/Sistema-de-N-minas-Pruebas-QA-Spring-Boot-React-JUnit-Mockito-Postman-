import React, { useState } from "react";
import Card from "@utilitiesComponents/card/Card";

const listaEmpleados = [
  {
    nombre: 'Juan Perez',
    curp: 'EADI8990CSV32',
    plaza: '1',
    numeroEmpleado: '320'
  },
  {
    nombre: 'Pedro Sanchez',
    curp: 'PSHEI8990CSV32',
    plaza: '2',
    numeroEmpleado: '324'
  }
]

const Input = ({ label, ...props }) => (
  <div>
    <label className="block font-semibold mb-1">{label}</label>
    <input
      className="w-full h-12 border rounded-lg px-3 text-lg"
      {...props}
      />
  </div>
);

const Select = ({ label, options, ...props }) => (
  <div>
    <label className="block font-semibold mb-1">{label}</label>
    <select
      className="w-full h-12 border rounded-lg px-3 text-lg bg-white"
      {...props}
      >
      <option value="">Seleccione una opción</option>
      {options.map((opt) => (
        <option key={opt} value={opt}>
          {opt}
        </option>
      ))}
    </select>
  </div>
);

const FileInput = ({ label, ...props }) => (
  <div>
    <label className="block font-semibold mb-1">{label}</label>
    <input
      type="file"
      className="w-full h-12 border rounded-lg px-3 text-lg file:mr-4 file:py-2 file:px-4 file:rounded-lg file:border-0 file:bg-blue-600 file:text-white file:cursor-pointer"
      {...props}
    />
  </div>
);

const Button = ({ children, ...props }) => (
  <button
    className="w-full h-12 bg-blue-600 text-white font-bold rounded-lg hover:bg-blue-700 transition"
    {...props}
  >
    {children}
  </button>
);

const GestionBajas = () => {
  const [empleadoBaja, setEmpleadoBaja] = useState("");
  const [mensaje, setMensaje] = useState({ text: "", type: "" });
  const [formData, setFormData] = useState({
    empleado: "",
    tipoBaja: "",
    documentos: null,
  });

  const tiposBaja = ["Renuncia", "Jubilación", "Fallecimiento", "Rescisión"];

  const handleChange = (e) => {
    const { name, value, files } = e.target;
    setFormData((prev) => ({
      ...prev,
      [name]: files ? files[0] : value,
    }));
  };

  const handleConfirm = (numeroEmpleado) => {
    if (!numeroEmpleado) {
      setMensaje({ text: "Ingrese un número de empleado.", type: "error" });
      return;
    }
  
    const empleadoEncontrado = listaEmpleados.find(emp => emp.numeroEmpleado === numeroEmpleado);
  
    if (empleadoEncontrado) {
      setMensaje({ text: `Empleado encontrado: ${empleadoEncontrado.nombre}`, type: "success" });
      setEmpleadoBaja(empleadoEncontrado.nombre)
      console.log("empleadoencontrado", empleadoEncontrado);
    } else {
      setMensaje({ text: "Empleado no encontrado.", type: "error" });
    }
  };

  const handleSubmit = () => {
    const { empleado, tipoBaja, documentos } = formData;

    if (!empleado || !tipoBaja || !documentos || !empleadoBaja) {
      setMensaje({ text: "Todos los campos son obligatorios.", type: "error" });
      return;
    }

    setMensaje({
      text: `La baja del empleado ${empleado} ha sido registrada como ${tipoBaja}.`,
      type: "success",
    });
  };

  return (
    <div className="p-6 max-w-md mx-auto">
      <Card title="Baja de personal">
        <div className="border p-6 rounded-lg shadow-md">
          <h2 className="text-lg font-bold mb-4">Gestión de Bajas de Personal</h2>

          <Input
            label="Numero de Empleado"
            type="text"
            name="empleado"
            value={formData.empleado}
            onChange={handleChange}
            placeholder="Ingrese el nombre"
          />

          <Button onClick={() => handleConfirm(formData.empleado)}>Buscar Empleado</Button>
          
                    {mensaje.text && (
                      <p className={`mt-2 text-sm ${mensaje.type === "error" ? "text-red-600" : "text-green-600"}`}>
                        {mensaje.text}
                      </p>
                    )}

          <Select
            label="Tipo de Baja"
            name="tipoBaja"
            options={tiposBaja}
            value={formData.tipoBaja}
            onChange={handleChange}
          />

          <FileInput name="documentos" label="Documentos" onChange={handleChange} />

          <Button onClick={handleSubmit}>Registrar Baja</Button>
        </div>
      </Card>
    </div>
  );
};

export default GestionBajas;
