package com.andres19r.payflow.wallet.api;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.andres19r.payflow.wallet.application.CreateWalletUseCase;
import com.andres19r.payflow.wallet.domain.Wallet;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import tools.jackson.databind.ObjectMapper;

@WebMvcTest(WalletController.class)
public class WalletControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private CreateWalletUseCase createWalletUseCase;

    @Test
    void shouldCreateWallet() throws Exception {
        UUID walletId = UUID.randomUUID();
        UUID customerId = UUID.randomUUID();

        Wallet wallet = new Wallet(walletId, customerId);

        when(createWalletUseCase.execute(customerId)).thenReturn(wallet);

        CreateWalletRequest request = new CreateWalletRequest(customerId);
        mockMvc.perform(
                        post("/api/wallets")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request))
                )
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(walletId.toString()))
                .andExpect(jsonPath("$.customerId").value(customerId.toString()))
                .andExpect(jsonPath("$.balance").value(0))
                .andExpect(jsonPath("$.currency").value("BOB"))
                .andExpect(jsonPath("$.status").value("ACTIVE"));
        verify(createWalletUseCase).execute(customerId);
    }

    @Test
    void shouldReturnBadRequestWhenCustomerIdIsNull() throws Exception {
        CreateWalletRequest request = new CreateWalletRequest(null);

        mockMvc.perform(
                        post("/api/wallets")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request))
                )
                .andExpect(status().isBadRequest());
        verifyNoInteractions(createWalletUseCase);
    }
}
