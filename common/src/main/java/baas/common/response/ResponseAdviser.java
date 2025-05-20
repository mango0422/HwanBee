package baas.common.response;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.http.server.ServletServerHttpResponse;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;
import org.springframework.web.util.ContentCachingRequestWrapper;

import static baas.common.consts.HwanBeeConsts.SwaggerPatterns;

@RestControllerAdvice
public class ResponseAdviser implements ResponseBodyAdvice<Object> {

    private static final String JWKS_PATH = "/.well-known/jwks.json";

    @Override
    public boolean supports(
            MethodParameter returnType, Class<? extends HttpMessageConverter<?>> converterType) {
        return true;
    }

    @Override
    public Object beforeBodyWrite(
            Object body,
            MethodParameter returnType,
            MediaType selectedContentType,
            Class<? extends HttpMessageConverter<?>> selectedConverterType,
            org.springframework.http.server.ServerHttpRequest request,
            org.springframework.http.server.ServerHttpResponse response) {

        HttpServletRequest servletRequest  = ((ServletServerHttpRequest) request).getServletRequest();
        HttpServletResponse servletResponse = ((ServletServerHttpResponse) response).getServletResponse();

        ContentCachingRequestWrapper wrapped = new ContentCachingRequestWrapper(servletRequest);

        String url = wrapped.getRequestURI();

        for (String swaggerPattern : SwaggerPatterns) {
            if (url.contains(swaggerPattern)) {
                return body;
            }
        }

        if (url.equals(JWKS_PATH)) {
            return body;
        }

        int status = servletResponse.getStatus();
        if (status >= 200 && status < 300) {
            return SuccessResponse.onSuccess(status, body);
        }

        return body;
    }
}
