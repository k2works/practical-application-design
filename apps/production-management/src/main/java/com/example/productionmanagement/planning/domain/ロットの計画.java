package com.example.productionmanagement.planning.domain;

import com.example.productionmanagement.master.domain.製品コード;
import com.example.productionmanagement.shared.業務ルール違反;
import org.jmolecules.ddd.annotation.ValueObject;

/** これから作るロットの内訳。受注明細に充てる数と、どの受注にも充てない見込の数を合わせて、1 つのロットにする。 */
@ValueObject
public record ロットの計画(製品コード 製品, 対応受注明細一覧 対応, int 見込の数) {

    private static final int 上限 = 999_999;

    public ロットの計画 {
        int 合わせた数 = 対応.合計() + 見込の数;
        if (合わせた数 < 1 || 合わせた数 > 上限) {
            throw new 業務ルール違反("ロットで作る数の合計は、1〜999,999 個にしてください");
        }
    }

    public int 数量() {
        return 対応.合計() + 見込の数;
    }
}
