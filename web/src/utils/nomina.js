import { toMXN } from "@utils/main";
import * as XLSX from "xlsx";
import { twoDecimalsFloat } from "@utils/main";

function validateFilters(
    visibleRows,
    filtroNotas,
    filtroIncidencias,
    isRowSelected,
    hasNotas,
    hasIncidencias
) {
    const { selected: s, unselected: u } = visibleRows;
    const r = {
        s: isRowSelected,
        u: !isRowSelected,
    };

    let rF = null;
    if (s && u) rF = "all";
    else if (s && !u) rF = "onlyS";
    else if (u && !s) rF = "onlyU";

    const notasPredicates = {
        todos: () => true,
        "con-notas": (h) => h.n,
        "sin-notas": (h) => !h.n,
    };

    const incidenciasPredicates = {
        todos: () => true,
        "con-incidencias": (h) => h.i,
        "sin-incidencias": (h) => !h.i,
    };

    const notasPred =
        notasPredicates[filtroNotas] ||
        notasPredicates.todos;
    const incidenciasPred =
        incidenciasPredicates[filtroIncidencias] ||
        incidenciasPredicates.todos;

    const combinedPred = (h) =>
        notasPred(h) && incidenciasPred(h);

    const objectPred = {
        n: hasNotas,
        i: hasIncidencias,
    };

    if (rF === "all") {
        return combinedPred(objectPred);
    } else if (rF === "onlyS") {
        return r.s && combinedPred(objectPred);
    } else if (rF === "onlyU") {
        return r.u && combinedPred(objectPred);
    }

    return false;
}

// Respaldo de la funcion original
// para validar multiples filtros
function validateFiltersLOGIC_BACKUP(
    visibleRows,
    filtroNotas,
    filtroIncidencias,
    isRowSelected,
    hasNotas,
    hasIncidencias
) {
    const rV = {
        all: visibleRows.selected && visibleRows.unselected,
        onlyS:
            visibleRows.selected && !visibleRows.unselected,
        onlyU:
            visibleRows.unselected && !visibleRows.selected,
    };
    const r = {
        s: isRowSelected,
        u: !isRowSelected,
    };
    const f = {
        n: filtroNotas,
        i: filtroIncidencias,
    };
    const h = {
        n: hasNotas,
        i: hasIncidencias,
    };

    if (rV.all) {
        if (f.i === "con-incidencias") {
            if (f.n === "todos") {
                return h.i;
            } else if (f.n === "con-notas") {
                return h.i && h.n;
            } else if (f.n === "sin-notas") {
                return h.i && !h.n;
            }
        } else if (f.i === "sin-incidencias") {
            if (f.n === "todos") {
                return !h.i;
            } else if (f.n === "con-notas") {
                return !h.i && h.n;
            } else if (f.n === "sin-notas") {
                return !h.i && !h.n;
            }
        }
    } else if (rV.onlyS) {
        if (f.i === "todos" && f.n === "todos") {
            return r.s;
        } else if (f.i === "con-incidencias") {
            if (f.n === "todos") {
                return h.i && r.s;
            } else if (f.n === "con-notas") {
                return h.i && h.n && r.s;
            } else if (f.n === "sin-notas") {
                return h.i && !h.n && r.s;
            }
        } else if (f.i === "sin-incidencias") {
            if (f.n === "todos") {
                return !h.i && r.s;
            } else if (f.n === "con-notas") {
                return !h.i && h.n && r.s;
            } else if (f.n === "sin-notas") {
                return !h.i && !h.n && r.s;
            }
        }
    } else if (rV.onlyU) {
        if (f.i === "todos" && f.n === "todos") {
            return !r.s;
        } else if (f.i === "con-incidencias") {
            if (f.n === "todos") {
                return h.i && !r.s;
            } else if (f.n === "con-notas") {
                return h.i && h.n && !r.s;
            } else if (f.n === "sin-notas") {
                return h.i && !h.n && !r.s;
            }
        } else if (f.i === "sin-incidencias") {
            if (f.n === "todos") {
                return !h.i && !r.s;
            } else if (f.n === "con-notas") {
                return !h.i && h.n && !r.s;
            } else if (f.n === "sin-notas") {
                return !h.i && !h.n && !r.s;
            }
        }
    }
}

function getMontoStr(data, th) {
    let concpt = [];
    if (th.idx) {
        concpt = data.conceptos.filter(
            (c) => c.claveEstatal == th.claveEstatal
        );

        concpt = concpt[th.idx] ?? null;
    } else {
        concpt = data.conceptos.find(
            (c) => c.claveEstatal == th.claveEstatal
        );
    }

    return concpt
        ? `${
              th.tipoConcepto == "DEDUCCION" &&
              concpt.monto > 0
                  ? "-"
                  : ""
          }${toMXN(concpt.monto)}`
        : "--";
}

function formatMontoStr(monto) {
    return monto ? toMXN(monto) : "--";
}

