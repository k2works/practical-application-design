package com.example.salesmanagement.ecorder.application;

import com.example.salesmanagement.ecorder.domain.EC出荷リポジトリ;
import com.example.salesmanagement.ecorder.domain.EC注文リポジトリ;
import com.example.salesmanagement.ecorder.domain.EC注文番号;
import com.example.salesmanagement.ecorder.domain.出荷後キャンセルリポジトリ;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 出荷後に EC 側のキャンセルが来た注文の一覧（G6）。自動では戻さず、人が対応する。
 * どの荷物か分かるよう、配送番号と届け先の氏名を添える（電話・住所は出さない）。
 * あわせて、出荷指示のあとに取り消された注文（G12。梱包を止める知らせ）も返す。どちらも「キャンセルの知らせ」を画面に出す照会。
 */
@Service
public class 人が対応する注文の照会 {

    /** 画面に出す、取り消された出荷指示の件数。古いものは出ないが、状態の履歴には残る。 */
    public static final int 取り消された出荷指示の件数 = 取り消された出荷指示の照会.件数;

    private final 出荷後キャンセルリポジトリ キャンセル一覧;
    private final EC注文リポジトリ 注文一覧;
    private final EC出荷リポジトリ 出荷一覧;
    private final 取り消された出荷指示の照会 取り消された指示;

    public 人が対応する注文の照会(出荷後キャンセルリポジトリ キャンセル一覧, EC注文リポジトリ 注文一覧, EC出荷リポジトリ 出荷一覧,
            取り消された出荷指示の照会 取り消された指示) {
        this.キャンセル一覧 = キャンセル一覧;
        this.注文一覧 = 注文一覧;
        this.出荷一覧 = 出荷一覧;
        this.取り消された指示 = 取り消された指示;
    }

    /** 出荷指示のあとに取り消された注文（配送依頼の出力済みか、品目つき）。 */
    public List<取り消された出荷指示の表示> 取り消された出荷指示() {
        return 取り消された指示.取り消された出荷指示();
    }

    @Transactional(readOnly = true)
    public 人が対応する注文の一覧 一覧() {
        return 一覧を求める();
    }

    /** 対応済みにする前の確認に出す、人が対応する注文 1 件。人が対応する注文でなければ、空。 */
    @Transactional(readOnly = true)
    public Optional<人が対応する注文> 確認の対象(EC注文番号 番号) {
        return 一覧を求める().並び().stream().filter(一件 -> 一件.番号().equals(番号)).findFirst();
    }

    /** 取引は、呼ぶ側の公開メソッドが持つ（同じクラスの中から、取引つきのメソッドを呼ばない）。 */
    private 人が対応する注文の一覧 一覧を求める() {
        return new 人が対応する注文の一覧(キャンセル一覧.すべて().並び().stream()
                .flatMap(記録 -> 注文一覧.探す(記録.注文()).stream()
                        .map(注文 -> new 人が対応する注文(記録.注文(), 注文.内容().注文日時(), 記録.受信日時(), 注文.内容().顧客().氏名(),
                                出荷一覧.探す(記録.注文()).map(出荷 -> 出荷.配送番号().値()).orElse(""))))
                .toList());
    }
}
