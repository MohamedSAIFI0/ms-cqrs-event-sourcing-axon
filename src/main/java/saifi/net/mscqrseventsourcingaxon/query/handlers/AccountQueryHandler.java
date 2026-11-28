package saifi.net.mscqrseventsourcingaxon.query.handlers;

import lombok.extern.slf4j.Slf4j;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;
import saifi.net.mscqrseventsourcingaxon.query.dto.AccountStatementResponseDTO;
import saifi.net.mscqrseventsourcingaxon.query.entities.Account;
import saifi.net.mscqrseventsourcingaxon.query.entities.AccountOperation;
import saifi.net.mscqrseventsourcingaxon.query.queries.GetAccountStatementQuery;
import saifi.net.mscqrseventsourcingaxon.query.queries.GetAllAccountsQuery;
import saifi.net.mscqrseventsourcingaxon.query.queries.WatchEventQuery;
import saifi.net.mscqrseventsourcingaxon.query.repositories.AccountOperationRepository;
import saifi.net.mscqrseventsourcingaxon.query.repositories.AccountRepository;

import java.util.List;

@Component
@Slf4j
public class AccountQueryHandler {

    private final AccountRepository accountRepository;
    private final AccountOperationRepository operationRepository;

    public AccountQueryHandler(AccountRepository accountRepository,
                               AccountOperationRepository operationRepository) {
        this.accountRepository = accountRepository;
        this.operationRepository = operationRepository;
    }

    @QueryHandler
    public List<Account> on(GetAllAccountsQuery query) {
        log.info("Handling GetAllAccountsQuery");
        return accountRepository.findAll();
    }

    @QueryHandler
    public AccountStatementResponseDTO on(GetAccountStatementQuery query) {
        log.info("Handling GetAccountStatementQuery for accountId: {}", query.getAccountId());
        Account account = accountRepository.findById(query.getAccountId()).orElse(null);
        List<AccountOperation> operations = operationRepository.findByAccountId(query.getAccountId());
        return new AccountStatementResponseDTO(account, operations);
    }

    @QueryHandler
    public AccountOperation on(WatchEventQuery query) {
        log.info("Handling WatchEventQuery initial result for accountId: {}", query.getAccountId());
        return AccountOperation.builder().build();
    }
}
