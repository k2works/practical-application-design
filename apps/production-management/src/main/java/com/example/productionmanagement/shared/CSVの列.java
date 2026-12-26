package com.example.productionmanagement.shared;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** CSV の 1 行を、列に分けた値。 */
@ValueObject
public record CSVの列(List<String> 値) {

    public CSVの列 {
        値 = List.copyOf(値);
    }

    public boolean 数が違う(int 数) {
        return 値.size() != 数;
    }

    public String 番目(int 位置) {
        return 値.get(位置);
    }
}
