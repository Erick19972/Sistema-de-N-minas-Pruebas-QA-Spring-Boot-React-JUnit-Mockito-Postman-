import { loadHook } from "@utils/lattice-design";
import { useRef, useState, useEffect } from "react";
import { Form } from "react-bootstrap";
import Card from "@utilitiesComponents/card/Card";
import IncidenciasService from "@services/control-asistencia/incidencias";
import { Spinner } from "react-bootstrap";

export default function Opciones({
  query,
  setQuery,
  setCurrentCCT,
  currentCCT,
  empleadoQuery,
  setEmpleadoQuery,
  onHide, // 👈 nuevo prop para avisar al padre que debe ocultar la columna
}) {
  const [theme] = loadHook("useTheme");
  const [options, setOptions] = useState([]);
  const [loading, setLoading] = useState(false);
  const [ocultar, setOcultar] = useState(false);
  const inputRef = useRef(null);

  // Si desde fuera limpias el CCT, volvemos a mostrar el panel
  useEffect(() => {
    if (!currentCCT) setOcultar(false);
  }, [currentCCT]);

  const handleInputChange = (event) => {
    const value = event.target.value;
    setQuery(value);

    if (value.length < 4) {
      setOptions([]);
      return;
    }

    setLoading(true);
    IncidenciasService.getCentrosDeTrabajo(value.toUpperCase()).then(
      (centrosResp) => {
        setOptions(centrosResp);
        setLoading(false);

        // Refocus después del render
        if (inputRef.current) {
          setTimeout(() => {
            inputRef.current && inputRef.current.focus();
          }, 0);
        }
      }
    );
  };

  // Si debe ocultarse, no renderizamos nada
  if (ocultar) return null;

  return (
    <Card title="Buscar Centro de Trabajo">
      <div className="py-1">
        <style>{`
          .cct-option {
            transition: all 0.2s ease;
          }
          .cct-option:hover {
            cursor: pointer;
            background-color: var(--${theme}) !important;
            color: white;
          }
        `}</style>

        <Form.Control
          ref={inputRef}
          className="mb-2"
          placeholder="Clave CCT"
          value={query}
          onChange={handleInputChange}
          disabled={loading}
        />

        {!currentCCT && (
          <CajaCCTs
            options={options}
            loading={loading}
            setCurrentCCT={setCurrentCCT}
            setOcultar={setOcultar}
            onHide={onHide} // 👈 se pasa al hijo
          />
        )}

        {currentCCT && (
          <Form.Control
            placeholder="Buscar empleado"
            value={empleadoQuery}
            onChange={(e) => setEmpleadoQuery(e.target.value)}
          />
        )}
      </div>
    </Card>
  );
}

function CajaCCTs({ options, loading, setCurrentCCT, setOcultar, onHide }) {
  return (
    <div>
      {loading && (
        <div className="p-2">
          <Spinner size="md" />
        </div>
      )}

      {options.length === 0 && !loading && (
        <p className="mt-3 ms-1 text-muted fs-9">
          {"Escribe al menos 4 caracteres para buscar un centro de trabajo"}
        </p>
      )}

      {options.length > 0 && !loading && (
        <div
          style={{ maxHeight: "130px", overflowY: "auto" }}
          className="d-flex flex-column gap-2 mt-3"
        >
          {options.map((option, idx) => (
            <CCTOption
              key={idx}
              option={option}
              setCurrentCCT={setCurrentCCT}
              setOcultar={setOcultar}
              onHide={onHide}
            />
          ))}
        </div>
      )}
    </div>
  );
}

function CCTOption({ option, setCurrentCCT, setOcultar, onHide }) {
  const handleSelect = () => {
    setCurrentCCT(option);  // selecciona el CCT
    setOcultar(true);       // oculta el componente Opciones
    if (onHide) onHide();   // avisa al padre que debe expandir la columna de Detalles
  };

  return (
    <div
      className="cct-option p-2 rounded bg-light border border-2"
      onClick={handleSelect}
    >
      <span>{`${option.claveCct} - ${option.nombre}`}</span>
    </div>
  );
}
