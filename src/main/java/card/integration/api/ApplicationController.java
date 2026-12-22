package card.integration.api;

import card.integration.api.dto.CreateCardDto;
import card.integration.api.dto.CreateCardResponseDto;
import card.integration.services.ApplicationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tools.jackson.databind.json.JsonMapper;

@RestController
public class ApplicationController {

    private final JsonMapper jsonMapper;
    private final ApplicationService applicationService = new ApplicationService();

    public ApplicationController(JsonMapper jsonMapper) {
        this.jsonMapper = jsonMapper;
    }

    @PostMapping("/cards/")
    public ResponseEntity<CreateCardResponseDto> createCard(@RequestBody CreateCardDto data) {
        CreateCardResponseDto response = new CreateCardResponseDto();
        response.setClient(data.getClient());
        // создаем application
        try {
            applicationService.createApplication(data);
        } catch (RuntimeException e) {
            response.setMessage(e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(response);
        }

        // создаем workflow

        return ResponseEntity.ok(response);
    }
}
