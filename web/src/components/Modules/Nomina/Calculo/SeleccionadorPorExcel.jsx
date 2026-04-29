import { Form } from "react-bootstrap";
import { FaCircleInfo } from "react-icons/fa6";

export default function SeleccionadorPorExcel({
    onChange,
    can,
}) {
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
                        className="text-center w-100"
                        style={{
                            // width: "17rem",
                            fontSize: "0.85rem",
                        }}
                    >{`Sube un archivo excel que contenga una lista de RFCs para filtrar resultados`}</p>
                </div>
            </div>
        </div>
    );
}
