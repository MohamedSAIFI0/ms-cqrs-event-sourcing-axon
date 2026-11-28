package saifi.net.mscqrseventsourcingaxon.commands.aggregates;

import org.axonframework.test.aggregate.AggregateTestFixture;
import org.axonframework.test.aggregate.FixtureConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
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

import java.util.UUID;

class AccountAggregateTest {

    private FixtureConfiguration<AccountAggregate> fixture;

    @BeforeEach
    void setUp() {
        fixture = new AggregateTestFixture<>(AccountAggregate.class);
    }

    @Test
    void testAddAccountSuccess() {
        String id = UUID.randomUUID().toString();
        fixture.givenNoPriorActivity()
                .when(new AddAccountCommand(id, 1000.0, "USD"))
                .expectSuccessfulHandlerExecution()
                .expectEvents(
                        new AccountCreatedEvent(id, 1000.0, AccountStatus.CREATED, "USD"),
                        new AccountActivatedEvent(id, AccountStatus.ACTIVATED)
                );
    }

    @Test
    void testAddAccountNegativeBalanceFails() {
        String id = UUID.randomUUID().toString();
        fixture.givenNoPriorActivity()
                .when(new AddAccountCommand(id, -100.0, "USD"))
                .expectException(IllegalArgumentException.class);
    }

    @Test
    void testCreditAccountSuccess() {
        String id = UUID.randomUUID().toString();
        fixture.given(
                new AccountCreatedEvent(id, 1000.0, AccountStatus.CREATED, "USD"),
                new AccountActivatedEvent(id, AccountStatus.ACTIVATED)
        )
                .when(new CreditAccountCommand(id, 500.0, "USD"))
                .expectSuccessfulHandlerExecution()
                .expectEvents(new AccountCreditedEvent(id, 500.0, "USD"));
    }

    @Test
    void testCreditAccountWhenNotActivatedFails() {
        String id = UUID.randomUUID().toString();
        fixture.given(
                new AccountCreatedEvent(id, 1000.0, AccountStatus.CREATED, "USD")
        )
                .when(new CreditAccountCommand(id, 500.0, "USD"))
                .expectException(RuntimeException.class);
    }

    @Test
    void testDebitAccountSuccess() {
        String id = UUID.randomUUID().toString();
        fixture.given(
                new AccountCreatedEvent(id, 1000.0, AccountStatus.CREATED, "USD"),
                new AccountActivatedEvent(id, AccountStatus.ACTIVATED)
        )
                .when(new DebitAccountCommand(id, 400.0, "USD"))
                .expectSuccessfulHandlerExecution()
                .expectEvents(new AccountDebitedEvent(id, 400.0, "USD"));
    }

    @Test
    void testDebitAccountInsufficientBalanceFails() {
        String id = UUID.randomUUID().toString();
        fixture.given(
                new AccountCreatedEvent(id, 100.0, AccountStatus.CREATED, "USD"),
                new AccountActivatedEvent(id, AccountStatus.ACTIVATED)
        )
                .when(new DebitAccountCommand(id, 500.0, "USD"))
                .expectException(RuntimeException.class);
    }

    @Test
    void testUpdateStatusSuccess() {
        String id = UUID.randomUUID().toString();
        fixture.given(
                new AccountCreatedEvent(id, 1000.0, AccountStatus.CREATED, "USD"),
                new AccountActivatedEvent(id, AccountStatus.ACTIVATED)
        )
                .when(new UpdateAccountStatusCommand(id, AccountStatus.SUSPENDED))
                .expectSuccessfulHandlerExecution()
                .expectEvents(new AccountStatusUpdatedEvent(id, AccountStatus.SUSPENDED));
    }

    @Test
    void testUpdateStatusToSameStatusFails() {
        String id = UUID.randomUUID().toString();
        fixture.given(
                new AccountCreatedEvent(id, 1000.0, AccountStatus.CREATED, "USD"),
                new AccountActivatedEvent(id, AccountStatus.ACTIVATED)
        )
                .when(new UpdateAccountStatusCommand(id, AccountStatus.ACTIVATED))
                .expectException(RuntimeException.class);
    }
}
