package com.example.productionmanagement.quality.application;

import java.time.LocalDateTime;
import com.example.productionmanagement.shared.確定要求ID;
import com.example.productionmanagement.quality.domain.不合格の処置;
import com.example.productionmanagement.planning.domain.ロット番号;
import com.example.productionmanagement.quality.domain.検査;
import com.example.productionmanagement.quality.domain.検査の内容;
import com.example.productionmanagement.quality.domain.検査の証;
import com.example.productionmanagement.quality.domain.検査リポジトリ;
import com.example.productionmanagement.quality.domain.検査待ち;
import com.example.productionmanagement.shared.監査の対象;
import com.example.productionmanagement.shared.監査の記録;
import java.time.LocalDate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 検査に番号を付けて残し、登録した事実を監査ログにも残す。 */
@Service
public class 検査の記録 {

    private final 検査リポジトリ 検査の保管庫;
    private final 監査の記録 監査;

    public 検査の記録(検査リポジトリ 検査の保管庫, 監査の記録 監査) {
        this.検査の保管庫 = 検査の保管庫;
        this.監査 = 監査;
    }

    @Transactional
    public 検査 残す(検査待ち 待ち, 検査の内容 内容, LocalDate 今日) {
        検査 検査 = 待ち.検査する(内容, new 検査の証(検査の保管庫.検査番号を採番する(今日), 今日));
        検査の保管庫.登録する(検査);
        監査.確定した(new 監査の対象("工程検査データ", 検査.番号().値()),
                "%s 合格 %d 個、不合格 %d 個".formatted(検査.ロット().値(), 内容.数().合格(), 内容.数().不合格()));
        return 検査;
    }

    /** 最後の検査の不合格の分を、廃棄した記録を残す。 */
    @Transactional
    public 不合格の処置 廃棄を残す(ロット番号 番号, LocalDateTime 今, String 理由, 確定要求ID 要求) {
        検査 対象 = 検査の保管庫.ロットの検査(番号).orElseThrow();
        不合格の処置 処置 = 不合格の処置.廃棄(対象, 今, 理由, 要求);
        検査の保管庫.処置を登録する(処置);
        監査.確定した(new 監査の対象("検査処置データ", 対象.番号().値()), "%s 廃棄 %d 個".formatted(番号.値(), 処置.数量()));
        return 処置;
    }
}
