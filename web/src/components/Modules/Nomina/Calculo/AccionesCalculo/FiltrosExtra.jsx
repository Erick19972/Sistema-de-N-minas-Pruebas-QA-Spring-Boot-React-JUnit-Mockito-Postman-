import { useState } from "react";
import { Button, CloseButton, Form } from "react-bootstrap";
import { FaCircleInfo } from "react-icons/fa6";

export default function FiltrosExtra({
    onChange,
    can,
}) {
    const [filtro, setFiltro] = useState(null);

    return (
        <div style={{ width: "20rem" }}>
            <Opciones
                filtro={filtro}
                setFiltro={setFiltro}
            />
            <div>
                {/* {filtro == "Columnas" && (
                    <BusquedaAvanzada
                        busquedaAvanzada={busquedaAvanzada}
                        setBusquedaAvanzada={
                            setBusquedaAvanzada
                        }
                    />
                )} */}
                {filtro == "Archivo Excel" && (
                    <SeleccionadorPorExcel
                        onChange={onChange}
                        can={can}
                    />
                )}
            </div>
        </div>
    );
}

function Opciones({ filtro, setFiltro }) {
    return (
        <div>
            <div className="d-flex justify-content-between align-items-center mb-2">
                <p className="mb-0">
                    <span className="text-muted me-1">{`Filtro${
                        filtro ? ":" : ""
                    }`}</span>
                    <span className="fw-bold">{`${
                        filtro ? ` Por ${filtro}` : ""
                    }`}</span>
                </p>

                {filtro && (
                    <CloseButton
                        className="fs-8"
                        onClick={() => setFiltro(null)}
                    />
                )}
            </div>

            {!filtro && (
                <div
                    className="d-grid w-100 gap-2"
                    style={{
                        gridTemplateColumns:
                            "repeat(2, 1fr)",
                    }}
                >
                    <Button
                        onClick={() =>
                            setFiltro("Columnas")
                        }
                    >
                        {"Por Columnas"}
                    </Button>
                    <Button
                        onClick={() =>
                            setFiltro("Archivo Excel")
                        }
                    >
                        {"Por Archivo Excel"}
                    </Button>
                </div>
            )}
        </div>
    );
}

// function BusquedaAvanzada({
//     busquedaAvanzada,
//     setBusquedaAvanzada,
// }) {
//     return (
//         <div className="d-flex gap-2 align-items-center">
//             <Form.Check
//                 type="checkbox"
//                 id="busqueda-avanzada-check"
//                 label="Región"
//                 checked={busquedaAvanzada.region.state}
//                 onChange={() => {
//                     setBusquedaAvanzada({
//                         ...busquedaAvanzada,
//                         region: {
//                             ...busquedaAvanzada.region,
//                             state: !busquedaAvanzada.region
//                                 .state,
//                         },
//                     });
//                 }}
//             />

//             <Form.Control
//                 type="text"
//                 placeholder="Escribe aquí..."
//                 value={busquedaAvanzada.region.query}
//                 onChange={(e) => {
//                     setBusquedaAvanzada({
//                         ...busquedaAvanzada,
//                         region: {
//                             ...busquedaAvanzada.region,
//                             query: e.target.value,
//                         },
//                     });
//                 }}
//             />
//         </div>
//     );
// }

function SeleccionadorPorExcel({ onChange, can }) {
    return (
        <div className="w-100 d-flex flex-column align-items-center gap-2">
            {can("Subir Archivo Calculo") && (
                <Form.Control
                    onChange={onChange}
                    type="file"
                />
            )}

            <div>
                <div className="w-100 d-flex pt-2 gap-2">
                    <span>
                        <FaCircleInfo />
                    </span>
                    <p
                        className="text-center w-100 fs-8"
                    >{`Sube un archivo excel que contenga una lista de RFCs`}</p>
                </div>
            </div>
        </div>
    );
}
