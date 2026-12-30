package card.processor.api;

import card.processor.dto.GetAccountInfoResponseDTO;
import card.processor.persistence.repository.AccountRepository;
import card.processor.persistence.repository.CardRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AccountQueryController {
    private final AccountRepository accountRepo;
    private final CardRepository cardRepo;

    public AccountQueryController(AccountRepository accountRepo, CardRepository cardRepo) {
        this.accountRepo = accountRepo;
        this.cardRepo = cardRepo;
    }

    @GetMapping("/internal/accounts/{id}")
    public ResponseEntity<GetAccountInfoResponseDTO> getAccountInfo(@PathVariable int id) {
        var account = accountRepo.findById(id);
        var card = cardRepo.findByAccountId(id);
        if (account.isEmpty() || card.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        var response = new GetAccountInfoResponseDTO()
                .setBalance(account.get().getBalance())
                .setLimit(card.get().getLimit())
                .setAccountMode(account.get().getMode());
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
