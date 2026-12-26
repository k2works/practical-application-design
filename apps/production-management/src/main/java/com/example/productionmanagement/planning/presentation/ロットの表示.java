package com.example.productionmanagement.planning.presentation;

import com.example.productionmanagement.master.domain.工程;
import com.example.productionmanagement.master.domain.工程一覧;
import com.example.productionmanagement.master.domain.製品;
import com.example.productionmanagement.master.domain.製品一覧;
import com.example.productionmanagement.planning.domain.生産ロット;
import java.io.Serializable;
import java.util.stream.Collectors;

/** 作ったロットを知らせる内容。次の画面へ渡すので、直列化できるようにする。 */
public record ロットの表示(String number, String order, String product, int quantity, String processes)
        implements Serializable {

    static ロットの表示 作る(生産ロット ロット, 製品一覧 製品, 工程一覧 工程) {
        String 工程の並び = ロット.工程().値().stream()
                .map(一工程 -> 一工程.工順() + ". " + 工程.名称(一工程.工程コード()))
                .collect(Collectors.joining("、"));
        return new ロットの表示(ロット.番号().値(), ロット.対応().番号().受注番号().値(),
                製品.選ぶ(ロット.製品コード()).内容().名称().値(), ロット.数量(), 工程の並び);
    }
}
