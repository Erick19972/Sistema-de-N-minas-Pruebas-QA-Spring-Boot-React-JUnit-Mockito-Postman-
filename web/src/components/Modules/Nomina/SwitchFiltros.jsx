import { Form } from "react-bootstrap";

export default function SwitchFiltros({
    visibleRows,
    setVisibleRows,
    lote,
}) {
    return (
        <div
            className={`d-flex flex-column mb-2 gap-2 py-1`}
            style={{ paddingLeft: "0.35rem" }}
        >
            <div className="d-flex gap-2 w-100">
                <Form.Switch
                    type="switch"
                    checked={visibleRows.selected}
                    onChange={() => {
                        const prev = visibleRows.selected;
                        setVisibleRows({
                            ...visibleRows,
                            selected: !prev,
                        });
                    }}
                    disabled={
                        visibleRows.unselected == false
                    }
                />
                <b
                    style={{
                        fontSize: "1.1rem",
                    }}
                >
                    {lote.seleccionados.length}
                </b>
                <b>{"Seleccionados"}</b>
            </div>

            <div className="d-flex gap-2 w-100">
                <Form.Switch
                    type="switch"
                    checked={visibleRows.unselected}
                    onChange={() => {
                        const prev = visibleRows.unselected;
                        setVisibleRows({
                            ...visibleRows,
                            unselected: !prev,
                        });
                    }}
                    disabled={visibleRows.selected == false}
                />
                <span
                    className="text-muted"
                    style={{
                        fontSize: "1.1rem",
                    }}
                >
                    {lote.omitidos.length}
                </span>
                <span className="text-muted">
                    {"Omitidos"}
                </span>
            </div>
        </div>
    );
}
