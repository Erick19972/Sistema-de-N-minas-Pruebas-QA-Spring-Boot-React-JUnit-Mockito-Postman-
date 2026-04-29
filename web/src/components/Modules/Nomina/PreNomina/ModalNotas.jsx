import {
    Badge,
    Button,
    Form,
    Modal,
    Spinner,
} from "react-bootstrap";
import { useEffect, useState } from "react";
import "../Nomina.css";
import NotasService from "@services/nominas/notas";
import { FaRegStickyNote } from "react-icons/fa";
import { loadHook } from "@utils/lattice-design";
import LoaderFullWidth from "@common/LoaderFullWidth";
import { format } from "date-fns";

export default function ModalNotas({
    showModal,
    setShowModal,
    empleadoID,
    jobID,
    setCurrentEmpleadoID,
    setCurrentJobID,
    setDetalleNomina,
    detalleNomina,
    setCurrentNumEmpleado,
    currentNumEmpleado,
}) {
    // const [isLoading, setIsLoading] = useState(true);
    const [notas, setNotas] = useState(null);
    const [currentView, setCurrentView] = useState("lista");
    const [currentNota, setCurrentNota] = useState(null);
    const [usuario] = loadHook("useUsuario");

    useEffect(() => {
        // console.log(usuario);
        if (
            empleadoID &&
            jobID &&
            currentView === "lista"
        ) {
            NotasService.getNotas(empleadoID, jobID).then(
                (notasResp) => {
                    console.log(notasResp);
                    setNotas(notasResp);
                    if (notasResp.length > 0) {
                        setDetalleNomina((prev) =>
                            addNotasToDetalleNomina(
                                notasResp,
                                prev
                            )
                        );
                    }
                }
            );
        }
    }, [currentView]);

    return (
        <Modal
            size="lg"
            show={showModal}
            onHide={() => {
                setShowModal(false);
                setCurrentEmpleadoID(null);
                setCurrentJobID(null);
                setCurrentNumEmpleado(null);
                console.log(detalleNomina);
            }}
            centered
            id={"ModalNotas"}
        >
            <Modal.Header closeButton>
                <span>{"Notas"}</span>
            </Modal.Header>
            <Modal.Body className="px-4 pb-5 pt-4 w-100">
                <div className="d-flex flex-column w-100">
                    <div className="d-flex gap-2 border-bottom border-2 justify-content-between align-items-center w-100 mb-4 pb-3">
                        <div>
                            <span>
                                {"ID de Empleado: "}
                            </span>
                            {/* <b>{empleadoID}</b> */}
                            <b>{currentNumEmpleado}</b>
                        </div>

                        {currentNota && (
                            <Badge
                                className={`text-white ${
                                    currentNota.revisada
                                        ? "bg-success"
                                        : "bg-warning"
                                }`}
                            >
                                {currentNota.revisada
                                    ? "Revisada"
                                    : "Pendiente"}
                            </Badge>
                        )}
                    </div>

                    {currentView === "lista" && !notas && (
                        <LoaderFullWidth />
                    )}

                    {currentView === "lista" && notas && (
                        <ListaDeNotas
                            notas={notas}
                            setCurrentView={setCurrentView}
                            setCurrentNota={setCurrentNota}
                        />
                    )}

                    {currentView === "nota-detalles" &&
                        currentNota && (
                            <NotaDetalles
                                nota={currentNota}
                                setCurrentView={
                                    setCurrentView
                                }
                                setCurrentNota={
                                    setCurrentNota
                                }
                                setNotas={setNotas}
                                notas={notas}
                                setDetalleNomina={
                                    setDetalleNomina
                                }
                            />
                        )}

                    {currentView === "nueva-nota" && (
                        <NuevaNota
                            setCurrentView={setCurrentView}
                            jobID={jobID}
                            empleadoID={empleadoID}
                        />
                    )}
                </div>
            </Modal.Body>
        </Modal>
    );
}

