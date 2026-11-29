package com.hendisantika.blockchain.transactionservice;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = "web3j.client-address=http://localhost:8545")
public class TransactionServiceApplicationTests {

    @Test
    public void contextLoads() {
    }

}
