package com.meerkatgram.v1.global.error;

import com.meerkatgram.v1.global.error.constant.CustomErrorCode;
import com.meerkatgram.v1.global.response.GlobalResponseDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.multipart.MultipartException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {
    private final ResponseEntityExceptionHandler responseEntityExceptionHandler;

    public GlobalExceptionHandler(ResponseEntityExceptionHandler responseEntityExceptionHandler) {
        this.responseEntityExceptionHandler = responseEntityExceptionHandler;
    }

    // 유효성 관련 핸들르리릴ㅇ
    @ExceptionHandler({
        // @RequestBody DTO 객체 내 유효송 체크 예외 발생했을때 사용
        MethodArgumentNotValidException.class,
        // @PathVariable @RequestParam에서 선언한 제약조건들을 위반했을떼 사용
        HandlerMethodValidationException.class,

        // Request Body가 엾거나 JSON형식이 잘못됐을때 사용
        HttpMessageNotReadableException.class,
        // 형식이 잘못된 multipart 요청에서 사용
        MultipartException.class,
        // 인코딩 깨짐, 파라미터 개수 초과
        org.apache.tomcat.util.http.InvalidParameterException.class
    })
    public ResponseEntity<GlobalResponseDTO<Void>> handle(Exception e) {
        log.debug(CustomErrorCode.INVALID_PARAMETER_ERROR.name(),e);

        return ResponseEntity
            .status(CustomErrorCode.INVALID_PARAMETER_ERROR.getHttpStatus())
            .body(GlobalResponseDTO.error(CustomErrorCode.INVALID_PARAMETER_ERROR));
    }
}
