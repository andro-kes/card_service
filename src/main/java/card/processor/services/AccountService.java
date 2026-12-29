package card.processor.services;

import card.processor.enums.AccountMode;
import card.processor.persistence.entity.AccountEntity;
import card.processor.persistence.repository.AccountRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class AccountService {

    private final AccountRepository repo;

    public AccountService(AccountRepository repo) {
        this.repo = repo;
    }

    public int createAccount() {
        var entity = new AccountEntity(BigDecimal.ZERO, AccountMode.DEBIT);
        AccountEntity savedEntity = repo.save(entity);
        return savedEntity.getId();
    }
}
