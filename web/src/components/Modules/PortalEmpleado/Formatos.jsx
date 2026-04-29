import { Button, Card, Form } from "react-bootstrap";
import { FiDownload } from "react-icons/fi";
import { GrDocumentPdf } from "react-icons/gr";
import Swal from "sweetalert2";
import dayjs from "dayjs";
import { useEffect, useState } from "react";
import { loadHook } from "@utils/lattice-design";
import { axiosInstance } from "@utils/axios.config";
import { set } from "date-fns";

export default function Formatos() {
    const [usuario] = loadHook("useUsuario");
    const [motivos, setMotivos] = useState(null);
    const [currentMotivo, setCurrentMotivo] =
        useState(null);
    const [userData, setUserData] = useState({
        carga: "",
        adscripcion: "",
        cct: "",
        jefe: "",
        hora_inicio: dayjs().format("YYYY-MM-DD"),
        hora_fin: dayjs().format("YYYY-MM-DD"),
    });

    useEffect(() => {
        try {
            if (!usuario) {
                throw new Error("Usuario no cargado");
            } else {
                axiosInstance
                    .get(
                        "/recursos_humanos/catalogos/tipos-justificantes"
                    )
                    .then((cat) => {
                        console.log(cat.data);

                        const motivos = cat.data.map(
                            (mot) => {
                                return {
                                    value: mot.id,
                                    label: mot.nombre,
                                    orden: mot.orden,
                                    prefijo: mot.prefijo,
                                    dias: rangeInfo.dias.includes(
                                        mot.nombre
                                    )
                                        ? true
                                        : false,
                                    hora: rangeInfo.horas.includes(
                                        mot.nombre
                                    )
                                        ? true
                                        : false,
                                };
                            }
                        );
                        setMotivos(motivos);
                        setCurrentMotivo(motivos[0]);
                    });
            }
        } catch (error) {}
    }, []);

    function handlePreview() {
        Swal.fire({
            title: `${currentMotivo.label}`,
            html: `
                <div style="margin-top: 1rem">
                    <iframe src="/formatos/justificante-seduzac.pdf" style="width: 100%; height: 65vh;"></iframe>
                </div>
            `,
            width: "65vw",
            showCancelButton: true,
            cancelButtonText: "Cerrar",
            confirmButtonText: "Descargar",
            allowOutsideClick: false,
        }).then((result) => {
            // Si el usuario quiere descargar el PDF
            if (result.isConfirmed) {
                const a = document.createElement("a");
                a.href =
                    "/formatos/justificante-seduzac.pdf";
                a.download = `${currentMotivo.label}.pdf`;
                document.body.appendChild(a);
                a.click();
                document.body.removeChild(a);
            }
        });
    }

    const handleSubmit = async () => {
        const {
            carga,
            adscripcion,
            cct,
            jefe,
            hora_inicio,
            hora_fin,
        } = userData;
        try {
            const body = {
                motivo: currentMotivo.label,
                rfc: usuario.rfc,
                nombres: usuario.nombre,
                p_apellido: "",
                s_apellido: "",
                carga,
                adscripcion,
                cct,
                jefe,
                hora_inicio,
                hora_fin,
                prefijo: currentMotivo.prefijo,
            };

            axiosInstance
                .post(
                    "/recursos_humanos/nomina-motor-utilerias/pdfJustificante",
                    body,
                    { responseType: "blob" }
                )
                .then((res) => {
                    const pdfBlob = new Blob([res.data], {
                        type: "application/pdf",
                    });
                    const pdfUrl =
                        URL.createObjectURL(pdfBlob);

                    Swal.fire({
                        title: `${currentMotivo.label}`,
                        html: `
            <iframe src="${pdfUrl}" width="100%" height="500px" style="border:none;"></iframe>
          `,
                        width: "80%",
                        showCloseButton: true,
                        showConfirmButton: false,
                    });
                });
        } catch (error) {
            console.error(
                "Error al generar el justificante:",
                error
            );
            Swal.fire({
                title: "Error",
                text: "No se pudo generar el justificante. Por favor, verifica los datos ingresados.",
                icon: "error",
            });
        }
    };

    function updateMotivo(e) {
        const selected = e.target.value;
        const obj = motivos.find(
            (mot) => selected == mot.value
        );

        setCurrentMotivo(obj);
    }

    return (
        <div
            className="w-50 d-flex flex-column gap-3"
            // style={{ gridTemplateColumns: "repeat(3, 1fr)" }}
        >
            <div>
                <p
                    style={{ fontWeight: 700 }}
                    className="mb-3"
                >
                    Motivo:
                </p>
                {motivos && (
                    <Form.Select
                        defaultValue={motivos?.[0].value}
                        onChange={updateMotivo}
                    >
                        {motivos.map((mot, idx) => (
                            <option
                                key={idx}
                                value={mot.value}
                            >
                                {mot.label}
                            </option>
                        ))}
                    </Form.Select>
                )}
            </div>

            <div
                className="d-grid gap-3 my-3"
                style={{
                    gridTemplateColumns: "repeat(2, 1fr)",
                }}
            >
                {usuario && (
                    <>
                        <Form.Control
                            type="text"
                            value={usuario.rfc}
                            disabled
                        />
                        <Form.Control
                            type="text"
                            value={usuario.nombre}
                            disabled
                        />
                    </>
                )}
                <Form.Control
                    type="text"
                    onChange={(e) =>
                        setUserData((prev) => ({
                            ...prev,
                            [e.target.name]: e.target.value,
                        }))
                    }
                    value={userData.carga}
                    name="carga"
                    placeholder="Carga o Funcion"
                />
                <Form.Control
                    type="text"
                    onChange={(e) =>
                        setUserData((prev) => ({
                            ...prev,
                            [e.target.name]: e.target.value,
                        }))
                    }
                    value={userData.adscripcion}
                    name="adscripcion"
                    placeholder="Adscripción"
                />
                <Form.Control
                    type="text"
                    onChange={(e) =>
                        setUserData((prev) => ({
                            ...prev,
                            [e.target.name]: e.target.value,
                        }))
                    }
                    value={userData.cct}
                    name="cct"
                    placeholder="Clave Centro de Trabajo"
                />
                <Form.Control
                    type="text"
                    onChange={(e) =>
                        setUserData((prev) => ({
                            ...prev,
                            [e.target.name]: e.target.value,
                        }))
                    }
                    value={userData.jefe}
                    name="jefe"
                    placeholder="Nombre de Jefe Inmediato"
                />

                {currentMotivo && currentMotivo.dias && (
                    <>
                        <div>
                            <p style={{ fontWeight: 700 }}>
                                Fecha Inicio:
                            </p>
                            <Form.Control type="date" />
                        </div>
                        <div>
                            <p style={{ fontWeight: 700 }}>
                                Fecha Fin:
                            </p>
                            <Form.Control type="date" />
                        </div>
                    </>
                )}

                {currentMotivo && currentMotivo.hora && (
                    <>
                        <div>
                            <p style={{ fontWeight: 700 }}>
                                Hora Inicio:
                            </p>
                            <Form.Control type="time" />
                        </div>
                        <div>
                            <p style={{ fontWeight: 700 }}>
                                Hora Fin:
                            </p>
                            <Form.Control type="time" />
                        </div>
                    </>
                )}
                {/* <div>
          <p style={{ fontWeight: 700 }}>Fecha Inicio:</p>
          <Form.Control onChange={(e) => setUserData(prev => ({ ...prev, [e.target.name]: dayjs(e.target.value).format('YYYY-MM-DD') }))} name="hora_inicio" value={userData.hora_inicio} type="date" />
        </div>
        <div>
          <p style={{ fontWeight: 700 }}>Fecha Fin:</p>
          <Form.Control onChange={(e) => setUserData(prev => ({ ...prev, [e.target.name]: dayjs(e.target.value).format('YYYY-MM-DD') }))} name="hora_fin" value={userData.hora_fin} type="date" />
        </div> */}
            </div>

            <Button onClick={handleSubmit}>
                Descargar Formato
            </Button>

            {/* {formatosData.map((formato) => {
                return (
                    <FormatoCard key={formato.documento} formato={formato} />
                );
            })} */}
        </div>
    );
}

