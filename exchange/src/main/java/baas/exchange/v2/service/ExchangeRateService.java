package baas.exchange.v2.service;

import baas.accountdomain.entity.common.CurrencyCode;
import baas.exchange.v2.dto.response.ExchangeRateItemDto;
import baas.exchange.v2.dto.response.ExchangeRateResDto;
import baas.exchange.v2.exception.ExchangeErrorCode;
import baas.exchange.v2.exception.ExchangeErrorException;
import lombok.RequiredArgsConstructor;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ExchangeRateService {

    @Value("${woori.exchange.url}")
    private String exchangeUrl;

    private final RestTemplate restTemplate;

    /**
     * 단일 통화(CurrencyCode)의 최신 환율 정보를 조회
     */
    public ExchangeRateResDto fetchLatest(CurrencyCode currency) {
        String url = this.exchangeUrl;

        ZoneId zone       = ZoneId.of("Asia/Seoul");
        LocalDate today   = LocalDate.now(zone);
        LocalTime nowTime = LocalTime.now(zone);

        String basDt      = today.format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String selectDate = today.format(DateTimeFormatter.ofPattern("yyyy.MM.dd"));
        String dateTime   = selectDate + " " +
                nowTime.format(DateTimeFormatter.ofPattern("H:mm:ss"));

        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("BAS_DT", basDt);
        form.add("DATE_TIME", dateTime);
        form.add("asfd", basDt);
        form.add("NAT_CODE", currency.getCode());
        form.add("SELECT_DATE_601_02", selectDate);
        form.add("SELECT_DATE_601_02Y", String.valueOf(today.getYear()));
        form.add("SELECT_DATE_601_02M", String.format("%02d", today.getMonthValue()));
        form.add("SELECT_DATE_601_02D", String.format("%02d", today.getDayOfMonth()));

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        HttpEntity<MultiValueMap<String, String>> requestEntity =
                new HttpEntity<>(form, headers);

        ResponseEntity<String> response;
        try {
            response = restTemplate.postForEntity(url, requestEntity, String.class);
        } catch (RestClientException e) {
            throw new ExchangeErrorException(ExchangeErrorCode.EXCHANGE_PARSING_FAILED);
        }

        String html = response.getBody();
        if (html == null || html.isEmpty()) {
            throw new ExchangeErrorException(ExchangeErrorCode.EXCHANGE_RESULT_EMPTY);
        }

        Document doc = Jsoup.parse(html);
        Element firstRow = doc.selectFirst("table.tbl-type-1 tbody tr");
        if (firstRow == null) {
            throw new ExchangeErrorException(ExchangeErrorCode.EXCHANGE_PARSING_FAILED);
        }

        Elements tds = firstRow.select("td");
        if (tds.size() < 8) {
            throw new ExchangeErrorException(ExchangeErrorCode.EXCHANGE_PARSING_FAILED);
        }

        String registrationTime = tds.get(1).text().trim();
        String bankOfKoreaRate  = tds.get(7).text().trim();

        return new ExchangeRateResDto(registrationTime, bankOfKoreaRate);
    }

    /**
     * USD, JPY, EUR, CNY, INR 5개 통화를 Builder 패턴을 이용해 List로 반환
     */
    public List<ExchangeRateItemDto> fetchAll() {
        List<CurrencyCode> currencies = List.of(
                CurrencyCode.USD,
                CurrencyCode.JPY,
                CurrencyCode.EUR,
                CurrencyCode.CNY,
                CurrencyCode.INR
        );

        List<ExchangeRateItemDto> result = new ArrayList<>();
        for (CurrencyCode code : currencies) {
            ExchangeRateResDto singleDto = fetchLatest(code);

            // Builder 패턴으로 ExchangeRateItemDto 생성
            ExchangeRateItemDto item = ExchangeRateItemDto.builder()
                    .currency(code.getCode())
                    .registrationTime(singleDto.getRegisterationTime())
                    .bankOfKoreaRate(singleDto.getBankOfKoreaRate())
                    .build();

            result.add(item);
        }
        return result;
    }
}
