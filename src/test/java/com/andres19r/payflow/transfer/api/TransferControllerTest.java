package com.andres19r.payflow.transfer.api;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.andres19r.payflow.shared.domain.Currency;
import com.andres19r.payflow.shared.domain.Money;
import com.andres19r.payflow.transfer.application.TransferMoneyUseCase;
import com.andres19r.payflow.transfer.application.exception.WalletNotFoundException;
import com.andres19r.payflow.transfer.domain.Transfer;
import com.andres19r.payflow.wallet.domain.exception.CurrencyMismatchException;
import com.andres19r.payflow.wallet.domain.exception.InsufficientBalanceException;
import com.andres19r.payflow.wallet.domain.exception.WalletNotActiveException;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.UUID;

import tools.jackson.databind.ObjectMapper;

@WebMvcTest(TransferController.class)
public class TransferControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private TransferMoneyUseCase transferMoneyUseCase;

    @Test
    void shouldCreateTransferSuccessfully() throws Exception {
        UUID sourceWalletId = UUID.randomUUID();
        UUID destinationWalletId = UUID.randomUUID();
        Money amount = new Money(new BigDecimal("100.00"), Currency.BOB);

        Transfer transfer = new Transfer(UUID.randomUUID(), sourceWalletId, destinationWalletId, amount);

        when(transferMoneyUseCase.execute(sourceWalletId, destinationWalletId, amount)).thenReturn(transfer);

        CreateTransferRequest request =
                new CreateTransferRequest(sourceWalletId, destinationWalletId, amount.amount(),
                        amount.currency());
        mockMvc.perform(
                        post("/api/transfers")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request))
                )
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(transfer.getId().toString()))
                .andExpect(jsonPath("$.sourceWalletId").value(sourceWalletId.toString()))
                .andExpect(jsonPath("$.destinationWalletId").value(destinationWalletId.toString()))
                .andExpect(jsonPath("$.amount").value(100.00))
                .andExpect(jsonPath("$.currency").value(amount.currency().toString()));
        verify(transferMoneyUseCase).execute(sourceWalletId, destinationWalletId, amount);
    }

    @Test
    void shouldReturnBadRequestWhenAmountIsNull() throws Exception {
        UUID sourceWalletId = UUID.randomUUID();
        UUID destinationWalletId = UUID.randomUUID();

        CreateTransferRequest request =
                new CreateTransferRequest(sourceWalletId, destinationWalletId, null, Currency.BOB);
        mockMvc.perform(
                        post("/api/transfers")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request))
                )
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturnBadRequestWhenAmountIsZero() throws Exception {
        UUID sourceWalletId = UUID.randomUUID();
        UUID destinationWalletId = UUID.randomUUID();
        Money amount = new Money(BigDecimal.ZERO, Currency.BOB);

        when(transferMoneyUseCase.execute(
                sourceWalletId,
                destinationWalletId,
                amount))
                .thenThrow(new IllegalArgumentException("Transfer amount must be greater than zero"));

        CreateTransferRequest request =
                new CreateTransferRequest(sourceWalletId, destinationWalletId, amount.amount(), amount.currency());
        mockMvc.perform(
                        post("/api/transfers")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request))
                )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Transfer amount must be greater than zero"));
    }

    @Test
    void shouldReturnNotFoundWhenWalletDoesNotExist() throws Exception {
        UUID sourceWalletId = UUID.randomUUID();
        UUID destinationWalletId = UUID.randomUUID();
        Money amount = new Money(new BigDecimal("100.00"), Currency.BOB);

        when(transferMoneyUseCase.execute(
                eq(sourceWalletId),
                eq(destinationWalletId),
                any(Money.class)))
                .thenThrow(new WalletNotFoundException(sourceWalletId));

        CreateTransferRequest request =
                new CreateTransferRequest(sourceWalletId, destinationWalletId, amount.amount(),
                        amount.currency());
        mockMvc.perform(
                        post("/api/transfers")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request))
                )
                .andExpect(status().isNotFound());
        verify(transferMoneyUseCase).execute(sourceWalletId, destinationWalletId, amount);
    }

    @Test
    void shouldReturnConflictWhenBalanceIsInsufficient() throws Exception {
        UUID sourceWalletId = UUID.randomUUID();
        UUID destinationWalletId = UUID.randomUUID();
        Money amount = new Money(new BigDecimal("100.00"), Currency.BOB);

        when(transferMoneyUseCase.execute(
                eq(sourceWalletId),
                eq(destinationWalletId),
                any(Money.class)))
                .thenThrow(new InsufficientBalanceException("Insufficient balance"));

        CreateTransferRequest request =
                new CreateTransferRequest(sourceWalletId, destinationWalletId, amount.amount(),
                        amount.currency());
        mockMvc.perform(
                        post("/api/transfers")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request))
                )
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"))
                .andExpect(jsonPath("$.message").value("Insufficient balance"))
                .andExpect(jsonPath("$.path").value("/api/transfers"));
        verify(transferMoneyUseCase).execute(sourceWalletId, destinationWalletId, amount);
    }

    @Test
    void shouldReturnConflictWhenWalletIsNotActive() throws Exception {
        UUID sourceWalletId = UUID.randomUUID();
        UUID destinationWalletId = UUID.randomUUID();
        Money amount = new Money(new BigDecimal("100.00"), Currency.BOB);

        when(transferMoneyUseCase.execute(
                eq(sourceWalletId),
                eq(destinationWalletId),
                any(Money.class)))
                .thenThrow(new WalletNotActiveException("Source wallet is not active"));

        CreateTransferRequest request =
                new CreateTransferRequest(sourceWalletId, destinationWalletId, amount.amount(),
                        amount.currency());
        mockMvc.perform(
                        post("/api/transfers")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request))
                )
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"))
                .andExpect(jsonPath("$.message").value("Source wallet is not active"))
                .andExpect(jsonPath("$.path").value("/api/transfers"));
        verify(transferMoneyUseCase).execute(sourceWalletId, destinationWalletId, amount);
    }

    @Test
    void shouldReturnUnprocessableContentWhenCurrenciesMismatch() throws Exception {
        UUID sourceWalletId = UUID.randomUUID();
        UUID destinationWalletId = UUID.randomUUID();
        Money amount = new Money(new BigDecimal("100.00"), Currency.BOB);

        when(transferMoneyUseCase.execute(
                eq(sourceWalletId),
                eq(destinationWalletId),
                any(Money.class)))
                .thenThrow(new CurrencyMismatchException("Source and destination wallets have different currencies"));

        CreateTransferRequest request =
                new CreateTransferRequest(sourceWalletId, destinationWalletId, amount.amount(),
                        amount.currency());
        mockMvc.perform(
                        post("/api/transfers")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request))
                )
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.status").value(422))
                .andExpect(jsonPath("$.error").value("Unprocessable Content"))
                .andExpect(jsonPath("$.message").value("Source and destination wallets have different currencies"))
                .andExpect(jsonPath("$.path").value("/api/transfers"));
        verify(transferMoneyUseCase).execute(sourceWalletId, destinationWalletId, amount);
    }
}
