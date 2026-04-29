export default function SeccionarDataEmpleado(
    data,
    nivelMaximoDeEstudios = null,
    estadoCivil = null,
    empleadoMap = null
) {
    console.log(empleadoMap);

    const { filiacion } = data;
    const Secciones = [
        { title: "Datos Generales", payload: [] },
        { title: "Información Laboral", payload: [] },
        { title: "Información Financiera", payload: [] },
    ];

    Secciones[0].payload = [
        {
            label: "Nombre",
            value: `${
                filiacion.nombre ? filiacion.nombre : ""
            }`,
        },
        {
            label: "Primer Apellido",
            value: `${
                filiacion.primerApellido
                    ? filiacion.primerApellido
                    : ""
            }`,
        },
        {
            label: "Segundo Apellido",
            value: `${
                filiacion.segundoApellido
                    ? filiacion.segundoApellido
                    : ""
            }`,
        },
        { label: "CURP", value: filiacion.curp },
        // { label: "Estado Civil", value: filiacion.estadoCivil },
        {
            label: "Estado Civil",
            value: estadoCivil,
        },
        {
            label: "Afiliación al IMSS",
            value: filiacion.nss,
        },
        {
            label: "Domicilio",
            value:
                filiacion.calle != null &&
                filiacion.colonia != null &&
                filiacion.codigoPostal != null
                    ? `${
                          filiacion.calle
                              ? filiacion.calle
                              : ""
                      } ${
                          filiacion.colonia
                              ? filiacion.colonia
                              : ""
                      } ${
                          filiacion.codigoPostal
                              ? filiacion.codigoPostal
                              : ""
                      }`
                    : null,
        },
        { label: "RFC", value: filiacion.rfc },
        { label: "Email", value: filiacion.email },
        { label: "Teléfono", value: filiacion.telefono },
        {
            label: "Afiliación al IMSS",
            value: filiacion.nss,
        },
        { label: "Género", value: filiacion.generoId },
    ];

    Secciones[1].payload = [
        { label: "Estado", value: filiacion.actInact },
        {
            label: "Numero de Empleado",
            value: empleadoMap.laboral.numeroEmpleado,
        },
        {
            label: "Último Grado de Estudios",
            value: nivelMaximoDeEstudios,
        },
        {
            label: "Año de Egreso",
            value: filiacion.anioEgreso,
        },
        { label: "Área", value: filiacion.area },
        { label: "Cédula", value: filiacion.cedula },
        {
            label: "Escuela de Egreso",
            value: filiacion.escuelaEgreso,
        },
        {
            label: "Estudios",
            value: empleadoMap.laboral.estudios,
        },
        {
            label: "Folio de Credencial",
            value: filiacion.folioCredencial,
        },
        {
            label: "Tipo de Empleado",
            value: empleadoMap.laboral.tipoEmpleado,
        },
        // { label: "Último Grado de Estudios", value: filiacion.nivelMaximoDeEstudiosId },
    ];

    Secciones[2].payload = [
        // { label: "Forma de Pago", value: filiacion.metodoPago },
        { label: "Transferencia Bancaria", value: true },
        { label: "Cheque", value: false },
        {
            label: "Cuenta Bancaria",
            value: filiacion.cuentaClabe,
        },
        { label: "Banco", value: filiacion.banco },
    ];

    return Secciones;
}
