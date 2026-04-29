import React from "react";
import TableContainer from "@common/TableContainer";


export default function TablaAdeudo ({ data = [] }) {
  
  const formatCurrency = (amount) => {
    const number = parseFloat(amount);
    return isNaN(number)
      ? "$0.00"
      : number.toLocaleString("es-MX", { style: "currency", currency: "MXN" });
  };

  return (
    <> 
        <div 
        className="p-3 mb-4 rounded" 
        style={{ 
            backgroundColor: '#f0f9ff', 
            borderLeft: '5px solid #0ea5e9',
            color: '#0c4a6e', 
            fontSize: '1.1rem'
        }}
      >
        El empleado cuenta con un total de <strong>{data.length} adeudo(s)</strong> en demasía.
      </div> 
    <TableContainer
      title="Adeudo(s)"
      tableHeads={[
        "ID",
        "CLAVE ESTATAL",
        "DESCRIPCIÓN",
        "CHEQUE",
        "ESTATUS",
        "MONTO",
      ]}
    >
      {data.length > 0 ? (
        data.map((adeudo) => (
          <tr key={adeudo.id}>
            <td className="text-center">{adeudo.id}</td>
            <td className="text-center">{adeudo.claveEstatal}</td>
            <td className="text-center">{adeudo.descripcion}</td>
            <td className="text-center">{adeudo.cheque}</td>
            <td className="text-center">{adeudo.status}</td>
            <td className="text-center">{formatCurrency(adeudo.monto)}</td>
          </tr>
        ))
      ) : (
        <tr>
          <td colSpan="6" className="text-center">
            El empleado no tiene adeudos registrados.
          </td>
        </tr>
      )}
    </TableContainer>
    </>
  );
};