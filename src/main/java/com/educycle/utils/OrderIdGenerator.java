package com.educycle.utils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class OrderIdGenerator {
    private static int sequence = 0;

    public static String generate() {
        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        return "ORD" + date + String.format("%04d", sequence++ % 10000);
    }
}