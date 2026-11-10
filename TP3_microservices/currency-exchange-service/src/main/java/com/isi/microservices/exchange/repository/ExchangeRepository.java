package com.isi.microservices.exchange.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.isi.microservices.exchange.model.ExchangeValue;

@Repository
public interface ExchangeRepository extends JpaRepository<ExchangeValue, Long> {

}
