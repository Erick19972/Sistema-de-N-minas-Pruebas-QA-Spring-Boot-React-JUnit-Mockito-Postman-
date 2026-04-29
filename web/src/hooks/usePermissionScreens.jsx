import { useEffect } from "react";
import { loadHook as loadState } from "@utils/lattice-design";
import PermisosServices from "@services/permisos.service";

export const usePermissionScreens = (pantallaIds) => {
  const [usuarioSIAPSEZ] = loadState("useUsuario");
  const [, setPermisos] = loadState("usePermisos");

  useEffect(() => {
      const fetchPermisos = async () => {
      if (!usuarioSIAPSEZ?.rolSistema.id || !pantallaIds) {
        return;
      }
      const ids = Array.isArray(pantallaIds) ? pantallaIds : [pantallaIds];
      if (ids.length === 0) return;
      try {
        const promises = ids.map(id => 
          PermisosServices.getPermisosByRolIdAndPantallaId(
            usuarioSIAPSEZ.rolSistema.id,
            id
          )
        );
        const results = await Promise.all(promises);
        const permisosCombinados = results.flat();
        setPermisos(permisosCombinados);

      } catch (error) {
        console.error(`Error al obtener permisos para las pantallas [${ids.join(', ')}]:`, error);
        setPermisos([]);
      }
    };
    fetchPermisos();
  }, [usuarioSIAPSEZ?.rolSistema.id, JSON.stringify(pantallaIds), setPermisos]);
}