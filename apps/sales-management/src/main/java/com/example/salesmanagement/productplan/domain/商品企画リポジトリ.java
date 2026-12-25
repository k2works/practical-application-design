package com.example.salesmanagement.productplan.domain;

import java.time.LocalDate;
import java.util.Optional;
import org.jmolecules.ddd.annotation.Repository;

/**
 * 商品企画の保管庫。企画・試作・判断は追記だけ。状態は、試作と判断の有無から導く。
 */
@Repository
public interface 商品企画リポジトリ {

    企画番号 企画番号を採番する(LocalDate 日付);

    void 起こしを記録する(商品企画 企画);

    /** 企画の行を押さえて読む（同じ企画への同時の操作を、直列にする）。取引の中で使う。 */
    Optional<商品企画> 押さえて探す(企画番号 番号);

    Optional<商品企画> 探す(企画番号 番号);

    商品企画の一覧 一覧();

    void 試作を記録する(企画番号 番号, 試作の記録 記録);

    /** 採用・見送り・商品登録済・販売中を記録する。理由は、採用と見送りだけ。 */
    void 状態を記録する(企画番号 番号, 企画の状態 状態, String 理由);
}
