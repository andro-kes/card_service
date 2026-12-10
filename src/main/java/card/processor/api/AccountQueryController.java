package card.processor.api;

import card.processor.domain.Account;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

@RestController
public class AccountQueryController {
    private final Account account;

    public AccountQueryController(Account account) {
    this.account = account;
    }

    @GetMapping("/accounts/{id}")
    public ResponseEntity<getAccountInfoResponse> getAccountInfo(@PathVariable("id") String id) {
        getAccountInfoResponse response = new getAccountInfoResponse(
                account.getBalance(),
                account.getLimit()
        );
        return ResponseEntity.ok(response);
    }

    public record getAccountInfoResponse (
        BigDecimal balance,
        BigDecimal limit
    ){}
}
