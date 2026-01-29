package com.example.demo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

        private final LoginSuccessHandler loginSuccessHandler;

        public SecurityConfig(LoginSuccessHandler loginSuccessHandler) {
                this.loginSuccessHandler = loginSuccessHandler;
        }

        @Bean
        public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
                http
                                .csrf(AbstractHttpConfigurer::disable)
                                .authorizeHttpRequests(auth -> auth
                                                .requestMatchers("/h2-console/**").permitAll()
                                                .requestMatchers("/admin/**").hasRole("ADMIN")
                                                .requestMatchers("/etudiant/**").hasRole("ETUDIANT")
                                                .requestMatchers("/formateur/**").hasRole("FORMATEUR")
                                                .requestMatchers("/pdf/admin/**").hasRole("ADMIN")
                                                .requestMatchers("/pdf/etudiant/**").hasRole("ETUDIANT")
                                                .requestMatchers("/pdf/formateur/**").hasRole("FORMATEUR")
                                                .requestMatchers("/api/**").hasAnyRole("ETUDIANT", "FORMATEUR", "ADMIN")
                                                .anyRequest().authenticated())
                                .headers(headers -> headers.frameOptions(frameOptions -> frameOptions.disable())) // For
                                                                                                                  // H2
                                                                                                                  // Console
                                .formLogin(form -> form
                                                .successHandler(loginSuccessHandler)
                                                .permitAll()) // Enable Form Login with custom success handler
                                .httpBasic(Customizer.withDefaults()); // Enable Basic Auth for REST API

                return http.build();
        }

        @Bean
        public UserDetailsService userDetailsService() {
                UserDetails admin = User.withDefaultPasswordEncoder()
                                .username("admin")
                                .password("admin123")
                                .roles("ADMIN")
                                .build();

                UserDetails formateur = User.withDefaultPasswordEncoder()
                                .username("formateur")
                                .password("formateur123")
                                .roles("FORMATEUR")
                                .build();

                UserDetails etudiant = User.withDefaultPasswordEncoder()
                                .username("etudiant")
                                .password("etudiant123")
                                .roles("ETUDIANT")
                                .build();

                return new InMemoryUserDetailsManager(admin, formateur, etudiant);
        }
}
