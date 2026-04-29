import { Table } from "react-bootstrap";

export default function ListaRoles() {
  const roles = [
    {
      id: 1,
      name: "Administrador",
    },
    {
      id: 2,
      name: "Reloj Checador",
    },
    {
      id: 3,
      name: "Pagos",
    },
    {
      id: 4,
      name: "Nóminas",
    },
    {
      id: 5,
      name: "Plazas",
    },
    {
      id: 6,
      name: "Regionales",
    },
    {
      id: 7,
      name: "Docentes",
    },
  ];
  return (
    <>
      <Table striped bordered hover>
        <thead>
          <tr>
            <th>ID</th>
            <th>Nombre del Rol</th>
          </tr>
        </thead>
        <tbody>
          {roles.map((rol, index) => (
            <tr key={index}>
              <td>{rol.id}</td>
              <td>{rol.name}</td>
            </tr>
          ))}
        </tbody>
      </Table>
    </>
  );
}
