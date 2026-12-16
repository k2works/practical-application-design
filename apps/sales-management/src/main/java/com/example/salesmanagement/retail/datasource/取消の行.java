package com.example.salesmanagement.retail.datasource;

import java.time.LocalDateTime;

/** 店頭販売取消データへ追記する 1 行。 */
public record 取消の行(
        long 販売ID, String 理由, String 備考, LocalDateTime 取消日時, String 取消者コード, long 赤伝売上ID) {
}
