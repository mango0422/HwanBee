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
        ZoneId zone     = ZoneId.of("Asia/Seoul");
        LocalDate today = LocalDate.now(zone);

        // 최대 몇 일 전까지 뒤져볼지 (10일로 한정)
        for (int offset = 0; offset < 10; offset++) {
            LocalDate targetDate = today.minusDays(offset);
            String basDt        = targetDate.format(DateTimeFormatter.ofPattern("yyyyMMdd"));
            String selectDate   = targetDate.format(DateTimeFormatter.ofPattern("yyyy.MM.dd"));
            // 실제 "등록 시간"은 HTML에서 파싱하므로, 여기서는 미리 dateTime을 만들어 두지 않고,
            // 테이블에서 가져온 registrationTime을 그대로 사용합니다.

            // 폼 데이터 구성
            MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
            form.add("BAS_DT", basDt);
            form.add("DATE_TIME", selectDate + " 00:00:00");
            // DATE_TIME 필드는 서버 쪽에서 크게 중요하게 보지 않으므로, 시간은 00:00:00으로 넣어도 무방합니다.
            form.add("asfd", basDt);
            form.add("NAT_CODE", currency.getCode());
            form.add("SELECT_DATE_601_02", selectDate);
            form.add("SELECT_DATE_601_02Y", String.valueOf(targetDate.getYear()));
            form.add("SELECT_DATE_601_02M", String.format("%02d", targetDate.getMonthValue()));
            form.add("SELECT_DATE_601_02D", String.format("%02d", targetDate.getDayOfMonth()));

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
            // (만약 필요하다면) headers.set("User-Agent", "Mozilla/5.0");
            HttpEntity<MultiValueMap<String, String>> requestEntity = new HttpEntity<>(form, headers);

            ResponseEntity<String> response;
            try {
                response = restTemplate.postForEntity(exchangeUrl, requestEntity, String.class);
            } catch (RestClientException e) {
                throw new ExchangeErrorException(ExchangeErrorCode.EXCHANGE_PARSING_FAILED);
            }

            String html = response.getBody();
            if (html == null || html.isEmpty()) {
                throw new ExchangeErrorException(ExchangeErrorCode.EXCHANGE_RESULT_EMPTY);
            }

            Document doc = Jsoup.parse(html);
            // 예시에서는 <table class="tbl-type-1 mb10"> 에서 공시 정보를 뽑습니다.
            Element firstRow = doc.selectFirst("table.tbl-type-1 tbody tr");
            if (firstRow == null) {
                // 테이블 자체가 없다면 파싱 실패로 간주
                continue;
            }

            Elements tds = firstRow.select("td");
            if (tds.size() == 1) {
                // colspan=8인 안내문: "당일의 환율이 고시되지 않았습니다." 메시지가 온 경우
                String text = tds.get(0).text().trim();
                if (text.contains("당일의 환율이 고시되지 않았습니다")) {
                    // 아직 공시되지 않은 날이므로, offset을 증가시켜 하루 더 이전 날짜를 뒤져본다
                    continue;
                }
            }

            // 정상 데이터(row)가 들어왔을 때(td 개수 >= 8)
            if (tds.size() >= 8) {
                // tds.get(1): "등록시간"
                String registrationTime = tds.get(1).text().trim();
                // tds.get(7): "한국은행 기준율"(인덱스 7)
                String bankOfKoreaRate  = tds.get(7).text().trim();
                return new ExchangeRateResDto(registrationTime, bankOfKoreaRate);
            }

            // 그 외 케이스(예: td 개수는 2~7개 정도인데, 유효 데이터가 아닌 경우)는
            // 이전 날짜를 확인하도록 continue
        }

        // 10일 동안 모두 공시가 안 됐다면 예외 처리
        throw new ExchangeErrorException(ExchangeErrorCode.EXCHANGE_PARSING_FAILED);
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
                CurrencyCode.INR,
                CurrencyCode.VND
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
