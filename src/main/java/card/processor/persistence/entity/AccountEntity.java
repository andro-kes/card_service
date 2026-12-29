package card.processor.persistence.entity;

import card.processor.enums.AccountMode;
import jakarta.persistence.*;
import lombok.Getter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;

@Entity
@Table(name = "accounts", schema = "public")
public class AccountEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Getter
    private int id;

    @Getter
    @Convert(converter = MoneyConverter.class)
    @Column(name = "balance")
    private BigDecimal balance;

    @Enumerated(EnumType.STRING)
    @Getter
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "mode", columnDefinition = "public.account_mode")
    private AccountMode mode;

    public AccountEntity(BigDecimal balance, AccountMode mode) {
        this.balance = balance;
        this.mode = mode;
    }

    public AccountEntity() {}
}
