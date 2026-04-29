package rh;


import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.servlet.ServletComponentScan;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;

@SpringBootApplication(scanBasePackages = "rh.api")
@ServletComponentScan
@EnableTransactionManagement
@EnableAsync
@OpenAPIDefinition(info=@Info(title="Proyecto Backend SEZ"))
public class Application {

	public static void main(String[] args) {
		SpringApplication.run(Application.class, args);
	}


	/*@Bean
	WebMvcConfigurer corsConfigurer() {
		return new WebMvcConfigurer() {
			@Override
			public void addCorsMappings(CorsRegistry registry) {
				registry.addMapping("/").allowedOrigins(
						"https://id.zacatecas.gob.mx,http://localhost:3000,https://siapsez.demo-pruebas.com");
			}
		};
	} */

	/*@Bean
	WebMvcConfigurer corsConfigurer() {

		return new WebMvcConfigurer() {

			@Override

			public void addCorsMappings(CorsRegistry registry) {

				registry.addMapping("/**") // Aplica a todas las rutas

						.allowedOrigins(

								"https://id.zacatecas.gob.mx",

								"http://localhost:3000",

								"https://localhost:3000",

								"https://siapsez.demo-pruebas.com",

								"https://id.zacatecas.gob.mx/oauth2/token"


						) // Lista de orígenes permitidos

						.allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS") // Métodos HTTP permitidos

						.allowedHeaders("*") // Encabezados permitidos

						.allowCredentials(true); // Permite cookies y encabezados de autenticación

			}

		};

	} */


}