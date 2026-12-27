package com.example.salesmanagement.ecorder.application;

import com.example.salesmanagement.ecorder.domain.EC注文リポジトリ;
import com.example.salesmanagement.ecorder.domain.出荷後キャンセルリポジトリ;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 出荷後に EC 側のキャンセルが来た注文の一覧（G6）。自動では戻さず、人が対応する。 */
@Service
public class 人が対応する注文の照会 {

    private final 出荷後キャンセルリポジトリ キャンセル一覧;
    private final EC注文リポジトリ 注文一覧;

    public 人が対応する注文の照会(出荷後キャンセルリポジトリ キャンセル一覧, EC注文リポジトリ 注文一覧) {
        this.キャンセル一覧 = キャンセル一覧;
        this.注文一覧 = 注文一覧;
    }

    @Transactional(readOnly = true)
    public 人が対応する注文の一覧 一覧() {
        return new 人が対応する注文の一覧(キャンセル一覧.すべて().並び().stream()
                .flatMap(記録 -> 注文一覧.探す(記録.注文()).stream()
                        .map(注文 -> new 人が対応する注文(記録.注文(), 注文.内容().注文日時(), 記録.受信日時())))
                .toList());
    }
}
