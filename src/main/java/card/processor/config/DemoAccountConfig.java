package card.processor.config;

import card.processor.domain.Account;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;

@Configuration
public class DemoAccountConfig {

    @Bean
    Account demoAccount() {
        return new Account(BigDecimal.ZERO, new BigDecimal(10_000));
    }
}
