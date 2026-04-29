package rh.api.seguridad.servicios;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import rh.core.persistence.model.UsuarioRegistrado;
import rh.core.persistence.repository.UsuariosRegistradosRepository;


@Service
public class UserDetailsServiceImpl implements UserDetailsService {

  @Autowired
  UsuariosRegistradosRepository userRepository;

  @Override
  @Transactional
  public UserDetails loadUserByUsername(String rfc) throws UsernameNotFoundException {
    UsuarioRegistrado user = userRepository.findByRfc(rfc)
        .orElseThrow(() -> new UsernameNotFoundException("User Not Found with RFC: " + rfc));

    return UserDetailsImpl.build(user);
  }
}
