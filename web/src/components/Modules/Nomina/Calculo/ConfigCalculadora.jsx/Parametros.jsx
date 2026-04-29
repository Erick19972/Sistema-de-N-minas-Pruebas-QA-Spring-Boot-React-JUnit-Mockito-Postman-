import SelectCustom from "@common/SelectCustom";
import { Form } from "react-bootstrap";

export default function Parametros({
  tiposDeNomina,
  calculoForm,
  setCalculoForm,
  isCriterio,
  setIsCriterio,
  tabuladores,
}) {
  return (
    <div className="d-flex pt-2 gap-3 flex-column align-items-start">
      <BaseParametros
        tiposDeNomina={tiposDeNomina}
        calculoForm={calculoForm}
        setCalculoForm={setCalculoForm}
        isCriterio={isCriterio}
        setIsCriterio={setIsCriterio}
      />
 
        <CriterioParametros
          tabuladores={tabuladores}
          calculoForm={calculoForm}
          setCalculoForm={setCalculoForm}
        />

      {/* Descripción */}
      <Form.Control
        onChange={(e) => {
          setCalculoForm({
            ...calculoForm,
            descripcion: e.target.value,
          });
        }}
        type="text"
        placeholder="Escribe una descripción"
        value={calculoForm.descripcion}
      />
    </div>
  );
}

function BaseParametros({
  tiposDeNomina,
  calculoForm,
  setCalculoForm,
  setIsCriterio,
  isCriterio,
}) {
  const handlePeriodoChange = (e) => {
    const rawValue = e.target.value.replace(/[^0-9]/g, ""); 
    let formattedValue = rawValue;

    if (rawValue.length > 4) {
      formattedValue = `${rawValue.slice(0, 4)} / ${rawValue.slice(4, 6)}`;
    }
    if (formattedValue !== calculoForm.periodo_formatted) {
      setCalculoForm({
        ...calculoForm,
        periodo: rawValue, 
        periodo_formatted: formattedValue,
        year: rawValue.substring(0, 4),
      });
    }
  };
  return (
    <div className="d-flex gap-3 align-items-end col-md-2">
      {tiposDeNomina && (
        <SelectCustom
          title={"Tipo de Nómina"}
          options={tiposDeNomina}
          value={calculoForm.tipo_nomina}
          setValue={(e) => {
            const tipo = tiposDeNomina.find(
              (tn) => tn.value == e.target.value
            ).tipo;
            if (tipo == "CRITERIO") {
              setIsCriterio(true);
            } else {
              setIsCriterio(false);
            }

            setCalculoForm({
              ...calculoForm,
              tipo_nomina: e.target.value,
            });
          }}
        />
      )}
      <div className="d-flex flex-column col-md-6">
        <Form.Label>{`Periodo ${isCriterio ? "(Desde)" : ""}`}</Form.Label>
        <Form.Control
          style={{ width: "10rem" }}
          type="text"
          placeholder="YYYY / QQ"
          maxLength="9" 
          value={calculoForm.periodo_formatted || ""}
          onChange={handlePeriodoChange}
        />
      </div>
      {/* <SelectCustom
                title={`Año ${isCriterio ? "(Desde)" : ""}`}
                options={years}
                value={calculoForm.year}
                setValue={(e) => {
                    setCalculoForm({
                        ...calculoForm,
                        year: e.target.value,
                    });
                }}
            />

            <SelectCustom
                title={`Periodo ${
                    isCriterio ? "(Desde)" : ""
                }`}
                options={quincenas}
                value={calculoForm.periodo}
                setValue={(e) => {
                    setCalculoForm({
                        ...calculoForm,
                        periodo: e.target.value,
                    });
                }}
            /> */}
    </div>
  );
}

function CriterioParametros({ tabuladores, calculoForm, setCalculoForm }) {
  return (
    <>
      {tabuladores && ( 
       <div className="d-flex flex-column">
          <Form.Label>Tabulador</Form.Label>
          <Form.Select
            value={calculoForm.tabulador}
            onChange={(e) => {
              setCalculoForm({
                ...calculoForm,
                tabulador: e.target.value,
              });
            }}
          >
            {tabuladores.map((opt) => (
              <option key={opt.value} value={opt.value}>
                {opt.label}
              </option>
            ))}
          </Form.Select>
        </div>
      )}

      {/* <SelectCustom
        title={"Año (Hasta)"}
        options={years}
        value={calculoForm.year}
        setValue={(e) => {
          setCalculoForm({
            ...calculoForm,
            year: e.target.value,
          });
        }}
      />

      <SelectCustom
        title={"Periodo (Hasta)"}
        options={quincenas}
        value={calculoForm.periodo}
        setValue={(e) => {
          setCalculoForm({
            ...calculoForm,
            periodo: e.target.value,
          });
        }}
      /> */}
    </>
  );
}

const quincenas = [...Array(24)].map((_, idx) => {
  const newIdx = `${idx + 1 < 10 ? "0" : ""}${idx + 1}`;
  const quincenaID = `2025${newIdx}`;
  return {
    label: `Quincena ${idx + 1 < 10 ? "0" : ""}${idx + 1}`,
    value: quincenaID,
  };
});

const years = [
  { label: "2022", value: 2022 },
  { label: "2023", value: 2023 },
  { label: "2024", value: 2024 },
  { label: "2025", value: 2025 },
  { label: "2026", value: 2026 },
];
