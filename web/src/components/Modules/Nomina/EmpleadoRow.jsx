import { Button } from "react-bootstrap";
const cellWidths = [
    "5rem",
    "15rem",
    "10rem",
    "10rem",
    "10rem",
    "10rem",
    "10rem",
    "10rem",
    "10rem",
    "10rem",
    "10rem",
    "10rem",
    "10rem",
];

export default function EmpleadoRow({
    empleado,
    idx,
    omitidos,
    setOmitidos,
    empleados,
    setEmpleados,
}) {
    // const { persona } = empleado;

    return (
        <tr>
            <td className="text-center px-3">
                {empleado.numeroEmpleado}
            </td>
            <td style={{ width: cellWidths[1] }}>
                <p className="m-0">
                    {`${empleado.nombre}`}
                </p>
                <p className="m-0">
                    {`${empleado.primerApellido} ${empleado.segundoApellido}`}
                </p>
            </td>
            <td>{empleado.rfc}</td>
            <td>{empleado.curp}</td>
            <td>{empleado.centroTrabajo}</td>
            <td>{empleado.claveFederal}</td>
            <td>{empleado.puesto}</td>
            <td>{empleado.categoria}</td>
            <td>{empleado.codigoPago}</td>
            <td>{empleado.unidad}</td>
            <td>{empleado.subUnidad}</td>
            <td>{empleado.horas}</td>
            <td>
                <Button
                    onClick={() => {
                        setOmitidos([
                            ...omitidos,
                            empleado,
                        ]);
                        const filtered = empleados.filter(
                            (_, i) => {
                                return i != idx;
                            }
                        );
                        setEmpleados([...filtered]);
                    }}
                >
                    {"Omitir"}
                </Button>
            </td>
        </tr>
    );
}