package in.co.princesingh.athlyx.auth.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {
	private final CustomerUserDetailsService uds;

	public SecurityConfig(CustomerUserDetailsService uds) {
		super();
		this.uds = uds;
	}
	
	@Bean
	@Order(1)
	SecurityFilterChain publicFilterChain(HttpSecurity http) throws Exception {
	    http
	        .securityMatcher("/auth/**", "/actuator/**", "/media/**")
	        .csrf(csrf -> csrf.disable())
	        .cors(c -> {})
	        .authorizeHttpRequests(auth -> auth.anyRequest().permitAll())
	        .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
	        .httpBasic(h -> h.disable())
	        .formLogin(f -> f.disable());

	    return http.build();
	}

	@Bean
	@Order(2)
	SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

		// Map "scope" claims to authorities
		var authoritiesConverter = new JwtGrantedAuthoritiesConverter();
		authoritiesConverter.setAuthorityPrefix(""); // keep ROLE_ from DB
		authoritiesConverter.setAuthoritiesClaimName("scope");

		var jwtAuthConverter = new JwtAuthenticationConverter();
		jwtAuthConverter.setJwtGrantedAuthoritiesConverter(authoritiesConverter);

		http
		.securityMatcher("/user/**","/api/v1/**", "/actuator/**")
		.csrf(csrf -> csrf.disable())
		.cors(c -> {}) // configure in CorsConfig
				.sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
				.authorizeHttpRequests(auth -> auth
						.anyRequest().authenticated())
				//.httpBasic(h -> h.disable()).formLogin(f -> f.disable())
				
				.oauth2ResourceServer(ors -> ors.jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthConverter)));
		
		

		return http.build();

	}

	@Bean
	public AuthenticationProvider authProvider(BCryptPasswordEncoder encoder, CustomerUserDetailsService uds) {

		DaoAuthenticationProvider provider = new DaoAuthenticationProvider(uds);

		provider.setPasswordEncoder(encoder);
		return provider;
	}

	@Bean
	public AuthenticationManager authenticationManager(AuthenticationProvider provider) {
		return new ProviderManager(provider);
	}

	@Bean
	public BCryptPasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder(); // strength default 10
	}
}
