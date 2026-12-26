package com.example.salesmanagement.ecorder.application;

import com.example.salesmanagement.customer.domain.電話番号;
import com.example.salesmanagement.ecorder.domain.EC注文;
import com.example.salesmanagement.ecorder.domain.EC注文の状態;
import com.example.salesmanagement.ecorder.domain.EC注文の要約の一覧;
import com.example.salesmanagement.ecorder.domain.EC注文リポジトリ;
import com.example.salesmanagement.ecorder.domain.EC注文明細;
import com.example.salesmanagement.ecorder.domain.EC注文番号;
import com.example.salesmanagement.ecorder.domain.EC顧客;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.監査の記録;
import com.example.salesmanagement.shared.監査操作;
import com.example.salesmanagement.shared.記録の対象;
import com.example.salesmanagement.shared.顧客の表示;
import com.example.salesmanagement.shared.顧客番号;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 顧客統合の画面に出す内容（US-37）。氏名と電話は一部を伏せて見せ、メールと住所は出さない。
 * 注文の中身（商品・数量・金額）と、候補のフリガナ・最終来店日は、同じ人かを見分ける材料として出す（H21 の決定 1）。
 * 詳細を開いたことは、注文番号だけで監査（閲覧）に残す。
 */
@Service
public class EC顧客統合の照会 {

    private final EC注文リポジトリ 注文一覧;
    private final EC顧客の統合候補 候補;
    private final 候補の見分け 見分け;
    private final 監査の記録 監査;

    EC顧客統合の照会(EC注文リポジトリ 注文一覧, EC顧客の統合候補 候補, 候補の見分け 見分け, 監査の記録 監査) {
        this.注文一覧 = 注文一覧;
        this.候補 = 候補;
        this.見分け = 見分け;
        this.監査 = 監査;
    }

    @Transactional(readOnly = true)
    public 統合の一覧 一覧() {
        EC注文の要約の一覧 すべて = 注文一覧.要約の一覧();
        return new 統合の一覧(すべて.絞る(EC注文の状態.取込済), すべて.絞る(EC注文の状態.顧客確定));
    }

    /** 顧客番号の手入力で、統合する前に相手を見せる。見つからなければ、理由つきで断る。 */
    @Transactional(readOnly = true)
    public 候補の表示 相手を確かめる(String 入力) {
        return 見分け.相手を確かめる(new 顧客番号(入力.strip()));
    }

    @Transactional
    public 統合の詳細 詳細(EC注文番号 番号) {
        EC注文 注文 = 注文一覧.探す(番号).orElseThrow(() -> new 業務ルール違反("EC 注文が見つかりません"));
        EC顧客 顧客 = 注文.内容().顧客();
        監査.記録する(監査操作.閲覧, new 記録の対象("EC顧客データ", 番号.値()), "顧客統合の画面で表示");
        var 候補の一覧 = 見分け.候補を見分ける(候補.探す(番号).候補().toList());
        顧客の表示 統合先 = 見分け.統合先を見せる(候補.統合先(番号)).orElse(null);
        List<EC注文明細> 明細 = 注文.内容().明細().明細().toList();
        long 合計 = 明細.stream().mapToLong(行 -> 行.金額().円()).sum();
        return new 統合の詳細(番号, 注文.状態(), 顧客.氏名(), 顧客.電話番号().map(電話番号::伏せた表示).orElse(""), 明細, 合計,
                候補の一覧, 統合先);
    }
}
