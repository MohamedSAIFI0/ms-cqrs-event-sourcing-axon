package saifi.net.mscqrseventsourcingaxon.commands.dto;

public record CreditAccountRequestDTO(String accountId, double amount, String currency) {
}
