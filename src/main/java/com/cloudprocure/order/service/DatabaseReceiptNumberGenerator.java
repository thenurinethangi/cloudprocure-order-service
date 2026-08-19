package com.cloudprocure.order.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.LocalDate;

@Component
public class DatabaseReceiptNumberGenerator implements ReceiptNumberGenerator {
    private final JdbcTemplate jdbcTemplate;
    private final Clock clock;
    public DatabaseReceiptNumberGenerator(JdbcTemplate jdbcTemplate, Clock clock) {
        this.jdbcTemplate = jdbcTemplate;
        this.clock = clock;
    }
    @Override public String next() {
        Long value = jdbcTemplate.queryForObject("select nextval('goods_receipt_number_seq')", Long.class);
        return "GR-%d-%06d".formatted(LocalDate.now(clock).getYear(), value);
    }
}
