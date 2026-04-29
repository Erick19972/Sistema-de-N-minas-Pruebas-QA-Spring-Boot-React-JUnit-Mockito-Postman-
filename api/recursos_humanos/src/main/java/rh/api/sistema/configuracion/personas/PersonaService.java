package rh.api.sistema.configuracion.personas;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import rh.core.persistence.model.ContactoEntity;
import rh.core.persistence.model.EstadoCivilEntity;
import rh.core.persistence.model.PersonaEntity;
import rh.core.persistence.repository.ContactoRepository;
import rh.core.persistence.repository.EstadoCivilRepository;
import rh.core.persistence.repository.PersonaRepository;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Service
@Slf4j
public class PersonaService {

    @Autowired
    private PersonaRepository personaRepository;

    @Autowired
    private ContactoRepository contactoRepository;

    @Autowired
    private EstadoCivilRepository estadoCivilRepository;

    private final RestClient restClient;

    public PersonaService() {
        this.restClient = RestClient.builder()
                .baseUrl("http://10.113.5.224:8088")
                .build();
    }

    public Persona obtenerPersonaPorRfcRestClient(String rfc) {
        try {
            return restClient
                    .get()
                    .uri("/personas/obtenerPersona?rfc={rfc}", rfc)
                    .retrieve()
                    .body(Persona.class);
        } catch (RestClientResponseException e) {
            log.error("Error en la respuesta HTTP: " + e.getStatusText());
            return null;
        } catch (RestClientException e) {
            log.error("Error en la solicitud HTTP: " + e.getMessage());
            return null;
        }
    }

    public Persona obtenerPersonaPorRfc(final String rfc) {
        Persona persona = null;

        try {
            Optional<Persona> personaResult = Optional.ofNullable(obtenerPersonaPorRfcRestClient(rfc));

            if (personaResult.isPresent()) {
                log.info("Guardar datos de persona");
                persona = personaResult.get();

                PersonaEntity personaEntity = new PersonaEntity();

                personaEntity.setIdPersona(persona.getIdPersona());
                personaEntity.setRfc(persona.getRfc());
                personaEntity.setNombre(persona.getNombre());
                personaEntity.setTipoPersona(persona.getTipoPersona());

                personaRepository.save(personaEntity);

                if (persona.getContacto() != null) {
                    log.info("Guardar datos de contacto");
                    ContactoEntity contactoEntity = new ContactoEntity();

                    contactoEntity.setEmail(persona.getContacto().getEmail());
                    contactoEntity.setMovil(persona.getContacto().getMovil());
                    contactoEntity.setIdPersona(persona.getIdPersona());

                    contactoRepository.save(contactoEntity);
                }

            }
        } catch (Exception e) {
            log.error("Ocurrio un error getPersonaByRfc: " + e.getMessage());
        }
        return persona;
    }

    public String obtenerEstadoCivilPersona(final String rfc) {
        return Optional.ofNullable(rfc)
                .map(id -> {
                    try {
                        return estadoCivilRepository.obtenerEstadoCivilPorRFC(id);
                    } catch (Exception e) {
                        log.error("Error en el método obtenerEstadoCivilPersona para RFC {}: {}", id, e.getMessage(), e);
                        return null;
                    }
                })
                .orElse(null);
    }

    public List<EstadoCivilEntity> obtenerListaEstadoCivil() {
        return Optional.ofNullable(estadoCivilRepository.findAll())
                .orElseGet(() -> {
                    log.error("Error al obtener la lista de estados civiles");
                    return Collections.emptyList();
                });
    }

    public PersonaEntity guardarPersona(PersonaEntity persona) throws Exception {
        try {
            Optional<PersonaEntity> personaResult = personaRepository.findByRfc(persona.getRfc());

            if (!personaResult.isPresent()) {
                PersonaEntity saved = personaRepository.saveAndFlush(persona);
                return saved;
            } else {
                throw new IllegalArgumentException("La persona ya se encuentra registrada.");
            }

        } catch (Exception e) {
            throw new IllegalArgumentException("Error al guardar nueva persona");
        }
    }


    public PersonaEntity buscarPersonaEntityPorRFC( String rfc ){
         Optional<PersonaEntity> personaResult = personaRepository.findByRfc(rfc);
         if(personaResult.isPresent()) {
          return personaResult.get();
         }else
             return null;
     }

}
