import { Button, Modal } from "react-bootstrap";

export default function ModalNotasRechazo({
    show,
    setShow,
    notas,
    setNotas,
    usuarioRechazo,
    setUsuarioRechazo,
}) {
    return (
        <Modal
            show={show}
            onHide={() => {
                setShow(false);
                setUsuarioRechazo(null);
                setTimeout(() => {
                    setNotas(null);
                }, 500);
            }}
            // size="full"
            centered
            id="modalAccionesDocumento"
        >
            {/* Header */}
            <Modal.Header closeButton>
                <span>{"Motivo de Rechazo"}</span>
            </Modal.Header>

            {/* Body */}
            <Modal.Body className="pt-4 pb-5 mt-2">
                {notas && (
                    <>
                        {notas.length > 0 &&
                            notas.map((nota, idx) => (
                                <Nota
                                    nota={nota}
                                    usuarioRechazo={usuarioRechazo}
                                    key={idx}
                                />
                            ))}
                        {notas.length == 0 && (
                            <p>
                                {"No hay motivo de rechazo"}
                            </p>
                        )}
                    </>
                )}
            </Modal.Body>

            {/* Footer */}
            <Modal.Footer className="d-flex gap-2 justify-content-end w-100">
                <Button
                    className="py-1"
                    variant="secondary"
                    onClick={() => {
                        setShow(false);
                    }}
                >
                    {"Cerrar"}
                </Button>
            </Modal.Footer>
        </Modal>
    );
}

function Nota({ nota, usuarioRechazo }) {
    return (
        <div className="d-flex gap-2 flex-column">
            <div className="d-flex gap-2">
                <span>{"Usuario Rechazó:"}</span>
                <b>{usuarioRechazo}</b>
            </div>
            <div className="d-flex gap-2">
                <span>{"Motivo:"}</span>
                <b>{nota.descripcion}</b>
            </div>
            <div className="d-flex gap-2">
                <span>{"Fecha:"}</span>
                <b>{nota.fechaCreacion}</b>
            </div>
        </div>
    );
}
