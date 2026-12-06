package card.processor;

import card.processor.domain.Card;

import java.math.BigDecimal;

public class Main{

    public static void main(String[] args) {
        Card card = new Card(new BigDecimal(100_000));
        card.getAccount().credit(new BigDecimal(1_000));
        System.out.println(card.getAccount().getCommonBalance());
    }
}