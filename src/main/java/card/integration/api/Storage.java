package card.integration.api;

import java.util.HashMap;
import java.util.Map;

public class Storage {
    /**
     * Временное внутренне хранилище для сохранения
     * созданных заявко по транзакциям.
     * Позже заявки будут класться в производитель kafka
     * и отправляться в процессор на обработку
     */

    public static Map<String, String> storage = new HashMap<>();
}
