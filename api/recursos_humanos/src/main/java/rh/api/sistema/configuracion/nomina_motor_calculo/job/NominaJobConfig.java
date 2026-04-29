package rh.api.sistema.configuracion.nomina_motor_calculo.job;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingQueue;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import rh.api.sistema.configuracion.nomina_motor_calculo.dto.NominaJobDTO;

@Configuration
public class NominaJobConfig {
    @Bean
    public BlockingQueue<NominaJobDTO> nominaQueue() {
        return new LinkedBlockingQueue<>();
    }

    @Bean
    public ExecutorService nominaExecutorService() {
        int cores = Runtime.getRuntime().availableProcessors();
        int threads = cores * 2; // Ajusta a *1 para CPU-bound, *2 o más para I/O-bound
        return Executors.newFixedThreadPool(threads); // Número de hilos paralelos
    }
}
