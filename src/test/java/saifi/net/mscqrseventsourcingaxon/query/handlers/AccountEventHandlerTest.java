package saifi.net.mscqrseventsourcingaxon.query.handlers;

import org.axonframework.eventhandling.GenericEventMessage;
import org.axonframework.queryhandling.QueryUpdateEmitter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import saifi.net.mscqrseventsourcingaxon.common.enums.AccountStatus;
import saifi.net.mscqrseventsourcingaxon.common.events.AccountActivatedEvent;
import saifi.net.mscqrseventsourcingaxon.common.events.AccountCreatedEvent;
import saifi.net.mscqrseventsourcingaxon.common.events.AccountCreditedEvent;
import saifi.net.mscqrseventsourcingaxon.common.events.AccountDebitedEvent;
import saifi.net.mscqrseventsourcingaxon.query.entities.Account;
import saifi.net.mscqrseventsourcingaxon.query.entities.AccountOperation;
import saifi.net.mscqrseventsourcingaxon.query.enums.OperationType;
import saifi.net.mscqrseventsourcingaxon.query.repositories.AccountOperationRepository;
import saifi.net.mscqrseventsourcingaxon.query.repositories.AccountRepository;

import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AccountEventHandlerTest {

    private AccountRepository accountRepository;
    private AccountOperationRepository operationRepository;
    private QueryUpdateEmitter queryUpdateEmitter;
    private AccountEventHandler eventHandler;

    @BeforeEach
    void setUp() {
        accountRepository = Mockito.mock(AccountRepository.class);
        operationRepository = Mockito.mock(AccountOperationRepository.class);
        queryUpdateEmitter = Mockito.mock(QueryUpdateEmitter.class);
        eventHandler = new AccountEventHandler(accountRepository, operationRepository, queryUpdateEmitter);
    }

    @Test
    void testOnAccountCreatedEvent() {
        AccountCreatedEvent event = new AccountCreatedEvent("acc-1", 1000.0, AccountStatus.CREATED, "USD");
        GenericEventMessage<AccountCreatedEvent> message = new GenericEventMessage<>(event);

        eventHandler.on(event, message);

        verify(accountRepository).save(any(Account.class));
    }

    @Test
    void testOnAccountActivatedEvent() {
        Account account = Account.builder().id("acc-1").status(AccountStatus.CREATED).balance(1000.0).build();
        when(accountRepository.findById("acc-1")).thenReturn(Optional.of(account));

        eventHandler.on(new AccountActivatedEvent("acc-1", AccountStatus.ACTIVATED));

        assertEquals(AccountStatus.ACTIVATED, account.getStatus());
        verify(accountRepository).save(account);
    }

    @Test
    void testOnAccountCreditedEvent() {
        Account account = Account.builder().id("acc-1").status(AccountStatus.ACTIVATED).balance(1000.0).build();
        when(accountRepository.findById("acc-1")).thenReturn(Optional.of(account));
        AccountOperation operation = AccountOperation.builder()
                .amount(200.0)
                .type(OperationType.CREDIT)
                .account(account)
                .build();
        when(operationRepository.save(any(AccountOperation.class))).thenReturn(operation);

        AccountCreditedEvent event = new AccountCreditedEvent("acc-1", 200.0, "USD");
        eventHandler.on(event, new GenericEventMessage<>(event));

        assertEquals(1200.0, account.getBalance());
        verify(accountRepository).save(account);
    }

    @Test
    void testOnAccountDebitedEvent() {
        Account account = Account.builder().id("acc-1").status(AccountStatus.ACTIVATED).balance(1000.0).build();
        when(accountRepository.findById("acc-1")).thenReturn(Optional.of(account));
        AccountOperation operation = AccountOperation.builder()
                .amount(300.0)
                .type(OperationType.DEBIT)
                .account(account)
                .build();
        when(operationRepository.save(any(AccountOperation.class))).thenReturn(operation);

        AccountDebitedEvent event = new AccountDebitedEvent("acc-1", 300.0, "USD");
        eventHandler.on(event, new GenericEventMessage<>(event));

        assertEquals(700.0, account.getBalance());
        verify(accountRepository).save(account);
    }
}
