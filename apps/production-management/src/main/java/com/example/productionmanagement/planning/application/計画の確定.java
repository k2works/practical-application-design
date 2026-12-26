package com.example.productionmanagement.planning.application;

import com.example.productionmanagement.planning.domain.ロット一覧;
import com.example.productionmanagement.planning.domain.対象週;
import com.example.productionmanagement.planning.domain.生産ロット;
import com.example.productionmanagement.planning.domain.生産ロットリポジトリ;
import com.example.productionmanagement.planning.domain.生産計画リポジトリ;
import com.example.productionmanagement.planning.domain.計画の版;
import com.example.productionmanagement.shared.監査の対象;
import com.example.productionmanagement.shared.監査の記録;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 対象週の計画を確定し、載ったロットを指示済にする。 */
@Service
public class 計画の確定 {

    private final 生産ロットリポジトリ ロットの保管庫;
    private final 生産計画リポジトリ 計画の保管庫;
    private final 監査の記録 監査;
    private final 確定の証の発行 証;

    public 計画の確定(生産ロットリポジトリ ロットの保管庫, 生産計画リポジトリ 計画の保管庫, 監査の記録 監査, 確定の証の発行 証) {
        this.ロットの保管庫 = ロットの保管庫;
        this.計画の保管庫 = 計画の保管庫;
        this.監査 = 監査;
        this.証 = 証;
    }

    /** ロットを先に押さえてから前の版を読むので、2 人が同時に確定しても、後の人は変わっていないと分かる。 */
    @Transactional
    public 計画の版 確定する(対象週 週, boolean 納期超過を承知) {
        ロット一覧 ロット = ロットの保管庫.週のロットを押さえて読む(週);
        if (!納期超過を承知) {
            ロット.週のロット(週).計画中().納期超過がないことを確かめる(ロットの保管庫.未完成ロットの出荷期限());
        }
        計画の版 版 = 計画の版.確定する(週, 計画の保管庫.すべての版(週).最新(), ロット, 証.発行する());
        計画の保管庫.登録する(版);
        ロット.週のロット(週).計画中().値().stream().map(生産ロット::指示済にする).forEach(ロットの保管庫::状態を保存する);
        監査.確定した(new 監査の対象("生産計画データ", 週.開始日() + "/" + 版.番号().番号()),
                "ロット " + 版.行().ロット数() + " 件");
        return 版;
    }
}
