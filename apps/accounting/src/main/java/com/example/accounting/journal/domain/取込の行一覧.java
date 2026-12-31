package com.example.accounting.journal.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 取込ファイルの行の並び。 */
@ValueObject
public record 取込の行一覧(List<取込の行> 値) {

    public 取込の行一覧 {
        値 = List.copyOf(値);
    }

    int 件数() {
        return 値.size();
    }

    boolean 先頭の欄が(List<String> 欄) {
        return 値.stream().findFirst().filter(行 -> 行.欄().値().equals(欄)).isPresent();
    }

    取込の行一覧 先頭を除く() {
        return new 取込の行一覧(値.stream().skip(1).toList());
    }
}
