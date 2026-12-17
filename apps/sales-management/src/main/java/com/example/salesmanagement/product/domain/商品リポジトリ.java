package com.example.salesmanagement.product.domain;

import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.商品コードの一覧;
import java.time.LocalDate;
import java.util.Optional;
import org.jmolecules.ddd.annotation.Repository;

/**
 * 商品の保管庫。
 */
@Repository
public interface 商品リポジトリ {

    商品コード 商品コードを採番する();

    void 登録する(商品 商品);

    Optional<商品> 商品コードで探す(商品コード 商品コード);

    /** 商品の更新と販売終了を保存し、変更履歴に残す。区分と販売単位は書き換えない。 */
    void 更新する(商品 変更前, 商品 変更後);

    /** 変更前と変更後の履歴の差（閉じた期間と、加えた条件）を保存し、変更履歴に残す。 */
    void 販売条件を保存する(商品コード 商品コード, 販売条件の履歴 変更前, 販売条件の履歴 変更後);

    /** 指定日に店頭で販売できるときだけ答える。 */
    default Optional<店頭の商品> 店頭の商品を探す(商品コード 商品コード, LocalDate 指定日) {
        return 商品コードで探す(商品コード).flatMap(商品 -> 商品.店頭の商品(指定日));
    }

    default Optional<String> 商品名を探す(商品コード 商品コード) {
        return 商品コードで探す(商品コード).map(商品 -> 商品.内容().名称().名称());
    }

    /** 分類（下位の分類を含む）に属する商品のコード。販売終了の商品も含む。商品コードの順。 */
    商品コードの一覧 分類の商品コードを探す(String 分類コード);

    /** 管理の一覧。販売終了の商品も含め、名称か読みの一部で探す。最大 100 件。 */
    商品の一覧 名称で探す(String 名称の一部);

    /** 指定日に店頭で販売できる商品を、区分と名称か読みの一部で探す。 */
    商品の一覧 店頭で販売できる商品を探す(String 名称の一部, 商品区分 区分, LocalDate 指定日);

    /** 指定日に店頭で販売できる商品を、名称か読みの一部で探す。 */
    商品の一覧 店頭で販売できる商品を探す(String 名称の一部, LocalDate 指定日);
}
