package com.meerkatgram.v1.global.security.config;

import com.meerkatgram.v1.global.security.filter.JwtAuthenticationFilter;
import com.meerkatgram.v1.global.security.jwt.JwtProvider;
import com.meerkatgram.v1.global.security.jwt.config.JwtProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

@Configuration // spring boot가 `@Bean`메서드를 자동관리하고 의존성 주입할수 잇도록 지정하는 클레스 레벨의 어노테이션
@EnableWebSecurity // 해당 클래스를 spring Security로 등록해 사용
@EnableMethodSecurity // 메서드 레벨 권한 제어 활성화
public class SecurityConfiguration {
    @Bean // 메소드의 반환하는 객체를 sb가 bean으로 등록해 자동관리
    public SecurityFilterChain filterChain(HttpSecurity httpSecurity, JwtProvider jwtProvider, JwtProperties jwtProperties, ObjectMapper objectMapper) {
        return httpSecurity
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)) // 세션 비활성화
            .httpBasic(AbstractHttpConfigurer::disable) // 화면 생셩기능 비활성화
            .formLogin(AbstractHttpConfigurer::disable) // 폼 로그인 기능 비활성화
            .logout(AbstractHttpConfigurer::disable) // 기본 로그아웃 기능 비화ㅗ서얼댜
            .csrf(AbstractHttpConfigurer::disable) // CSRF 토큰인증 비활성로ㅜㅏ
            .cors(Customizer.withDefaults()) // `corsConfigurationSource()` Bean을 적용

            // 컨트롤러에 도착하기 전에 Access Token 확인 필터를 실행
            .addFilterBefore(
                new JwtAuthenticationFilter(jwtProvider, jwtProperties, objectMapper), // 실행할 필터 인스턴스
                UsernamePasswordAuthenticationFilter.class // 해당 필터에서 생성한 인증 정보 객체의 리터럴
            )
            .authorizeHttpRequests(request -> request.anyRequest().permitAll()) // 인증 여부와 무관하게 모든 요청 통과
            .build();
    }

    /**
     * CORS 설정
     * - Cross Origin에서 브라우저와 서버가 통신을 할때 브라우저에서 발생하는 에러
     * - 허용할 화면 주소는 `Application.yaml`에 `cors.allowed-origins`에 설정
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource(CorsProperties corsProperties) {
        CorsConfiguration configuration = new CorsConfiguration();
        // Cross Origin 요청을 허용할 도메인(Origin) 목록 설정
        configuration.setAllowedOrigins(corsProperties.allowedOrigins());
        // 허용할 http Method 목록 설정 (`OPTIONS`는 Preflight 요청을 위해 추가 필수)
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        // 허용할 Http Header 목록 설정
        configuration.setAllowedHeaders(List.of("*"));
        // Credential 정보(Cookie, Authorization 헤더 등등) 허용 설정
        configuration.setAllowCredentials(true);

        // URL 패턴별 CORS 설정을 맵핑할 Source 객체 생성
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        // 어플리케이션의 모든 경로에 대해 CORS 정책 적용
        source.registerCorsConfiguration("/**", configuration);

        return source;
    }
}
