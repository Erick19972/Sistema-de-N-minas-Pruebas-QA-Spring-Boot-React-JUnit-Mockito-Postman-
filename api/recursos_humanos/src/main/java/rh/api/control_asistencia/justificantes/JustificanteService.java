package rh.api.control_asistencia.justificantes;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rh.api.control_asistencia.justificantes.dto.AprobacionMasivaRequest;
import rh.api.control_asistencia.justificantes.dto.AprobacionRequest;
import rh.api.control_asistencia.justificantes.dto.CreacionMasivaRequest;
import rh.api.control_asistencia.justificantes.dto.JustificanteDTO;
import rh.api.control_asistencia.justificantes.dto.JustificanteRequest;
import rh.api.control_asistencia.justificantes.dto.RechazoRequest;
import rh.core.persistence.model.Justificante;
import rh.core.persistence.repository.*;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class JustificanteService {

        private final JustificanteRepository justificanteRepository;
        private final EmpleadoRepository empleadoRepository;
        private final CatTipoJustificanteRepository tipoJustificanteRepository;
        private final UsuariosRegistradosRepository usuariosRegistradosRepository;
        private final DocumentosAdicionalesEmpleadoRepository documentosAdicionalesEmpleadoRepository;

        @Transactional(readOnly = true)
        public List<JustificanteDTO> findAll() {
                return justificanteRepository.findAll().stream()
                                .map(this::toDTO)
                                .collect(Collectors.toList());
        }

        @Transactional(readOnly = true)
        public JustificanteDTO findById(Long id) {
                return justificanteRepository.findById(id)
                                .map(this::toDTO)
                                .orElseThrow(() -> new RuntimeException("Justificante no encontrado"));
        }

        @Transactional
        public JustificanteDTO create(JustificanteRequest request) {
                Justificante justificante = fromRequest(request);
                return toDTO(justificanteRepository.save(justificante));
        }

        @Transactional
        public JustificanteDTO update(Long id, JustificanteRequest request) {
                Justificante existente = justificanteRepository.findById(id)
                                .orElseThrow(() -> new RuntimeException("Justificante no encontrado"));

                existente.setEmpleado(empleadoRepository.findById(request.getEmpleadoId().intValue())
                                .orElseThrow(() -> new RuntimeException("Empleado no encontrado")));
                existente.setTipoJustificante(tipoJustificanteRepository.findById(request.getTipoJustificanteId())
                                .orElseThrow(() -> new RuntimeException("Tipo de justificante no encontrado")));
                if (request.getDocumentoAdicionalId() != null) {
                        existente.setDocumentoAdicional(
                                        documentosAdicionalesEmpleadoRepository
                                                        .findById(request.getDocumentoAdicionalId().intValue())
                                                        .orElseThrow(() -> new RuntimeException(
                                                                        "Documento adicional no encontrado")));
                }
                existente.setFechaInicio(request.getFechaInicio());
                existente.setFechaFin(request.getFechaFin());
                existente.setMotivo(request.getMotivo());

                if (request.getHoraInicio() != null && !request.getHoraInicio().isEmpty()) {
                        existente.setHoraInicio(LocalTime.parse(request.getHoraInicio()));
                } else {
                        existente.setHoraInicio(null);
                }
                if (request.getHoraFin() != null && !request.getHoraFin().isEmpty()) {
                        existente.setHoraFin(LocalTime.parse(request.getHoraFin()));
                } else {
                        existente.setHoraFin(null);
                }

                return toDTO(justificanteRepository.save(existente));
        }

        @Transactional
        public void delete(Long id) {
                if (!justificanteRepository.existsById(id)) {
                        throw new RuntimeException("Justificante no encontrado");
                }
                justificanteRepository.deleteById(id);
        }

        @Transactional
        public List<JustificanteDTO> createMasivo(CreacionMasivaRequest request) {
                List<Justificante> justificantes = request.getJustificantes().stream()
                                .map(this::fromRequest)
                                .collect(Collectors.toList());
                return justificanteRepository.saveAll(justificantes).stream()
                                .map(this::toDTO)
                                .collect(Collectors.toList());
        }

        @Transactional
        public List<JustificanteDTO> aprobarMasivo(AprobacionMasivaRequest request) {
                List<Justificante> justificantes = justificanteRepository.findAllById(request.getJustificanteIds());
                var usuarioAprobador = usuariosRegistradosRepository.findById(request.getUsuarioAprobadorId())
                                .orElseThrow(() -> new RuntimeException("Usuario aprobador no encontrado"));

                justificantes.forEach(j -> {
                        j.setEstatus(request.getEstatus());
                        j.setUsuarioAprobador(usuarioAprobador);
                        j.setFechaActualizacion(LocalDateTime.now());
                });

                return justificanteRepository.saveAll(justificantes).stream()
                                .map(this::toDTO)
                                .collect(Collectors.toList());
        }

        @Transactional
        public JustificanteDTO aprobar(Long id, AprobacionRequest request) {
                Justificante justificante = justificanteRepository.findById(id)
                                .orElseThrow(() -> new RuntimeException("Justificante no encontrado"));
                var usuarioAprobador = usuariosRegistradosRepository.findById(request.getUsuarioAprobadorId())
                                .orElseThrow(() -> new RuntimeException("Usuario aprobador no encontrado"));

                justificante.setEstatus(request.getEstatus());
                justificante.setUsuarioAprobador(usuarioAprobador);
                justificante.setFechaActualizacion(LocalDateTime.now());

                return toDTO(justificanteRepository.save(justificante));
        }

        @Transactional
        public JustificanteDTO rechazar(Long id, RechazoRequest request) {
                Justificante justificante = justificanteRepository.findById(id)
                                .orElseThrow(() -> new RuntimeException("Justificante no encontrado"));
                var usuarioAprobador = usuariosRegistradosRepository.findById(request.getUsuarioAprobadorId())
                                .orElseThrow(() -> new RuntimeException("Usuario aprobador no encontrado"));

                justificante.setEstatus(Justificante.EstatusJustificante.RECHAZADO);
                justificante.setUsuarioAprobador(usuarioAprobador);
                justificante.setMotivoRechazo(request.getMotivoRechazo());
                justificante.setFechaActualizacion(LocalDateTime.now());

                return toDTO(justificanteRepository.save(justificante));
        }

        @Transactional(readOnly = true)
        public Page<JustificanteDTO> findByEmpleadoId(Integer empleadoId, Pageable pageable) {
                return justificanteRepository.findByEmpleadoIdNumeroEmpleado(empleadoId, pageable)
                                .map(this::toDTO);
        }

        private JustificanteDTO toDTO(Justificante entity) {
                JustificanteDTO dto = new JustificanteDTO();
                dto.setId(entity.getId());
                dto.setEmpleadoId(entity.getEmpleado().getIdNumeroEmpleado().longValue());
                dto.setNombreEmpleado(entity.getEmpleado().getPersona().getNombreCompleto());
                dto.setTipoJustificanteId(entity.getTipoJustificante().getId());
                dto.setTipoJustificanteNombre(entity.getTipoJustificante().getNombre());
                if (entity.getDocumentoAdicional() != null) {
                        dto.setDocumentoAdicionalId(entity.getDocumentoAdicional().getId().longValue());
                }
                dto.setFechaInicio(entity.getFechaInicio());
                dto.setFechaFin(entity.getFechaFin());

                if (entity.getHoraInicio() != null) {
                        dto.setHoraInicio(entity.getHoraInicio());
                }
                if (entity.getHoraFin() != null) {
                        dto.setHoraFin(entity.getHoraFin());
                }

                dto.setMotivo(entity.getMotivo());
                dto.setMotivoRechazo(entity.getMotivoRechazo());
                dto.setEstatus(entity.getEstatus());
                return dto;
        }

        private Justificante fromRequest(JustificanteRequest request) {
                Justificante justificante = new Justificante();
                justificante.setEmpleado(empleadoRepository.findById(request.getEmpleadoId().intValue())
                                .orElseThrow(() -> new RuntimeException("Empleado no encontrado")));
                justificante.setTipoJustificante(tipoJustificanteRepository.findById(request.getTipoJustificanteId())
                                .orElseThrow(() -> new RuntimeException("Tipo de justificante no encontrado")));
                if (request.getDocumentoAdicionalId() != null) {
                        justificante.setDocumentoAdicional(
                                        documentosAdicionalesEmpleadoRepository
                                                        .findById(request.getDocumentoAdicionalId().intValue())
                                                        .orElseThrow(() -> new RuntimeException(
                                                                        "Documento adicional no encontrado")));
                }
                justificante.setUsuarioCreador(usuariosRegistradosRepository.findById(request.getUsuarioCreadorId())
                                .orElseThrow(() -> new RuntimeException("Usuario creador no encontrado")));
                justificante.setFechaInicio(request.getFechaInicio());
                justificante.setFechaFin(request.getFechaFin());
                justificante.setMotivo(request.getMotivo());

                if (request.getHoraInicio() != null && !request.getHoraInicio().isEmpty()) {
                        justificante.setHoraInicio(LocalTime.parse(request.getHoraInicio()));
                }
                if (request.getHoraFin() != null && !request.getHoraFin().isEmpty()) {
                        justificante.setHoraFin(LocalTime.parse(request.getHoraFin()));
                }

                return justificante;
        }
}