function NuevaNota({ setCurrentView, jobID, empleadoID }) {
    const [descripcion, setDescripcion] = useState("");
    const [loading, setLoading] = useState(false);
    const [success, setSuccess] = useState(false);

    function agregarNota() {
        setLoading(true);
        NotasService.altaNota({
            jobId: jobID,
            idNumeroEmpleado: empleadoID,
            tipoNotaId: 4,
            descripcion: descripcion,
        }).then((notasResp) => {
            console.log(notasResp);
            setLoading(false);
            setSuccess(true);
            setTimeout(() => {
                setCurrentView("lista");
            }, 1100);
        });
    }

    return (
        <div className="w-100">
            <p className="fw-bold fs-5 mb-3">
                {"Nueva Nota:"}
            </p>
            <Form.Control
                className="w-100 mb-3"
                style={{ height: "7rem" }}
                as="textarea"
                placeholder="Escribe aquí"
                value={descripcion}
                onChange={(e) => {
                    setDescripcion(e.target.value);
                }}
            />
            <div className="d-flex gap-2 justify-content-end align-items-center">
                {loading && <Spinner animation="border" />}
                {success && (
                    <p className="text-success mb-0">
                        {"Nota agregada correctamente"}
                    </p>
                )}
                {!loading && !success && (
                    <>
                        <Button
                            className="py-2"
                            onClick={() => {
                                setCurrentView("lista");
                            }}
                        >
                            {"Cancelar"}
                        </Button>
                        <Button
                            className="py-2"
                            onClick={agregarNota}
                        >
                            Agregar Nota
                        </Button>
                    </>
                )}
            </div>
        </div>
    );
}

function ListaDeNotas({
    notas,
    setNotas,
    setCurrentView,
    setCurrentNota,
}) {
    return (
        <div className="w-100">
            <div
                className="w-100 d-flex flex-column gap-3 mb-3"
                style={{
                    maxHeight: "50vh",
                    overflowY: "scroll",
                }}
            >
                {notas.length > 0 ? (
                    // Sort notas so that those with revisada === true come first
                    notas
                        .slice()
                        .sort((a, b) => {
                            return sortByNotaStatus(a, b);
                        })
                        .map((nota, idx) => (
                            <Nota
                                data={nota}
                                key={idx}
                                setCurrentNota={
                                    setCurrentNota
                                }
                                setCurrentView={
                                    setCurrentView
                                }
                            />
                        ))
                ) : (
                    // notas.map((nota, idx) => (
                    //     <Nota
                    //         data={nota}
                    //         key={idx}
                    //         setCurrentNota={setCurrentNota}
                    //         setCurrentView={setCurrentView}
                    //     />
                    // ))
                    <p className="fs-5 text-center">
                        {
                            "Aún no hay notas en este registro"
                        }
                    </p>
                )}
            </div>
            <Button
                className="py-2"
                onClick={() => {
                    setCurrentView("nueva-nota");
                }}
            >
                Nueva Nota
            </Button>
        </div>
    );
}

function Nota({ data, setCurrentView, setCurrentNota }) {
    return (
        <div
            style={{ border: "1px solid #000" }}
            className="w-100 nota d-flex gap-2 p-3 py-2 rounded-3 border-2"
            onClick={() => {
                console.log(data);
                setCurrentNota(data);
                setCurrentView("nota-detalles");
            }}
        >
            <span className={"text-primary"}>
                <FaRegStickyNote />
            </span>
            <span
                className="flex-grow-1"
                style={{
                    display: "inline-block",
                    whiteSpace: "nowrap",
                    overflow: "hidden",
                    textOverflow: "ellipsis",
                    // maxWidth: 450,
                    // minWidth: 400,
                    // flex: 1,
                }}
                title={data.descripcion}
            >
                {data.descripcion}
            </span>
            <Badge
                // bg={data.revisada ? "primary" : "danger"}
                className={`text-white ${
                    data.revisada
                        ? "bg-success"
                        : "bg-warning"
                }`}
            >
                {data.revisada ? "Revisada" : "Pendiente"}
            </Badge>
        </div>
    );
}

