package card.processor.api;

import card.processor.domain.Account;
import card.processor.dto.GetAccountInfoResponseDTO;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

@RestController
public class AccountQueryController {
    private final Account account;

    public AccountQueryController(Account account) {
    this.account = account;
    }

    @GetMapping("/internal/accounts/{id}")
    public ResponseEntity<GetAccountInfoResponseDTO> getAccountInfo(@PathVariable("id") String id) {
        GetAccountInfoResponseDTO response = new GetAccountInfoResponseDTO()
                .setBalance(account.getBalance())
                .setLimit(account.getLimit())
                .setAccountMode(account.getMode());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/internal/accounts/{id}")
    public void postTransaction(@PathVariable("id") String id) {
        // вызвать сервис транзакций
        // получить ответ
        // оставить response
        // вернуть response
    }

}
