import { useState, useEffect } from "react";
import { loadHook } from "@utils/lattice-design";
import { ProgressBar } from "react-bootstrap";
import { BsDatabaseFillGear } from "react-icons/bs";
import { axiosInstance } from "@utils/axios.config";

const procesarNominaURL = `/recursos_humanos/api/nomina/procesar-lote`;

export default function Procesando({
  empleados,
  calculoForm,
  setCurrentVista,
  lote,
}) {
  const [progress, setProgress] = useState(0);
  const [success, setSuccess] = useState(false);
  const [batchID, setBatchID] = useState(null);
  const [theme] = loadHook("useTheme");

  useEffect(() => {
    // console.log(progress);
    if (progress < 100) {
      setTimeout(() => {
        setProgress(progress + 1);
      }, 50);
    }
    if (progress == 100) {
      setTimeout(() => {
        setSuccess(true);
      }, 750);
    }
  }, [progress]);

  useEffect(() => {
    // console.log(calculoForm, empleados);
    console.log(lote);
    // if(lote.length == 0){
    // }
    const send = {
      numeroQuincena: Number(calculoForm.periodo),
      tipoNomina: calculoForm.tipo_nomina.toUpperCase(),
      descripcion: calculoForm.descripcion,
      tabuladorNombreId: calculoForm.tabulador,
      empleados: empleados
        .filter((emp, i) => lote.includes(i))
        .map((emp) => ({
          idEmpleado: emp.idRegistroEmpleado,
          idPlaza: emp.plazaId,
        })),
    };
    console.log("Objeto para el calculo", send);
    //  return;

    axiosInstance.post(procesarNominaURL, send).then((procesarResp) => {
      setBatchID(procesarResp.data.jobId);
      console.log(procesarResp);
    });
  }, []);

  return (
    <div className="w-100 d-flex justify-content-center">
      <div
        className="py-5 gap-3 d-flex flex-column align-items-center bg-white border border-2 rounded shadow shadow-sm"
        style={{ width: "60vw" }}
      >
        <div className="w-100 d-flex flex-column align-items-center">
          <p className="m-0 text-center">Procesando Nómina</p>
          <h1
            style={{
              borderBottom: "2px solid rgb(223, 223, 223)",
              width: "75%",
            }}
            className="m-2 pb-3 text-center"
          >
            {/* {"Calculando Nómina"} */}
            {calculoForm.descripcion}
          </h1>
        </div>

        <div
          className="mt-4 mb-3 d-flex flex-column align-items-center gap-3"
          style={{ width: "75%" }}
        >
          <div className="d-flex w-75 justify-content-between">
            <span className="m-0">{"Tipo de Nómina: "}</span>
            <b>{calculoForm.tipo_nomina.toUpperCase()}</b>
          </div>

          <div className="d-flex w-75 justify-content-between">
            <span className="m-0">{"Período: "}</span>
            <b>{calculoForm.periodo}</b>
          </div>

          <div className="d-flex w-75 justify-content-between">
            <span className="m-0">{"Año: "}</span>
            <b>{calculoForm.year}</b>
          </div>

          <div className="d-flex w-75 justify-content-between">
            <span className="m-0">{"ID: "}</span>
            <b
              className={`text-${theme}`}
              style={{
                textDecoration: "underline",
              }}
            >
              {success ? `${batchID}` : "--"}
            </b>
          </div>

          {!success && (
            <ProgressBar
              variant="primary"
              animated
              now={progress}
              className="mt-5"
              style={{
                height: "2rem",
                width: "75%",
              }}
            />
          )}
          <div className="mt-1">
            {success && (
              <div
                style={
                  {
                    // marginTop: "-rem",
                  }
                }
              >
                <h1
                  className="m-0 mb-3 text-primary text-center"
                  style={{
                    // color: "green",
                    fontSize: "5rem",
                  }}
                >
                  <BsDatabaseFillGear />
                </h1>
                <p
                  style={{
                    // color: "green",
                    // textDecoration:
                    //     "underline",
                    fontWeight: 600,
                  }}
                  className="mb-2 mt-0 m-auto w-75 text-center"
                >
                  {"Nómina agregada a la cola de procesos"}
                </p>
              </div>
            )}
          </div>
        </div>

        <div
          className="d-flex w-75 pt-4 justify-content-between"
          style={{
            borderTop: "2px solid rgb(226, 226, 226)",
          }}
        >
          <p
            className="text-center mb-0"
            onClick={() => {
              setCurrentVista("configuracion");
            }}
          >
            <a href="#">Regresar</a>
          </p>
          <p className="text-center mb-0">
            <a href="registros-calculo">{"Ir a registros"}</a>
          </p>
        </div>
      </div>
    </div>
  );
}
