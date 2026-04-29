import React, { Suspense } from "react";
import { javascript } from "@codemirror/lang-javascript";
import { materialLight } from "@uiw/codemirror-theme-material";

const CodeMirror = React.lazy(() =>
    import("@uiw/react-codemirror")
);

const CodeEditor = ({
    value,
    onChange = () => {},
    height = "160px",
    readOnly = false,
    editable = true,
}) => {
    return (
        <Suspense
            fallback={
                <div className="border rounded p-2 bg-light">
                    Cargando editor...
                </div>
            }
        >
            <div
                className="shadow-sm border rounded"
                // style={{ width: "42vw" }}
                style={{ width: "100%", overflowX: "scroll" }}
            >
                <CodeMirror
                    value={value || ""}
                    onChange={onChange}
                    height={height}
                    theme={materialLight}
                    extensions={[javascript({ jsx: true })]}
                    readOnly={readOnly}
                    editable={!readOnly && editable}
                />
            </div>
        </Suspense>
    );
};

export default CodeEditor;
