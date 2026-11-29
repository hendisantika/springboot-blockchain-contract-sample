package com.hendisantika.blockchain.contractservice;

import com.hendisantika.blockchain.contractservice.service.ContractService;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.web3j.protocol.Web3j;
import org.web3j.protocol.core.methods.response.Transaction;

@SpringBootApplication
public class ContractServiceApplication {
    private static final Logger LOGGER = LoggerFactory.getLogger(ContractServiceApplication.class);

    @Autowired
    private Web3j web3j;

    @Autowired
    private ContractService service;

    public static void main(String[] args) {
        SpringApplication.run(ContractServiceApplication.class, args);
    }

    @PostConstruct
    public void listen() {
        try {
            web3j.transactionObservable().subscribe(this::onTransaction,
                    e -> LOGGER.warn("Transaction listener stopped, Ethereum node is not reachable: {}", e.getMessage()));
        } catch (RuntimeException e) {
            LOGGER.warn("Unable to start transaction listener: {}", e.getMessage());
        }
    }

    private void onTransaction(Transaction tx) {
        if (tx.getTo() != null && tx.getTo().equals(service.getOwnerAccount())) {
            LOGGER.info("New tx: id={}, block={}, from={}, to={}, value={}", tx.getHash(), tx.getBlockHash(), tx.getFrom(), tx.getTo(), tx.getValue().intValue());
            service.processContracts(tx.getValue().longValue());
        } else {
            LOGGER.info("Not matched: id={}, to={}", tx.getHash(), tx.getTo());
        }
    }
}
