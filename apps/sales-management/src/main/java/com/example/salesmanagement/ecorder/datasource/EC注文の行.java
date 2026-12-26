package com.example.salesmanagement.ecorder.datasource;

import java.time.LocalDateTime;

/** EC 注文の読み出しの 1 行（注文・顧客・現在の状態）。個人情報を含むので、文字列表現に出さない。 */
public record EC注文の行(String 番号, LocalDateTime 日時, String 配送先, String 氏名, String メール, String 電話,
        Boolean 案内の同意, String 状態) {

    @Override
    public String toString() {
        return "EC注文の行(個人情報は出さない)";
    }
}
