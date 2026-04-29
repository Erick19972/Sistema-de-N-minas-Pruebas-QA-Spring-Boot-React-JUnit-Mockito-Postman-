import { AsistenciaService } from "@services/asistencia.service";
import JustificantesService from "@services/portal-asistencia/catalogoJustificantes.service";
import { useEffect, useState } from "react";
import {
    Modal,
    Button,
    Row,
    Col,
    Form,
    Spinner,
    Alert,
} from "react-bootstrap";
import { FaUser } from "react-icons/fa6";
import { addDays, format, parse } from "date-fns";
import { loadHook } from "@utils/lattice-design";

const defaultFyD = {
    fecha: format(new Date(), "yyyy-MM-dd"),
    descripcion: "",
    isInvalid: false,
};

const defaultFormIncidencia = {
    idEmpleado: 0,
    numeroEmpleado: 0,
    tipoAsistenciaId: 10,
    motivo: null,
    tipoRegistro: "Carga de Inasistencia Manual",
    horaInicio: "08:00:00",
    horaFin: "16:00:00",
};

export default function ModalAltaInasistencias({
    show,
    setShow,
    currentEmpleado,
    setCurrentEmpleado,
}) {
    const [theme] = loadHook("useTheme");
    const [numDias, setNumDias] = useState([defaultFyD]);
    const [formIncidencia, setFormIncidencia] = useState(
        defaultFormIncidencia
    );
    const [loading, setLoading] = useState(false);
    const [status, setStatus] = useState("idle");
    const [formIsValid, setFormIsValid] = useState(true);

    useEffect(() => {
        if (show && currentEmpleado) {
            const updatedFormIncidencia = {
                ...formIncidencia,
                idEmpleado: Number(
                    currentEmpleado.empleado
                        .idNumeroEmpleado
                ),
                numeroEmpleado: Number(
                    currentEmpleado.empleado.numeroEmpleado
                ),
            };
            setFormIncidencia(updatedFormIncidencia);
            console.log(updatedFormIncidencia);
        }
        // console.log(currentEmpleado.empleado);
    }, [show]);

    const handleSubmit = () => {
        // const someInvalid = numDias.some(
        //     (FyD) => FyD.isInvalid
        // );
        // if (someInvalid) {
        //     setFormIsValid(false);
        //     return;
        // }
        // const isValid = validateFechasRepetidas(
        //     numDias,
        //     setNumDias
        // );
        // if (!isValid) return;

        setLoading(true);
        const payload = numDias.map((FyD) => ({
            fechaInicio: FyD.fecha,
            fechaFin: FyD.fecha,
            descripcion: FyD.descripcion,
            ...formIncidencia,
        }));

        console.log(payload);
        // return;

        // setTimeout(() => {
        //     setLoading(false);
        //     setStatus("success");
        // }, 1000);
        // return;
        const incidenciasPromises = payload.map((p) => {
            return AsistenciaService.createAsistencia(p);
        });

        Promise.all(incidenciasPromises).then(
            (responses) => {
                console.log(responses);
                setLoading(false);
                setStatus("success");
            }
        );
    };

    const handleClose = () => {
        setShow(false);
        setTimeout(() => {
            setNumDias([defaultFyD]);
            setFormIncidencia(defaultFormIncidencia);
            setStatus("idle");
        }, 300);
    };

    return (
        <Modal
            size="lg"
            show={show}
            onHide={handleClose}
            centered
        >
            <Modal.Header closeButton>
                <b>{"Alta de Inasistencias"}</b>
            </Modal.Header>

            <Modal.Body>
                {currentEmpleado && (
                    <div
                        className="d-flex flex-column gap-4 px-3"
                        style={{
                            height: `${
                                numDias.length < 5
                                    ? "50"
                                    : "60"
                            }vh`,
                            overflowY: "auto",
                        }}
                    >
                        {currentEmpleado && (
                            <DatosEmpleado
                                currentEmpleado={
                                    currentEmpleado
                                }
                            />
                        )}

                        <FormularioFechas
                            numDias={numDias}
                            setNumDias={setNumDias}
                            loading={loading}
                            status={status}
                            setFormIsValid={setFormIsValid}
                        />
                    </div>
                )}
            </Modal.Body>

            <Modal.Footer className="px-3">
                <div
                    className={`px-2 ${
                        formIsValid ? "" : "w-100"
                    }`}
                >
                    {loading && (
                        <div className="px-2">
                            <Spinner
                                className={`text-${theme}`}
                                animation="border"
                            />
                        </div>
                    )}

                    {!loading && status == "idle" && (
                        <div
                            className={`d-flex w-100 justify-content-${
                                formIsValid
                                    ? "end"
                                    : "between"
                            } align-items-center`}
                        >
                            {!formIsValid && (
                                <p className="text-danger mb-0">
                                    {
                                        "Las fechas no pueden ser repetidas"
                                    }
                                </p>
                            )}
                            <div className="d-flex gap-2 align-items-center">
                                <Button
                                    className="py-2"
                                    variant="secondary"
                                    onClick={handleClose}
                                >
                                    Cerrar
                                </Button>
                                <Button
                                    disabled={!formIsValid}
                                    className="py-2"
                                    variant="danger"
                                    onClick={handleSubmit}
                                >
                                    Guardar
                                </Button>
                            </div>
                        </div>
                    )}

                    {!loading && status == "success" && (
                        <Alert
                            className="py-2 mb-1"
                            variant="success"
                        >
                            {
                                "Inasistencias guardadas correctamente"
                            }
                        </Alert>
                    )}
                </div>
            </Modal.Footer>
        </Modal>
    );
}

