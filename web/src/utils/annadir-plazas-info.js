const arrangement = [
    "claveCct",
    "codigoPago",
    "unidad",
    "subUnidad",
    "cvefed",
    "puesto",
    "categoriaName",
    "horas",
    "modelo",
    "subModelo",
    // "plazaConcat",
];

const labelMap = {
    claveCct: "Clave Centro de Trabajo",
    codigoPago: "Codigo de Pago",
    unidad: "Unidad",
    subUnidad: "Sub Unidad",
    cvefed: "Clave Federal",
    puesto: "Puesto",
    categoriaName: "Categoría",
    horas: "Horas",
    modelo: "Modelo",
    subModelo: "Sub Modelo",
    
    // conPlaza: "Consecutivo Plaza",
    // plazaConcat: "Clave Presupuestal",
};

const parseToInt = ["codigoPago", "unidad", "subUnidad", "motivo"];


const removeKeys = [
    "id",
    // "puesto",
    "plazaConcat",
    "puestoName",
    "catPuestoId",
    "puestoId",
    "claveFederalId",
    "categoriaId",
    "clavePresupuestal",
    "categoriaPuesto",
    "modeloId",
    "conPlaza", // 👈 AGREGAR ESTA LÍNEA
];

export default function AnnadirPlazasInfo(data) {
    if (data.length > 0) {
        const infoEmpleadoPlazas = data.map((plaza) => {
            const puestoData = plaza.puesto;
            const puestoArr = Object.entries(puestoData).map((pd) => {
                let key = pd[0];
                let value = pd[1];
                return { label: key, value };
            });
            // console.log("PO", puestoObj);

            let payload = Object.entries(plaza).map((data) => {
                let key = data[0];
                let value = data[1];

                if (key != "puesto") {
                    return { label: key, value };
                } else {
                    return { label: key, value: value.puestoName };
                }
            });

            // Extendemos Payload
            payload = [...payload, ...puestoArr];

            payload = sortPlazasInfo(payload, arrangement)
            // Filtramos keys
            payload = payload.filter((dp) => {
                return !removeKeys.includes(dp.label);
            });

            payload = payload.filter((dp) => {
                return dp.value != null;
            });

            // Corregimos Labels
            // Formateamos decimales a enteros
            // Corregimos Labels
            // Formateamos números: si es decimal exacto (como 20.0) lo convertimos a entero
            payload = payload.map((dp) => {
                return {
                    label: labelMap[dp.label] || dp.label,
                    value:
                        typeof dp.value === "number" && Number.isInteger(dp.value)
                            ? dp.value
                            : typeof dp.value === "number"
                                ? parseFloat(dp.value.toFixed(2))
                                : dp.value,
                };
            });



            console.log("payload", payload);

            return {
                // title: `${plaza.plazaConcat}`,
                title: `${plaza.puesto.puestoName}`,
                payload,
            };
        });

        // console.log(infoEmpleadoPlazas);
        return infoEmpleadoPlazas;
    }
}

const sortPlazasInfo = (data, arrangement) => {
    const sorted = [...data].sort((a, b) => {
        const indexA = arrangement.indexOf(a.label);
        const indexB = arrangement.indexOf(b.label);
        if (indexA === -1 && indexB === -1) return 0; // Keep original order for non-prioritized
        if (indexA === -1) return 1; // Move non-prioritized after prioritized
        if (indexB === -1) return -1; // Move non-prioritized after prioritized
        return indexA - indexB; // Sort by arrangement order
    });
    return sorted;
};
