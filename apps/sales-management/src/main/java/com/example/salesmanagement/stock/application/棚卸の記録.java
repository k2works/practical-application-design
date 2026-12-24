package com.example.salesmanagement.stock.application;

import com.example.salesmanagement.shared.監査の記録;
import com.example.salesmanagement.shared.監査操作;
import com.example.salesmanagement.shared.記録の対象;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.stock.domain.保管場所;
import com.example.salesmanagement.stock.domain.入荷リポジトリ;
import com.example.salesmanagement.stock.domain.帳簿の一覧;
import com.example.salesmanagement.stock.domain.数えた結果の一覧;
import com.example.salesmanagement.stock.domain.棚卸;
import com.example.salesmanagement.stock.domain.棚卸リポジトリ;
import com.example.salesmanagement.stock.domain.棚卸の確定;
import com.example.salesmanagement.stock.domain.棚卸番号;
import com.example.salesmanagement.stock.domain.棚卸明細;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 棚卸の開始と確定（US-33）。確定・明細・調整の履歴・監査を、1 つの取引で残す。監査の備考に個人情報は入れない。
 */
@Service
public class 棚卸の記録 {

    private final 入荷リポジトリ 保管場所一覧;
    private final 棚卸リポジトリ 棚卸一覧;
    private final Clock 時計;
    private final 監査の記録 監査;

    public 棚卸の記録(入荷リポジトリ 保管場所一覧, 棚卸リポジトリ 棚卸一覧, Clock 時計, 監査の記録 監査) {
        this.保管場所一覧 = 保管場所一覧;
        this.棚卸一覧 = 棚卸一覧;
        this.時計 = 時計;
        this.監査 = 監査;
    }

    @Transactional
    public 棚卸 開始する(String 保管場所コード) {
        LocalDate 今日 = LocalDate.now(時計);
        保管場所 場所 = new 保管場所(保管場所コード);
        if (!保管場所一覧.保管場所がある(場所)) {
            throw new 業務ルール違反("保管場所 " + 保管場所コード + " がありません");
        }
        棚卸 始めた棚卸 = 棚卸.開始する(棚卸一覧.棚卸番号を採番する(今日), 場所, 今日);
        棚卸一覧.開始を記録する(始めた棚卸);
        監査.記録する(監査操作.登録, new 記録の対象("棚卸データ", 始めた棚卸.番号().値()), "棚卸の開始: " + 場所.コード());
        return 始めた棚卸;
    }

    @Transactional
    public 棚卸の確定 確定する(String 番号, 数えた結果の一覧 数えた結果) {
        棚卸番号 識別子 = new 棚卸番号(番号);
        棚卸 対象 = 棚卸一覧.探す(識別子).orElseThrow(() -> new 業務ルール違反("棚卸 " + 番号 + " がありません"));
        if (棚卸一覧.確定済みか(識別子)) {
            throw new 業務ルール違反("棚卸 " + 番号 + " は、確定済みです");
        }
        帳簿の一覧 帳簿 = 棚卸一覧.帳簿を探す(対象.場所());
        棚卸の確定 確定 = 対象.確定する(帳簿, 数えた結果, LocalDate.now(時計));
        棚卸一覧.確定を記録する(確定, LocalDateTime.now(時計));
        long 廃棄 = 確定.明細().明細().stream().filter(棚卸明細::廃棄).count();
        監査.記録する(監査操作.登録, new 記録の対象("棚卸確定データ", 番号),
                "棚卸の確定: 保管場所 " + 対象.場所().コード() + "、調整 " + 確定.調整().調整().size() + " ロット、廃棄 " + 廃棄 + " ロット");
        return 確定;
    }
}
