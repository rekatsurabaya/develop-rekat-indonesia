package com.dure.imonitor.core.config;

import static org.springframework.security.config.Customizer.withDefaults;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityCustomizer;
import org.springframework.security.config.annotation.web.configurers.CsrfConfigurer;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfiguration {

	private static final String[] AUTH = { //
            "/v2/api-docs", //
            "/configuration/ui", //
            "/swagger-resources", //
            "/configuration/security", //
            "/swagger-ui.html", //
            "/webjars/**" //
};

	@Bean
	InMemoryUserDetailsManager inMemoryAuthManager() throws Exception {
		return new InMemoryUserDetailsManager(User.builder()
	            .username("dure")
	            .password(passwordEncoder().encode("imon@21"))  // Set a password
	            .roles("USER")  // Assign a role
	            .build());
	}

	@Bean
	SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
		http.csrf(CsrfConfigurer::disable).anonymous(withDefaults()).authorizeRequests(requests -> requests.requestMatchers(AUTH).authenticated()).httpBasic(withDefaults());
		return http.build();
	    
	}

	@Bean
	WebSecurityCustomizer webSecurityCustomizer() throws Exception {
	return (web) -> {
		web.ignoring().requestMatchers("service**");
	};
}
	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}
	
	
}