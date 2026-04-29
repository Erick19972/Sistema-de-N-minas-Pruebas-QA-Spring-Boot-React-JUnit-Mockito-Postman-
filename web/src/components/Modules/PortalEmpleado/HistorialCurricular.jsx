import React from "react";
import Card from "@utilitiesComponents/card/Card";
import TableContainer from "@common/TableContainer";

export default function HistorialCurricular() {
    return (
        <TableContainer
            title="Historial Curricular"
            tableHeads={tableHeads}
            opcionesFiltro={opcionesFiltro}
        >
            {Data_HistorialCurricular.map((hc, idx)=>{
                return (
                    <tr key={idx}>
                        <td>{hc.institucion}</td>
                        <td>{hc.certificacion}</td>
                        <td>{hc.periodo}</td>
                        <td>{hc.ubicacion}</td>
                    </tr>
                )
            })}
        </TableContainer>
    );
}

const opcionesFiltro = [
    { title: "Certificación", value: "cert" },
    { title: "Institución", value: "inst" },
    { title: "Ubicación", value: "ubi" },
];

const tableHeads = ["Institucion", "Certificación", "Periodo", "Ubicación"];

const Data_HistorialCurricular = [
    {
        institucion: "Esc. Maria Vadillo Pereyra No.1",
        certificacion: "MAESTRO Y EDUC CMB",
        periodo: "Agosto 2018 - Actualidad (6 años 8 meses)",
        ubicacion: "Mérida, Yucatán, México",
    },
    {
        institucion: "Esc. Maria Vadillo Pereyra No.1",
        certificacion: "DIRECTOR",
        periodo: "Agosto 2015 - Agosto 2018 (3 años)",
        ubicacion: "Mérida, Yucatán, México",
    },
    {
        institucion: "Normal Superior",
        certificacion: "Lic. en Educación",
        periodo: "Agosto 2006 - 2011",
        ubicacion: "Mérida, Yucatán, México",
    },
    {
        institucion: "Universidad Autónoma de Yucatán",
        certificacion: "Maestría en Educación Infantil",
        periodo: "Agosto 2011 - Agosto 2013",
        ubicacion: "Mérida, Yucatán, México",
    },
    {
        institucion: "Universidad Autónoma de Yucatán",
        certificacion: "Certificación en Psicología Infantil",
        periodo: "Agosto 2011 - Agosto 2013",
        ubicacion: "Mérida, Yucatán, México",
    },
    {
        institucion: "Universidad Autónoma de Yucatán",
        certificacion: "Diplomado en Liderazgo",
        periodo: "Agosto 2011 - Agosto 2013",
        ubicacion: "Mérida, Yucatán, México",
    },
    {
        institucion: "Universidad Autónoma de Yucatán",
        certificacion: "Curso en Pedagogía",
        periodo: "Agosto 2011 - Agosto 2013",
        ubicacion: "Mérida, Yucatán, México",
    },
];

// const HistorialCurricular = () => {
//     return (
//         <Card title="Empleado">
//         <div id="HistorialCurricular">
//             {historialCurricularData.map((categoria) => {
//                 return (
//                     <div className="categoria mb-5" key={categoria.title}>
//                         <h2 className="mb-4"
//                             style={{
//                                 fontSize: "2.5rem", // Ajusta este valor para el tamaño deseado
//                                 fontWeight: "bold",
//                             }}
//                         >
//                             {categoria.title}
//                         </h2>

//                         {categoria.payload.map((elemento) => {
//                             return (
//                                 <div
//                                     key={elemento.title}
//                                     className="dataPayload d-flex flex-column gap-2 pb-4 mb-4 ps-4"
//                                     style={{ borderBottom: "1px solid black" }}
//                                 >
//                                     <b>{elemento.title}</b>
//                                     {elemento.data.map((dato, index) => {
//                                         return <p key={index}>{dato}</p>;
//                                     })}
//                                 </div>
//                             );
//                         })}
//                     </div>
//                 );
//             })}
//         </div>
//         </Card>
//     );
// };

// export default HistorialCurricular;

const historialCurricularData = [
    {
        title: "Experiencia",
        payload: [
            {
                title: "2MAESTRO Y EDUC CMB",
                data: [
                    "Esc. Maria Vadillo Pereyra No.1",
                    "Agosto 2018 - Actualidad (6 años 8 meses)",
                    "Mérida, Yucatán, México",
                    "Dato 1",
                    "Dato 2",
                ],
            },
            {
                title: "DIRECTOR",
                data: [
                    "Esc. Maria Vadillo Pereyra No.1",
                    "Agosto 2015 - Agosto 2018 (3 años)",
                    "Mérida, Yucatán, México",
                    "Dato 1",
                    "Dato 2",
                ],
            },
        ],
    },
    {
        title: "Educación",
        payload: [
            {
                title: "Lic. en Educación",
                data: [
                    "Normal Superior",
                    "Agosto 2006 - 2011",
                    "Mérida, Yucatán, México",
                    "Dato 1",
                    "Dato 2",
                ],
            },
        ],
    },
    {
        title: "Maestrías",
        payload: [
            {
                title: "Maestría en Educación Infantil",
                data: [
                    "Universidad Autónoma de Yucatán",
                    "Agosto 2011 - Agosto 2013",
                    "Mérida, Yucatán, México",
                    "Dato 1",
                    "Dato 2",
                ],
            },
        ],
    },
    {
        title: "Cursos y Certificaciones",
        payload: [
            {
                title: "Certificación en Psicología Infantil",
                data: [
                    "Universidad Autónoma de Yucatán",
                    "Agosto 2011 - Agosto 2013",
                    "Mérida, Yucatán, México",
                    "Dato 1",
                    "Dato 2",
                ],
            },
            {
                title: "Diplomado en Liderazgo",
                data: [
                    "Universidad Autónoma de Yucatán",
                    "Agosto 2011 - Agosto 2013",
                    "Mérida, Yucatán, México",
                    "Dato 1",
                    "Dato 2",
                ],
            },
            {
                title: "Curso en Pedagogía",
                data: [
                    "Universidad Autónoma de Yucatán",
                    "Agosto 2011 - Agosto 2013",
                    "Mérida, Yucatán, México",
                    "Dato 1",
                    "Dato 2",
                ],
            },
        ],
    },
];