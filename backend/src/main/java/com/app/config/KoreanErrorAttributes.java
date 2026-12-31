package com.app.config;

import java.util.Map;
import org.springframework.boot.web.error.ErrorAttributeOptions;
import org.springframework.boot.web.servlet.error.DefaultErrorAttributes;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.WebRequest;

/**
 * Boot 기본 오류 응답의 영어 문구(error: "Internal Server Error")를 뺀다.
 * 화면은 error 값이 없을 때 준비된 한국어 안내를 보여준다.
 */
@Component
public class KoreanErrorAttributes extends DefaultErrorAttributes {

    @Override
    public Map<String, Object> getErrorAttributes(WebRequest request, ErrorAttributeOptions options) {
        Map<String, Object> attributes = super.getErrorAttributes(request, options);
        attributes.remove("error");
        return attributes;
    }
}
