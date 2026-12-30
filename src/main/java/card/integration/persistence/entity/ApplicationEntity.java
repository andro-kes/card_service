package card.integration.persistence.entity;

import card.library.enums.Actions;
import jakarta.persistence.*;
import lombok.Getter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Getter
@Entity
@Table(schema = "public", name = "applications")
public class ApplicationEntity {

    @Id
    private String id;

    @Column(name = "card_number")
    private String cardNumber;

    @Column(name = "client_id")
    private Integer clientId;

    @Enumerated(EnumType.STRING)
    @Column(name = "action")
    private Actions action;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "payload")
    private String payload;

    public ApplicationEntity(String id, Integer clientId, String cardNumber,
                             Actions action, String payload) {
        this.id = id;
        this.cardNumber = cardNumber;
        this.clientId = clientId;
        this.action = action;
        this.payload = payload;
    }

    public ApplicationEntity() {}
}
