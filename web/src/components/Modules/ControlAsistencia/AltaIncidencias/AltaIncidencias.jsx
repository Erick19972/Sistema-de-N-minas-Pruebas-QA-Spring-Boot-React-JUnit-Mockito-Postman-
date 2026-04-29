import { useEffect, useState } from "react";
import BuscadorEmpleado from "./BuscadorEmpleado";
import Card from "@utilitiesComponents/card/Card";
import EmpleadoPlazaCard from "./EmpleadoPlazaCard";
import AltaIncidenciasCalendar from "./AltaIncidenciasCalendar";

const AltaIncidencias = () => {
  const [empleadoSeleccionado, setEmpleadoSeleccionado] = useState();

  useEffect(() => {
    console.log(empleadoSeleccionado);
  }, [empleadoSeleccionado]);
  return (
    <>
      <Card title="Alta Incidencias" className="card-alta-incidencias">
        <BuscadorEmpleado onEmpleadoSeleccionado={setEmpleadoSeleccionado} />
        {empleadoSeleccionado && (
          <>
            <div className="mt-4">
              <EmpleadoPlazaCard empleadoConPlazas={empleadoSeleccionado} />
            </div>
            <div>
              <AltaIncidenciasCalendar empleado={empleadoSeleccionado.empleado} />
            </div>
          </>
        )}
      </Card>
    </>
  );
};

export default AltaIncidencias;
