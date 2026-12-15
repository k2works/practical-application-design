package com.example.salesmanagement.security.domain;

import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 役割と操作の対応（US-24）。
 */
@ValueObject
public record 役割操作権限(Map<役割, Set<操作>> 対応) {

    public 役割操作権限 {
        対応 = Map.copyOf(対応.entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getKey, entry -> Set.copyOf(entry.getValue()))));
    }

    /** どれかの役割に許されていれば、その操作ができる。 */
    public boolean 許すか(役割の集まり 役割一覧, 操作 操作) {
        return 役割一覧.役割一覧().stream()
                .anyMatch(役割 -> 対応.getOrDefault(役割, Set.of()).contains(操作));
    }
}
