package com.predictionmarket.config;

import com.predictionmarket.security.JwtAuthFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(cors -> {})
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // Public: SPA (React) + API
                        .requestMatchers("/", "/index.html", "/assets/**").permitAll()
                        .requestMatchers("/markets", "/markets/**", "/login", "/register", "/leaderboard", "/my-bets", "/profile", "/transactions", "/create-market").permitAll()
                        .requestMatchers("/api/auth/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/markets/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/statuses/**").permitAll()
                        .requestMatchers("/api/users/leaderboard", "/api/users/*/profile").permitAll()
                        // User
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, "/api/bets")).hasRole("USER")
                        .requestMatchers("/api/bets/my", "/api/bets/market/**").hasRole("USER")
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, "/api/markets")).hasRole("USER")
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, "/api/users/me")).hasRole("USER")
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PUT, "/api/users/me")).hasRole("USER")
                        .requestMatchers("/api/transactions/my").hasRole("USER")
                        .requestMatchers("/api/chat/**").hasRole("USER")
                        .requestMatchers("/api/statuses/**").hasRole("USER")
                        // Admin
                        .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PUT, "/api/markets/*/resolve")).hasRole("ADMIN")
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")
                        .anyRequest().authenticated()
                )
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
