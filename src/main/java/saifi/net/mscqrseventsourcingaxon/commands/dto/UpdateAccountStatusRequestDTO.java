package saifi.net.mscqrseventsourcingaxon.commands.dto;

import saifi.net.mscqrseventsourcingaxon.common.enums.AccountStatus;

public record UpdateAccountStatusRequestDTO(String accountId, AccountStatus status) {
}
