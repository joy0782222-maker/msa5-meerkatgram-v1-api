package com.meerkatgram.v1.global.error;

import com.meerkatgram.v1.global.response.GlobalResponseDTO;
import com.meerkatgram.v1.global.error.constant.CustomErrorCode;
import com.meerkatgram.v1.global.error.custom.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.apache.tomcat.util.http.InvalidParameterException;
import org.springframework.dao.DataAccessException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {
    private ResponseEntity<GlobalResponseDTO<Void>> generateErrorResponse(CustomErrorCode customErrorCode) {
        return ResponseEntity
            .status(customErrorCode.getHttpStatus())
            .body(GlobalResponseDTO.error(customErrorCode));
    }

    /**
     * 미어켓그램의 커스텀 Exceptions 처리
     * @param e BusinessException
     */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<GlobalResponseDTO<Void>> handle(BusinessException e) {
        // 서버의 문제(5xx)는 운영 설정의 로그에도 남김
        if(e.getCustomErrorCode().getHttpStatus().is5xxServerError()) {
            log.error(e.getMessage(), e);
        } else {
            log.debug(e.getMessage(), e);
        }

        return this.generateErrorResponse(e.getCustomErrorCode());
    }

    // ------------------------------------
    // 이하 Spring에서 발생하는 Exceptions
    // ------------------------------------
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<GlobalResponseDTO<Void>> handle(AccessDeniedException e) {
        log.debug(CustomErrorCode.FORBIDDEN_ERROR.name(), e);
        // 현재 로그인한 사용자의 정보를 컨텍스트에서 확인
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        // 로그인하지 않은 익명 사용자가 접근한 경우 (인증 실패 - 401)
        if (authentication instanceof AnonymousAuthenticationToken) {
            return this.generateErrorResponse(CustomErrorCode.UNAUTHENTICATED_ERROR); // E02
        }

        // 로그인은 했으나 권한(Role)이 부족한 경우 (인가 실패 - 403)
        return this.generateErrorResponse(CustomErrorCode.FORBIDDEN_ERROR);
    }

    // 유효성 관련 핸들르리릴ㅇ (E21)
    @ExceptionHandler({
        // @RequestBody DTO 객체 내 유효송 체크 예외 발생했을때 사용
        MethodArgumentNotValidException.class,
        // @PathVariable @RequestParam에서 선언한 제약조건들을 위반했을떼 사용
        HandlerMethodValidationException.class,
        // 값의 타입이 맞지 않음 (예: 번호 자리에 문자)
        MethodArgumentTypeMismatchException.class,
        // Request Body가 엾거나 JSON형식이 잘못됐을때 사용
        HttpMessageNotReadableException.class,
        // 형식이 잘못된 multipart 요청에서 사용 (용량 초과는 별도 처리기)
        MultipartException.class,
        // 인코딩 깨짐, 파라미터 개수 초과
        InvalidParameterException.class
    })
    public ResponseEntity<GlobalResponseDTO<Void>> handleInvalidRequest(Exception e) {
        log.debug(CustomErrorCode.INVALID_PARAMETER_ERROR.name(), e);
        return this.generateErrorResponse(CustomErrorCode.INVALID_PARAMETER_ERROR);
    }

    // 지원하지 않는 HTTP 메서드
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<GlobalResponseDTO<Void>> handle(HttpRequestMethodNotSupportedException e) {
        log.debug(CustomErrorCode.METHOD_NOT_ALLOWED_ERROR.name(), e);
        return this.generateErrorResponse(CustomErrorCode.METHOD_NOT_ALLOWED_ERROR);
    }

    // 지원하지 않는 Content-Type
    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<GlobalResponseDTO<Void>> handle(HttpMediaTypeNotSupportedException e) {
        log.debug(CustomErrorCode.UNSUPPORTED_MEDIA_TYPE_ERROR.name(), e);
        return this.generateErrorResponse(CustomErrorCode.UNSUPPORTED_MEDIA_TYPE_ERROR);
    }

    // 업로드 허용 용량 초과
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<GlobalResponseDTO<Void>> handle(MaxUploadSizeExceededException e) {
        log.debug(CustomErrorCode.PAYLOAD_TOO_LARGE_ERROR.name(), e);
        return this.generateErrorResponse(CustomErrorCode.PAYLOAD_TOO_LARGE_ERROR);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<GlobalResponseDTO<Void>> handle(NoResourceFoundException e) {
        log.debug(CustomErrorCode.NOT_FOUND_ERROR.name(), e);
        return this.generateErrorResponse(CustomErrorCode.NOT_FOUND_ERROR);
    }

    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<GlobalResponseDTO<Void>> handle(DataAccessException e) {
        log.error("DB 에러", e);
        return this.generateErrorResponse(CustomErrorCode.DB_ERROR);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<GlobalResponseDTO<Void>> handle(Exception e) {
        log.error("시스템 에러", e);
        return this.generateErrorResponse(CustomErrorCode.SYSTEM_ERROR);
    }
}
