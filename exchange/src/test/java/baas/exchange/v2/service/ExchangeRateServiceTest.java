package baas.exchange.v2.service;

import baas.exchange.v2.dto.response.ExchangeRateResDto;
import baas.exchange.v2.exception.ExchangeErrorException;
import baas.exchange.v2.exception.ExchangeErrorCode;
import baas.accountdomain.entity.common.CurrencyCode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ExchangeRateServiceTest {

    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private ExchangeRateService exchangeRateService;


    @BeforeEach
    void setUp() {

        ReflectionTestUtils.setField(
                exchangeRateService,
                "exchangeUrl",
                "http://dummy-url"
        );
    }


    @Test
    @DisplayName("당일 환율이 존재하면 등록시간과 한국은행 기준율을 올바르게 파싱한다")
    void fetchLatest_Success() {
        //given
        LocalDate today = LocalDate.now(ZoneId.of("Asia/Seoul"));
        String selectDate = today.format(DateTimeFormatter.ofPattern("yyyy.MM.dd"));


        String validHtml =
                "<html><body>\n" +
                        "  <table class=\"tbl-type-1 mb10\">\n" +
                        "    <tbody>\n" +
                        "      <tr>\n" +
                        "        <td>1</td>\n" +
                        "        <td>12:34:56</td>\n" +
                        "        <td>935.00</td>\n" +
                        "        <td>930.00</td>\n" +
                        "        <td>940.00</td>\n" +
                        "        <td>925.00</td>\n" +
                        "        <td>938.00</td>\n" +
                        "        <td>937.50</td>\n" +
                        "      </tr>\n" +
                        "    </tbody>\n" +
                        "  </table>\n" +
                        "</body></html>";


        ResponseEntity<String> responseEntity =
                ResponseEntity.ok()
                        .header(HttpHeaders.CONTENT_TYPE, MediaType.TEXT_HTML_VALUE)
                        .body(validHtml);
        when(restTemplate.postForEntity(
                eq("http://dummy-url"),
                ArgumentMatchers.<LinkedMultiValueMap<String, String>>any(),
                eq(String.class))
        ).thenReturn(responseEntity);


        ExchangeRateResDto dto = exchangeRateService.fetchLatest(CurrencyCode.USD);

        //then
        assertEquals("12:34:56", dto.getRegisterationTime());
        assertEquals("937.50", dto.getBankOfKoreaRate());
    }


    @Test
    @DisplayName("당일 환율이 없으면 이전일 환율을 파싱해 온다")
    void fetchLatest_todayMissing_Success() {
        //given
        String missingHtml =
                "<html><body>\n" +
                        "  <table class=\"tbl-type-1 mb10\">\n" +
                        "    <tbody>\n" +
                        "      <tr>\n" +
                        "        <td colspan=\"8\" align=\"center\">당일의 환율이 고시되지 않았습니다.<br>잠시후 다시 거래하여 주시기 바랍니다.</td>\n" +
                        "      </tr>\n" +
                        "    </tbody>\n" +
                        "  </table>\n" +
                        "</body></html>";


        String prevDayHtml =
                "<html><body>\n" +
                        "  <table class=\"tbl-type-1 mb10\">\n" +
                        "    <tbody>\n" +
                        "      <tr>\n" +
                        "        <td>1</td>\n" +
                        "        <td>10:22:33</td>\n" +
                        "        <td>920.00</td>\n" +
                        "        <td>915.00</td>\n" +
                        "        <td>925.00</td>\n" +
                        "        <td>910.00</td>\n" +
                        "        <td>923.00</td>\n" +
                        "        <td>922.50</td>\n" +
                        "      </tr>\n" +
                        "    </tbody>\n" +
                        "  </table>\n" +
                        "</body></html>";

       ResponseEntity<String> respMissing = ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE, MediaType.TEXT_HTML_VALUE)
                .body(missingHtml);
       ResponseEntity<String> respPrevDay = ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE, MediaType.TEXT_HTML_VALUE)
                .body(prevDayHtml);

       when(restTemplate.postForEntity(
                eq("http://dummy-url"),
                ArgumentMatchers.<LinkedMultiValueMap<String, String>>any(),
                eq(String.class))
        ).thenReturn(respMissing, respPrevDay);

       //when
       ExchangeRateResDto dto = exchangeRateService.fetchLatest(CurrencyCode.JPY);

       //then
       assertEquals("10:22:33", dto.getRegisterationTime());
       assertEquals("922.50", dto.getBankOfKoreaRate());
    }


    @Test
    @DisplayName("10일 동안 환율이 없으면 ExchangeErrorException을 던진다")
    void fetchLatest_Failure() {
        //given
        String missingHtml =
                "<html><body>\n" +
                        "  <table class=\"tbl-type-1 mb10\">\n" +
                        "    <tbody>\n" +
                        "      <tr>\n" +
                        "        <td colspan=\"8\" align=\"center\">당일의 환율이 고시되지 않았습니다.<br>잠시후 다시 거래하여 주시기 바랍니다.</td>\n" +
                        "      </tr>\n" +
                        "    </tbody>\n" +
                        "  </table>\n" +
                        "</body></html>";

        ResponseEntity<String> respMissing = ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE, MediaType.TEXT_HTML_VALUE)
                .body(missingHtml);


        when(restTemplate.postForEntity(
                eq("http://dummy-url"),
                ArgumentMatchers.<LinkedMultiValueMap<String, String>>any(),
                eq(String.class))
        ).thenReturn(
                respMissing, respMissing, respMissing, respMissing, respMissing,
                respMissing, respMissing, respMissing, respMissing, respMissing
        );

       //then
        ExchangeErrorException ex = assertThrows(
                ExchangeErrorException.class,
                () -> exchangeRateService.fetchLatest(CurrencyCode.EUR)
        );
        
        assertEquals(ExchangeErrorCode.EXCHANGE_PARSING_FAILED, ex.getErrorCode());
    }
}
