package com.example.productionmanagement.planning.domain;

import com.example.productionmanagement.master.domain.工程;
import com.example.productionmanagement.master.domain.標準工程;
import com.example.productionmanagement.master.domain.製品コード;
import com.example.productionmanagement.sales.domain.受注明細;
import com.example.productionmanagement.shared.業務ルール違反;
import java.time.LocalDate;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

/** 生産ロット。工程を順に進める、製造の単位。 */
@AggregateRoot
public record 生産ロット(
        @Identity ロット番号 番号, LocalDate 作成日, 製品コード 製品コード, int 数量, 生産ロット状態 状態,
        対応受注明細 対応, ロット工程一覧 工程) {

    /** 1 つの受注明細の全量を作るロット。 */
    public static 生産ロット 作る(ロット番号 番号, LocalDate 作成日, 受注明細 明細, 標準工程 標準工程) {
        if (!標準工程.決まっている()) {
            throw new 業務ルール違反("この製品には標準工程がないので、ロットを作れません");
        }
        int 数量 = 明細.数量().値();
        return new 生産ロット(番号, 作成日, 明細.製品コード(), 数量, 生産ロット状態.計画,
                new 対応受注明細(明細.番号(), 数量), ロット工程一覧.作る(標準工程));
    }
}
