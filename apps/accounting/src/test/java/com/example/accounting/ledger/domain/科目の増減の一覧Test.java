package com.example.accounting.ledger.domain;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.accounting.shared.勘定科目コード;
import com.example.accounting.shared.金額;
import java.util.List;
import org.junit.jupiter.api.Test;

class 科目の増減の一覧Test {

    @Test
    void 合わせると_同じ科目は足して_コードの順に並ぶ() {
        var 前 = new 科目の増減の一覧(List.of(増減("41110", 0, 100), 増減("11410", 100, 0)));
        var 後 = new 科目の増減の一覧(List.of(増減("11410", 20, 5), 増減("21510", 0, 10)));

        assertThat(前.合わせる(後).値())
                .containsExactly(増減("11410", 120, 5), 増減("21510", 0, 10), 増減("41110", 0, 100));
    }

    private static 科目の増減 増減(String コード, long 借方, long 貸方) {
        return new 科目の増減(new 勘定科目コード(コード), 金額.円(借方), 金額.円(貸方));
    }
}
