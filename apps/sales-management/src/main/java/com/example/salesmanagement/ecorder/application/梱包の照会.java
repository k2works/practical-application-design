package com.example.salesmanagement.ecorder.application;

import com.example.salesmanagement.ecorder.domain.EC引当の行の一覧;
import com.example.salesmanagement.ecorder.domain.EC商品対応の一覧;
import com.example.salesmanagement.ecorder.domain.EC商品対応リポジトリ;
import com.example.salesmanagement.ecorder.domain.EC注文;
import com.example.salesmanagement.ecorder.domain.EC注文の状態;
import com.example.salesmanagement.ecorder.domain.EC注文リポジトリ;
import com.example.salesmanagement.ecorder.domain.配送方法;
import com.example.salesmanagement.shared.商品名の照会;
import com.example.salesmanagement.shared.業務ルール違反;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 梱包一覧（出荷指示済の注文）を、自社の商品名・数量・配送方法つきで求める（US-39）。顧客の個人情報は返さない。 */
@Service
public class 梱包の照会 {

    private final EC注文リポジトリ 注文一覧;
    private final EC商品対応リポジトリ 対応表;
    private final 配送の手配 配送;
    private final 商品名の照会 商品名;

    public 梱包の照会(EC注文リポジトリ 注文一覧, EC商品対応リポジトリ 対応表, 配送の手配 配送, 商品名の照会 商品名) {
        this.注文一覧 = 注文一覧;
        this.対応表 = 対応表;
        this.配送 = 配送;
        this.商品名 = 商品名;
    }

    @Transactional(readOnly = true)
    public 梱包の一覧 梱包() {
        EC商品対応の一覧 対応 = 対応表.現在の対応();
        List<梱包の注文> 注文 = new ArrayList<>();
        注文一覧.要約の一覧().絞る(EC注文の状態.出荷指示済).要約()
                .forEach(要約 -> 注文一覧.探す(要約.番号()).ifPresent(一件 -> 注文.add(梱包にする(一件, 対応))));
        return new 梱包の一覧(注文);
    }

    /** 出荷指示済の注文 1 件を、梱包の 1 件にする。 */
    public 梱包の注文 梱包にする(EC注文 注文, EC商品対応の一覧 対応) {
        var 行 = 注文.出荷の行(対応);
        List<梱包の品> 品 = 行.行()
                .map(一行 -> new 梱包の品(商品名.名称(一行.商品()).orElse(一行.商品().値()), 一行.数量())).toList();
        return new 梱包の注文(注文.番号(), 注文.内容().注文日時(), 配送方法(行), 品);
    }

    /** 出荷指示済の注文を、対応表を 1 回だけ読んで、梱包にする（配送依頼の出力が使う）。 */
    @Transactional(readOnly = true)
    public List<梱包の注文> 梱包にする(List<EC注文> 注文) {
        EC商品対応の一覧 対応 = 対応表.現在の対応();
        return 注文.stream().map(一件 -> 梱包にする(一件, 対応)).toList();
    }

    private 配送方法 配送方法(EC引当の行の一覧 行) {
        try {
            return 配送.決める(行);
        } catch (業務ルール違反 _) {
            return null;
        }
    }
}
