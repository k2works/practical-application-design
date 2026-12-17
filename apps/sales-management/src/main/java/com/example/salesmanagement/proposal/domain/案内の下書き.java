package com.example.salesmanagement.proposal.domain;

import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

/**
 * 送信する前の案内。条件・件名・本文・除外した顧客だけを持ち、氏名・住所・電話番号は持たない（Q30）。
 * 再開するときは、条件で抽出し直して、除外を重ねる。
 */
@AggregateRoot
public record 案内の下書き(
        @Identity 案内下書き番号 番号, 案内抽出条件 条件, 案内の件名 件名, 案内の本文 本文, 除外した顧客の一覧 除外) {

    public static 案内の下書き 新しく(案内抽出条件 条件, 案内の件名 件名, 案内の本文 本文, 除外した顧客の一覧 除外) {
        return new 案内の下書き(案内下書き番号.新しく(), 条件, 件名, 本文, 除外);
    }

    /** 件名・本文・除外を直す。番号と条件は変わらない（条件を変えるなら、新しい下書きにする）。 */
    public 案内の下書き 直す(案内の件名 新しい件名, 案内の本文 新しい本文, 除外した顧客の一覧 新しい除外) {
        return new 案内の下書き(番号, 条件, 新しい件名, 新しい本文, 新しい除外);
    }
}
