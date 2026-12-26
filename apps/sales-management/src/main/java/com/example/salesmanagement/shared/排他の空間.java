package com.example.salesmanagement.shared;

import org.jmolecules.ddd.annotation.ValueObject;

/**
 * PostgreSQL の advisory lock の鍵の空間。advisory lock は DB 全体で共有する数値なので、用途ごとに空間（1 つ目の int）を分け、
 * 別の用途の鍵とぶつからないようにする。鍵（2 つ目の int）は、空間の中で、用途が決める。
 */
@ValueObject
public enum 排他の空間 {
    /** 商品企画の操作。鍵は、企画番号の hash。 */
    企画の操作(1),
    /** 日次ジョブ。鍵は、ジョブごとの固定の値。 */
    日次ジョブ(2),
    /** EC 注文の操作。鍵は、EC 注文番号の hash。 */
    EC注文(3);

    private final int 空間番号;

    排他の空間(int 空間番号) {
        this.空間番号 = 空間番号;
    }

    public int 値() {
        return 空間番号;
    }
}
