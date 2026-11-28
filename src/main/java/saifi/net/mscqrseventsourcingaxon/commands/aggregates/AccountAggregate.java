package saifi.net.mscqrseventsourcingaxon.commands.aggregates;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;
import saifi.net.mscqrseventsourcingaxon.commands.commands.AddAccountCommand;
import saifi.net.mscqrseventsourcingaxon.commands.commands.CreditAccountCommand;
import saifi.net.mscqrseventsourcingaxon.commands.commands.DebitAccountCommand;
import saifi.net.mscqrseventsourcingaxon.commands.commands.UpdateAccountStatusCommand;
import saifi.net.mscqrseventsourcingaxon.common.enums.AccountStatus;
import saifi.net.mscqrseventsourcingaxon.common.events.AccountActivatedEvent;
import saifi.net.mscqrseventsourcingaxon.common.events.AccountCreatedEvent;
import saifi.net.mscqrseventsourcingaxon.common.events.AccountCreditedEvent;
import saifi.net.mscqrseventsourcingaxon.common.events.AccountDebitedEvent;
import saifi.net.mscqrseventsourcingaxon.common.events.AccountStatusUpdatedEvent;

@Aggregate
@Slf4j
@Getter
public class AccountAggregate {

    @AggregateIdentifier
    private String accountId;
    private double balance;
    private AccountStatus status;

    public AccountAggregate() {
        // Required by Axon
    }

    // --- Decision Function: AddAccount ---
    @CommandHandler
    public AccountAggregate(AddAccountCommand command) {
        log.info("AddAccountCommand received for account: {}", command.getId());
        if (command.getInitialBalance() <= 0) {
            throw new IllegalArgumentException("Balance must be positive");
        }
        AggregateLifecycle.apply(new AccountCreatedEvent(
                command.getId(),
                command.getInitialBalance(),
                AccountStatus.CREATED,
                command.getCurrency()
        ));
        AggregateLifecycle.apply(new AccountActivatedEvent(
                command.getId(),
                AccountStatus.ACTIVATED
        ));
    }

    // --- Evolution Function: AccountCreatedEvent ---
    @EventSourcingHandler
    public void on(AccountCreatedEvent event) {
        log.info("AccountCreatedEvent occurred for account: {}", event.getAccountId());
        this.accountId = event.getAccountId();
        this.balance = event.getInitialBalance();
        this.status = event.getStatus();
    }

    // --- Evolution Function: AccountActivatedEvent ---
    @EventSourcingHandler
    public void on(AccountActivatedEvent event) {
        log.info("AccountActivatedEvent occurred for account: {}", event.getAccountId());
        this.accountId = event.getAccountId();
        this.status = event.getStatus();
    }

    // --- Decision Function: CreditAccount ---
    @CommandHandler
    public void handle(CreditAccountCommand command) {
        log.info("CreditAccountCommand received for account: {}", command.getId());
        if (!AccountStatus.ACTIVATED.equals(this.status)) {
            throw new RuntimeException("Account " + accountId + " is not activated");
        }
        if (command.getAmount() <= 0) {
            throw new IllegalArgumentException("Amount should be positive");
        }
        AggregateLifecycle.apply(new AccountCreditedEvent(
                command.getId(),
                command.getAmount(),
                command.getCurrency()
        ));
    }

    // --- Evolution Function: AccountCreditedEvent ---
    @EventSourcingHandler
    public void on(AccountCreditedEvent event) {
        log.info("AccountCreditedEvent occurred for account: {}", event.getAccountId());
        this.balance += event.getAmount();
    }

    // --- Decision Function: DebitAccount ---
    @CommandHandler
    public void handle(DebitAccountCommand command) {
        log.info("DebitAccountCommand received for account: {}", command.getId());
        if (!AccountStatus.ACTIVATED.equals(this.status)) {
            throw new RuntimeException("Account " + accountId + " is not activated");
        }
        if (this.balance < command.getAmount()) {
            throw new RuntimeException("Balance not sufficient Exception");
        }
        if (command.getAmount() <= 0) {
            throw new IllegalArgumentException("Amount should be positive");
        }
        AggregateLifecycle.apply(new AccountDebitedEvent(
                command.getId(),
                command.getAmount(),
                command.getCurrency()
        ));
    }

    // --- Evolution Function: AccountDebitedEvent ---
    @EventSourcingHandler
    public void on(AccountDebitedEvent event) {
        log.info("AccountDebitedEvent occurred for account: {}", event.getAccountId());
        this.balance -= event.getAmount();
    }

    // --- Decision Function: UpdateAccountStatus ---
    @CommandHandler
    public void handle(UpdateAccountStatusCommand command) {
        log.info("UpdateAccountStatusCommand received for account: {}", command.getId());
        if (this.status != null && this.status.equals(command.getStatus())) {
            throw new RuntimeException("This account is already in " + command.getStatus() + " status");
        }
        AggregateLifecycle.apply(new AccountStatusUpdatedEvent(
                command.getId(),
                command.getStatus()
        ));
    }

    // --- Evolution Function: AccountStatusUpdatedEvent ---
    @EventSourcingHandler
    public void on(AccountStatusUpdatedEvent event) {
        log.info("AccountStatusUpdatedEvent occurred for account: {}", event.getAccountId());
        this.status = event.getStatus();
    }
}
