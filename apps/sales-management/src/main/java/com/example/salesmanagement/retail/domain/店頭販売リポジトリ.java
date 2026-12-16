package com.example.salesmanagement.retail.domain;

import com.example.salesmanagement.sales.domain.集計期間;
import com.example.salesmanagement.shared.annotation.livingdocument.MustSee;
import com.example.salesmanagement.shared.商品コードの一覧;
import com.example.salesmanagement.shared.顧客番号;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;
import org.jmolecules.ddd.annotation.Repository;

/**
 * 店頭販売の記録。
 */
@MustSee(topic = MustSee.題材.アーキテクチャ,
        description = "保存の口は、ドメインが業務の言葉で宣言する。")
@Repository
public interface 店頭販売リポジトリ {

    店頭販売の記録先 登録する(店頭販売 店頭販売);

    Optional<記録した販売> 探す(UUID 確定要求ID);

    /** 指定した日の販売を、新しい順に返す。 */
    販売の一覧 その日の販売(LocalDate 日);

    /** 販売が、その顧客のものか。提案が引き継ぐ販売の確認。 */
    boolean 顧客の販売である(String 店頭販売番号, 顧客番号 顧客);

    /** 販売にある商品のコード（行の順）。 */
    商品コードの一覧 販売の商品(String 店頭販売番号);

    /** 同じ控え番号の後入力が、すでにあるか。 */
    boolean 控え番号がある(String 控え番号);

    /** 日時と税込の合計が同じ後入力の販売が、すでにあるか。控え番号のない控えの重複の確認。 */
    boolean 同じ日時と合計の後入力がある(LocalDateTime 販売日時, long 税込の合計);

    /** 販売の明細を、行の順に返す。取り消す前に確かめるため。 */
    販売の明細の一覧 明細(String 販売番号);

    /** 取り消す販売を、番号で探す。 */
    Optional<取消の対象> 取消の対象を探す(String 販売番号);

    /** 取消を追記する。赤伝は、売上の側で先に起こしておく。 */
    void 取り消す(取消の記録 記録, long 赤伝売上ID);

    /**
     * 期間の販売の明細を、販売日時の順に返す。販売の行は販売日、取消の行は取消日で期間に入れる。
     * 件数が上限を超えたかを知らせるため、上限より 1 行多く読む。
     */
    販売ごとの明細の一覧 期間の明細(集計期間 期間);

    /** 指定した日時以降に確定した販売に含まれる件数を、商品ごとに数える。 */
    販売回数 販売回数を数える(LocalDateTime 以降);
}
