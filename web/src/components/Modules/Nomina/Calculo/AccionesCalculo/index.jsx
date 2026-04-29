import SeleccionadorPorExcel from "../SeleccionadorPorExcel";
import BotonCalculadora from "./BotonCalculadora";
import BuscadorMasFiltros from "./BuscadorMasFiltros";
import FiltrosExtra from "./FiltrosExtra";

export default function AccionesCalculo({
    searchInResults,
    setSearchInResults,
    showConfigParams,
    setShowConfigParams,
    visibleRows,
    setVisibleRows,
    lote,
    can,
    totalResults,
    onChange,
    navigate,
    handleFileChange,
}) {
    return (
        <div
            className={`pt-4 ${
                !showConfigParams ? "mb-4" : "mb-2"
            } d-flex gap-4 w-100 justify-content-between`}
        >
            {/* Col Izquierda */}
            <div className="d-flex flex-column gap-3 justify-content-between align-items-start">
                <BuscadorMasFiltros
                    searchInResults={searchInResults}
                    setSearchInResults={setSearchInResults}
                    totalResults={totalResults}
                    visibleRows={visibleRows}
                    setVisibleRows={setVisibleRows}
                    lote={lote}
                />

                <BotonCalculadora
                    showConfigParams={showConfigParams}
                    setShowConfigParams={
                        setShowConfigParams
                    }
                />
            </div>

            {/* Col Derecha */}
            <div
                className="d-flex flex-column justify-content-between align-items-end gap-5"
                style={{
                    width: "20rem",
                }}
            >
                {/* <FiltrosExtra
                    can={can}
                    onChange={onChange}
                /> */}
                <SeleccionadorPorExcel
                    onChange={handleFileChange}
                    can={can}
                />
                <div>
                    {can("Mostrar") && (
                        <span
                            className="ms-1 mx-4 link"
                            onClick={() =>
                                navigate(
                                    "/nomina/registros-calculo"
                                )
                            }
                        >
                            {"Ir a Registros / Calculos"}
                        </span>
                    )}
                </div>
            </div>
        </div>
    );
}
