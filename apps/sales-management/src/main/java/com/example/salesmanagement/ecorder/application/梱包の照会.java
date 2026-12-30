package com.example.salesmanagement.ecorder.application;

import com.example.salesmanagement.ecorder.domain.EC引当の行の一覧;
import com.example.salesmanagement.ecorder.domain.EC商品対応の一覧;
import com.example.salesmanagement.ecorder.domain.EC商品対応リポジトリ;
import com.example.salesmanagement.ecorder.domain.EC注文;
import com.example.salesmanagement.ecorder.domain.EC注文の状態;
import com.example.salesmanagement.ecorder.domain.EC注文リポジトリ;
import com.example.salesmanagement.ecorder.domain.EC注文番号;
import com.example.salesmanagement.ecorder.domain.配送方法;
import com.example.salesmanagement.shared.商品名の照会;
import com.example.salesmanagement.shared.業務ルール違反;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 梱包一覧（出荷指示済の注文）を、自社の商品名・数量・配送方法つきで求める（US-39）。梱包一覧は、顧客の個人情報を返さない。
 * 配送番号の確認（{@link #確認の内容}）だけは、送り状の宛名と見比べるために、届け先の氏名を返す（電話番号・住所は返さない）。
 */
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

    /** 注文ごとの品目を、対応表を 1 回だけ読んで求める。状態を問わない（取り消された出荷指示にも出す）。 */
    @Transactional(readOnly = true)
    public Map<EC注文番号, String> 品目(List<EC注文> 注文) {
        EC商品対応の一覧 対応 = 対応表.現在の対応();
        return 注文.stream().collect(Collectors.toMap(EC注文::番号, 一件 -> 品目(一件, 対応)));
    }

    /** 注文の品目（「商品名 × 数量」を「／」でつなぐ）。状態を問わない。求められないときは、その旨。 */
    private String 品目(EC注文 注文, EC商品対応の一覧 対応) {
        try {
            return new 梱包の注文(注文.番号(), 注文.内容().注文日時(), null, 注文.品の行(対応).行()
                    .map(一行 -> new 梱包の品(商品名.名称(一行.商品()).orElse(一行.商品().値()), 一行.数量())).toList()).品目();
        } catch (業務ルール違反 _) {
            return "品目を求められません（商品の対応を確認してください）";
        }
    }

    /** 配送番号の見比べに添える、届け先の氏名と品目。出荷指示済でない注文や、無い注文は、業務ルール違反。 */
    @Transactional(readOnly = true)
    public 配送の確認の内容 確認の内容(EC注文番号 番号) {
        EC注文 注文 = 注文一覧.探す(番号).orElseThrow(() -> new 業務ルール違反("注文が見つかりません（" + 番号.値() + "）"));
        梱包の注文 一件 = 梱包にする(注文, 対応表.現在の対応());
        return new 配送の確認の内容(注文.内容().顧客().氏名(), 一件.品目());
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
