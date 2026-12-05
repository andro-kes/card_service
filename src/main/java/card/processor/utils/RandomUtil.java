package card.processor.utils;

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
            cardNumber.append(String.valueOf(i));
        }

        return cardNumber.toString();
    }
}
