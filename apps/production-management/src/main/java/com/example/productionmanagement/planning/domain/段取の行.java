package com.example.productionmanagement.planning.domain;

import com.example.productionmanagement.master.domain.工程コード;
import com.example.productionmanagement.master.domain.製品コード;
import org.jmolecules.ddd.annotation.ValueObject;

/** ある設備のある日の、段取順に並ぶ 1 つの作業。 */
@ValueObject
public record 段取の行(
        ロット番号 ロット, 製品コード 製品, int 数量, 生産ロット状態 状態, 対応受注明細一覧 対応,
        int 工順, 工程コード 工程, 工程の予定 予定) {

    static 段取の行 作る(生産ロット 生産ロット, ロット工程 一工程) {
        return new 段取の行(生産ロット.番号(), 生産ロット.製品コード(), 生産ロット.数量(), 生産ロット.状態(), 生産ロット.対応(),
                一工程.工順(), 一工程.工程コード(), 一工程.予定());
    }

    /** 確定して現場に出した作業は、動かさない。 */
    public boolean 動かせる() {
        return 状態 == 生産ロット状態.計画;
    }

    /** 画面を開いた後に並びが変わったことを見つけるための、行の目印。 */
    String 目印() {
        return ロット.値() + ":" + 工順 + ":" + 予定.段取順();
    }

    boolean 同じ作業(ロット番号 番号, int 順) {
        return ロット.equals(番号) && 工順 == 順;
    }

    段取の行 段取順を変える(int 段取順) {
        return new 段取の行(ロット, 製品, 数量, 状態, 対応, 工順, 工程, 予定.段取順を付ける(段取順));
    }
}
