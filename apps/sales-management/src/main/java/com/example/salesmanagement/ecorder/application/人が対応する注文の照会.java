package com.example.salesmanagement.ecorder.application;

import com.example.salesmanagement.ecorder.domain.EC注文リポジトリ;
import com.example.salesmanagement.ecorder.domain.出荷後キャンセルリポジトリ;
import com.example.salesmanagement.ecorder.domain.取り消された出荷指示の一覧;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 出荷後に EC 側のキャンセルが来た注文の一覧（G6）。自動では戻さず、人が対応する。
 * あわせて、出荷指示のあとに取り消された注文（G12。梱包を止める知らせ）も返す。どちらも「キャンセルの知らせ」を画面に出す照会。
 */
@Service
public class 人が対応する注文の照会 {

    private final 出荷後キャンセルリポジトリ キャンセル一覧;
    private final EC注文リポジトリ 注文一覧;

    public 人が対応する注文の照会(出荷後キャンセルリポジトリ キャンセル一覧, EC注文リポジトリ 注文一覧) {
        this.キャンセル一覧 = キャンセル一覧;
        this.注文一覧 = 注文一覧;
    }

    /** 画面に出す、取り消された出荷指示の件数。古いものは出ないが、状態の履歴には残る。 */
    public static final int 取り消された出荷指示の件数 = 20;

    /** 出荷指示のあとに取り消された注文を、新しい順に、件数まで。状態の履歴から導く（表は足さない）。個人情報は出さない。 */
    @Transactional(readOnly = true)
    public 取り消された出荷指示の一覧 取り消された出荷指示() {
        return 注文一覧.取り消された出荷指示(取り消された出荷指示の件数);
    }

    @Transactional(readOnly = true)
    public 人が対応する注文の一覧 一覧() {
        return new 人が対応する注文の一覧(キャンセル一覧.すべて().並び().stream()
                .flatMap(記録 -> 注文一覧.探す(記録.注文()).stream()
                        .map(注文 -> new 人が対応する注文(記録.注文(), 注文.内容().注文日時(), 記録.受信日時())))
                .toList());
    }
}
