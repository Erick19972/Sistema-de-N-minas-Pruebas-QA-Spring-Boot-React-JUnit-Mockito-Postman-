function tiposMovimiento(data) {
    // Ordenar alfanuméricamente por idTipoMovimiento
    const sortedData = [...data].sort((a, b) =>
        a.idTipoMovimiento.localeCompare(
            b.idTipoMovimiento,
            "es",
            {
                numeric: true,
                sensitivity: "base",
            }
        )
    );

    const formattedOptions = sortedData.map((item) => ({
        value: item.idTipoMovimiento,
        label: `${item.idTipoMovimiento} ${item.descripcionLarga}`,
    }));

    return formattedOptions;
}

function convertirFechaAPeriodo(fechaString) {
  if (!fechaString || typeof fechaString !== 'string' || fechaString.length < 10) {
    return null; 
  }

  const partes = fechaString.split('-'); 
  
  const yyyy = partes[0];
  const mm = parseInt(partes[1], 10);
  const dd = parseInt(partes[2], 10);

  let qq = mm * 2; 

  if (dd >= 1 && dd <= 15) {
    qq -= 1;
  }

  const qqString = String(qq).padStart(2, '0');
  
  const res = yyyy + qqString; 
  
  return parseInt(res, 10); 
}

const formatters = {
    tiposMovimiento,
    convertirFechaAPeriodo,
};

export default formatters;
