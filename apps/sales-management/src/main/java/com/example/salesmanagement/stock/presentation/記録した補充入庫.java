package com.example.salesmanagement.stock.presentation;

import java.util.List;

/**
 * 記録した補充入庫を、次の画面で知らせるための表示用の値。使った原料は「ロット番号 数量」の並び。
 */
public record 記録した補充入庫(String 完成入庫番号, String ロット番号, List<String> 使った原料) {

    public 記録した補充入庫 {
        使った原料 = List.copyOf(使った原料);
    }
}
