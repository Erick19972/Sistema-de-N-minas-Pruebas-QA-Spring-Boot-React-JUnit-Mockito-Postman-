package rh.api.sistema.configuracion.organigrama;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.CrossOrigin;

import rh.api.sistema.configuracion.organigrama.interfaces.OrganigramaDTO;
import rh.api.sistema.configuracion.organigrama.interfaces.OrganigramaRequest;

@CrossOrigin(origins = "${cors.allowed-origins}") 
@RestController
@RequestMapping("/organigrama")
public class OrganigramaController {

    @Autowired
    private OrganigramaService organigramaService;

    @PostMapping("/obtenerOrganigrama")
    public List<OrganigramaDTO> obtenerOrganigrama(@RequestBody OrganigramaRequest request) {
        return organigramaService.obtenerOrganigrama(request);
    }
}