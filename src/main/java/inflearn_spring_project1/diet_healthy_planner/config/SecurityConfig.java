package inflearn_spring_project1.diet_healthy_planner.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Spring Security 설정 - 수정된 버전
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {
    
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
    
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)
            .headers(headers -> headers.frameOptions(HeadersConfigurer.FrameOptionsConfig::sameOrigin))
            .authorizeHttpRequests(auth -> auth
                // 인증 없이 접근 가능한 경로 - 확장
                .requestMatchers("/", "/index.html", "/login.html", "/dashboard.html").permitAll()
                .requestMatchers("/login", "/register", "/dashboard").permitAll()
                
                // API 엔드포인트들
                .requestMatchers("/api/users/register", "/api/users/login", "/api/users/logout").permitAll()
                .requestMatchers("/api/foods/**").permitAll() // 음식 관련 API는 모두 허용
                .requestMatchers("/api/test/**", "/test").permitAll()
                .requestMatchers("/api/health/**").permitAll()
                .requestMatchers("/api/reports/**").permitAll() // 리포트 API 추가
                
                // 정적 리소스
                .requestMatchers("/css/**", "/js/**", "/images/**", "/static/**").permitAll()
                .requestMatchers("/error").permitAll()
                
                // 인증된 사용자만 접근 가능한 API
                .requestMatchers("/api/users/profile", "/api/users/me").authenticated()
                .requestMatchers("/api/meals/**").authenticated()
                .requestMatchers("/api/dashboard/**").authenticated()
                
                // 기타 모든 요청은 허용 (개발 단계용)
                .anyRequest().permitAll()
            )
            .sessionManagement(session -> session
                .maximumSessions(1)
                .maxSessionsPreventsLogin(false)
            );
            
        return http.build();
    }
}
