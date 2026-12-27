package com.example.productionmanagement.inventory.application;

import com.example.productionmanagement.inventory.domain.移行先;
import com.example.productionmanagement.inventory.domain.移行在庫リポジトリ;
import com.example.productionmanagement.inventory.domain.移行在庫ファイル;
import com.example.productionmanagement.inventory.domain.製品の集まり;
import com.example.productionmanagement.master.domain.製品;
import com.example.productionmanagement.master.domain.製品リポジトリ;
import com.example.productionmanagement.shared.監査の対象;
import com.example.productionmanagement.shared.監査の記録;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 導入の時点の製品在庫を、CSV でまとめて受け入れる（運用設計 9.1）。 */
@Service
public class 移行在庫の登録 {

    private final 移行在庫リポジトリ 移行の保管庫;
    private final 製品リポジトリ 製品の保管庫;
    private final 監査の記録 監査;
    private final Clock 時計;

    public 移行在庫の登録(移行在庫リポジトリ 移行の保管庫, 製品リポジトリ 製品の保管庫, 監査の記録 監査, Clock 時計) {
        this.移行の保管庫 = 移行の保管庫;
        this.製品の保管庫 = 製品の保管庫;
        this.監査 = 監査;
        this.時計 = 時計;
    }

    /** 誤りがあれば何も登録せず、行ごとの理由を返す。 */
    @Transactional
    public 移行在庫ファイル 登録する(byte[] ファイル) {
        製品の集まり 在庫あり = 移行の保管庫.押さえて在庫のある製品を読む();
        製品の集まり 登録済み = new 製品の集まり(製品の保管庫.すべての製品().値().stream()
                .map(製品::コード)
                .collect(Collectors.toSet()));
        移行在庫ファイル 読んだ結果 = 移行在庫ファイル.読む(ファイル, new 移行先(登録済み, 在庫あり));
        if (読んだ結果.登録できる()) {
            LocalDateTime 日時 = LocalDateTime.now(時計);
            読んだ結果.内容().値().forEach(一件 -> 移行の保管庫.受け入れる(一件, 日時));
            監査.確定した(new 監査の対象("在庫受払データ", "移行"), "");
        }
        return 読んだ結果;
    }
}
