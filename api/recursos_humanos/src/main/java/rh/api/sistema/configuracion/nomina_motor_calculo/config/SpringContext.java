package rh.api.sistema.configuracion.nomina_motor_calculo.config;

import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

/**
 * Utilidad que permite acceder al {@link ApplicationContext} de Spring desde clases estáticas o que
 * no son gestionadas directamente por el contenedor de Spring.
 *
 * <p>Esta clase es útil, por ejemplo, cuando se requiere obtener un bean dentro de una función estática
 * registrada en el contexto SpEL o en utilerías auxiliares.</p>
 *
 * <p>Debe estar registrada como un {@code @Component} para que Spring la inicialice automáticamente
 * y pueda capturar el contexto.</p>
 *
 * <p>Ejemplo de uso:</p>
 * <pre>{@code
 *   MiServicio servicio = SpringContext.getBean(MiServicio.class);
 * }</pre>
 */
@Component
public class SpringContext implements ApplicationContextAware {

    private static ApplicationContext context;

    /**
     * Implementación del método de {@link ApplicationContextAware}.
     * Spring invoca automáticamente este método y proporciona el {@link ApplicationContext}
     * actual al inicializar el componente.
     *
     * @param ctx el contexto de aplicación proporcionado por Spring
     * @throws BeansException si ocurre un error durante la inicialización
     */
    @Override
    public void setApplicationContext(ApplicationContext ctx) throws BeansException {
        context = ctx;
    }

  /**
     * Obtiene un bean por clase.
     *
     * @param requiredType tipo de clase del bean requerido
     * @param <T> tipo genérico
     * @return instancia del bean
     * @throws IllegalStateException si el contexto aún no ha sido inicializado
     */
    public static <T> T getBean(Class<T> requiredType) {
        assertContextInitialized();
        return context.getBean(requiredType);
    }

    /**
     * Obtiene un bean por nombre.
     *
     * @param name nombre del bean
     * @return instancia del bean
     * @throws IllegalStateException si el contexto aún no ha sido inicializado
     */
    public static Object getBean(String name) {
        assertContextInitialized();
        return context.getBean(name);
    }

    /**
     * Verifica si el contexto de Spring ya está disponible.
     *
     * @return {@code true} si está inicializado; {@code false} en caso contrario
     */
    public static boolean isReady() {
        return context != null;
    }

    /**
     * Devuelve el {@link ApplicationContext} actual.
     *
     * @return contexto de Spring
     * @throws IllegalStateException si el contexto aún no ha sido inicializado
     */
    public static ApplicationContext getApplicationContext() {
        assertContextInitialized();
        return context;
    }
    
   /**
     * Método auxiliar para pruebas unitarias. Permite establecer el contexto de forma manual.
     * No debe utilizarse en producción.
     *
     * @param testContext contexto simulado para pruebas
     */
    public static void setApplicationContextForTest(ApplicationContext testContext) {
        context = testContext;
    }

    // Validación interna
    private static void assertContextInitialized() {
        if (context == null) {
            throw new IllegalStateException("El contexto de Spring aún no ha sido inicializado.");
        }
    }
}