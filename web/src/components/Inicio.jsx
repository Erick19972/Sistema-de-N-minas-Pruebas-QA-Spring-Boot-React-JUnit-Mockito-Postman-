import { useLocation } from "react-router-dom";
import MenuItems from "./common/MenuItems";
import { loadHook as loadState } from "@utils/lattice-design";
import { useEffect, useState } from "react";

export default function App() {
    const { pathname } = useLocation();
    const [DOM, setDOM] = loadState("useDOM");

    useEffect(() => {
        setDOM({ ...DOM, title: "Inicio | SIAPSEZ" });
    }, []);

    return (
        <div id="MotorContainer">
            <MenuItems
                path={pathname}
                className="menuPrincipal"
            />
        </div>
    );
}
