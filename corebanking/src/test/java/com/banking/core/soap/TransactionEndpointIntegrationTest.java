package com.banking.core.soap;

import com.banking.core.service.IAccountService;
import com.banking.core.soap.model.DepositRequest;
import com.banking.core.soap.model.DepositResponse;
import com.banking.core.soap.model.WithdrawRequest;
import com.banking.core.soap.model.WithdrawResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TransactionEndpointIntegrationTest {

        @Mock
        private IAccountService accountService;

        @InjectMocks
        private TransactionEndpoint transactionEndpoint;

        @BeforeEach
        void setUp() {
                MockitoAnnotations.openMocks(this);
        }

        @Test
        void deposit_Success() {
                DepositRequest request = new DepositRequest();
                request.setIban("TN5998765432109876543210");
                request.setAmount(new BigDecimal("100.00"));

                when(accountService.deposit("TN5998765432109876543210", new BigDecimal("100.00")))
                                .thenReturn(new BigDecimal("100.00"));

                DepositResponse response = transactionEndpoint.deposit(request);

                assertNotNull(response);
                assertEquals(new BigDecimal("100.00"), response.getNewBalance());
                verify(accountService).deposit("TN5998765432109876543210", new BigDecimal("100.00"));
        }

        @Test
        void withdraw_Success() {
                WithdrawRequest request = new WithdrawRequest();
                request.setIban("TN5998765432109876543210");
                request.setAmount(new BigDecimal("50.00"));

                when(accountService.withdraw("TN5998765432109876543210", new BigDecimal("50.00")))
                                .thenReturn(new BigDecimal("50.00"));

                WithdrawResponse response = transactionEndpoint.withdraw(request);

                assertNotNull(response);
                assertEquals(new BigDecimal("50.00"), response.getNewBalance());
                verify(accountService).withdraw("TN5998765432109876543210", new BigDecimal("50.00"));
        }
}
