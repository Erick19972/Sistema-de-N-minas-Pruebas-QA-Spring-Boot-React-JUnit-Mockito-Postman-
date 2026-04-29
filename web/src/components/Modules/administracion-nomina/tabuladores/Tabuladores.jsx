import { useLocation, useNavigate } from "react-router-dom";
import TabuladoresAgrupados from "./TabuladoresAgrupados";
import TabuladoresDesglosados from "./TabuladoresDesglosados";
import { useEffect, useState } from "react";

const Tabuladores = () => {
  const [tableView, setTableView] = useState(true);
  const location = useLocation();
  const navigate = useNavigate();
  const tabData = location.state;

  const changeView = () => {
    setTableView(!tableView);
  };

  useEffect(() => {
    if (!tabData) {
      navigate("/nomina/configuracion-de-nomina/tabuladores");
    }
  }, [tabData, navigate]);

  if (!tabData) {
    return null;
  }

  return tableView ? (
    <TabuladoresAgrupados tab={tabData} onChangeView={changeView} />
  ) : (
    <TabuladoresDesglosados tab={tabData} onChangeView={changeView} />
  );
};

export default Tabuladores;
