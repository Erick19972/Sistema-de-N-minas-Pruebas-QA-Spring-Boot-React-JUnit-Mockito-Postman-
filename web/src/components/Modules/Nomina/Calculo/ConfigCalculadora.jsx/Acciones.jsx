import { Button } from "react-bootstrap";
import { PiMicrosoftExcelLogoFill } from "react-icons/pi";
import { FaArrowRightLong } from "react-icons/fa6";

export default function Acciones({
    can,
    exportarExcel,
    calculoForm,
    setError,
    lote,
    calcularNomina,
}) {
    return (
        <div className="d-flex gap-3">
            {can("Exportar Excel") && (
                <Button
                    className="pt-1 pb-2"
                    onClick={exportarExcel}
                    disabled={
                        calculoForm.descripcion == "" ||
                        lote.seleccionados.length == 0
                    }
                >
                    Exportar Excel{" "}
                    <span
                        style={{
                            fontSize: "1.3rem",
                        }}
                    >
                        <PiMicrosoftExcelLogoFill />
                    </span>
                </Button>
            )}
            {can("Calcular Nómina") && (
                <Button
                    className="py-2"
                    onClick={() => {
                        setError("");
                        if (
                            lote.seleccionados.length == 0
                        ) {
                            setError(
                                "*Debes seleccionar al menos a una persona"
                            );
                        } else {
                            calcularNomina(calculoForm);
                        }
                    }}
                    disabled={
                        calculoForm.descripcion === "" ||
                        calculoForm.periodo.length < 6
                    }
                >
                    Calcular Nómina <FaArrowRightLong />
                </Button>
            )}
        </div>
    );
}
