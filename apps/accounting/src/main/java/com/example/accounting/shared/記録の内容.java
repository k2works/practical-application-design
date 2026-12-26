package com.example.accounting.shared;

import java.util.Map;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 記録の内容。
 * ある時点の、項目の名前と値の組。値のない項目は含めない。
 */
@ValueObject
public record 記録の内容(Map<String, String> 項目) {

    public 記録の内容 {
        項目 = Map.copyOf(項目);
    }
}
