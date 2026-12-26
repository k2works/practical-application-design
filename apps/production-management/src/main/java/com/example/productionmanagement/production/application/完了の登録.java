package com.example.productionmanagement.production.application;

import com.example.productionmanagement.master.domain.担当者リポジトリ;
import com.example.productionmanagement.planning.domain.ロット番号;
import com.example.productionmanagement.planning.domain.生産ロット;
import com.example.productionmanagement.planning.domain.生産ロットリポジトリ;
import com.example.productionmanagement.production.domain.完了の内容;
import com.example.productionmanagement.production.domain.実績の証;
import com.example.productionmanagement.production.domain.工程実績;
import com.example.productionmanagement.production.domain.工程実績リポジトリ;
import com.example.productionmanagement.shared.業務ルール違反;
import com.example.productionmanagement.shared.登録済み;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 工程の完了を記録し、ロットの状態を進める。 */
@Service
public class 完了の登録 {

    private final 生産ロットリポジトリ ロットの保管庫;
    private final 工程実績リポジトリ 実績の保管庫;
    private final 担当者リポジトリ 担当者の保管庫;
    private final Clock 時計;

    public 完了の登録(生産ロットリポジトリ ロットの保管庫, 工程実績リポジトリ 実績の保管庫,
            担当者リポジトリ 担当者の保管庫, Clock 時計) {
        this.ロットの保管庫 = ロットの保管庫;
        this.実績の保管庫 = 実績の保管庫;
        this.担当者の保管庫 = 担当者の保管庫;
        this.時計 = 時計;
    }

    /**
     * ロットを先に押さえてから実績を読むので、2 人が同時に登録しても、後の人は登録済みと分かる。
     * 送り直しは、ほかの判定より先に見分ける。一度目の後にロットや担当者の状態が変わっていても、一度目の結果を返す。
     */
    @Transactional
    public 工程実績 完了する(ロット番号 番号, int 工順, 完了の内容 内容) {
        LocalDateTime 今 = LocalDateTime.now(時計);
        生産ロット ロット = ロットの保管庫.押さえて読む(番号)
                .orElseThrow(() -> new 業務ルール違反("ロットを選び直してください"));
        Optional<工程実績> 一度目 = 実績の保管庫.要求の実績(内容.要求());
        if (一度目.isPresent()) {
            return 一度目.filter(実績 -> 実績.同じ登録である(番号, 工順, 内容)).orElseThrow(登録済み::違う内容);
        }
        return 新しく登録する(ロット, 工順, 内容, 今);
    }

    private 工程実績 新しく登録する(生産ロット ロット, int 工順, 完了の内容 内容, LocalDateTime 今) {
        担当者の保管庫.有効な担当者(今.toLocalDate()).選ぶ(内容.担当者());
        工程実績 実績 = 実績の保管庫.完了の実績(List.of(ロット.番号())).完了する(
                ロット, 工順, 内容, new 実績の証(実績の保管庫.実績番号を採番する(今.toLocalDate()), 今));
        実績の保管庫.登録する(実績);
        ロットの保管庫.状態を保存する(ロット.工程を終える(工順));
        return 実績;
    }
}
