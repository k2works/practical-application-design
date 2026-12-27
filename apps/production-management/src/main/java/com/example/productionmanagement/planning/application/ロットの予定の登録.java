package com.example.productionmanagement.planning.application;

import com.example.productionmanagement.planning.domain.出来高の照会;
import com.example.productionmanagement.master.domain.工程リポジトリ;
import com.example.productionmanagement.master.domain.設備リポジトリ;
import com.example.productionmanagement.planning.domain.ロットの予定;
import com.example.productionmanagement.planning.domain.ロット番号;
import com.example.productionmanagement.planning.domain.生産ロット;
import com.example.productionmanagement.planning.domain.生産ロットリポジトリ;
import com.example.productionmanagement.shared.業務ルール違反;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** ロットの工程に、予定日、設備、段取順を決める。 */
@Service
public class ロットの予定の登録 {

    private final 生産ロットリポジトリ ロットの保管庫;
    private final 工程リポジトリ 工程の保管庫;
    private final 設備リポジトリ 設備の保管庫;
    private final 出来高の照会 出来高;

    public ロットの予定の登録(
            生産ロットリポジトリ ロットの保管庫, 工程リポジトリ 工程の保管庫, 設備リポジトリ 設備の保管庫, 出来高の照会 出来高) {
        this.ロットの保管庫 = ロットの保管庫;
        this.工程の保管庫 = 工程の保管庫;
        this.設備の保管庫 = 設備の保管庫;
        this.出来高 = 出来高;
    }

    @Transactional
    public void 予定する(ロット番号 番号, int 読んだバージョン, ロットの予定 予定) {
        生産ロット ロット = ロットの保管庫.押さえて読む(番号)
                .orElseThrow(() -> new 業務ルール違反("ロットを選び直してください"));
        ロットの予定 補った予定 = 予定.段取順を補う(
                一工程 -> 一工程.段取順を付ける(ロットの保管庫.次の段取順(番号, 一工程)));
        ロットの保管庫.予定を保存する(
                ロット.終わった工程を保つ(補った予定, 出来高.終わった工順(List.of(番号)).ロットの(番号))
                        .予定する(読んだバージョン, 補った予定, 工程の保管庫.すべての工程(), 設備の保管庫.すべての設備()));
    }
}
