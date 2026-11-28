package saifi.net.mscqrseventsourcingaxon.query.handlers;

import lombok.extern.slf4j.Slf4j;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.EventMessage;
import org.axonframework.queryhandling.QueryUpdateEmitter;
import org.springframework.stereotype.Service;
import saifi.net.mscqrseventsourcingaxon.common.events.AccountActivatedEvent;
import saifi.net.mscqrseventsourcingaxon.common.events.AccountCreatedEvent;
import saifi.net.mscqrseventsourcingaxon.common.events.AccountCreditedEvent;
import saifi.net.mscqrseventsourcingaxon.common.events.AccountDebitedEvent;
import saifi.net.mscqrseventsourcingaxon.common.events.AccountStatusUpdatedEvent;
import saifi.net.mscqrseventsourcingaxon.query.entities.Account;
import saifi.net.mscqrseventsourcingaxon.query.entities.AccountOperation;
import saifi.net.mscqrseventsourcingaxon.query.enums.OperationType;
import saifi.net.mscqrseventsourcingaxon.query.queries.WatchEventQuery;
import saifi.net.mscqrseventsourcingaxon.query.repositories.AccountOperationRepository;
import saifi.net.mscqrseventsourcingaxon.query.repositories.AccountRepository;

@Service
@Slf4j
public class AccountEventHandler {

    private final AccountRepository accountRepository;
    private final AccountOperationRepository operationRepository;
    private final QueryUpdateEmitter queryUpdateEmitter;

    public AccountEventHandler(AccountRepository accountRepository,
                               AccountOperationRepository operationRepository,
                               QueryUpdateEmitter queryUpdateEmitter) {
        this.accountRepository = accountRepository;
        this.operationRepository = operationRepository;
        this.queryUpdateEmitter = queryUpdateEmitter;
    }

    @EventHandler
    public void on(AccountCreatedEvent event, EventMessage<?> eventMessage) {
        log.info("Query side : AccountCreatedEvent received for account: {}", event.getAccountId());
        Account account = Account.builder()
                .id(event.getAccountId())
                .balance(event.getInitialBalance())
                .status(event.getStatus())
                .createdAt(eventMessage.getTimestamp())
                .currency(event.getCurrency())
                .build();
        accountRepository.save(account);
    }

    @EventHandler
    public void on(AccountActivatedEvent event) {
        log.info("Query side : AccountActivatedEvent received for account: {}", event.getAccountId());
        accountRepository.findById(event.getAccountId()).ifPresent(account -> {
            account.setStatus(event.getStatus());
            accountRepository.save(account);
        });
    }

    @EventHandler
    public void on(AccountStatusUpdatedEvent event) {
        log.info("Query side : AccountStatusUpdatedEvent received for account: {}", event.getAccountId());
        accountRepository.findById(event.getAccountId()).ifPresent(account -> {
            account.setStatus(event.getStatus());
            accountRepository.save(account);
        });
    }

    @EventHandler
    public void on(AccountDebitedEvent event, EventMessage<?> eventMessage) {
        log.info("Query side : AccountDebitedEvent received for account: {}", event.getAccountId());
        accountRepository.findById(event.getAccountId()).ifPresent(account -> {
            AccountOperation accountOperation = AccountOperation.builder()
                    .amount(event.getAmount())
                    .timestamp(eventMessage.getTimestamp())
                    .type(OperationType.DEBIT)
                    .currency(event.getCurrency())
                    .account(account)
                    .build();
            AccountOperation savedOperation = operationRepository.save(accountOperation);
            account.setBalance(account.getBalance() - savedOperation.getAmount());
            accountRepository.save(account);

            queryUpdateEmitter.emit(WatchEventQuery.class,
                    query -> query.getAccountId() != null && query.getAccountId().equals(event.getAccountId()),
                    savedOperation);
        });
    }

    @EventHandler
    public void on(AccountCreditedEvent event, EventMessage<?> eventMessage) {
        log.info("Query side : AccountCreditedEvent received for account: {}", event.getAccountId());
        accountRepository.findById(event.getAccountId()).ifPresent(account -> {
            AccountOperation accountOperation = AccountOperation.builder()
                    .amount(event.getAmount())
                    .timestamp(eventMessage.getTimestamp())
                    .type(OperationType.CREDIT)
                    .currency(event.getCurrency())
                    .account(account)
                    .build();
            AccountOperation savedOperation = operationRepository.save(accountOperation);
            account.setBalance(account.getBalance() + savedOperation.getAmount());
            accountRepository.save(account);

            queryUpdateEmitter.emit(WatchEventQuery.class,
                    query -> query.getAccountId() != null && query.getAccountId().equals(event.getAccountId()),
                    savedOperation);
        });
    }
}
