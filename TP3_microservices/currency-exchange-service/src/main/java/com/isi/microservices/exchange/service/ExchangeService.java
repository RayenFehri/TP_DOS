package com.isi.microservices.exchange.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.isi.microservices.exchange.model.ExchangeValue;
import com.isi.microservices.exchange.repository.ExchangeRepository;

@Service
public class ExchangeService {

    @Autowired
    ExchangeRepository exchangeRepository;

    // CREATE
    public ExchangeValue createExchangeValue(ExchangeValue ex) {
        return exchangeRepository.save(ex);
    }

    // READ
    public List<ExchangeValue> getAllExchangeValues() {
        return exchangeRepository.findAll();
    }
}
