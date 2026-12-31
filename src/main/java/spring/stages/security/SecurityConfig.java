package spring.stages.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import spring.stages.repository.UtilisateurRepository;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

	@Bean
	PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	@Bean
	UserDetailsService userDetailsService(UtilisateurRepository repository) {
		return username -> repository.findByUsername(username)
				.map(u -> User.withUsername(u.getUsername()).password(u.getPassword()).roles(u.getRole().name()).build())
				.orElseThrow(() -> new UsernameNotFoundException(username));
	}

	/** API REST (client CSR) : sans session, authentification HTTP Basic. */
	@Bean
	@Order(1)
	SecurityFilterChain api(HttpSecurity http) throws Exception {
		return http.securityMatcher("/api/**")
				.csrf(c -> c.disable())
				.sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
				.authorizeHttpRequests(a -> a
						.requestMatchers("/api/etudiants/**", "/api/enseignants/**", "/api/entreprises/**", "/api/statistiques").hasRole("ADMIN")
						.anyRequest().authenticated())
				// 401 simple : evite la fenetre de connexion du navigateur
				.httpBasic(b -> b.authenticationEntryPoint((req, res, ex) -> res.sendError(401)))
				.build();
	}

	/** Pages Thymeleaf (SSR) : formulaire de connexion et session (stateful). */
	@Bean
	SecurityFilterChain web(HttpSecurity http) throws Exception {
		return http.authorizeHttpRequests(a -> a
						.requestMatchers("/css/**", "/error").permitAll()
						.requestMatchers("/admin/**").hasRole("ADMIN")
						.anyRequest().authenticated())
				.formLogin(f -> f.loginPage("/login").defaultSuccessUrl("/", true).permitAll())
				.logout(l -> l.permitAll())
				.build();
	}
}
