package com.example.productionmanagement.production.presentation;

import java.util.List;

/** 生産指示書の 1 日分。版は、確定した計画がなければ空。 */
public record 指示書の1日(String date, String version, List<設備の指示> machines) {

    public 指示書の1日 {
        machines = List.copyOf(machines);
    }
}
