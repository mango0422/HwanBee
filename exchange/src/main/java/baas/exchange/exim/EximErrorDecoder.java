package baas.exchange.exim;

import baas.common.error.BaseRunTimeException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import feign.Response;
import feign.codec.ErrorDecoder;
import lombok.SneakyThrows;
import org.apache.commons.io.IOUtils;

import java.io.InputStream;

public class EximErrorDecoder implements ErrorDecoder {
    @Override
    @SneakyThrows
    public Exception decode(String methodKey, Response response) {
        InputStream inputStream = response.body().asInputStream();
        byte[] byteArray = IOUtils.toByteArray(inputStream);
        String responseBody = new String(byteArray);
        ObjectMapper objectMapper = new ObjectMapper();
        JsonNode jsonNode = objectMapper.readTree(responseBody);

        String error = jsonNode.get("error") == null ? null : jsonNode.get("error").asText();
        String errorDescription =
                jsonNode.get("error_description") == null
                        ? null
                        : jsonNode.get("error_description").asText();
        throw new BaseRunTimeException(error, errorDescription);
    }
}