function computeEmpleados(empleados, theads) {
    const newArray = empleados.map((empleado, idx) => {
        const { conceptos } = empleado;

        const filledConceptos = {};
        theads.forEach((th, idx) => {
            if (th.count == 1) {
                const concepto = conceptos.find(
                    (c) => c.claveEstatal == th.claveEstatal
                );
                filledConceptos[`${th.claveEstatal}`] =
                    concepto ? concepto.monto : null;
            } else {
                for (let i = 0; i < th.count; i++) {
                    const conceptosMultiples =
                        conceptos.filter(
                            (c) =>
                                c.claveEstatal ==
                                th.claveEstatal
                        );
                    filledConceptos[
                        `${th.claveEstatal}#${i}`
                    ] = conceptosMultiples[i]
                        ? conceptosMultiples[i].monto
                        : null;
                }
            }
        });
        if (idx == 0) {
            console.log(filledConceptos);
        }
        return {
            // Base Columns
            id: empleado.id,
            numeroEmpleado: empleado.numeroEmpleado,
            nombre: empleado.nombre,
            primerApellido: empleado.primerApellido,
            segundoApellido: empleado.segundoApellido,
            rfc: empleado.rfc,
            curp: empleado.curp,
            claveCct: empleado.claveCct,
            descClaveFederal: empleado.descClaveFederal,
            descPuesto: empleado.descPuesto,
            descCategoria: empleado.descCategoria,
            cuentaClabe: empleado.cuentaClabe || "--",
            banco: empleado.banco || "--",
            codigoPostal: empleado.codigoPostal || "--",
            region: empleado.region,
            habilitado: empleado.habilitado,
            zonaEscolar: empleado.zonaEscolar,
            cctZona: empleado.cctZona,
            cctRegion: empleado.cctRegion,
            nombreModelo: empleado.nombreModelo,
            subNombreModelo: empleado.subNombreModelo,
            totalNeto: empleado.totalNeto,
            totalPercepciones: empleado.totalPercepciones,
            totalDeducciones: empleado.totalDeducciones,
            // Conceptos Columns
            ...filledConceptos,
            // Extra columns para modales
            ["notas-correccion-pagos"]:
                empleado["notas-correccion-pagos"],
            incidencias: empleado.incidencias,
            empleadoId: empleado.empleadoId,
            jobId: empleado.jobId,
            conceptos: empleado.conceptos,
            cheque: empleado.cheque,
        };
    });
    // console.log(filledConceptos);
    // console.log(theads);
    // console.log(getConceptosColsInfo(theads));
    // console.log(newArray);
    return newArray;
}

function getConceptosColObjects(titulos) {
    const sortedByType = {
        percepciones: [],
        deducciones: [],
    };
    titulos.forEach((tituloObject) => {
        if (tituloObject.tipoConcepto == "PERCEPCION") {
            sortedByType.percepciones.push(tituloObject);
        } else if (
            tituloObject.tipoConcepto == "DEDUCCION"
        ) {
            sortedByType.deducciones.push(tituloObject);
        }
    });
    // console.log("sortedByType", sortedByType);

    return formatConceptos(sortedByType);
}

function formatConceptos(sortedByType) {
    const formattedConceptos = {
        percepciones: [],
        deducciones: [],
    };
    const tipos = ["percepciones", "deducciones"];
    tipos.forEach((tipo) => {
        sortedByType[tipo].forEach((tituloObject) => {
            if (tituloObject.count == 1) {
                formattedConceptos[tipo].push(
                    buildConceptoColObject(
                        tituloObject,
                        tituloObject.claveEstatal
                    )
                );
            } else {
                for (
                    let i = 0;
                    i < tituloObject.count;
                    i++
                ) {
                    formattedConceptos[tipo].push(
                        buildConceptoColObject(
                            tituloObject,
                            `${tituloObject.claveEstatal}#${i}`
                        )
                    );
                }
            }
        });
    });
    return formattedConceptos;
}

function buildConceptoColObject(tituloObject, field) {
    return {
        field,
        title: tituloObject.claveEstatal,
        tipo: tituloObject.tipoConcepto,
        idConcepto: tituloObject.idConcepto,
    };
}