function FormatoCard({ formato }) {
    function handlePreview(archivo) {
        Swal.fire({
            title: archivo,
            html: `
                <div style="margin-top: 1rem">
                    <iframe src="/formatos/dummy.pdf" style="width: 100%; height: 65vh;"></iframe>
                </div>
            `,
            width: "65vw",
            showCancelButton: true,
            cancelButtonText: "Cerrar",
            confirmButtonText: "Descargar",
            allowOutsideClick: false,
        }).then((result) => {
            // Si el usuario quiere descargar el PDF
            if (result.isConfirmed) {
                const a = document.createElement("a");
                a.href = "/formatos/dummy.pdf";
                a.download = `${archivo}.pdf`;
                document.body.appendChild(a);
                a.click();
                document.body.removeChild(a);
            }
        });
    }
    return (
        <Card className="brand-shadow">
            <Card.Img
                variant="top"
                style={{
                    height: "10rem",
                    objectFit: "cover",
                }}
                src={`/img/formatos/${formato.image}`}
            />
            <Card.Body style={{ paddingBottom: "1rem" }}>
                <div className="my-3 mb-5">
                    <Card.Title className="d-flex gap-2">
                        <GrDocumentPdf />
                        {formato.documento}
                    </Card.Title>
                    <Card.Text
                        className="mb-4"
                        style={{
                            fontSize: "0.9rem",
                            opacity: 0.6,
                        }}
                    >
                        {formato.url}
                    </Card.Text>
                </div>
                <div className="d-flex flex-column align-items-end w-100">
                    <Button
                        className="d-flex gap-2 align-items-center justify-content-center"
                        onClick={() => {
                            handlePreview(
                                formato.documento
                            );
                        }}
                    >
                        Descargar
                        <FiDownload />
                    </Button>
                </div>
            </Card.Body>
        </Card>
    );
}

