package card.integration.persistence.repository;

import card.integration.persistence.entity.ApplicationEntity;
import card.library.events.CreateCardResultEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ApplicationRepository extends JpaRepository<ApplicationEntity, String> {

    @Query(value = """
            select a.id as application_id, p.status, c.id as card_id, a.card_number, c.account_id, p.reason
            from public.applications a
            join workflow.process p on p.application_id = a.id
            left join public.cards c on c.number = a.card_number
            where a.id = :id
            """, nativeQuery = true)
    Optional<CreateCardResultEvent> getResult(String id);

    @Query(value = """
            select a.* from public.applications a
            join workflow.process p on p.application_id = a.id
            where p.status = 'PENDING' and p.process_name = 'CREATE_CARD'
            """, nativeQuery = true)
    List<ApplicationEntity> findPendingApplications();

    @Query(value = "select id from public.clients where id = :client_id", nativeQuery = true)
    Integer findClient(Integer clientId);
}
