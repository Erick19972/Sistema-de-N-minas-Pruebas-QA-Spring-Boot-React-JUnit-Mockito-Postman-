package rh.api.seguridad.servicios;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import rh.core.exception.TokenRefreshException;
import rh.core.persistence.model.RefreshToken;
import rh.core.persistence.model.UserSession;
import rh.core.persistence.repository.RefreshTokenRepository;
import rh.core.persistence.repository.UsuariosRegistradosRepository;


@Service
public class RefreshTokenService {
  @Value("${security.jwt.refreshExpirationMs}")
  private Long refreshTokenDurationMs;

  @Autowired
  private RefreshTokenRepository refreshTokenRepository;

  @Autowired
  private UsuariosRegistradosRepository userRepository;

  public Optional<RefreshToken> findByToken(String token) {
    return refreshTokenRepository.findByToken(token);
  }

  public List<RefreshToken> findAll(){ return refreshTokenRepository.findAll(); }

  public void deleteAll( List<RefreshToken> lstRefresh ){ refreshTokenRepository.deleteAll(lstRefresh); }

  public List<UserSession> getUserSessions() {

    List<UserSession> sessions;
    List<RefreshToken> refreshTokenList = refreshTokenRepository.findAll();
    if(!refreshTokenList.isEmpty()) {
      sessions = (List<UserSession>) refreshTokenList.stream().map(rf ->
              {
                return new UserSession(rf.getUsuario().getId(), rf.getId(), rf.getUsuario().getRfc(), rf.getExpiryDate());
              }

      ).collect(Collectors.toList());;
    }else{
      sessions = new ArrayList<UserSession>();
    }

    return sessions;
  }

  public RefreshToken createRefreshToken(Long userId) {
    RefreshToken refreshToken = new RefreshToken();

    refreshToken.setUsuario(userRepository.findById(userId).get());
    refreshToken.setExpiryDate(Instant.now().plusMillis(refreshTokenDurationMs));
    refreshToken.setToken(UUID.randomUUID().toString());

    refreshToken = refreshTokenRepository.save(refreshToken);
    return refreshToken;
  }

  public RefreshToken verifyExpiration(RefreshToken token) {
    if (token.getExpiryDate().compareTo(Instant.now()) < 0) {
      refreshTokenRepository.deleteByUsuario(token.getUsuario().getId());
      throw new TokenRefreshException(token.getToken(), "Refresh token was expired. Please make a new signin request");
    }

    return token;
  }

  @Transactional
  public int deleteByUserId(Long userId) {
    return refreshTokenRepository.deleteByUsuario(userRepository.findById(userId).get().getId());
  }
}
