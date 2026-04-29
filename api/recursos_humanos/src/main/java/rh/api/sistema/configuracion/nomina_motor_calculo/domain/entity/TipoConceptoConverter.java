package rh.api.sistema.configuracion.nomina_motor_calculo.domain.entity;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import rh.api.sistema.configuracion.nomina_motor_calculo.constantes.TipoConcepto;

@Converter(autoApply = false)
public class TipoConceptoConverter implements AttributeConverter<TipoConcepto, String> {
    
    @Override
    public String convertToDatabaseColumn(TipoConcepto attribute) {
        return attribute != null ? attribute.getCodigo() : null;
    }

    @Override
    public TipoConcepto convertToEntityAttribute(String dbData) {
        return dbData != null ? TipoConcepto.fromCodigo(dbData) : null;
    }
}
