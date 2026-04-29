import { toMXN } from "@utils/main"

export default function EmpleadoLoteRow({
    empleado,
    setNominaEmpleado,
    setShowModal,
}) {
    // const { persona } = empleado.empleado;
    return (
        <tr>
            <td>
                <span className="mx-3">
                    {empleado.empleadoId}
                </span>
            </td>
            <td>{Number(empleado.numeroEmpleado)}</td>
            <td
                className="text-decoration-underline hover-pointer"
                style={{ whiteSpace: "nowrap" }}
                onClick={() => {
                    setNominaEmpleado(empleado);
                    setShowModal(true);
                }}
            >
                <p className="mb-2">{empleado.nombre}</p>
                <p className="m-0">{`${empleado.primerApellido} ${empleado.segundoApellido}`}</p>
            </td>
            <td>{empleado.rfc}</td>
            <td>{empleado.curp}</td>
            <td>{empleado.claveCct}</td>
            <td>{empleado.descClaveFederal}</td>
            <td>
                <p className="m-0" style={{width: "15rem"}}>{empleado.descPuesto}</p>
            </td>
            <td>{empleado.descCategoria}</td>
            <td
                style={{
                    // color: "rgb(36, 89, 163)",
                    fontSize: "1.1rem",
                    // textDecoration: "underline",
                }}
            >
                <b className="ms-5 me-1 text-primary">
                    {toMXN(empleado.totalNeto)}
                </b>
            </td>
            <td
                className="text-end"
                style={{ color: "green" }}
            >
                {toMXN(empleado.totalPercepciones)}
            </td>
            {/* <td>
                {empleado.totalPercepcionesGravablesConPlan ? toMXN(
                    empleado.totalPercepcionesGravablesConPlan
                ) : "N-A"}
            </td> */}
            <td
                className="text-end"
                style={{ color: "rgb(201, 21, 21)" }}
            >
                {`-${toMXN(empleado.totalDeducciones)}`}
            </td>
            {/* <td>{toMXN(empleado.salarioConPlan)}</td>
            <td>{toMXN(empleado.salarioSinPlan)}</td> */}
            {empleado.conceptos.map((concepto, idx) => (
                <td
                    className={"text-end"}
                    // style={{
                    //     color:
                    //         concepto.tipoConcepto ==
                    //         "PERCEPCION"
                    //             ? "GREEN"
                    //             : "rgb(201, 21, 21)",
                    // }}
                    key={idx}
                >
                    {concepto.tipoConcepto == "DEDUCCION"
                        ? "-"
                        : ""}
                    {concepto.monto
                        ? toMXN(concepto.monto)
                        : "--"}
                </td>
            ))}
        </tr>
    );
}
