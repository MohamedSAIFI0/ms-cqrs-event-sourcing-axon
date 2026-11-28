package saifi.net.mscqrseventsourcingaxon.query.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import saifi.net.mscqrseventsourcingaxon.query.entities.Account;

public interface AccountRepository extends JpaRepository<Account, String> {
}
