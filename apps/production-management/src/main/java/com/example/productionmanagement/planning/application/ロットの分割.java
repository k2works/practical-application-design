package com.example.productionmanagement.planning.application;

import com.example.productionmanagement.shared.監査の記録;
import com.example.productionmanagement.shared.監査の対象;
import com.example.productionmanagement.planning.domain.ロット番号;
import com.example.productionmanagement.planning.domain.出来高の照会;
import com.example.productionmanagement.planning.domain.生産ロット;
import com.example.productionmanagement.planning.domain.生産ロットリポジトリ;
import com.example.productionmanagement.shared.業務ルール違反;
import com.example.productionmanagement.shared.確定要求ID;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 一部完了のロットの残りを、別のロットにする。元のロットは、作り終えた数に縮む。 */
@Service
public class ロットの分割 {

    private final 生産ロットリポジトリ ロットの保管庫;
    private final 出来高の照会 出来高;
    private final Clock 時計;
    private final 監査の記録 監査;

    public ロットの分割(生産ロットリポジトリ ロットの保管庫, 出来高の照会 出来高, Clock 時計,
            監査の記録 監査) {
        this.ロットの保管庫 = ロットの保管庫;
        this.出来高 = 出来高;
        this.時計 = 時計;
        this.監査 = 監査;
    }

    /** 同じ画面からの送り直しは、元のロットの版が進んでいるので断る。 */
    @Transactional
    public ロット番号 残りを分ける(ロット番号 番号, int 読んだバージョン) {
        生産ロット 元 = ロットの保管庫.押さえて読む(番号).orElseThrow(() -> new 業務ルール違反("ロットを選び直してください"));
        int できた数 = 出来高.出来高(List.of(番号)).できた数(元);
        if (できた数 == 0) {
            throw new 業務ルール違反("良品が 0 個のロットは、分けられません。続行するか、取り消してください");
        }
        生産ロット 縮めた = 元.残りを取り消す(読んだバージョン, できた数);
        ロットの保管庫.数量を保存する(縮めた);
        LocalDate 今日 = LocalDate.now(時計);
        生産ロット 分けた先 = 元.残りのロット(ロットの保管庫.ロット番号を採番する(今日), 今日, 縮めた);
        ロットの保管庫.登録する(分けた先, new 確定要求ID(UUID.randomUUID()));
        ロットの保管庫.持越元を記録する(分けた先.番号(), 番号);
        監査.訂正した(new 監査の対象("作業指示データ", 番号.値()), "残りを %s に分けて数量 %d から %d".formatted(
                分けた先.番号().値(), 元.数量(), 縮めた.数量()));
        return 分けた先.番号();
    }
}
