package com.example.productionmanagement.shared;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 担当者の欄で選べる人の一覧。 */
@ValueObject
public record 選べる人の一覧(List<選べる人> people) {

    public 選べる人の一覧 {
        people = List.copyOf(people);
    }

    選べる人の一覧 部門の人(String 部門) {
        return new 選べる人の一覧(people.stream().filter(一人 -> 一人.department().equals(部門)).toList());
    }

    選べる人の一覧 ほかの部門の人(String 部門) {
        return new 選べる人の一覧(people.stream().filter(一人 -> !一人.department().equals(部門)).toList());
    }

    boolean 含む(String コード) {
        return people.stream().anyMatch(一人 -> 一人.code().equals(コード));
    }
}
