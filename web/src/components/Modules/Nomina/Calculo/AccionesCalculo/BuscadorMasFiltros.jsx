import { Form } from "react-bootstrap";
import { loadHook } from "@utils/lattice-design";
import SwitchFiltros from "../../SwitchFiltros";

export default function BuscadorMasFiltros({
    searchInResults,
    setSearchInResults,
    totalResults,
    visibleRows,
    setVisibleRows,
    lote,
}) {
    const [brandTheme] = loadHook("useTheme");

    return (
        <div className="d-flex flex-column gap-2 align-items-start">
            <Buscador
                searchInResults={searchInResults}
                setSearchInResults={setSearchInResults}
                totalResults={totalResults}
                brandTheme={brandTheme}
            />
            
            <SwitchFiltros
                visibleRows={visibleRows}
                setVisibleRows={setVisibleRows}
                lote={lote}
            />
        </div>
    );
}

function Buscador({
    searchInResults,
    setSearchInResults,
    totalResults,
    brandTheme,
}) {
    return (
        <div className="d-flex gap-3 mb-0">
            <Form.Control
                className="mb-2"
                style={{
                    width: "15rem",
                }}
                type="text"
                placeholder="Buscar"
                value={searchInResults}
                onChange={(e) => {
                    setSearchInResults(e.target.value);
                }}
                name="search"
            />

            <div
                style={{ gap: "0.3rem" }}
                className={`d-flex mb-1 align-items-end`}
            >
                <b
                    className={`m-0 text-${brandTheme}`}
                    style={{
                        fontWeight: 600,
                        fontSize: "1.38rem",
                    }}
                >
                    {totalResults}
                </b>
                <span
                    style={{
                        marginBottom: "0.2rem",
                    }}
                >
                    {"resultados"}
                </span>
            </div>
        </div>
    );
}