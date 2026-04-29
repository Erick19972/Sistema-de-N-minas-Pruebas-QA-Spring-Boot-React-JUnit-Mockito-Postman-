import { useState, useEffect } from "react";
import {
    capFirstLetter,
    obtenerQuincenaActual,
} from "@utils/main";
import CalculoNominaService from "@services/nominas/calculo.service";
import Parametros from "./Parametros";
import Acciones from "./Acciones";

export default function ConfigCalculadora({
    calcularNomina,
    calculoForm,
    setCalculoForm,
    exportarExcel,
    error,
    setError,
    lote,
    can,
    empleados,
}) {
    const [tiposDeNomina, setTiposDeNomina] =
        useState(null);
    const [tabuladores, setTabuladores] = useState(null);
    const [isCriterio, setIsCriterio] = useState(false);

    useEffect(() => {
        // console.log(obtenerQuincena());
        const quincena = obtenerQuincenaActual();
        Promise.all([
            CalculoNominaService.getTiposDeNomina(),
            CalculoNominaService.getTabuladores(),
        ]).then(([tiposDeNominaResp, tabuladoresResp]) => {
            console.log(tiposDeNominaResp, tabuladoresResp);
            const formattedTabuladores = tabuladoresResp
                .map((t) => ({
                    ...t,
                    label: t.nombre,
                    value: t.id,
                }))
                .filter((t) => t.isActivo == true);
            setTabuladores(formattedTabuladores);

            const formattedTiposDeNomina =
                tiposDeNominaResp.map((tn) => ({
                    ...tn,
                    label: capFirstLetter(tn.tipoNomina),
                    value: tn.tipoNomina,
                    // value: tn.id,
                }));
            setTiposDeNomina(formattedTiposDeNomina);
            setCalculoForm({
                ...calculoForm,
                tabulador: formattedTabuladores[0].value,
                tipo_nomina:
                    formattedTiposDeNomina[0].value,
                // periodo: quincena.str,
                // year: quincena.anno,
            });
        });
    }, []);

    return (
        <div
            style={{ borderTop: "2px solid #ccc" }}
            className="d-flex pt-4 pb-3 w-100 justify-content-between align-items-end"
        >
            <Parametros
                tiposDeNomina={tiposDeNomina}
                calculoForm={calculoForm}
                setCalculoForm={setCalculoForm}
                isCriterio={isCriterio}
                setIsCriterio={setIsCriterio}
                tabuladores={tabuladores}
            />

            <div>
                {error && (
                    <p className="wp-100 text-right text-danger">
                        {error}
                    </p>
                )}

                <Acciones
                    can={can}
                    exportarExcel={() =>
                        exportarExcel(
                            empleados,
                            lote,
                            calculoForm
                        )
                    }
                    calculoForm={calculoForm}
                    setError={setError}
                    lote={lote}
                    calcularNomina={calcularNomina}
                />
            </div>
        </div>
    );
}
