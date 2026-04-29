package sif.api;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.OffsetDateTime;

public class RelojChecadorTest {


    @Test
    public void shoulConvertLocalDate(){

        String dateStr = "2025-08-01T00:00:00 06:00";
        LocalDate local = parseFecha(dateStr);

    }


    private LocalDate parseFecha(String isoWithSpaceOffset) {
        if (isoWithSpaceOffset == null || isoWithSpaceOffset.isBlank()) {
            throw new IllegalArgumentException("Fecha inválida: " + isoWithSpaceOffset);
        }
        return OffsetDateTime.parse(isoWithSpaceOffset.trim().replace(" ", "+")).toLocalDate();
    }

}
