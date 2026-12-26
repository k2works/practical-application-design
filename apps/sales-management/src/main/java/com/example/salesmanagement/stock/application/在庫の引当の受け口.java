package com.example.salesmanagement.stock.application;

import com.example.salesmanagement.product.domain.商品リポジトリ;
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.必要な商品;
import com.example.salesmanagement.shared.必要な商品の一覧;
import com.example.salesmanagement.shared.引当番号の一覧;
import com.example.salesmanagement.shared.在庫の引当の窓口;
import com.example.salesmanagement.stock.domain.引当;
import com.example.salesmanagement.stock.domain.引当の状態;
import com.example.salesmanagement.stock.domain.引当番号;
import com.example.salesmanagement.stock.domain.呼び出し元;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Stream;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** EC 注文へ、在庫の引当を答える。共有の窓口を、在庫のコンテキストで満たす（既存の引当の規則をそのまま使う）。 */
@Component
public class 在庫の引当の受け口 implements 在庫の引当の窓口 {

    private final 引当の記録 記録;
    private final 商品リポジトリ 商品一覧;

    public 在庫の引当の受け口(引当の記録 記録, 商品リポジトリ 商品一覧) {
        this.記録 = 記録;
        this.商品一覧 = 商品一覧;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean 足りる(必要な商品の一覧 必要) {
        Map<商品コード, Integer> 合計 = new LinkedHashMap<>();
        必要.行().flatMap(this::構成商品に展開する).forEach(行 -> 合計.merge(行.商品(), 行.数量(), Integer::sum));
        return 合計.entrySet().stream().allMatch(組 -> 記録.見込む(組.getKey(), 組.getValue()).確定できる());
    }

    private Stream<必要な商品> 構成商品に展開する(必要な商品 行) {
        return 商品一覧.今の構成を探す(行.商品())
                .map(構成 -> 構成.内訳().明細().stream()
                        .map(明細 -> new 必要な商品(明細.構成商品コード(), 行.数量() * 明細.数量())))
                .orElseGet(() -> Stream.of(行));
    }

    @Override
    @Transactional
    public 引当番号の一覧 引き当てる(商品コード 商品, int 数量, String 注文番号) {
        return new 引当番号の一覧(記録.引当を求める(new 引当の依頼(商品, 数量, new 呼び出し元(呼び出し元の種別, 注文番号)))
                .引当().stream().map(引当::番号).map(引当番号::値).toList());
    }

    @Override
    @Transactional
    public void 出庫する(String 引当番号) {
        引当番号 番号 = new 引当番号(引当番号);
        // すでに出庫済なら何もしない（出荷の記録の再送で、出庫を二重にしない）。
        if (記録.引当を探す(番号).状態() == 引当の状態.出庫済) {
            return;
        }
        記録.出庫する(番号);
    }

    @Override
    @Transactional
    public void 取り消す(String 引当番号) {
        引当番号 番号 = new 引当番号(引当番号);
        // 在庫の側で、すでに取り消されていれば、何もしない（取り消しの重ね掛けで、EC のキャンセルを止めない）。
        if (記録.引当を探す(番号).状態() == 引当の状態.取消) {
            return;
        }
        記録.取り消す(番号);
    }
}
