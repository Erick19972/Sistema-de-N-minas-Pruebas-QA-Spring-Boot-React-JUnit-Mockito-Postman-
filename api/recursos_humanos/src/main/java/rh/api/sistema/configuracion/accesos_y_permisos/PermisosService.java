package rh.api.sistema.configuracion.accesos_y_permisos;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rh.api.sistema.configuracion.accesos_y_permisos.Dtos.AddPermisosRequest;
import rh.core.persistence.model.PermisosSistema;
import rh.core.persistence.model.RolPermiso;
import rh.core.persistence.model.RolSistema;
import rh.core.persistence.repository.PermisosRepository;
import rh.core.persistence.repository.RolPermisoRepository;

import java.util.List;

@Service
public class PermisosService {

    @Autowired
    PermisosRepository permisosRepository;

    @PersistenceContext
    private EntityManager em;

    @Autowired
    private RolPermisoRepository rolPermisoRepo;


    public List<RolPermiso> getPermisosByRolId(Long rolId ){
        return permisosRepository.findAllPermisosByRole(rolId);
    }

    public List<RolPermiso> getPermisosByRolIdAndPantallaId(Long rolId, Long pantallaId ){
        return permisosRepository.findAllPermisosByRoleAndPantalla(rolId, pantallaId);
    }

    /**
     * Lista todos los permisos del sistema.
     * Si 'habilitado' es no nulo, filtra por ese valor.
     */
    public List<PermisosSistema> getPermisos(Boolean habilitado) {
        if (habilitado == null) {
            return permisosRepository.findAll();
        } else {
            return permisosRepository.findByHabilitado(habilitado);
        }
    }


    /**
     * Reemplaza los permisos asignados a un rol:
     *  1) Borra todas las asignaciones anteriores.
     *  2) Crea y guarda un RolPermiso por cada permisoId recibido.
     *  3) No devuelve lista, solo realiza la operación.
     */
    @Transactional
    public void savePermisosByRole(Long rolId, AddPermisosRequest request) {
        rolPermisoRepo.deleteByRolId(rolId);

        RolSistema rolRef = em.getReference(RolSistema.class, rolId);
        for (Long permisoId : request.getPermisosIds()) {
            PermisosSistema permisoRef = em.getReference(PermisosSistema.class, permisoId);
            rolPermisoRepo.save(new RolPermiso(rolRef, permisoRef));
        }
    }
}
