package card.integration.api;

import card.integration.api.dto.CreateCardDto;
import card.integration.api.dto.CreateCardResponseDto;
import card.integration.services.ApplicationService;
import card.library.events.CreateCardResultEvent;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
public class ApplicationController {

    private final ApplicationService applicationService;

    public ApplicationController(ApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    /**
     * API для заведения новой карты и нового счета
     * для существующего пользователя
     *
     * @param data тело запроса на создание карты
     * @return статус по операции и ее id
     */
    @PostMapping("/cards/")
    public ResponseEntity<CreateCardResponseDto> createCard(@RequestBody CreateCardDto data) {
        if (data.getClientId() == null || Integer.signum(data.getClientId()) < 0
                || data.getLimit() == null || data.getLimit().signum() < 0) {
            return ResponseEntity.badRequest().build();
        }

        String applicationId = applicationService.createApplication(data);
        var response = new CreateCardResponseDto(applicationId, "PENDING");
        return ResponseEntity.accepted()
                .location(URI.create("/applications/" + applicationId))
                .body(response);
    }

    @GetMapping("/applications/{id}")
    public ResponseEntity<CreateCardResultEvent> getApplication(@PathVariable String id) {
        return ResponseEntity.of(applicationService.getResult(id));
    }
}
