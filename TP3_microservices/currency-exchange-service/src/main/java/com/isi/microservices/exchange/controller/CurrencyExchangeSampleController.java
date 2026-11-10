package com.isi.microservices.exchange.controller;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.isi.microservices.exchange.model.ExchangeValue;
import com.isi.microservices.exchange.service.ExchangeService;

// @RestController = @Controller + @ResponseBody
@RestController
@RequestMapping("/currency-exchange-sample")
public class CurrencyExchangeSampleController {

    @Autowired
    private Environment environment;

    @Autowired
    private ExchangeService exchangeService;

    // fromCurrency : USD, EUR, AUD, INR ... toCurrency : INR (ou USD pour INR->USD)
    @GetMapping("/fromCurrency/{fromCurrency}/toCurrency/{toCurrency}")
    public ExchangeValue retrieveExchangeValue(@PathVariable String fromCurrency,
                                               @PathVariable String toCurrency) {

        // Logique metier (taux fixes pour le TP)
        BigDecimal conversionMultiple = null;

        if (fromCurrency != null && toCurrency != null) {
            if (fromCurrency.equalsIgnoreCase("USD") && toCurrency.equalsIgnoreCase("INR")) {
                conversionMultiple = BigDecimal.valueOf(78);
            }
            if (fromCurrency.equalsIgnoreCase("INR") && toCurrency.equalsIgnoreCase("USD")) {
                conversionMultiple = BigDecimal.valueOf(0.013);
            }
            if (fromCurrency.equalsIgnoreCase("EUR") && toCurrency.equalsIgnoreCase("INR")) {
                conversionMultiple = BigDecimal.valueOf(82);
            }
            if (fromCurrency.equalsIgnoreCase("AUD") && toCurrency.equalsIgnoreCase("INR")) {
                conversionMultiple = BigDecimal.valueOf(54);
            }
        }

        if (conversionMultiple == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Pas de taux de change pour " + fromCurrency + " -> " + toCurrency);
        }

        ExchangeValue exchangeValue = new ExchangeValue(1000L, fromCurrency.toUpperCase(),
                toCurrency.toUpperCase(), conversionMultiple);

        // On renvoie le port reel de l'instance (utile quand on lance plusieurs instances)
        exchangeValue.setPort(Integer.parseInt(environment.getProperty("local.server.port")));
        return exchangeValue;
    }

    // Enregistre un taux en base (utilise ExchangeService -> ExchangeRepository)
    @PostMapping("/exchange-values")
    @ResponseStatus(HttpStatus.CREATED)
    public ExchangeValue createExchangeValue(@RequestBody ExchangeValue exchangeValue) {
        return exchangeService.createExchangeValue(exchangeValue);
    }

    // Liste les taux enregistres en base
    @GetMapping("/exchange-values")
    public List<ExchangeValue> getAllExchangeValues() {
        return exchangeService.getAllExchangeValues();
    }
}
