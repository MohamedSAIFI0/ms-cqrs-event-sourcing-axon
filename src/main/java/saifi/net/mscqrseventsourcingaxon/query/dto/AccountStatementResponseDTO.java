package saifi.net.mscqrseventsourcingaxon.query.dto;

import saifi.net.mscqrseventsourcingaxon.query.entities.Account;
import saifi.net.mscqrseventsourcingaxon.query.entities.AccountOperation;

import java.util.List;

public record AccountStatementResponseDTO(Account account, List<AccountOperation> operations) {
}
