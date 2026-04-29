import { loadHook } from "@utils/lattice-design";
import { Table } from "react-bootstrap";
import { FaUserGraduate } from "react-icons/fa6";

const cellClasses = ["text-center px-3"];

const tableHeads = [
    "Empleado",
    "Nombre Completo",
    "RFC",
    "CURP",
    "Centro de Trabajo",
    "Clave Federal",
    "Puesto",
    "Categoría",
    "Código de Pago",
    "Unidad",
    "Sub Unidad",
    "Horas",
    "Acciones",
    // "Período",
];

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

export default function TablaEmpleadosNomina({ children }) {
    const [brandTheme] = loadHook("useTheme");

    return (
        <div className="w-100 d-flex flex-column">
            <style>
                {`
                    th, td {
                        // display: inline-block !important;
                        vertical-align: middle;
                    }
                `}
            </style>
            <div className="table-responsive w-100">
                <Table
                    striped
                    bordered
                    hover
                    className="w-100 mb-0"
                    style={{ tableLayout: "fixed" }}
                >
                    <thead>
                        <tr>
                            {tableHeads.map((th, i) => {
                                return (
                                    <th
                                        key={th}
                                        className={`bg-${brandTheme} text-white ${cellClasses[i]}`}
                                        style={{
                                            width: `${cellWidths[i]}`,
                                        }}
                                    >
                                        {th ==
                                            "Empleado" && (
                                            <FaUserGraduate />
                                        )}
                                        {th != "Empleado" &&
                                            th}
                                    </th>
                                );
                            })}
                        </tr>
                    </thead>
                    <tbody>{children}</tbody>
                </Table>
            </div>

            {/* {children} */}
            {/* <div
                style={{ maxHeight: "80vh" }}
                className="table-responsive w-100"
            >
                <table className="w-100 table table-hover table-striped"> */}
            {/* <tbody>{children}</tbody> */}
            {/* </table>
            </div> */}
        </div>
    );
}
