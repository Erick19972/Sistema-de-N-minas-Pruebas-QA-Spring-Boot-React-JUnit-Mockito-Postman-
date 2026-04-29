package rh.core.persistence.repository;

import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import rh.core.persistence.model.UsuarioRegistrado;

import java.util.Optional;

@Repository
public interface UsuariosRegistradosRepository extends JpaRepository<UsuarioRegistrado, Long> {

    Optional<UsuarioRegistrado> findByRfc(String rfc);

    @Transactional
    @Modifying
    @Query("update UsuarioRegistrado u set u.rfc=:rfc, u.nombre=:nombre, u.contraseña=:contraseña, u.rolSistema.id=:rolSistemaId where u.id = :usuarioId")
    int updateUsuariosRegistrados(@Param("usuarioId") Long id, @Param("rfc") String rfc, @Param("nombre")String nombre, @Param("contraseña")String contraseña,
                      @Param("rolSistemaId")Long rolSistemaId);

     Optional<UsuarioRegistrado> findByNombre(String name);

}
