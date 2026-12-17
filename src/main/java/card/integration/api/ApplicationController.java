package card.integration.api;

import card.integration.api.dto.CreateTransactionResponseDTO;
import card.integration.api.dto.TransactionDTO;
import card.library.utils.RandomUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tools.jackson.databind.json.JsonMapper;

import java.net.URI;

@RestController
public class ApplicationController {

    private final JsonMapper jsonMapper;

    public ApplicationController(JsonMapper jsonMapper) {
        this.jsonMapper = jsonMapper;
    }

    @PostMapping("/cards/")
    public ResponseEntity<CreateTransactionResponseDTO> createTransaction(@RequestBody TransactionDTO body) {
        var applicationId = RandomUtil.generateApplicationId();

        // TODO отправка в кафку
        var payload = jsonMapper.writeValueAsString(body);
        // temporary saving
        // пока что сервис не вызывается, заявка просто сохраняется в мапе
        Storage.storage.put(applicationId, payload);

        return ResponseEntity.accepted()
                .location(URI.create("/applications/" + applicationId))
                .body(new CreateTransactionResponseDTO(applicationId, "PENDING"));
    }
}
