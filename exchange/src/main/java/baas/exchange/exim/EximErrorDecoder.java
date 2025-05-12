package baas.exchange.exim;

import baas.common.error.BaseRunTimeException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import feign.Response;
import feign.codec.ErrorDecoder;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.apache.commons.io.IOUtils;

import java.io.IOException;
import java.io.InputStream;
@RequiredArgsConstructor
public class EximErrorDecoder implements ErrorDecoder {

    private final ObjectMapper objectMapper;

    @Override
    public Exception decode(String methodKey, Response response) {
        try (InputStream inputStream = response.body().asInputStream()) {
            byte[] byteArray = IOUtils.toByteArray(inputStream);
            String responseBody = new String(byteArray);
            JsonNode jsonNode = objectMapper.readTree(responseBody);

            String error = jsonNode.path("error").asText(null);
            String errorDescription = jsonNode.path("error_description").asText(null);
            throw new BaseRunTimeException(error, errorDescription);
        } catch (IOException e) {
            throw new BaseRunTimeException("EXIM_ERROR", "EXIM API ERROR");
        }
    }
}