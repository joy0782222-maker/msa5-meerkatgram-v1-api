package com.meerkatgram.v1.global.cookie;

import com.meerkatgram.v1.global.cookie.config.CookieProperties;
import com.meerkatgram.v1.global.security.jwt.config.JwtProperties;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CookieManager {
    private final CookieProperties cookieProperties;
    private final JwtProperties jwtProperties;

    /**
     * 리프레시 토근 쿠기에 저장
     * @param refreshToken 지정할 리프레시 토큰
     */
    public void setRefreshTokenCookie(HttpServletResponse response, String refreshToken) {
        this.addCookie(
            response,
            cookieProperties.refreshTokenName(),
            refreshToken,
            jwtProperties.refreshTokenExpiry() / 1000,
            "/api/auth/reissue-token"
        );
    }

    /**
     * 쿠키를 설정하고 Response에 추가
     * @param name 명
     * @param value 값
     * @param maxAge 유효시간(s)
     * @param path 전송허가 Path
     */
    private void addCookie(HttpServletResponse response, String name, String value, int maxAge, String path) {
        Cookie cookie = new Cookie(name, value); // 해당 이름과 값으로 쿠키 인스턴스 생성
        cookie.setPath(path); // 쿠키를 설정한 path에서만 보내도록 하는 설정
        cookie.setSecure(cookieProperties.secure());
        cookie.setHttpOnly(true); // HTTP Only 설정
        cookie.setMaxAge(maxAge); // 쿠키 유효시간(f/s) 설정

        response.addCookie(cookie);
    }
}
