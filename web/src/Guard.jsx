import { useLocation } from "react-router-dom";
import AccessDenied from "./components/AccessDenied";
import { loadHook as loadState } from "@utils/lattice-design";
import { useEffect, useState } from "react";
import PermisosServices from "@services/permisos.service";
import { usePermission } from "./hooks/usePermission";

const matchRuta = (rutaActual, rutasPermitidas) => {
    return rutasPermitidas.some((rutaPermitida) => {
        const regexStr =
            "^" +
            rutaPermitida
                .replace(/:[^/]+/g, "[^/]+")
                .replace(/\//g, "\\/") +
            "$";
        const regex = new RegExp(regexStr);
        return regex.test(rutaActual);
    });
};

const Guard = ({ children, rutasPermitidas, dev }) => {
    const { pathname } = useLocation();
    const [isLoading, setIsLoading] =
        loadState("useLoader");
    const [usuarioSIAPSEZ] = loadState("useUsuario");
    const [permisos, setPermisos] =
        loadState("usePermisos");
    const { isReady } = usePermission();
    const rutaActual = pathname.startsWith("/")
        ? pathname.slice(1)
        : pathname;
    const [allowAccess, setAllowAccess] = useState(false);
    const [loading, setLoading] = useState(true);

    useEffect(() => {
        if (rutasPermitidas.length > 1) {
            rutasPermitidas = [...rutasPermitidas, ...dev];
            if (!matchRuta(rutaActual, rutasPermitidas)) {
                setAllowAccess(false);
            } else {
                setAllowAccess(true);
            }
            setLoading(false);
        }
    }, [rutasPermitidas]);

    // const fetchPermisos = async () => {
    //   const permisos = await PermisosServices.getPermisosByRolId(
    //     usuarioSIAPSEZ.rolSistema.id
    //   );
    //   setPermisos(permisos);
    // };

    //   useEffect(() => {
    //   if (usuarioSIAPSEZ?.rolSistema.id && (!permisos || permisos.length === 0)) {
    //     fetchPermisos();
    //   }
    // }, [usuarioSIAPSEZ]);

    if (!allowAccess && !loading) {
        return <AccessDenied />;
    } else {
        return <>{children}</>;
    }
};

export default Guard;
