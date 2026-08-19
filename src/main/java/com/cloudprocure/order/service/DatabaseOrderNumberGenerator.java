package com.cloudprocure.order.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.LocalDate;

@Component
public class DatabaseOrderNumberGenerator implements OrderNumberGenerator {
    private final JdbcTemplate jdbcTemplate;
    private final Clock clock;
    public DatabaseOrderNumberGenerator(JdbcTemplate jdbcTemplate, Clock clock) {
        this.jdbcTemplate = jdbcTemplate;
        this.clock = clock;
    }
    @Override public String next() {
        Long value = jdbcTemplate.queryForObject("select nextval('purchase_order_number_seq')", Long.class);
        return "PO-%d-%06d".formatted(LocalDate.now(clock).getYear(), value);
    }
}
