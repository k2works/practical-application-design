package com.example.salesmanagement.ecorder.application;

import com.example.salesmanagement.ecorder.domain.EC注文リポジトリ;
import com.example.salesmanagement.ecorder.domain.EC注文番号;
import com.example.salesmanagement.ecorder.domain.出荷後キャンセルリポジトリ;
import com.example.salesmanagement.shared.監査の記録;
import com.example.salesmanagement.shared.監査操作;
import com.example.salesmanagement.shared.記録の対象;
import com.example.salesmanagement.shared.業務ルール違反;
import java.time.Clock;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 出荷後にキャンセルが来た注文を、人が対応済みにする（G9）。追記だけで、注文の状態は変えない。
 * もう一度押しても何も起きない（監査も 1 回だけ）。監査には注文番号だけを残す。
 */
@Service
public class 人が対応する注文の対応 {

    private static final String 対象表 = "EC注文データ";

    private final 出荷後キャンセルリポジトリ キャンセル一覧;
    private final EC注文リポジトリ 注文一覧;
    private final 監査の記録 監査;
    private final Clock 時計;

    public 人が対応する注文の対応(出荷後キャンセルリポジトリ キャンセル一覧, EC注文リポジトリ 注文一覧, 監査の記録 監査, Clock 時計) {
        this.キャンセル一覧 = キャンセル一覧;
        this.注文一覧 = 注文一覧;
        this.監査 = 監査;
        this.時計 = 時計;
    }

    @Transactional
    public void 対応済みにする(EC注文番号 番号) {
        注文一覧.押さえる(番号);
        if (!キャンセル一覧.記録がある(番号)) {
            throw new 業務ルール違反("人が対応する注文ではありません（" + 番号.値() + "）");
        }
        if (キャンセル一覧.対応済みにする(番号, LocalDateTime.now(時計))) {
            監査.記録する(監査操作.更新, new 記録の対象(対象表, 番号.値()), "出荷後キャンセルの注文に対応した");
        }
    }
}
