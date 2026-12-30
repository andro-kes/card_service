package card.processor.persistence.entity;

import card.processor.enums.CardStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "cards", schema = "public")
public class CardEntity {

    @Getter
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Getter
    @Setter
    @Column(name = "number", unique = true)
    private String number;

    @Getter
    @Setter
    @Column(name = "client_id")
    private int clientId;

    @Getter
    @Setter
    @Convert(converter = MoneyConverter.class)
    @Column(name = "limit")
    private BigDecimal limit;

    @Getter
    @Setter
    @Column(name = "account_id")
    private int accountId;

    @Getter
    @Setter
    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private CardStatus status;

    public CardEntity() {}
}
