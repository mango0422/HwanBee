package baas.exchange.service;

import baas.exchange.dao.ExchangeRateRepository;
import baas.exchange.domain.ExchangeRate;
import baas.exchange.dto.ExchangeRateRequestDto;
import baas.exchange.dto.ExchangeRateResponse;
import baas.exchange.exim.EximClient;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import com.fasterxml.jackson.core.type.TypeReference;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ExchangeRateService {

    private final EximClient eximClient;
    private final ObjectMapper objectMapper = new ObjectMapper(); // 또는 생성자 주입으로 받기
    private final ExchangeRateRepository exchangeRateRepository;

    @Value("${exim.api.key}")
    private String apiKey;

    @Transactional
    public List<ExchangeRate> fetchAndSaveRates(ExchangeRateRequestDto requestDto) {
        LocalDate date = requestDto.dateOrToday();
        String formattedDate = date.format(DateTimeFormatter.ofPattern("yyyyMMdd"));

        String rawJson = eximClient.getEximData(apiKey, formattedDate, "AP01");

        List<ExchangeRateResponse> dtos;
        try {
            dtos = objectMapper.readValue(rawJson, new TypeReference<>() {});
        } catch (Exception e) {
            throw new RuntimeException("환율 JSON 파싱 실패", e);
        }

        if (dtos.isEmpty()) {
            throw new RuntimeException("환율 응답이 비어 있습니다.");
        }

        List<ExchangeRate> response = new ArrayList<>();
        for (ExchangeRateResponse exchangeRateResponse : dtos) {

            ExchangeRate exchangeRate = exchangeRateResponse.toEntity();
            exchangeRateRepository.save(exchangeRate);
            response.add(exchangeRate);
        }
        return response;
    }
}
