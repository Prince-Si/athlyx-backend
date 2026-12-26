package in.co.princesingh.athlyx.auth.security;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.interfaces.RSAPublicKey;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;

// not part of the project now as we want persistent keys
//@Configuration
public class JwtConfigInMemoryRSAKeys {
/*
	@Value("${app.jwt.key-mode:in-memory}")
	private String keyMode;
	//DEV: in-memory RSA Keys (tokens invalid after restart)

	@Bean
	public KeyPair keyPair() {
		if(!"in-memory".equalsIgnoreCase(keyMode)) return null;
		try {
			var kpg = KeyPairGenerator.getInstance("RSA");
			kpg.initialize(2048);
			return kpg.generateKeyPair();
		}
		catch(Exception e) {throw new RuntimeException(e);}
	}
	
	@Bean
	public RSAKey rsaKey(KeyPair keyPair) {
		if("in-memory".equalsIgnoreCase(keyMode)) {
			return new RSAKey.Builder((RSAPublicKey) keyPair.getPublic())
							.privateKey(keyPair.getPrivate())
							.keyID(UUID.randomUUID().toString())
							.build();
		}
		//TODO: implement PEM/keystore load for prod
		throw new IllegalStateException("Configure PEM/Keystore load for producation key-mode="+keyMode);
	}
	
	
	@Bean
	public JWKSource<SecurityContext> jwkSource(RSAKey rsaKey){
		var jwkSet = new JWKSet(rsaKey);
		return (jwkSelector,context) -> jwkSelector.select(jwkSet);
	}
	
	@Bean
	public JwtDecoder jwtDecoder(RSAKey rsaKey) throws JOSEException{
		return NimbusJwtDecoder.withPublicKey(rsaKey.toRSAPublicKey()).build();
	}
	
	@Bean
	public JwtEncoder jwtEncoder(JWKSource<SecurityContext> jwkSource) {
		return new NimbusJwtEncoder(jwkSource);
	}
	*/
}
