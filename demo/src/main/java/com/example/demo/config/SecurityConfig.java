package com.example.demo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    // Шаг 3: Настройка кодировщика паролей
    // Используем BCryptPasswordEncoder для надежного шифрования
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Шаг 3: Настройка правил доступа
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // Отключаем CSRF для упрощения тестирования POST-запросов (например, через Postman)
                .csrf(csrf -> csrf.disable())

                .authorizeHttpRequests(auth -> auth
                        // Разрешаем всем доступ к регистрации
                        .requestMatchers("/register").permitAll()

                        // Доступ к админке только для роли ADMIN
                        // Spring автоматически добавит префикс ROLE_, поэтому проверяется ROLE_ADMIN
                        .requestMatchers("/admin/**").hasRole("ADMIN")

                        // Доступ к пользовательским эндпоинтам для USER и ADMIN
                        .requestMatchers("/user/**").hasAnyRole("USER", "ADMIN")

                        // Все остальные запросы требуют аутентификации
                        .anyRequest().authenticated()
                )

                // Включаем базовую аутентификацию (Basic Auth) для передачи логина/пароля в заголовках
                .httpBasic(Customizer.withDefaults())

                // Также включаем стандартную форму логина (опционально)
                .formLogin(Customizer.withDefaults());

        return http.build();
    }
}