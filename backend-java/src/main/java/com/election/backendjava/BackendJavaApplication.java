package com.election.backendjava;

import com.election.backendjava.Utils.DutchElectionProcessor;
import com.election.backendjava.Utils.DutchElectionTransformer;
import com.election.backendjava.Models.Election;
import com.election.backendjava.Utils.PathUtils;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import javax.xml.stream.XMLStreamException;
import java.io.IOException;
import java.util.Arrays;

@SpringBootApplication
public class BackendJavaApplication {

	public static void main(String[] args) throws XMLStreamException, IOException {
		ApplicationContext context = SpringApplication.run(BackendJavaApplication.class, args);

		DutchElectionTransformer transformer = context.getBean(DutchElectionTransformer.class);
		DutchElectionProcessor<Election> electionProcessor = new DutchElectionProcessor<>(transformer);

		// Get the path of the election data
		String resourcePath = PathUtils.getResourcePath("/DATASETS");
		System.out.println("Resource path: " + resourcePath);

		if (resourcePath == null || resourcePath.isEmpty()) {
			throw new IllegalArgumentException("elections resource path is null or empty");
		}

		Election election = electionProcessor.processResults("TK2023", resourcePath);

		System.out.println("All the files are processed.\n");
		System.out.println(election);

		System.out.println("Beans loaded:");
		Arrays.stream(context.getBeanDefinitionNames()).forEach(System.out::println);
	}

	// 🔧 Add this bean inside the class (outside the main method)
	@Bean
	public WebMvcConfigurer corsConfigurer() {
		return new WebMvcConfigurer() {
			@Override
			public void addCorsMappings(CorsRegistry registry) {
				registry.addMapping("/**")
						.allowedOrigins("http://localhost:5173")
						.allowedMethods("GET", "POST", "PUT", "DELETE")
						.allowedHeaders("*");
			}
		};
	}

	@Configuration
	public class SecurityConfig {

		@Bean
		public PasswordEncoder passwordEncoder() {
			return new BCryptPasswordEncoder();
		}
	}
}
