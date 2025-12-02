package com.banking.core.controller;

import com.banking.core.config.TestSecurityConfig;
import com.banking.core.dto.CardApplicationDto;
import com.banking.core.entity.Card;
import com.banking.core.entity.CardStatus;
import com.banking.core.entity.CardType;
import com.banking.core.service.ICardService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CardController.class)
@Import(TestSecurityConfig.class)
class CardControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ICardService cardService;

    @Autowired
    private ObjectMapper objectMapper;

    private Card testCard;

    @BeforeEach
    void setUp() {
        testCard = Card.builder()
                .id(1L)
                .cardNumber("4000000000000000")
                .status(CardStatus.ACTIVE)
                .cardType(CardType.DEBIT_CLASSIC)
                .dailyWithdrawalLimit(new BigDecimal("2000.00"))
                .build();
    }

    @Test
    @DisplayName("Apply for card - success")
    void applyForCard_Success() throws Exception {
        CardApplicationDto dto = new CardApplicationDto();
        dto.setAccountId(1L);
        dto.setCardType(CardType.DEBIT_CLASSIC);
        dto.setPin("1234");

        when(cardService.issueCard(any(CardApplicationDto.class))).thenReturn(testCard);

        mockMvc.perform(post("/api/v1/cards/apply")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cardNumber").value("4000000000000000"))
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    @DisplayName("Freeze card - success")
    void freezeCard_Success() throws Exception {
        testCard.setStatus(CardStatus.FROZEN);
        when(cardService.freezeCard(anyLong())).thenReturn(testCard);

        mockMvc.perform(post("/api/v1/cards/1/freeze"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("FROZEN"));
    }
}
