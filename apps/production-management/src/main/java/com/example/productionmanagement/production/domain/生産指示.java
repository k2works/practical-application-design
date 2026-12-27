package com.example.productionmanagement.production.domain;

import com.example.productionmanagement.master.domain.工程コード;
import com.example.productionmanagement.master.domain.製品コード;
import com.example.productionmanagement.planning.domain.ロット工程;
import com.example.productionmanagement.planning.domain.ロット番号;
import com.example.productionmanagement.planning.domain.工程の予定;
import com.example.productionmanagement.planning.domain.生産ロット;
import org.jmolecules.ddd.annotation.ValueObject;

/** 現場に出す、1 つの工程の作業。 */
@ValueObject
public record 生産指示(
        ロット番号 ロット, 製品コード 製品, int 数量, int 工順, 工程コード 工程, 工程の予定 予定, 工程の進み 進み, 指示の数 数) {

    static 生産指示 作る(生産ロット ロット, ロット工程 工程, 工程の進み 進み, 指示の数 数) {
        return new 生産指示(ロット.番号(), ロット.製品コード(), ロット.数量(),
                工程.工順(), 工程.工程コード(), 工程.予定(), 進み, 数);
    }

    public int 残数() {
        return 数.残数();
    }

    public int 予定数() {
        return 数.予定数();
    }

    public boolean 前が一部完了() {
        return 数.前が一部完了();
    }
}
