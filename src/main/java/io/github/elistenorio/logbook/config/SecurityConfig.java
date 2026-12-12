package io.github.elistenorio.logbook.config;

import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    private static final int TRINTA_DIAS = (int) Duration.ofDays(30).toSeconds();

    @Bean
    public SecurityFilterChain filtroDeSeguranca(HttpSecurity http,
                                                 @Value("${logbook.lembrar.chave}") String chaveLembrar) throws Exception {
        http
                .authorizeHttpRequests(acesso -> acesso
                        .requestMatchers("/login", "/css/**", "/img/**", "/error", "/actuator/health", "/manifest.webmanifest").permitAll()
                        .anyRequest().authenticated())
                .formLogin(login -> login
                        .loginPage("/login"))
                .rememberMe(lembrar -> lembrar
                        .key(chaveLembrar)
                        .tokenValiditySeconds(TRINTA_DIAS))
                .logout(sair -> sair
                        .logoutSuccessUrl("/login?logout"));
        return http.build();
    }

    @Bean
    public UserDetailsService usuarios(@Value("${logbook.usuario.nome}") String nome,
                                       @Value("${logbook.usuario.senha}") String senha) {
        InMemoryUserDetailsManager usuarios = new InMemoryUserDetailsManager(
                User.withUsername(nome).password("{noop}" + senha).build());
        return usuarios::loadUserByUsername;
    }
}