function NotaDetalles({
    nota,
    setCurrentNota,
    setCurrentView,
    notas,
    setNotas,
    setDetalleNomina,
}) {
    const [status, setStatus] = useState("idle");
    const [usuario] = loadHook("useUsuario");
    const [theme] = loadHook("useTheme");

    return (
        <div className="w-100 d-flex gap-4">
            <div className="w-50 d-flex flex-column gap-3 align-items-start">
                <p className="mb-0">
                    <b>{"Fecha Creación: "}</b>
                    {nota.fechaCreacion}
                </p>
                <p className="mb-0">
                    <b>{"Usuario Creación: "}</b>
                    {nota.idNumeroEmpleado}
                </p>
                {/* <p className="mb-0">
                    <b>{"Revisada: "}</b>
                    {nota.revisada ? "Si" : "No"}
                </p> */}
                {nota.revisada && (
                    <>
                        <p className="mb-0">
                            <b>{"Fecha Revisión: "}</b>
                            {nota.fechaRevision
                                ? nota.fechaRevision
                                : "No revisada"}
                        </p>
                        <p className="mb-0">
                            <b>{"Usuario Revisión: "}</b>
                            {nota.usuarioRevisionId
                                ? nota.usuarioRevisionId
                                : "No revisada"}
                        </p>
                    </>
                )}
                {nota.revisada === false && (
                    <Button
                        className="py-2 fs-9"
                        onClick={() => {
                            setCurrentNota({
                                ...nota,
                                revisada: true,
                                fechaRevision: format(
                                    new Date(),
                                    "yyyy-MM-dd"
                                ),
                                usuarioRevisionId:
                                    usuario.id,
                            });
                            setStatus("ready");
                        }}
                    >
                        {"Marcar como revisada"}
                    </Button>
                )}
            </div>
            <div className="w-50 d-flex flex-column gap-3 align-items-start">
                <Form.Control
                    disabled={true}
                    className="w-100"
                    style={{ height: "15rem" }}
                    as="textarea"
                    value={nota.descripcion}
                />

                {status === "saving" && (
                    <div className="d-flex justify-content-end w-100 py-1 px-2">
                        <Spinner
                            animation="border"
                            className={`text-${theme}`}
                        />
                    </div>
                )}

                {status != "saving" && (
                    <div className="d-flex gap-2 justify-content-end w-100">
                        <Button
                            className={"py-2"}
                            onClick={() => {
                                setCurrentView("lista");
                                setCurrentNota(null);
                            }}
                        >
                            {"Cancelar"}
                        </Button>
                        <Button
                            className={"py-2"}
                            disabled={status === "idle"}
                            onClick={() => {
                                setStatus("saving");
                                // setTimeout(() => {
                                //     setStatus("ready");
                                // }, 1000);
                                console.log(nota);
                                NotasService.actualizarNota(
                                    nota
                                ).then((notasResp) => {
                                    console.log(notasResp);
                                    setStatus("idle");
                                    setCurrentView("lista");
                                    setTimeout(() => {
                                        setCurrentNota(
                                            null
                                        );
                                        setDetalleNomina(
                                            (prev) =>
                                                updateNotaInDetalleNomina(
                                                    nota,
                                                    prev
                                                )
                                        );
                                    }, 500);
                                });
                            }}
                        >
                            {"Guardar Cambios"}
                        </Button>
                    </div>
                )}
            </div>
        </div>
    );
}

function updateNotaInDetalleNomina(nota, prev) {
    const newDetalleNomina = {
        ...prev,
        empleados: prev.empleados.map((emp) =>
            emp.empleadoId === nota.idNumeroEmpleado
                ? {
                      ...emp,
                      ["notas-correccion-pagos"]: emp[
                          "notas-correccion-pagos"
                      ].map((notaSrc) =>
                          notaSrc.id === nota.id
                              ? {
                                    ...nota,
                                }
                              : notaSrc
                      ),
                  }
                : emp
        ),
    };
    console.log(newDetalleNomina);
    return newDetalleNomina;
}

function addNotasToDetalleNomina(notas, prev) {
    const newDetalleNomina = {
        ...prev,
        empleados: prev.empleados.map((emp) =>
            emp.empleadoId === notas[0].idNumeroEmpleado
                ? {
                      ...emp,
                      ["notas-correccion-pagos"]: notas,
                  }
                : emp
        ),
    };
    console.log(newDetalleNomina);
    return newDetalleNomina;
}

function sortByNotaStatus(a, b) {
    if (a.revisada === false && b.revisada === true) {
        return -1;
    }
    if (a.revisada === true && b.revisada === false) {
        return 1;
    }
    return 0;
}
