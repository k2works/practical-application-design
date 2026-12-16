package com.example.salesmanagement.security.domain;

import java.time.LocalDate;
import org.jmolecules.ddd.annotation.Repository;

/**
 * 監査ログの保管庫。記録は追記だけを行う。
 */
@Repository
public interface 監査記録リポジトリ {

    void 記録する(監査記録 記録);

    監査対象の設定 監査対象の設定を読む();

    /** 条件で絞り込んだ監査ログを、新しい順に最大件数まで返す。 */
    監査ログの一覧 絞り込む(監査の絞り込み 条件);

    /** 期間にある記録の、対象の表の名前（重複なし）。画面の候補に使う。 */
    対象の表の一覧 対象の表(LocalDate 開始, LocalDate 終了);
}
