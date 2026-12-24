package com.example.salesmanagement.stock.domain;

import java.time.LocalDate;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 棚卸の確定。確定日と、ロットごとの明細。履歴に追記する調整は、明細から導く。
 */
@ValueObject
public record 棚卸の確定(棚卸番号 番号, LocalDate 確定日, 棚卸明細の一覧 明細) {

    public 調整の一覧 調整() {
        return new 調整の一覧(明細.明細().stream().flatMap(一つ -> 一つ.調整().stream()).toList());
    }
}
