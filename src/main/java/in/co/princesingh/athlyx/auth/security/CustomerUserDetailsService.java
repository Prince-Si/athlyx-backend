package in.co.princesingh.athlyx.auth.security;

import java.util.stream.Collectors;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import in.co.princesingh.athlyx.auth.repository.UserRepository;

@Service
public class CustomerUserDetailsService implements UserDetailsService {
	
	private final UserRepository users;
	
	public CustomerUserDetailsService(UserRepository users) {
		super();
		this.users = users;
	}
	
	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException{
		var u = users.findByUsername(username)
					.orElseThrow(() -> new UsernameNotFoundException("User not Found."));
		
		var authorities = u.getRoles().stream()
							.map(r -> new SimpleGrantedAuthority(r.getName()))
							.collect(Collectors.toSet());
		
		return org.springframework.security.core.userdetails.User
				.withUsername(u.getUsername())
				.password(u.getPassword())
				.authorities(authorities)
//				.accountLocked(!u.isAccountNonLocked())      //prod only after full implementation
//				.accountExpired(!u.isAccountNonExpired())
//				.credentialsExpired(!u.isCredentialsNonExpired())
//				.disabled(!u.isEnabled())
				.accountLocked(false)
				.accountExpired(false)
				.credentialsExpired(false)
				.disabled(false)
				.build();
	}

}
