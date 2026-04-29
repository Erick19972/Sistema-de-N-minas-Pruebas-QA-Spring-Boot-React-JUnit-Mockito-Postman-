package rh.api.sistema.configuracion.nomina_motor_calculo.util;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.Map;

import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Predicate;
import com.querydsl.core.types.dsl.BooleanPath;
import com.querydsl.core.types.dsl.DatePath;
import com.querydsl.core.types.dsl.NumberPath;
import com.querydsl.core.types.dsl.PathBuilder;
import com.querydsl.core.types.dsl.StringPath;

import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.NominaStatus;
import rh.api.sistema.configuracion.nomina_motor_calculo.domain.entity.NominaMotorTotalesConceptosEntity;
import rh.api.sistema.configuracion.nomina_motor_calculo.domain.entity.NominaMotorTotalesEntity;
import rh.api.sistema.configuracion.nomina_motor_calculo.domain.entity.QNominaMotorTotalesConceptosEntity;
import rh.api.sistema.configuracion.nomina_motor_calculo.domain.entity.QNominaMotorTotalesEntity;
import rh.api.sistema.configuracion.nomina_motor_calculo.dto.FiltroBusquedaRequest;
import rh.api.sistema.configuracion.nomina_motor_calculo.dto.FiltrosBusquedaRequest;
import rh.api.sistema.configuracion.nomina_motor_calculo.filtro.FiltroPredicateStrategyFactory;

public class NominaMotorTotalesPredicateBuilder {

     // Registro manual de campos y tipos esperados
    private static final Map<String, Class<?>> campoTipoMap = new HashMap<>();

    static {
            // NominaMotorTotalesEntity 
            campoTipoMap.put("jobId", String.class);
            campoTipoMap.put("subjobid", String.class);
            campoTipoMap.put("empleadoId", Long.class);
            campoTipoMap.put("plazaId", Long.class);
            campoTipoMap.put("totalPercepciones", BigDecimal.class);
            campoTipoMap.put("totalDeducciones", BigDecimal.class);
            campoTipoMap.put("totalNeto", BigDecimal.class);
            campoTipoMap.put("fechaHoraRegistro", LocalDate.class);

            campoTipoMap.put("numeroEmpleado", String.class);
            campoTipoMap.put("claveCct", String.class);
            campoTipoMap.put("rfc", String.class);
            campoTipoMap.put("nombre", String.class);
            campoTipoMap.put("primerApellido", String.class);
            campoTipoMap.put("segundoApellido", String.class);
            campoTipoMap.put("email", String.class);
            campoTipoMap.put("telefono", String.class);
            campoTipoMap.put("nss", String.class);
            campoTipoMap.put("curp", String.class);
            campoTipoMap.put("descPuesto", String.class);
            campoTipoMap.put("descClaveFederal", String.class);
            campoTipoMap.put("descCategoria", String.class);
            campoTipoMap.put("desde", Integer.class);
            campoTipoMap.put("hasta", Integer.class);
            campoTipoMap.put("status", NominaStatus.class);

            campoTipoMap.put("cuentaClabe", String.class);
            campoTipoMap.put("banco", String.class);
            campoTipoMap.put("codigoPostal", String.class);
            campoTipoMap.put("tipoEmpleado", String.class);
            campoTipoMap.put("region", String.class);
            campoTipoMap.put("habilitado", String.class);
            campoTipoMap.put("zonaEscolar", String.class);
            campoTipoMap.put("cctZona", String.class);
            campoTipoMap.put("cctRegion", String.class);
            campoTipoMap.put("nombreModelo", String.class);
            campoTipoMap.put("subNombreModelo", String.class);

            // NominaMotorTotalesConceptosEntity
            campoTipoMap.put("conceptos.tipoConcepto", String.class); 
            campoTipoMap.put("conceptos.claveEstatal", String.class);
            campoTipoMap.put("conceptos.claveFederal", String.class);
            campoTipoMap.put("conceptos.descripcion", String.class);
            campoTipoMap.put("conceptos.monto", BigDecimal.class);
            campoTipoMap.put("conceptos.desde", Integer.class);
            campoTipoMap.put("conceptos.hasta", Integer.class);
            campoTipoMap.put("conceptos.status", NominaStatus.class);
            campoTipoMap.put("conceptos.periodoAplicacion", Integer.class);
    }

