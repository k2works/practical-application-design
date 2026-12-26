package com.example.salesmanagement.ecorder.domain;

import com.example.salesmanagement.shared.業務ルール違反;
import java.time.LocalDateTime;
import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * EC から受け取った注文の中身（注文日時・配送先・顧客・明細）。配送先と顧客は個人情報なので、文字列表現（ログ）に出さない。
 */
@ValueObject
public record EC注文の内容(LocalDateTime 注文日時, String 配送先, EC顧客 顧客, EC注文明細の一覧 明細) {

    private static final int 配送先の上限 = 300;

    public EC注文の内容 {
        if (注文日時 == null) {
            throw new 業務ルール違反("注文日時がありません");
        }
        if (配送先 == null || 配送先.isBlank() || 配送先.strip().length() > 配送先の上限) {
            throw new 業務ルール違反("配送先は、1〜" + 配送先の上限 + " 文字で入力してください");
        }
        配送先 = 配送先.strip();
    }

    public static EC注文の内容 作る(LocalDateTime 注文日時, String 配送先, EC顧客 顧客, List<EC注文明細> 明細) {
        return new EC注文の内容(注文日時, 配送先, 顧客, new EC注文明細の一覧(明細));
    }

    @Override
    public String toString() {
        return "EC注文の内容(個人情報は出さない)";
    }
}
