package rh.api.sistema.configuracion.usuarios;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Service;
import rh.api.sistema.configuracion.usuarios.payload.UsuarioLoginRequest;
import rh.api.sistema.configuracion.usuarios.payload.UsuarioRegistradoRequest;
import rh.core.persistence.model.UsuarioRegistrado;
import rh.core.persistence.repository.UsuariosRegistradosRepository;

import java.util.Date;
import java.util.List;

@Service
public class UsuarioRegistradoService {

    @Autowired
    UsuariosRegistradosRepository usuariosRegistradosRepository;

    public List<UsuarioRegistrado> getLstUsuarios(String getAll){

        return usuariosRegistradosRepository.findAll();

    }

    public UsuarioRegistrado getUsuarioById(Long usuarioId){

        return usuariosRegistradosRepository.findById(usuarioId).orElseThrow(()->new IllegalArgumentException("Usuario Not found"));

    }

    public UsuarioRegistrado saveUsuarioRegistrado(UsuarioRegistradoRequest request){

        request.setFechaCreacion(new Date());
        UsuarioRegistrado user = new UsuarioRegistrado(request);

        UsuarioRegistrado newUser = usuariosRegistradosRepository.save( user );

        return usuariosRegistradosRepository.findById( newUser.getId() ).orElseThrow(()->new IllegalArgumentException("Usuario Not found"));

    }

    public UsuarioRegistrado updateUsuarioRegistrado(Long usuarioId, UsuarioRegistradoRequest request){

        UsuarioRegistrado user = new UsuarioRegistrado(request);

        usuariosRegistradosRepository.updateUsuariosRegistrados(usuarioId, request.getRfc(), request.getNombre(), request.getContraseña(),
                request.getRolSistemaId());

        return usuariosRegistradosRepository.findById( usuarioId ).orElseThrow(()->new IllegalArgumentException("Usuario Not found"));

    }

    public UsuarioRegistrado login(UsuarioLoginRequest request){

        UsuarioRegistrado user = usuariosRegistradosRepository.findByRfc(request.getRfc()).orElseThrow(()->new IllegalArgumentException("Usuario Not found"));

        return user;

    }

}
