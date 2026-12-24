package com.example.salesmanagement.stock.domain;

import com.example.salesmanagement.product.domain.温度帯;
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.業務ルール違反;
import java.time.LocalDate;
import java.util.Optional;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

/**
 * 入荷（集約ルート・コト）。記録した後は変えない。
 * 受領と一部受領は在庫ロットを作る。不受領は記録だけ（理由が要る）。
 */
@AggregateRoot
public record 入荷(
        @Identity 入荷番号 番号, String 仕入先コード, 商品コード 商品コード, LocalDate 入荷日,
        int 入荷数量, int 受入数量, 受領区分 受領区分, 期限 期限, String 理由) {

    private static final int 理由の最大の長さ = 200;

    public static 入荷 受け付ける(入荷番号 番号, 入荷の申込み 申込み, LocalDate 今日) {
        if (申込み.仕入先コード() == null || 申込み.仕入先コード().isBlank()) {
            throw new 業務ルール違反("仕入先を選んでください");
        }
        var 区分 = 受領の判定.判定する(申込み.入荷数量(), 申込み.受入数量(), 申込み.期限(), 今日);
        理由を確かめる(区分, 申込み.理由());
        期限 残す期限 = 区分 == com.example.salesmanagement.stock.domain.受領区分.不受領 ? null : 申込み.期限();
        return new 入荷(番号, 申込み.仕入先コード(), 申込み.商品コード(), 申込み.入荷日(),
                申込み.入荷数量(), 申込み.受入数量(), 区分, 残す期限, 申込み.理由());
    }

    private static void 理由を確かめる(受領区分 区分, String 理由) {
        boolean 理由がある = 理由 != null && !理由.isBlank();
        if (区分 != com.example.salesmanagement.stock.domain.受領区分.受領 && !理由がある) {
            throw new 業務ルール違反("一部受領と不受領は、理由を入力してください");
        }
        if (理由がある && 理由.length() > 理由の最大の長さ) {
            throw new 業務ルール違反("理由は " + 理由の最大の長さ + " 文字までです");
        }
    }
    /** 受け入れた分を、在庫ロットにする。在庫区分は入荷なので原料。不受領は作らない。 */
    public Optional<在庫ロット> 在庫ロットにする(ロット番号 ロット, 保管場所 場所, 温度帯 温度帯) {
        if (受領区分 == com.example.salesmanagement.stock.domain.受領区分.不受領) {
            return Optional.empty();
        }
        return Optional.of(new 在庫ロット(ロット, 商品コード, 在庫区分.原料, 温度帯, 場所, 期限, 受入数量));
    }
}
