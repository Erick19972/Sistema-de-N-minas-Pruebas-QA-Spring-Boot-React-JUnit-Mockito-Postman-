package rh.core.persistence.repository;

import java.time.LocalDate;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import rh.core.persistence.model.ParametrosSistemaEntity;

@Repository
public interface FechaCicloRepository extends JpaRepository<ParametrosSistemaEntity, Long> {

  // Trae '16-08' (formato DD-MM) del registro fijo id=17
  @Query(value = "SELECT valor_parametro FROM parametros_sistema WHERE id = 17", nativeQuery = true)
  String getOpCicloInicioDmFixed(); // p.ej. "16-08"

  // Helper: construye la fecha con el año actual
  default LocalDate getOpCicloInicio() {
    String dm = getOpCicloInicioDmFixed();
    if (dm == null || !dm.matches("\\d{2}-\\d{2}")) {
      throw new IllegalStateException("valor_parametro (DD-MM) inválido para id=17: " + dm);
    }
    int year = java.time.Year.now().getValue();
    java.time.MonthDay md = java.time.MonthDay.parse(dm, java.time.format.DateTimeFormatter.ofPattern("dd-MM"));
    return md.atYear(year); // YYYY-(DD-MM)
  }
}
