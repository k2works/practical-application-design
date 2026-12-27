package com.example.productionmanagement.production.application;

import com.example.productionmanagement.production.domain.実績の履歴一覧;
import com.example.productionmanagement.planning.domain.ロット一覧;
import com.example.productionmanagement.planning.domain.ロット番号;
import com.example.productionmanagement.planning.domain.対象週;
import com.example.productionmanagement.planning.domain.生産ロット;
import com.example.productionmanagement.planning.domain.生産ロットリポジトリ;
import com.example.productionmanagement.production.domain.工程実績;
import com.example.productionmanagement.production.domain.工程実績リポジトリ;
import com.example.productionmanagement.production.domain.生産指示;
import com.example.productionmanagement.production.domain.生産指示一覧;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 現場に出した作業と、その実績の照会。 */
@Service
public class 生産指示の照会 {

    private final 生産ロットリポジトリ ロットの保管庫;
    private final 工程実績リポジトリ 実績の保管庫;
    private final Clock 時計;
    private final 指示の付帯の照会 付帯の照会;

    public 生産指示の照会(生産ロットリポジトリ ロットの保管庫, 工程実績リポジトリ 実績の保管庫, Clock 時計,
            指示の付帯の照会 付帯の照会) {
        this.ロットの保管庫 = ロットの保管庫;
        this.実績の保管庫 = 実績の保管庫;
        this.時計 = 時計;
        this.付帯の照会 = 付帯の照会;
    }

    public LocalDate 今日() {
        return LocalDate.now(時計);
    }

    /** その日の、設備ごとの作業。 */
    @Transactional(readOnly = true)
    public 生産指示一覧 日の指示(LocalDate 日) {
        ロット一覧 ロット = ロットの保管庫.週のロット(new 対象週(日)).合わせる(ロットの保管庫.手直し中のロット());
        return 実績の保管庫.完了の実績(ロット.値().stream().map(生産ロット::番号).toList()).生産指示(ロット, 日);
    }

    /** その日より前の予定で、まだ終わっていない工程。 */
    @Transactional(readOnly = true)
    public 生産指示一覧 残っている指示(LocalDate 日) {
        ロット一覧 ロット = ロットの保管庫.未完成のロット();
        return 実績の保管庫.完了の実績(ロット.値().stream().map(生産ロット::番号).toList()).残っている指示(ロット, 日);
    }

    /** 確定したロットの 1 つの工程。確定前のロットや、ない工程は空にする。 */
    @Transactional(readOnly = true)
    public Optional<生産指示> 工程の指示(ロット番号 番号, int 工順) {
        return ロットの保管庫.読む(番号).flatMap(ロット -> 実績の保管庫.完了の実績(List.of(番号)).工程の指示(ロット, 工順));
    }

    /** その工程で予定している数。前の工程があれば、その加工数。 */
    @Transactional(readOnly = true)
    public int 期待数量(ロット番号 番号, int 工順) {
        return 実績の保管庫.完了の実績(List.of(番号)).登録する予定の数(ロットの保管庫.読む(番号).orElseThrow(), 工順);
    }

    @Transactional(readOnly = true)
    public String 使用金型(生産指示 指示) {
        return 付帯の照会.使用金型(List.of(指示.製品())).名称(指示.製品(), 指示.工程());
    }

    @Transactional(readOnly = true)
    public 実績の履歴一覧 実績の履歴(ロット番号 番号, int 工順) {
        return 実績の保管庫.履歴(番号, 工順);
    }

    @Transactional(readOnly = true)
    public Optional<工程実績> 完了の実績(ロット番号 番号, int 工順) {
        return 実績の保管庫.完了の実績(List.of(番号)).完了(番号, 工順);
    }
}
