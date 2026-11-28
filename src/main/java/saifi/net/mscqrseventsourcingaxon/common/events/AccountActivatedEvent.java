package saifi.net.mscqrseventsourcingaxon.common.events;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import saifi.net.mscqrseventsourcingaxon.common.enums.AccountStatus;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class AccountActivatedEvent {
    private String accountId;
    private AccountStatus status;
}
