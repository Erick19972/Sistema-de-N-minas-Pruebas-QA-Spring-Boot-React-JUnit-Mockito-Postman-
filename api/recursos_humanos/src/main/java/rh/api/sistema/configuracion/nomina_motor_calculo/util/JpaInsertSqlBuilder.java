package rh.api.sistema.configuracion.nomina_motor_calculo.util;
import jakarta.persistence.Column;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.lang.reflect.Field;

public class JpaInsertSqlBuilder {

    public static String buildInsertSql(Class<?> entityClass) {
        Table table = entityClass.getAnnotation(Table.class);
        String tableName = (table != null && !table.name().isEmpty())
                ? table.name()
                : entityClass.getSimpleName();

        Field[] fields = entityClass.getDeclaredFields();
        StringBuilder columns = new StringBuilder();
        StringBuilder placeholders = new StringBuilder();

        for (Field field : fields) {
            if (field.isAnnotationPresent(Id.class)) continue; // omite el ID si es autoincremental

            // Si es @ManyToOne con @JoinColumn
            if (field.isAnnotationPresent(ManyToOne.class) && field.isAnnotationPresent(JoinColumn.class)) {
                JoinColumn joinColumn = field.getAnnotation(JoinColumn.class);
                String columnName = joinColumn.name();
                if (columns.length() > 0) {
                    columns.append(", ");
                    placeholders.append(", ");
                }
                columns.append(columnName);
                placeholders.append("?");
                continue;
            }

            // Si es campo normal
            Column column = field.getAnnotation(Column.class);
            String columnName = (column != null && !column.name().isEmpty())
                    ? column.name()
                    : field.getName();

            if (columns.length() > 0) {
                columns.append(", ");
                placeholders.append(", ");
            }
            columns.append(columnName);
            placeholders.append("?");
        }

        return "INSERT INTO " + tableName + " (" + columns + ") VALUES (" + placeholders + ")";
    }
}
