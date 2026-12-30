package com.example.salesmanagement.ecorder.application;

import com.example.salesmanagement.ecorder.domain.EC注文;
import com.example.salesmanagement.ecorder.domain.EC注文リポジトリ;
import com.example.salesmanagement.ecorder.domain.EC注文番号;
import com.example.salesmanagement.ecorder.domain.出荷後キャンセルリポジトリ;
import com.example.salesmanagement.ecorder.domain.取り消された出荷指示;
import com.example.salesmanagement.ecorder.domain.配送依頼出力リポジトリ;
import java.util.List;
import java.util.Map;
import java.util.Set;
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
    private final 配送依頼出力リポジトリ 出力一覧;
    private final 梱包の照会 梱包;

    public 人が対応する注文の照会(出荷後キャンセルリポジトリ キャンセル一覧, EC注文リポジトリ 注文一覧, 配送依頼出力リポジトリ 出力一覧,
            梱包の照会 梱包) {
        this.キャンセル一覧 = キャンセル一覧;
        this.注文一覧 = 注文一覧;
        this.出力一覧 = 出力一覧;
        this.梱包 = 梱包;
    }

    /** 画面に出す、取り消された出荷指示の件数。古いものは出ないが、状態の履歴には残る。 */
    public static final int 取り消された出荷指示の件数 = 20;

    /**
     * 出荷指示のあとに取り消された注文を、新しい順に、件数まで。状態の履歴から導く（表は足さない）。
     * 配送依頼に出力済みか（配送業者へ依頼が出ているか）と、梱包していた品目を添える。個人情報は出さない。
     */
    @Transactional(readOnly = true)
    public List<取り消された出荷指示の表示> 取り消された出荷指示() {
        List<取り消された出荷指示> 取消 = 注文一覧.取り消された出荷指示(取り消された出荷指示の件数).並び();
        Set<EC注文番号> 出力済み = Set.copyOf(出力一覧.出力済み(取消.stream().map(取り消された出荷指示::注文).toList()).並び());
        List<EC注文> 注文 = 取消.stream().flatMap(一件 -> 注文一覧.探す(一件.注文()).stream()).toList();
        Map<EC注文番号, String> 品目 = 梱包.品目(注文);
        return 取消.stream()
                .map(一件 -> new 取り消された出荷指示の表示(一件.注文(), 一件.取り消した日時(), 出力済み.contains(一件.注文()),
                        品目.getOrDefault(一件.注文(), "")))
                .toList();
    }

    @Transactional(readOnly = true)
    public 人が対応する注文の一覧 一覧() {
        return new 人が対応する注文の一覧(キャンセル一覧.すべて().並び().stream()
                .flatMap(記録 -> 注文一覧.探す(記録.注文()).stream()
                        .map(注文 -> new 人が対応する注文(記録.注文(), 注文.内容().注文日時(), 記録.受信日時())))
                .toList());
    }
}
