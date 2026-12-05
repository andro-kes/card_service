package card.processor;

import java.math.BigDecimal;

public class Main{

    public static void main(String[] args) {
        Account cardAccount = new Account(
                BigDecimal.valueOf(100_000),
                BigDecimal.valueOf(10_000));
        System.out.println(cardAccount.getCommonBalance());
    }
}