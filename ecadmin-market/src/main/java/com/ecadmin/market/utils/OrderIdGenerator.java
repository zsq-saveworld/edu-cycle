package com.ecadmin.market.utils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicInteger;

public class OrderIdGenerator {
    private static final AtomicInteger sequence = new AtomicInteger(0);
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    public static String generate() {
        String timestamp = LocalDateTime.now().format(formatter);
        int seq = sequence.incrementAndGet() % 10000;
        return "ORD" + timestamp + String.format("%04d", seq);
    }
}