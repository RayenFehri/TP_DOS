package com.isi.microservices.conversion.controller;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

import com.isi.microservices.conversion.bean.CurrencyConversionBean;
import com.isi.microservices.conversion.bean.ExchangeValueBean;

@RestController
public class CurrencyConversionController {

    @Autowired
    private RestTemplate restTemplate;

    @Value("${exchange.service.url}")
    private String exchangeServiceUrl;

    @GetMapping("/currency-conversion-sample/from/{from}/to/{to}/quantity/{quantity}")
    public CurrencyConversionBean convertCurrency(@PathVariable String from,
                                                  @PathVariable String to,
                                                  @PathVariable BigDecimal quantity) {

        Map<String, String> uriVariables = new HashMap<>();
        uriVariables.put("from", from);
        uriVariables.put("to", to);

        ExchangeValueBean response;
        try {
            // Appel HTTP vers le microservice currency-exchange-service
            response = restTemplate.getForObject(
                    exchangeServiceUrl + "/currency-exchange-sample/fromCurrency/{from}/toCurrency/{to}",
                    ExchangeValueBean.class, uriVariables);
        } catch (HttpClientErrorException.NotFound e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Pas de taux de change pour " + from + " -> " + to);
        } catch (ResourceAccessException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "currency-exchange-service est injoignable");
        }

        return new CurrencyConversionBean(
                response.getId(),
                from.toUpperCase(),
                to.toUpperCase(),
                response.getConversionMultiple(),
                quantity,
                quantity.multiply(response.getConversionMultiple()),
                response.getPort());
    }
}
