package card.processor;

import java.math.BigDecimal;

public class Main{

    public static void main(String[] args) {
        Card card = new Card(new BigDecimal(100_000));
        card.getAccount().deposit(new BigDecimal(1_000));
        System.out.println(card.getAccount().getCommonBalance());
    }
}