package card.library.utils;

import java.util.Random;
import java.util.UUID;

public class RandomUtil {

    /**
     * Генерирует новый номер карты
     *
     * @return номер карты
     */
    public static String generateCardNumber() {
        StringBuilder cardNumber = new StringBuilder("7");
        Random random = new Random();
        for (int i = 0; i < 9; ++i) {
            cardNumber.append(random.nextInt(9));
        }

        return cardNumber.toString();
    }

    public static String generateApplicationId() {
        return UUID.randomUUID().toString();
    }
}
