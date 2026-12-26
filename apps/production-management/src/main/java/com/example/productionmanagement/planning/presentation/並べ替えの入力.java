package com.example.productionmanagement.planning.presentation;

import java.util.Objects;

/** 段取順を動かすために、画面から送られた値。 */
public record 並べ替えの入力(String machine, String lot, int sequence, boolean earlier, String seen) {

    public 並べ替えの入力 {
        machine = Objects.requireNonNullElse(machine, "");
        lot = Objects.requireNonNullElse(lot, "");
        seen = Objects.requireNonNullElse(seen, "");
    }
}
