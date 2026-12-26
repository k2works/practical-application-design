package com.example.salesmanagement.shared;

import org.jmolecules.ddd.annotation.ValueObject;

/**
 * PostgreSQL の advisory lock の鍵の空間。advisory lock は DB 全体で共有する数値なので、用途ごとに空間（1 つ目の int）を分け、
 * 別の用途の鍵とぶつからないようにする。鍵（2 つ目の int）は、空間の中で決める。
 */
@ValueObject
public final class 排他の空間 {

    /** 商品企画の操作。鍵は、企画番号の hash。 */
    public static final int 企画の操作 = 1;

    /** 日次ジョブ。鍵は、ジョブごとの固定の値。 */
    public static final int 日次ジョブ = 2;

    /** 日次ジョブの鍵：期限の確認。 */
    public static final int 期限の確認の鍵 = 1;

    private 排他の空間() {
    }
}
