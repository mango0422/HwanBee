// src/test/java/baas/remittance/controller/RemittanceControllerTest.java
package baas.remittance.controller;

import baas.remittance.dto.RemittanceRequestDto;
import baas.remittance.entity.RemittanceTransaction;
import baas.remittance.service.RemittanceService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;

import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.beans.factory.annotation.Autowired;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(RemittanceController.class)
class RemittanceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RemittanceService remittanceService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createRemittance_shouldReturn201AndResponseBody() throws Exception {
        // given
        String txId = "tx-456";
        RemittanceRequestDto req = new RemittanceRequestDto(
                txId, "A1", "B2", 2000L,
                "KRW", "송금", "PIN", true
        );

        RemittanceTransaction saved = RemittanceTransaction.builder()
                .transactionId(txId)
                .build();
        when(remittanceService.createTransaction(any())).thenReturn(saved);

        // when & then
        mockMvc.perform(post("/api/remittance/api/v1/remittance")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.transactionId").value(txId))
                .andExpect(jsonPath("$.code").doesNotExist());
    }
}
