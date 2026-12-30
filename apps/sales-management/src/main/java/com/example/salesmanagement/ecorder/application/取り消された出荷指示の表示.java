package com.example.salesmanagement.ecorder.application;

import com.example.salesmanagement.ecorder.domain.EC注文番号;
import java.time.LocalDateTime;

/** 画面に出す、取り消された出荷指示の 1 件。配送依頼に出力済みか、何を梱包していたか。個人情報は持たない。 */
public record 取り消された出荷指示の表示(EC注文番号 注文, LocalDateTime 取り消した日時, boolean 出力済み, String 品目) {
}