const formatosData = [
    {
        documento: "Solicitud de Vacaciones",
        url: "/formatos/solicitud-vacaciones.pdf",
        image: "vacaciones.jpg",
    },
    {
        documento: "Justificante de Falta",
        url: "/formatos/justificante-falta.pdf",
        image: "faltas.jpeg",
    },
    {
        documento: "Solicitud de Permiso",
        url: "/formatos/solicitud-permiso.pdf",
        image: "permiso.jpg",
    },
    {
        documento: "Reporte de Incidencias en el Aula",
        url: "/formatos/reporte-incidencias.pdf",
        image: "aula.jpg",
    },
    {
        documento: "Solicitud de Material Didáctico",
        url: "/formatos/solicitud-material.pdf",
        image: "material.webp",
    },
    {
        documento: "Formato de Evaluación Docente",
        url: "/formatos/evaluacion-docente.pdf",
        image: "evaluacion.jpeg",
    },
    {
        documento: "Solicitud de Licencia Médica",
        url: "/formatos/licencia-medica.pdf",
        image: "medico.jpg",
    },
    {
        documento: "Carta de Compromiso Docente",
        url: "/formatos/carta-compromiso.pdf",
        image: "docente.jpg",
    },
];

const rangeInfo = {
    horas: [
        "Pase de entrada",
        "Pase de salida",
        "Lactancia",
        "Falla del sistema de registro de asistencia",
        "Falla en la lectura de huella digital",
        "Falla de luz",
    ],
    dias: [
        "Permiso por evento",
        "Comisión por servicio",
        "Consulta médica",
        "Cuidados maternales",
        "Licencia médica",
        "Incapacidad por gravidez",
        "Incapacidad médica",
        "Licencia sin goce de sueldo",
        "Permiso económico",
        "Permiso matrimonial",
        "Permiso por defunción",
        "Beca comisión",
        "Día inhábil",
        "Toma de edificio",
        "Contingencia ambiental",
        "Evento institucional",
        "Vacaciones",
        "Receso escolar",
        "Falla del sistema de registro de asistencia",
        "Cuidados familiares",
        "Cuidados paternales",
        "Asistir a honores a la bandera",
        "En proceso de cambio de adscripción",
        "Falla en la lectura de huella digital",
        "Reunión o comisión sindical",
        "Permiso por el día del servidor público",
        "Falla de luz",
        "Para crianza de hijos menores de 2 años",
        "Licencia pre-pensionaria",
    ],
};
