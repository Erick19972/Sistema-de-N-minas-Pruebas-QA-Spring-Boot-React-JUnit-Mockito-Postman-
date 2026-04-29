import { FaCalculator } from "react-icons/fa";
import { VscTriangleUp, VscTriangleDown } from "react-icons/vsc";

export default function BotonCalculadora({
    showConfigParams,
    setShowConfigParams,
}) {
    return (
        <div
            onClick={() => {
                setShowConfigParams(!showConfigParams);
            }}
            className="calculadora-siapsez d-flex align-items-end gap-2"
        >
            <h1
                style={{ fontSize: "3.3rem" }}
                className="m-0"
            >
                <FaCalculator />
            </h1>
            <div className="d-flex flex-column align-items-center">
                <span style={{ fontSize: "0.8rem" }}>
                    {"Calculadora"}
                </span>
                <h3
                    className="m-0"
                    style={{
                        letterSpacing: "0.15rem",
                    }}
                >
                    {"SIAPSEZ"}
                </h3>
            </div>
            {showConfigParams && (
                <h4>
                    <VscTriangleUp />
                </h4>
            )}
            {!showConfigParams && (
                <h4>
                    <VscTriangleDown />
                </h4>
            )}
        </div>
    );
}
