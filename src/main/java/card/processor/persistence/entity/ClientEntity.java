package card.processor.persistence.entity;

import jakarta.persistence.*;
import lombok.Getter;

@Entity
@Table(name = "clients", schema = "public")
public class ClientEntity {

    @Getter
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name = "name")
    private String name;

    public ClientEntity(int id, String name) {
        this.id = id;
        this.name = name;
    }

    public ClientEntity() {}
}
