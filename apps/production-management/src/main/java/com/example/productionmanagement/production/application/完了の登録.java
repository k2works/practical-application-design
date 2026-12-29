package com.example.productionmanagement.production.application;

import com.example.productionmanagement.master.domain.担当者コード;
import com.example.productionmanagement.shared.確定要求ID;
import com.example.productionmanagement.production.domain.工程の着手;
import com.example.productionmanagement.production.domain.工程実績一覧;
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
    private final 現場の選択肢の照会 選択肢の照会;
    private final Clock 時計;

    public 完了の登録(生産ロットリポジトリ ロットの保管庫, 工程実績リポジトリ 実績の保管庫,
            現場の選択肢の照会 選択肢の照会, Clock 時計) {
        this.ロットの保管庫 = ロットの保管庫;
        this.実績の保管庫 = 実績の保管庫;
        this.選択肢の照会 = 選択肢の照会;
        this.時計 = 時計;
    }

    /**
     * ロットを先に押さえてから実績を読むので、2 人が同時に登録しても、後の人は登録済みと分かる。
     * 送り直しは、ほかの判定より先に見分ける。一度目の後にロットや担当者の状態が変わっていても、一度目の結果を返す。
     */
    @Transactional
    public 工程実績 完了する(ロット番号 番号, int 工順, 完了の内容 内容, 完了の受け付け方 受け付け方) {
        生産ロット ロット = ロットの保管庫.押さえて読む(番号)
                .orElseThrow(() -> new 業務ルール違反("ロットを選び直してください"));
        Optional<工程実績> 一度目 = 実績の保管庫.要求の実績(内容.要求());
        if (一度目.isPresent()) {
            return 一度目.filter(実績 -> 実績.同じ登録である(番号, 工順, 内容)).orElseThrow(登録済み::違う内容);
        }
        return 新しく登録する(ロット, 工順, 内容, 受け付け方);
    }

    /** 作業の開始を記録する。同じ要求の送り直しは、何もしない。 */
    @Transactional
    public void 着手する(ロット番号 番号, int 工順, 担当者コード 担当者, 確定要求ID 要求) {
        LocalDateTime 今 = LocalDateTime.now(時計);
        生産ロット ロット = ロットの保管庫.押さえて読む(番号)
                .orElseThrow(() -> new 業務ルール違反("ロットを選び直してください"));
        工程実績一覧 記録 = 実績の保管庫.完了の実績(List.of(番号));
        if (記録.着手した要求である(番号, 工順, 要求)) {
            return;
        }
        選択肢の照会.選択肢(今.toLocalDate()).担当者().選ぶ(担当者);
        工程の着手 着手 = 記録.着手する(ロット,
                new 工程の着手(実績の保管庫.実績番号を採番する(今.toLocalDate()), 番号, 工順, 今, 担当者, 要求));
        実績の保管庫.着手を登録する(着手);
        ロットの保管庫.状態を保存する(ロット.着手する());
    }

    private 工程実績 新しく登録する(生産ロット ロット, int 工順, 完了の内容 内容, 完了の受け付け方 受け付け方) {
        LocalDateTime 作業日時 = 受け付け方.作業日時();
        LocalDateTime 今 = LocalDateTime.now(時計);
        if (作業日時 != null && 作業日時.isAfter(今)) {
            throw new 業務ルール違反("作業日・時刻は、いまより前にしてください");
        }
        現場の選択肢 選択肢 = 選択肢の照会.選択肢(今.toLocalDate());
        選択肢.担当者().選ぶ(内容.担当者());
        工程実績一覧 記録 = 実績の保管庫.完了の実績(List.of(ロット.番号()));
        工程実績 実績 = 記録.完了する(
                ロット, 工順, 内容, new 実績の証(実績の保管庫.実績番号を採番する(今.toLocalDate()), 作業日時 == null ? 今 : 作業日時));
        内容.段取時間を確かめる(段取のある設備で行う(ロット, 工順, 選択肢));
        記録.超過を確かめる(ロット, 工順, 内容, 受け付け方.超過を承知());
        実績の保管庫.登録する(実績, 今);
        ロットの保管庫.状態を保存する(ロット.工程を終える(工順, 良品がある(記録, 実績)));
        return 実績;
    }

    /** この完了か、続行する前の完了に、良品があるかどうか。 */
    private static boolean 良品がある(工程実績一覧 記録, 工程実績 実績) {
        return 実績.内容().加工数().値() > 0 || 記録.良品がある(実績.ロット(), 実績.工順());
    }

    private static boolean 段取のある設備で行う(生産ロット ロット, int 工順, 現場の選択肢 選択肢) {
        return ロット.工程().選ぶ(工順)
                .map(工程 -> 選択肢.設備().選ぶ(工程.予定().設備()).内容().段取あり())
                .orElse(false);
    }
}
