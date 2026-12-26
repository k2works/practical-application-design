package com.example.salesmanagement.customer.domain;

import com.example.salesmanagement.shared.仕入先の一覧;
import com.example.salesmanagement.shared.顧客番号;
import java.util.Optional;
import org.jmolecules.ddd.annotation.Repository;

/** 顧客の保管庫。保存の口は、ドメインが業務の言葉で宣言する。 */
@Repository
public interface 顧客リポジトリ {

    /** 取引禁止でない仕入先。コードの順。 */
    仕入先の一覧 仕入先の一覧();

    顧客番号 顧客番号を採番する();

    void 登録する(顧客 顧客);

    /** 案内可否だけを書き換える。 */
    void 案内可否を変える(顧客番号 顧客番号, 案内可否 値);

    Optional<顧客> 顧客番号で探す(顧客番号 顧客番号);

    /** 顧客の読み（フリガナ）。登録の画面は読みを受け取らないので、無いことが多い。無ければ空。 */
    Optional<String> 読みを探す(顧客番号 顧客番号);

    /** 検索語に合う顧客。最大 20 件。 */
    顧客の一覧 探す(顧客の検索語 検索語);

    /** 候補のうち、案内可の顧客だけ。顧客番号の順。存在しない番号は含まない。 */
    顧客の一覧 案内可の顧客を探す(java.util.List<顧客番号> 候補);

    /** 電話番号か会員番号が同じ顧客（同一人物の候補）。 */
    顧客の一覧 同じ識別の顧客を探す(顧客識別 識別);
}
