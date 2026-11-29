package com.hendisantika.blockchain.transactionservice.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;
import org.web3j.protocol.Web3j;
import org.web3j.protocol.http.HttpService;

/**
 * Created by IntelliJ IDEA.
 * Project : transaction-service
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 29/11/26
 * Time: 15.48
 *
 * The legacy web3j-spring-boot-starter registers its auto-configuration through
 * spring.factories, which Spring Boot 3+ no longer reads, so the Web3j client is
 * declared explicitly here.
 */
@Configuration(proxyBeanMethods = false)
public class Web3jConfig {

    @Bean
    public Web3j web3j(@Value("${web3j.client-address:http://localhost:8545}") String clientAddress) {
        return Web3j.build(new HttpService(clientAddress));
    }

    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}
