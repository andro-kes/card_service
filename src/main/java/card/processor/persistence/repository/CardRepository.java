package card.processor.persistence.repository;

import card.processor.persistence.entity.CardEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CardRepository extends JpaRepository<CardEntity, Integer> {
    Optional<CardEntity> findByAccountId(int accountId);
}
