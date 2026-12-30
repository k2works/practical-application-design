package com.example.accounting.period.datasource;

import com.example.accounting.period.domain.会計期間;
import com.example.accounting.period.domain.会計期間の一覧;
import com.example.accounting.period.domain.会計期間リポジトリ;
import com.example.accounting.period.domain.会計期間状態;
import com.example.accounting.period.domain.差し戻しの理由;
import com.example.accounting.period.domain.締めの操作;
import com.example.accounting.period.domain.締めの履歴;
import com.example.accounting.period.domain.締め操作;
import com.example.accounting.period.domain.期間;
import com.example.accounting.shared.会計期間ID;
import com.example.accounting.shared.操作者;
import com.example.accounting.shared.月度;
import com.example.accounting.shared.決算期;
import java.time.LocalDate;
import java.util.Optional;
import org.springframework.stereotype.Repository;

/**
 * 会計期間のデータソース。
 */
@Repository
public class 会計期間データソース implements 会計期間リポジトリ {

    private final 会計カレンダーMapper mapper;

    public 会計期間データソース(会計カレンダーMapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public 会計期間の一覧 すべての期間() {
        return new 会計期間の一覧(mapper.すべての期間().stream().map(会計期間データソース::期間にする).toList());
    }

    @Override
    public Optional<会計期間> 日付を含む期間(LocalDate 日付) {
        return mapper.日付を含む期間(日付).map(会計期間データソース::期間にする);
    }

    @Override
    public Optional<会計期間> 日付を含む期間を押さえる(LocalDate 日付) {
        return mapper.日付を含む期間を押さえる(日付).map(会計期間データソース::期間にする);
    }

    @Override
    public Optional<会計期間> 番号の期間を押さえる(会計期間ID 番号) {
        return mapper.番号の期間を押さえる(番号.決算期().値(), 番号.月度().値()).map(会計期間データソース::期間にする);
    }

    @Override
    public Optional<締めの操作> 最後の締めの操作(会計期間ID 番号) {
        return mapper.最後の締めの操作(番号.決算期().値(), 番号.月度().値()).map(会計期間データソース::操作にする);
    }

    @Override
    public 締めの履歴 締めの操作の履歴(会計期間ID 番号) {
        return new 締めの履歴(mapper.締めの操作の履歴(番号.決算期().値(), 番号.月度().値()).stream()
                .map(会計期間データソース::操作にする).toList());
    }

    private static 締めの操作 操作にする(締めの操作の行 行) {
        return new 締めの操作(締め操作.valueOf(行.締め操作()), 行.ログインID(), 行.操作日時(),
                Optional.ofNullable(行.理由()).map(差し戻しの理由::new));
    }

    @Override
    public int 最後の締めの操作の番号(会計期間ID 番号) {
        return mapper.最後の締めの操作の番号(番号.決算期().値(), 番号.月度().値());
    }

    @Override
    public 会計期間の一覧 差し戻されたままの期間() {
        return new 会計期間の一覧(mapper.差し戻されたままの期間().stream().map(会計期間データソース::期間にする).toList());
    }

    @Override
    public void 締めを残す(会計期間 期間, 締めの操作 操作) {
        会計期間の行 行 = 行にする(期間);
        mapper.状態を変える(行, 操作.ログインID());
        mapper.締めの操作を足す(行, new 締めの操作の行(操作.操作().name(), 操作.ログインID(), 操作.操作日時(),
                操作.理由().map(差し戻しの理由::値).orElse(null)));
    }

    @Override
    public void 新しい期間を残す(会計期間の一覧 期間, 操作者 操作者) {
        mapper.期間を足す(期間.値().stream().map(会計期間データソース::行にする).toList(), 操作者.ログインID());
    }

    private static 会計期間の行 行にする(会計期間 期間) {
        return new 会計期間の行(期間.番号().決算期().値(), 期間.番号().月度().値(),
                期間.範囲().開始日(), 期間.範囲().終了日(), 期間.状態().name());
    }

    private static 会計期間 期間にする(会計期間の行 行) {
        return new 会計期間(new 会計期間ID(new 決算期(行.決算期()), new 月度(行.月度())),
                new 期間(行.開始日(), 行.終了日()), 会計期間状態.valueOf(行.会計期間状態()));
    }
}
