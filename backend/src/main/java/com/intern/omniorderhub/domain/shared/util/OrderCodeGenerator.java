package com.intern.omniorderhub.domain.shared.util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class OrderCodeGenerator {

    private static int counter = 0;

    public static synchronized String generate() {
        String date = LocalDate.now().format(DateTimeFormatter.ofPattern("yyMMdd"));
        counter++;
        String sequence = String.format("%03d", counter);
        return "DH" + date + sequence;
    }
}