function exportarExcel(detalleNomina, lote) {
    console.log(lote, detalleNomina);
    const titulo = detalleNomina["job-status"].descripcion;
    const titulosConceptos = detalleNomina.titulos;
    let empleadosArr = [];

    if (lote.seleccionados.length > 0) {
        empleadosArr = detalleNomina.empleados.filter(
            (_, idx) => lote.seleccionados.includes(idx)
        );
    } else {
        empleadosArr = detalleNomina.empleados;
    }
    console.log(empleadosArr);
    // return;

    const decimalFields = [
        "Neto",
        "Total Percepciones",
        "Total Deducciones",
    ];

    // Base headers in desired order
    const baseHeaders = [
        "Num. Emp.",
        "Nombre Compledo",
        "RFC",
        "CURP",
        "Centro de Trabajo",
        "Clave Federal",
        "Puesto",
        "Categoría",
        "Neto",
        "Total Percepciones",
        "Total Deducciones",
    ];

    // Collect all unique conceptos
    let conceptosHeaders = [];
    titulosConceptos.forEach((th) => {
        for (let i = 0; i < th.count; i++) {
            conceptosHeaders.push(
                `${th.claveEstatal}${
                    th.count > 1 ? ` (${i + 1})` : ""
                }`
            );
        }
    });
    // console.log(conceptosHeaders);
    const headers = [...baseHeaders, ...conceptosHeaders];
    console.log(headers);

    // return;

    // Build rows
    const empleadosLoteExcel = empleadosArr.map((emp) => {
        const { conceptos } = emp;

        const baseFields = {
            "Num. Emp.": emp.numeroEmpleado
                ? Number(emp.numeroEmpleado)
                : "N/A",
            "Nombre Compledo": `${emp.nombre} ${emp.primerApellido} ${emp.segundoApellido}`,
            RFC: emp.rfc,
            CURP: emp.curp,
            "Centro de Trabajo": emp.claveCct,
            "Clave Federal": emp.descClaveFederal,
            Puesto: emp.descPuesto,
            Categoría: emp.descCategoria,
            Neto: twoDecimalsFloat(emp.totalNeto),
            "Total Percepciones": twoDecimalsFloat(
                emp.totalPercepciones
            ),
            "Total Deducciones": twoDecimalsFloat(
                emp.totalDeducciones
            ),
        };

        let conceptosFields = {};
        titulosConceptos.forEach((tc) => {
            for (let i = 0; i < tc.count; i++) {
                let monto = null;
                if (tc.count == 1) {
                    monto = conceptos.find(
                        (c) =>
                            c.claveEstatal ===
                            tc.claveEstatal
                    ).monto;
                } else if (tc.count > 1) {
                    const filteredConceptos =
                        conceptos.filter(
                            (c) =>
                                c.claveEstatal ===
                                tc.claveEstatal
                        );
                    monto =
                        filteredConceptos[i]?.monto || null;
                }
                conceptosFields[
                    `${tc.claveEstatal}${
                        tc.count > 1 ? ` (${i + 1})` : ""
                    }`
                ] =
                    tc.tipoConcepto === "DEDUCCION" &&
                    typeof monto === "number"
                        ? -monto
                        : monto;
            }
        });

        return {
            ...baseFields,
            ...conceptosFields,
        };
    });
    console.log(empleadosLoteExcel);
    // return;

    // Create sheet with correct column order
    const worksheet = XLSX.utils.json_to_sheet(
        empleadosLoteExcel,
        {
            header: headers,
        }
    );

    // Apply two-decimal format to specified columns
    const targetCols = [
        ...decimalFields,
        ...conceptosHeaders,
    ];
    const colIndexes = headers
        .map((h, idx) =>
            targetCols.includes(h) ? idx : null
        )
        .filter((i) => i !== null);

    for (const cell in worksheet) {
        if (cell[0] === "!") continue;
        const colLetter = cell.replace(/[0-9]/g, ""); // A, B, C...
        const colIndex =
            colLetter
                .split("")
                .reduce(
                    (acc, char) =>
                        acc * 26 +
                        (char.charCodeAt(0) - 64),
                    0
                ) - 1;

        if (
            colIndexes.includes(colIndex) &&
            typeof worksheet[cell].v === "number"
        ) {
            worksheet[cell].t = "n";
            worksheet[cell].z = "0.00"; // ✅ force 2 decimals
        }
    }

    // Build workbook and export
    const workbook = XLSX.utils.book_new();
    XLSX.utils.book_append_sheet(
        workbook,
        worksheet,
        "Pre-Nómina"
    );
    XLSX.writeFile(workbook, `${titulo}.xlsx`);

    console.log(
        "✅ Excel export complete:",
        empleadosLoteExcel
    );
}

function sortConceptosKeys(keys) {
    console.log("keys", keys);
    return keys.sort((a, b) => {
        const numA = parseInt(
            a.match(/^\d+/)?.[0] || "0",
            10
        );
        const numB = parseInt(
            b.match(/^\d+/)?.[0] || "0",
            10
        );
        return numA - numB;
    });
}

function buildPartialConceptoColObject(objectSrc) {
    return {
        headerName: `${objectSrc.title} (${
            objectSrc.tipo || ""
        })`,
        field: objectSrc.field,
        minWidth: 80,
        cellStyle: {
            justifyContent: "flex-end",
        },
    };
}

export {
    validateFilters,
    getMontoStr,
    computeEmpleados,
    formatMontoStr,
    exportarExcel,
    sortConceptosKeys,
    buildPartialConceptoColObject,
    getConceptosColObjects,
};
