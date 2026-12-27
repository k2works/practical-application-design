package com.example.salesmanagement.security.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 認可の単位となる業務の操作。監査ログの操作の区分（登録、更新など）とは別のもの。
 */
@ValueObject
public enum 操作 {
    店頭販売,
    販売の取消,
    前日以前の販売の取消,
    後入力,
    七日より前の後入力,
    顧客,
    提案,
    案内,
    商品の管理,
    売上の参照,
    利用者の管理,
    監査ログの参照,
    入荷の記録,
    引当と出庫,
    補充入庫,
    棚卸,
    在庫照会,
    期限の通知,
    期限閾値の設定,
    商品企画,
    試作の記録,
    販売反応,
    EC注文,
    顧客統合,
    EC出荷,
    出荷後の統合解除
}
