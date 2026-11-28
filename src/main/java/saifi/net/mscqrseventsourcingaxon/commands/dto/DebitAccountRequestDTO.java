package saifi.net.mscqrseventsourcingaxon.commands.dto;

public record DebitAccountRequestDTO(String accountId, double amount, String currency) {
}
