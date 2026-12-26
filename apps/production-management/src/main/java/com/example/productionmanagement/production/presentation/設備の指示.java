package com.example.productionmanagement.production.presentation;

import java.util.List;

/** 1 つの設備の、段取順の作業。 */
public record 設備の指示(String code, String name, List<指示の表示> lines) {

    public 設備の指示 {
        lines = List.copyOf(lines);
    }
}
