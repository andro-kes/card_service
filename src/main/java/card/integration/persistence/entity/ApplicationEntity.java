package card.integration.persistence.entity;

import card.integration.enums.Actions;
import jakarta.persistence.*;

@Entity
@Table(name = "applications")
public class ApplicationEntity {

    @Id
    private String id;

    @Column(name = "card_number")
    private String cardNumber;

    @Column(name = "client")
    private String client;

    @Enumerated(EnumType.STRING)
    @Column(name = "action")
    private Actions action;

    @Column(name = "payload")
    private String payload;

    public ApplicationEntity(String id, String client, String cardNumber,
                             Actions action, String payload) {
        this.id = id;
        this.cardNumber = cardNumber;
        this.client = client;
        this.action = action;
        this.payload = payload;
    }

    public ApplicationEntity() {}
}
