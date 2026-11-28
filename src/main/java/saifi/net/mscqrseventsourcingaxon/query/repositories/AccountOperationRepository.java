package saifi.net.mscqrseventsourcingaxon.query.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import saifi.net.mscqrseventsourcingaxon.query.entities.AccountOperation;

import java.util.List;

public interface AccountOperationRepository extends JpaRepository<AccountOperation, Long> {
    List<AccountOperation> findByAccountId(String id);
}
