package com.example.productionmanagement.metrics.application;

import java.util.Optional;
import com.example.productionmanagement.metrics.domain.受注状況の検索;
import com.example.productionmanagement.metrics.domain.工程の進捗一覧;
import com.example.productionmanagement.metrics.domain.工程実績日報;
import com.example.productionmanagement.metrics.domain.絞り込みの候補一覧;
import com.example.productionmanagement.metrics.domain.進捗の条件;
import com.example.productionmanagement.metrics.domain.進捗の検索;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** ロット × 工程の進捗の照会（UC-08）。 */
@Service
@Transactional(readOnly = true)
public class 進捗の照会 {

    private final 進捗の検索 検索;
    private final 受注状況の検索 候補の検索;
    private final Clock 時計;

    public 進捗の照会(進捗の検索 検索, 受注状況の検索 候補の検索, Clock 時計) {
        this.検索 = 検索;
        this.候補の検索 = 候補の検索;
        this.時計 = 時計;
    }

    public LocalDateTime 現在() {
        return LocalDateTime.now(時計);
    }

    public 工程の進捗一覧 進捗(進捗の条件 条件) {
        return 検索.探す(条件).見る分(条件.週(), LocalDate.now(時計));
    }

    public Optional<ロットの影響> 影響(String ロット番号) {
        工程の進捗一覧 工程 = 検索.ロットの工程(ロット番号);
        if (工程.値().isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(new ロットの影響(工程, 検索.影響する受注(ロット番号), 工程.仕上見込み(LocalDate.now(時計))));
    }

    public 工程実績日報 日報(LocalDate 日) {
        return 検索.日報(日);
    }

    public 絞り込みの候補一覧 設備の候補() {
        return 検索.設備の候補();
    }

    public 絞り込みの候補一覧 製品の候補() {
        return 候補の検索.製品の候補();
    }
}
