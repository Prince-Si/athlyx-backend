package in.co.princesingh.athlyx.auth.config;

import java.util.Arrays;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

@Configuration
public class CorsConfig {
	
	@Bean
	public CorsFilter corsFilter(Environment env) {
		var config = new CorsConfiguration();
		String origins = env.getProperty("cors.allowed-origins");
		
		if (origins == null || origins.isBlank()) {
            throw new IllegalStateException(
                "CORS configuration error: 'cors.allowed-origins' is not defined");
        }
		
		Arrays.stream(origins.split(","))
        .map(String::trim)
        .forEach(config::addAllowedOrigin);
		
		config.addAllowedHeader("*");
		config.addAllowedMethod("*");
		config.setAllowCredentials(true);
		
		var source = new UrlBasedCorsConfigurationSource();
		source.registerCorsConfiguration("/**",config);
		return new CorsFilter(source);
	}
}
