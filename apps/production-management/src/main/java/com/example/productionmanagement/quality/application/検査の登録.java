package com.example.productionmanagement.quality.application;

import com.example.productionmanagement.planning.domain.ロット番号;
import com.example.productionmanagement.planning.domain.生産ロット;
import com.example.productionmanagement.planning.domain.生産ロットリポジトリ;
import com.example.productionmanagement.quality.domain.検査;
import com.example.productionmanagement.quality.domain.検査の内容;
import com.example.productionmanagement.quality.domain.検査リポジトリ;
import com.example.productionmanagement.shared.業務ルール違反;
import com.example.productionmanagement.shared.登録済み;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 検査を登録し、ロットを検査済にする。どこかで断ると、すべて元に戻る。 */
@Service
public class 検査の登録 {

    private final 生産ロットリポジトリ ロットの保管庫;
    private final 検査リポジトリ 検査の保管庫;
    private final 検査の実施 実施;
    private final Clock 時計;

    public 検査の登録(生産ロットリポジトリ ロットの保管庫, 検査リポジトリ 検査の保管庫, 検査の実施 実施, Clock 時計) {
        this.ロットの保管庫 = ロットの保管庫;
        this.検査の保管庫 = 検査の保管庫;
        this.実施 = 実施;
        this.時計 = 時計;
    }

    /** 工程の完了と同じく、ロットを押さえてから、送り直しをほかの判定より先に見分ける。 */
    @Transactional
    public 検査 登録する(ロット番号 番号, 検査の内容 内容) {
        LocalDateTime 今 = LocalDateTime.now(時計);
        生産ロット ロット = ロットの保管庫.押さえて読む(番号)
                .orElseThrow(() -> new 業務ルール違反("ロットを選び直してください"));
        Optional<検査> 一度目 = 検査の保管庫.要求の検査(内容.要求());
        if (一度目.isPresent()) {
            return 一度目.filter(検査 -> 検査.同じ登録である(番号, 内容)).orElseThrow(登録済み::違う内容);
        }
        生産ロット 検査後 = ロット.検査を終える();
        検査 検査 = 実施.検査する(ロット, 内容, 今);
        ロットの保管庫.状態を保存する(検査後);
        return 検査;
    }
}
