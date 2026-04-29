import { useLocation } from "react-router-dom";
import MenuItems from "../../../common/MenuItems";
import GestionDePlazas from "../Plazas/ListaEmpleados";
import { useEffect } from "react";
import { loadHook as loadState } from "@utils/lattice-design";

export default function AdministracionDePersonal() {
    const { pathname } = useLocation();
    const [DOM, setDOM] = loadState("useDOM");

    useEffect(()=>{
      setDOM({...DOM, title: "Gestión de Plazas | SIAPSEZ"})

      return ()=>{setDOM({...DOM, title: "Default | SIAPSEZ"})}
    }, [])

    return (
        <>
            <MenuItems path={pathname} />
            <div className="mt-5">
                <GestionDePlazas />
            </div>
        </>
    );
}