    public static Predicate build(FiltrosBusquedaRequest request,
                                           QNominaMotorTotalesEntity qTotales,
                                           QNominaMotorTotalesConceptosEntity qConceptos
                                           ) {
        BooleanBuilder builder = new BooleanBuilder();

        for (FiltroBusquedaRequest filtro : request.getFiltros()) {
            String campoCompleto = filtro.getCampo();
            String operador = filtro.getOperador().toLowerCase();
            String valor = filtro.getValor();

            Class<?> tipo = campoTipoMap.get(campoCompleto);
            if (tipo == null) {
                throw new IllegalArgumentException("Tipo no definido para campo: " + campoCompleto);
            }

            String campo;
            PathBuilder<?> pathBuilder;

            if (campoCompleto.startsWith("conceptos.")) {
                campo = campoCompleto.substring("conceptos.".length());
                pathBuilder = new PathBuilder<>(NominaMotorTotalesConceptosEntity.class, qConceptos.getMetadata());
            } else {
                campo = campoCompleto;
                pathBuilder = new PathBuilder<>(NominaMotorTotalesEntity.class, qTotales.getMetadata());
            }

            Predicate predicate = FiltroPredicateStrategyFactory.build(pathBuilder, campo, tipo, operador, valor);
            builder.and(predicate);
        }

        return builder;
    }
    
    private static Predicate buildByType(PathBuilder<?> pathBuilder,String campo, Class<?> tipo, String operador, String valor) {
        if (String.class.equals(tipo)) {
            StringPath stringPath = pathBuilder.getString(campo);
            return switch (operador) {
                case "=" -> stringPath.eq(valor);
                case "!=" -> stringPath.ne(valor);
                case "like" -> stringPath.containsIgnoreCase(valor);
                default -> throw new IllegalArgumentException("Operador no válido para String: " + operador);
            };
        }

        if (Long.class.equals(tipo)) {
            NumberPath<Long> numberPath = pathBuilder.getNumber(campo, Long.class);
            Long parsed = Long.valueOf(valor);
            return switch (operador) {
                case "=" -> numberPath.eq(parsed);
                case "!=" -> numberPath.ne(parsed);
                case ">" -> numberPath.gt(parsed);
                case ">=" -> numberPath.goe(parsed);
                case "<" -> numberPath.lt(parsed);
                case "<=" -> numberPath.loe(parsed);
                default -> throw new IllegalArgumentException("Operador no válido para Long: " + operador);
            };
        }

        if (Integer.class.equals(tipo)) {
            NumberPath<Integer> numberPath = pathBuilder.getNumber(campo, Integer.class);
            Integer parsed = Integer.valueOf(valor);
            return switch (operador) {
                case "=" -> numberPath.eq(parsed);
                case "!=" -> numberPath.ne(parsed);
                case ">" -> numberPath.gt(parsed);
                case ">=" -> numberPath.goe(parsed);
                case "<" -> numberPath.lt(parsed);
                case "<=" -> numberPath.loe(parsed);
                default -> throw new IllegalArgumentException("Operador no válido para Integer: " + operador);
            };
        }

        if (BigDecimal.class.equals(tipo)) {
            NumberPath<BigDecimal> numberPath = pathBuilder.getNumber(campo, BigDecimal.class);
            BigDecimal parsed = new BigDecimal(valor);
            return switch (operador) {
                case "=" -> numberPath.eq(parsed);
                case "!=" -> numberPath.ne(parsed);
                case ">" -> numberPath.gt(parsed);
                case ">=" -> numberPath.goe(parsed);
                case "<" -> numberPath.lt(parsed);
                case "<=" -> numberPath.loe(parsed);
                default -> throw new IllegalArgumentException("Operador no válido para BigDecimal: " + operador);
            };
        }

        if (Boolean.class.equals(tipo)) {
            BooleanPath boolPath = pathBuilder.getBoolean(campo);
            boolean parsed = Boolean.parseBoolean(valor);
            return boolPath.eq(parsed);
        }

        if (LocalDate.class.equals(tipo)) {
            DatePath<LocalDate> datePath = pathBuilder.getDate(campo, LocalDate.class);
            LocalDate parsed;
            try {
                parsed = LocalDate.parse(valor);
            } catch (DateTimeParseException e) {
                throw new IllegalArgumentException("Fecha inválida: debe usar formato yyyy-MM-dd");
            }
            return switch (operador) {
                case "=" -> datePath.eq(parsed);
                case "!=" -> datePath.ne(parsed);
                case ">" -> datePath.gt(parsed);
                case ">=" -> datePath.goe(parsed);
                case "<" -> datePath.lt(parsed);
                case "<=" -> datePath.loe(parsed);
                default -> throw new IllegalArgumentException("Operador no válido para fecha: " + operador);
            };
        }

        throw new UnsupportedOperationException("Tipo no soportado: " + tipo.getSimpleName());
    }


    
}

