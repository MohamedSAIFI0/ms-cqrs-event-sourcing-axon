package saifi.net.mscqrseventsourcingaxon.common.events;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import saifi.net.mscqrseventsourcingaxon.common.enums.AccountStatus;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class AccountCreatedEvent {
    private String accountId;
    private double initialBalance;
    private AccountStatus status;
    private String currency;
}
