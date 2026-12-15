package com.meerkatgram.v1.global.security.config;

import com.meerkatgram.v1.global.security.filter.JwtAuthenticationFilter;
import com.meerkatgram.v1.global.security.jwt.JwtProvider;
import com.meerkatgram.v1.global.security.jwt.config.JwtProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import tools.jackson.databind.ObjectMapper;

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
            // 컨트롤러에 도착하기 전에 Access Token 확인 필터를 실행
            .addFilterBefore(
                new JwtAuthenticationFilter(jwtProvider, jwtProperties, objectMapper), // 실행할 필터 인스턴스
                UsernamePasswordAuthenticationFilter.class // 해당 필터에서 생성한 인증 정보 객체의 리터럴
            )
            .authorizeHttpRequests(request -> request.anyRequest().permitAll()) // 인증 여부와 무관하게 모든 요청 통과
            .build();
    }
}
