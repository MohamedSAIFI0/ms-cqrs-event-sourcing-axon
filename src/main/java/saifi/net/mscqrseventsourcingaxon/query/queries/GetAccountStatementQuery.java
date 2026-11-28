package saifi.net.mscqrseventsourcingaxon.query.queries;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class GetAccountStatementQuery {
    private String accountId;
}
