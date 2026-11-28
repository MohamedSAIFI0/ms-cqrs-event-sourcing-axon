package saifi.net.mscqrseventsourcingaxon.commands.commands;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.axonframework.modelling.command.TargetAggregateIdentifier;
import saifi.net.mscqrseventsourcingaxon.common.enums.AccountStatus;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class UpdateAccountStatusCommand {
    @TargetAggregateIdentifier
    private String id;
    private AccountStatus status;
}
