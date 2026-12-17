package card.library.utils;

import java.util.Random;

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
        StringBuilder id = new StringBuilder();
        Random random = new Random();
        for (int i = 0; i < 9; ++i) {
            id.append(random.nextInt(9));
        }

        return id.toString();
    }
}
