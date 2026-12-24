package card.integration.services;

import card.integration.api.dto.BaseDto;
import card.integration.persistence.entity.ApplicationEntity;
import card.integration.persistence.repository.ApplicationRepository;
import card.library.enums.TransactionType;
import card.library.utils.RandomUtil;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@Service
public class ApplicationService {

    private ApplicationRepository repo;

    /**
     * Универсальная функция для создания application
     * Работает для любого процесса
     *
     * @param data DTO операции
     */
    @Transactional
    public String createApplication(BaseDto data) throws RuntimeException {
        String applicationId = RandomUtil.generateApplicationId();
        String payload = data.buildPayload();
        ApplicationEntity entity = new ApplicationEntity(
                applicationId,
                data.getClient(),
                null,
                data.getAction(),
                payload
        );

        try {
            repo.save(entity);
        } catch (Exception e) {
            throw new RuntimeException("Не удалось создать application: ".concat(e.getMessage()));
        }

        return applicationId;
    }
}
