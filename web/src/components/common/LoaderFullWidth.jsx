import { loadHook } from "@utils/lattice-design";
import { Spinner } from "react-bootstrap";

export default function LoaderFullWidth({msg}) {
    const [theme] = loadHook("useTheme");
    return (
        <div className="w-100 mt-5 pt-4 mb-3 d-flex flex-column align-items-center gap-5">
            <div style={{transform: "scale(2)"}}>
                <Spinner
                    style={{ fontSize: "0.3rem" }}
                    className={`text-${theme}`}
                />
            </div>
            <p>{msg}</p>
        </div>
    );
}