function DatosEmpleado({ currentEmpleado }) {
    const [theme] = loadHook("useTheme");
    const { nombre, primerApellido, segundoApellido, rfc } =
        currentEmpleado.empleado.persona;
    const nombreCompleto = `${nombre} ${primerApellido} ${segundoApellido}`;

    return (
        <div
            className={`p-3 text-white rounded-3 bg-light border shadow-sm bg-${theme}`}
        >
            <Row className="g-2">
                <Col md={12}>
                    <h5>
                        <FaUser /> {nombreCompleto}
                    </h5>
                </Col>

                <div className="d-flex gap-2">
                    <strong>RFC:</strong>
                    <span>{rfc}</span>
                </div>
                <div className="d-flex gap-2">
                    <strong>Empleado:</strong>
                    <span>
                        {
                            currentEmpleado.empleado
                                .numeroEmpleado
                        }
                    </span>
                </div>
            </Row>
        </div>
    );
}

function FormularioFechas({
    numDias,
    setNumDias,
    loading,
    status,
    setFormIsValid,
}) {
    return (
        <div>
            <div className="d-flex w-100 justify-content-between">
                <h4 className="mb-3">{"Inasistencias"}</h4>

                <FechasControls
                    numDias={numDias}
                    setNumDias={setNumDias}
                    loading={loading}
                    status={status}
                />
            </div>

            {/* Labels  */}
            <div className="d-flex gap-3 w-100 fs-9 mb-2">
                <span className="w-30 text-muted">
                    {"Fecha"}
                </span>
                <span className="w-70 text-muted">
                    {"Descripción / Detalles"}
                </span>
            </div>

            <div className="d-flex flex-column gap-3 mb-4">
                {/* Inputs */}
                <div className="d-flex flex-column gap-3 w-100">
                    {numDias.map((FyD, idx) => (
                        <InputFechaDesc
                            key={idx}
                            FyD={FyD}
                            idx={idx}
                            setNumDias={setNumDias}
                            numDias={numDias}
                            loading={loading}
                            status={status}
                            setFormIsValid={setFormIsValid}
                        />
                    ))}
                </div>
            </div>
        </div>
    );
}

function FechasControls({
    numDias,
    setNumDias,
    loading,
    status,
}) {
    const agregarFecha = () => {
        const lastFecha = numDias[numDias.length - 1].fecha;
        const parsedFecha = parse(
            lastFecha,
            "yyyy-MM-dd",
            new Date()
        );
        const formattedFecha = format(
            addDays(parsedFecha, 1),
            "yyyy-MM-dd"
        );
        // console.log(formattedFecha);

        setNumDias([
            ...numDias,
            {
                fecha: formattedFecha,
                descripcion: "",
            },
        ]);
    };

    return (
        <div className="d-flex gap-1 align-items-center justify-content-end me-3">
            {numDias.length === 5 && (
                <span className="fs-9 text-danger me-2">
                    {"Max. 5 días por incidencia"}
                </span>
            )}
            <Button
                disabled={
                    numDias.length === 1 ||
                    loading ||
                    status == "success"
                }
                onClick={() =>
                    setNumDias([...numDias.slice(0, -1)])
                }
                className="py-1"
            >
                {"-"}
            </Button>
            <Button
                disabled={
                    numDias.length === 5 ||
                    loading ||
                    status == "success"
                }
                onClick={agregarFecha}
                className="py-1"
            >
                {"+"}
            </Button>
        </div>
    );
}

function InputFechaDesc({
    FyD,
    idx,
    setNumDias,
    numDias,
    loading,
    status,
    setFormIsValid,
}) {
    const handleFechaChange = (e) => {
        const newValue = e.target.value;
        const isValid = validateFechaChange(
            numDias,
            newValue
        );
        let updatedNumDias = numDias.map((FyD, i) =>
            i === idx
                ? {
                      ...FyD,
                      fecha: newValue,
                      isInvalid: !isValid,
                  }
                : FyD
        );
        const someInvalid = updatedNumDias.some(
            (FyD) => FyD.isInvalid
        );
        if (someInvalid) {
            setFormIsValid(false);
        } else {
            setFormIsValid(true);
        }
        // console.log(isValid);
        // if (!isValid) return;
        setNumDias(updatedNumDias);
    };

    const handleDescripcionChange = (e) => {
        setNumDias(
            numDias.map((FyD, i) =>
                i === idx
                    ? {
                          ...FyD,
                          descripcion: e.target.value,
                      }
                    : FyD
            )
        );
    };

    return (
        <div className="d-flex gap-3 w-100">
            <div className="w-30">
                <Form.Control
                    className={
                        FyD.isInvalid ? "border-danger" : ""
                    }
                    disabled={
                        loading || status == "success"
                    }
                    type="date"
                    value={FyD.fecha}
                    onChange={handleFechaChange}
                    isInvalid={FyD.isInvalid}
                />
            </div>
            <div className="w-70">
                <Form.Control
                    disabled={
                        loading || status == "success"
                    }
                    type="text"
                    value={FyD.descripcion}
                    onChange={handleDescripcionChange}
                    placeholder="Escribe aquí..."
                />
            </div>
        </div>
    );
}

const validateFechaChange = (numDias, newValue) => {
    const fechasArr = numDias.map((FyD) => FyD.fecha);
    return !fechasArr.includes(newValue);
};
