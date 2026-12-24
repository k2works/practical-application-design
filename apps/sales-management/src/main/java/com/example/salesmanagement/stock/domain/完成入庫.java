package com.example.salesmanagement.stock.domain;

import com.example.salesmanagement.product.domain.温度帯;
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.業務ルール違反;
import java.time.LocalDate;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

/**
 * 完成入庫（集約ルート・コト）。製造指示なしの補充入庫で、完成品のロットを作る。記録した後は変えない。
 */
@AggregateRoot
public record 完成入庫(
        @Identity 完成入庫番号 番号, 商品コード 商品コード, LocalDate 完成日, int 数量, 期限 期限,
        原料の使用の一覧 使う原料, 再送防止の識別子 識別子) {

    public static 完成入庫 受け付ける(完成入庫番号 番号, 完成入庫の申込み 申込み, LocalDate 今日) {
        if (申込み.数量() <= 0) {
            throw new 業務ルール違反("数量は 1 以上で入力してください");
        }
        if (申込み.期限() == null) {
            throw new 業務ルール違反("期限を入力してください");
        }
        if (申込み.期限().切れている(今日)) {
            throw new 業務ルール違反("期限が切れています。期限は今日以降にしてください");
        }
        return new 完成入庫(番号, 申込み.商品コード(), 今日, 申込み.数量(), 申込み.期限(), 申込み.原料(), 申込み.識別子());
    }

    /** 作った完成品を、製品の在庫ロットにする。 */
    public 在庫ロット 製品ロットにする(ロット番号 ロット, 保管場所 場所, 温度帯 温度帯) {
        return new 在庫ロット(ロット, 商品コード, 在庫区分.製品, 温度帯, 場所, 期限, 数量);
    }
}
