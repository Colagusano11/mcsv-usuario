package com.example.tiendaonline.usuario.mcsv_usuario.config;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;


@Configuration
@EnableWebSecurity
public class SecurityConfig {

  private final UsuarioDetailsService usuarioDetailsServiceservice;

  public SecurityConfig(UsuarioDetailsService usuarioDetailsServiceservice){
      this.usuarioDetailsServiceservice = usuarioDetailsServiceservice;
  }


  @Bean
  public BCryptPasswordEncoder paswordEncoder(){
    return new BCryptPasswordEncoder();
  }

@Bean
public AuthenticationProvider authenticationProvider(UserDetailsService userDetailsService,
                                                     PasswordEncoder passwordEncoder) {
    DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService); // ✅
    provider.setPasswordEncoder(passwordEncoder);
    return provider;
}



    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
            .csrf(csrf -> csrf.disable())
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/auth/oauth2/success", "/error").permitAll()
                .requestMatchers(HttpMethod.GET, "/usuarios/{email}","/usuarios//**","/usuarios").permitAll()
                .requestMatchers(HttpMethod.POST,"/auth/login","/auth/verificar-codigo","/usuarios/registro", 
                "/auth/forgot-password","/auth/reset-password").permitAll()
                .requestMatchers(HttpMethod.DELETE,"/usuarios/{email}").permitAll()
                .requestMatchers(HttpMethod.PUT,"/usuarios/{email}").permitAll()
                .anyRequest().authenticated()
            )
            .oauth2Login(oauth -> oauth
            .defaultSuccessUrl("/auth/oauth2/success", true)
        )
            .userDetailsService(usuarioDetailsServiceservice)   // ⬅ usa el bean inyectado
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED));


        return http.build();
    }


   @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(List.of("http://localhost:4200"));
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("Content-Type", "Authorization"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }




}
