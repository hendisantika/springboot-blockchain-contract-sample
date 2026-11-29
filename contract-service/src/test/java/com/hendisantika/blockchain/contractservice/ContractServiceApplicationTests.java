package com.hendisantika.blockchain.contractservice;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = "web3j.client-address=http://localhost:8545")
public class ContractServiceApplicationTests {

    @Test
    public void contextLoads() {
    }

}
