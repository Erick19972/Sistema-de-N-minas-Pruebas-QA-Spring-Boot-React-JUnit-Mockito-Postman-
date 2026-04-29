import { useEffect, useState } from "react";
import { loadHook as loadState } from "@utils/lattice-design";

export const usePermission = () => {
  const [permisos] = loadState("usePermisos");
  const [isReady, setIsReady] = useState(false);

  useEffect(() => {
    if (Array.isArray(permisos) && permisos.length > 0) {
      setIsReady(true);
    } else {
      setIsReady(false);
    }
  }, [permisos]);

  const can = (permiso) => {
    return hasPermission(permiso, permisos);
  };

  return { can, isReady };
};

const hasPermission = (p, permisos) => {
  if (!Array.isArray(permisos)) return false;

  return permisos.some((permisoItem) => {
    return permisoItem?.permisosSistema?.id == p || permisoItem?.permisosSistema?.nombrePermiso == p
  });
};
