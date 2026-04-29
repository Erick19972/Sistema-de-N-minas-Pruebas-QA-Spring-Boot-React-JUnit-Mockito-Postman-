import { FormControl, InputLabel, MenuItem, Select } from "@mui/material";
import { loadHook } from "@utils/lattice-design";
import { Button } from "react-bootstrap";

export default function AltaDocumentos() {
    return (
        <div className="d-flex flex-column gap-3" style={{ width: "50vw" }}>
            <SelectDoc />
            <Button>Agregar Nuevo Tipo de Documento</Button>
            <TableDocs />
        </div>
    );
}

function TableDocs() {
    const [brandTheme] = loadHook("useTheme");

    return (
        <div className="table-responsive mb-4">
            <table className="table table-hover table-striped">
                <thead className={`bg-${brandTheme} text-white`}>
                    <th className="p-2">Documento</th>
                    <th className="p-2">Acción</th>
                </thead>
                <tbody>
                    <tr>
                        <td>Documento 1</td>
                        <td>
                            <Button>Habilitar</Button>
                        </td>
                    </tr>
                    <tr>
                        <td>Documento 1</td>
                        <td>
                            <Button>Deshabilitar</Button>
                        </td>
                    </tr>
                    <tr>
                        <td>Documento 1</td>
                        <td>
                            <Button>Habilitar</Button>
                        </td>
                    </tr>
                    <tr>
                        <td>Documento 1</td>
                        <td>
                            <Button>Habilitar</Button>
                        </td>
                    </tr>
                </tbody>
            </table>
        </div>
    );
}

function SelectDoc() {
    return (
        <FormControl fullWidth style={{ width: "100%" }}>
            <InputLabel id="demo-simple-select-label">
                Tipo de Documento
            </InputLabel>
            <Select
                labelId="demo-simple-select-label"
                id="demo-simple-select"
                // value={age}
                label="Age"
                // onChange={handleChange}
            >
                <MenuItem value={"tramite"}>Trámite</MenuItem>
            </Select>
        </FormControl>
    );
}
