package rh.api.sistema.configuracion.nomina_motor_utilerias.utilities;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import rh.core.utils.ReadFile_Tabulador;

@Configuration
public class ReadFileConfig {

    @Bean
    public ReadFile_Tabulador readFileTabulador(TabuladorUtilities utilities) {
        return new ReadFile_Tabulador(utilities);
    }

}