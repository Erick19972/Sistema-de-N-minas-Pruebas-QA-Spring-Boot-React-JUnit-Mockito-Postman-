import React, { useState } from "react";
import ReactFlow, { MiniMap, Controls, Background } from "reactflow";
import "reactflow/dist/style.css";
import jsPDF from "jspdf";
import "./styles.css";

const GenericButton = ({ onClick, children }) => (
  <button onClick={onClick} className="button">{children}</button>
);

const HIERARCHY_LEVELS = [
  "Secretario", "Subsecretario", "Coordinador", "Director",
  "Jefe de Departamento", "Jefe de Sector", "Supervisor",
  "Usuario de Oficina Central", "Docente", "Usuario de Región"
];

const initialNodes = [
  { id: "1", data: { label: "Secretario: Juan Pérez", role: "Secretario" }, position: { x: 250, y: 0 } },
  { id: "2", data: { label: "Subsecretario: Ana Martínez", role: "Subsecretario" }, position: { x: 250, y: 100 } },
  { id: "3", data: { label: "Coordinador: Pedro Gómez", role: "Coordinador" }, position: { x: 250, y: 200 } },
  { id: "4", data: { label: "Director: María López", role: "Director" }, position: { x: 250, y: 300 } },
  { id: "5", data: { label: "Jefe de Departamento: Carlos Ruiz", role: "Jefe de Departamento" }, position: { x: 150, y: 400 } },
  { id: "6", data: { label: "Jefe de Sector: Laura Torres", role: "Jefe de Sector" }, position: { x: 350, y: 400 } },
  { id: "7", data: { label: "Supervisor: Andrés Díaz", role: "Supervisor" }, position: { x: 250, y: 500 } },
  { id: "8", data: { label: "Usuario de Oficina Central: Sofía Ramírez", role: "Usuario de Oficina Central" }, position: { x: 150, y: 600 } },
  { id: "9", data: { label: "Docente: Luis Mendoza", role: "Docente" }, position: { x: 350, y: 600 } },
  { id: "10", data: { label: "Usuario de Región: Gabriela Fernández", role: "Usuario de Región" }, position: { x: 250, y: 700 } },
];

export default function Organigrama() {
  const [nodes, setNodes] = useState(initialNodes);
  const [rol, setRol] = useState("");
  const [selectedRole, setSelectedRole] = useState("");

  const generatePDF = () => {
    const doc = new jsPDF();
    doc.setFontSize(18);
    doc.text("Reporte de Organigrama", 10, 10);
    doc.setFontSize(12);

    nodes.forEach((node, index) => {
      doc.text(`${index + 1}. ${node.data.label}`, 10, 20 + index * 10);
    });

    doc.save("organigrama.pdf");
  };

  const addNode = () => {
    const newId = (nodes.length + 1).toString();
    const newNode = {
      id: newId,
      data: { label: `Nuevo ${selectedRole}`, role: selectedRole },
      position: { x: Math.random() * 400, y: Math.random() * 400 },
    };
    setNodes([...nodes, newNode]);
  };

  const editNode = () => {
    const nodeId = prompt("Ingrese el ID del nodo a editar:");
    const newName = prompt("Ingrese el nuevo nombre:");
    setNodes(nodes.map(node => (node.id === nodeId ? { ...node, data: { ...node.data, label: newName } } : node)));
  };

  return (
    <div className="container">
      <h1 className="title">Organigrama</h1>
      <div className="input-container">
        <select
          value={selectedRole}
          onChange={(e) => setSelectedRole(e.target.value)}
          className="input"
        >
          <option value="" hidden>Selecciona una jerarquía</option>
          {HIERARCHY_LEVELS.map(role => (
            <option key={role} value={role}>{role}</option>
          ))}
        </select>
      </div>
      <div className="reactflow-container">
        <ReactFlow nodes={nodes} fitView>
          <MiniMap />
          <Controls />
          <Background color="#aaa" gap={16} />
        </ReactFlow>
      </div>
      <div className="button-container">
        <GenericButton onClick={addNode}>Agregar Nodo</GenericButton>
        <GenericButton onClick={editNode}>Editar Nodo</GenericButton>
        <GenericButton onClick={generatePDF}>Generar Reporte</GenericButton>
      </div>
    </div>
  );
}
