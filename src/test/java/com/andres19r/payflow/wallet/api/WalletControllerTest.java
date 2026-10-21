package com.andres19r.payflow.wallet.api;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.andres19r.payflow.transfer.application.exception.WalletNotFoundException;
import com.andres19r.payflow.wallet.application.CreateWalletUseCase;
import com.andres19r.payflow.wallet.application.GetWalletByIdUseCase;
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

    @MockitoBean
    private GetWalletByIdUseCase getWalletByIdUseCase;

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

    @Test
    void shouldReturnWalletWhenFound() throws Exception {
        UUID walletId = UUID.randomUUID();
        UUID customerId = UUID.randomUUID();

        Wallet wallet = new Wallet(walletId, customerId);

        when(getWalletByIdUseCase.execute(walletId)).thenReturn(wallet);

        mockMvc.perform(
                        get("/api/wallets/{id}", walletId)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(walletId.toString()))
                .andExpect(jsonPath("$.customerId").value(customerId.toString()))
                .andExpect(jsonPath("$.balance").value(0))
                .andExpect(jsonPath("$.currency").value("BOB"))
                .andExpect(jsonPath("$.status").value("ACTIVE"));
        verify(getWalletByIdUseCase).execute(walletId);
    }

    @Test
    void shouldReturnNotFoundWhenWalletDoesNotExist() throws Exception {
        UUID walletId = UUID.randomUUID();

        when(getWalletByIdUseCase.execute(walletId)).thenThrow(new WalletNotFoundException(walletId));

        mockMvc.perform(
                        get("/api/wallets/{id}", walletId)
                )
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Wallet not found with ID: " + walletId))
                .andExpect(jsonPath("$.path").value("/api/wallets/" + walletId));
        verify(getWalletByIdUseCase).execute(walletId);
    }
}
