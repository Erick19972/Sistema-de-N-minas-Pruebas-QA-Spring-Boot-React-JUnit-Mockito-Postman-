package rh.api.sistema.configuracion.usuarios;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import rh.api.sistema.configuracion.usuarios.payload.UsuarioLoginRequest;
import rh.api.sistema.configuracion.usuarios.payload.UsuarioRegistradoRequest;
import rh.core.persistence.model.UsuarioRegistrado;

import java.util.List;

@CrossOrigin(origins = "${cors.allowed-origins}")
@RestController
@RequestMapping("/api/usuarios")
public class UsuariosRegistradosController {

    @Autowired
    UsuarioRegistradoService usuarioRegistradoService;

    @GetMapping("")
    public ResponseEntity<List<UsuarioRegistrado>> getAllUsuariosSistema(@RequestParam(required = false,name = "getAll") String getAll) {

        List<UsuarioRegistrado> lstRoles= usuarioRegistradoService.getLstUsuarios(getAll);

        return ResponseEntity.ok().body(lstRoles);

    }

    @GetMapping("/{usuarioId}")
    public ResponseEntity<UsuarioRegistrado> getUsuarioSistemaById( @PathVariable Long usuarioId ) {

        UsuarioRegistrado usuario= usuarioRegistradoService.getUsuarioById(usuarioId);

        return ResponseEntity.ok().body(usuario);

    }

    @PutMapping("/{usuarioId}")
    public ResponseEntity<UsuarioRegistrado> updateUsuarioSistemaById( @PathVariable Long usuarioId, @RequestBody UsuarioRegistradoRequest request ) {

        UsuarioRegistrado usuario= usuarioRegistradoService.updateUsuarioRegistrado(usuarioId, request);

        return ResponseEntity.ok().body(usuario);

    }

    @PostMapping("")
    public ResponseEntity<UsuarioRegistrado> saveUsuarioRegistrado(@RequestBody UsuarioRegistradoRequest request ){

        UsuarioRegistrado usuario = usuarioRegistradoService.saveUsuarioRegistrado( request );

        return ResponseEntity.ok().body(usuario);

    }

    @PostMapping("/auth/login")
    public ResponseEntity<UsuarioRegistrado> login(@RequestBody UsuarioLoginRequest request ){

        UsuarioRegistrado usuario = usuarioRegistradoService.login( request );

        return ResponseEntity.ok().body(usuario);

    }

}
