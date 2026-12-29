package com.example.productionmanagement.inventory.domain;

import java.util.function.ToIntFunction;
import java.util.Map;
import com.example.productionmanagement.master.domain.製品コード;
import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 棚卸の明細の並び。 */
@ValueObject
public record 棚卸明細一覧(List<棚卸明細> 値) {

    public 棚卸明細一覧 {
        値 = List.copyOf(値);
    }

    /** 同じ製品の明細を、入力された内容に置き換える。 */
    public 棚卸明細一覧 入力する(棚卸明細一覧 入力) {
        return new 棚卸明細一覧(値.stream()
                .map(明細 -> 入力.値.stream()
                        .filter(一つ -> 一つ.製品().equals(明細.製品())).findFirst()
                        .map(一つ -> new 棚卸明細(明細.製品(), 明細.帳簿数(), 一つ.実数(), 一つ.理由()))
                        .orElse(明細))
                .toList());
    }

    /** 帳簿数がいまの在庫と違う明細を、いまの数を帳簿数にして返す。 */
    public 棚卸明細一覧 動いた明細(ToIntFunction<製品コード> 今の在庫数) {
        return new 棚卸明細一覧(値.stream()
                .map(明細 -> Map.entry(明細, 今の在庫数.applyAsInt(明細.製品())))
                .filter(組 -> 組.getKey().帳簿数() != 組.getValue())
                .map(組 -> 組.getKey().数え直す(組.getValue()))
                .toList());
    }

    棚卸明細一覧 数え直す(棚卸明細一覧 取り直した) {
        return new 棚卸明細一覧(値.stream()
                .map(明細 -> 取り直した.値.stream()
                        .filter(一つ -> 一つ.製品().equals(明細.製品())).findFirst()
                        .orElse(明細))
                .toList());
    }

    public 棚卸明細一覧 差異のある明細() {
        return new 棚卸明細一覧(値.stream().filter(明細 -> 明細.差異() != 0).toList());
    }

    boolean 数え終えていない() {
        return 値.stream().anyMatch(明細 -> 明細.実数() == null);
    }

    boolean 理由が足りない() {
        return 値.stream().anyMatch(棚卸明細::理由がない);
    }
}
