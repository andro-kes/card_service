package card.integration.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "applications")
public class ApplicationEntity {

    @Id
    private String id;

    @Column(name = "card_number")
    private String cardNumber;

    @Column(name = "client")
    private String client;

    @Column(name = "payload")
    private String payload;

    public ApplicationEntity(String id, String client, String cardNumber, String payload) {
        this.id = id;
        this.cardNumber = cardNumber;
        this.client = client;
        this.payload = payload;
    }
}
