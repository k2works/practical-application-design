package com.example.productionmanagement.metrics.datasource;

import com.example.productionmanagement.metrics.domain.未納品の明細一覧;
import com.example.productionmanagement.metrics.domain.影響する受注明細一覧;
import com.example.productionmanagement.metrics.domain.工程の進捗一覧;
import com.example.productionmanagement.metrics.domain.工程実績日報;
import com.example.productionmanagement.metrics.domain.指標の期間;
import com.example.productionmanagement.metrics.domain.納品した明細一覧;
import com.example.productionmanagement.metrics.domain.納品の検索;
import com.example.productionmanagement.metrics.domain.絞り込みの候補一覧;
import com.example.productionmanagement.metrics.domain.進捗の条件;
import com.example.productionmanagement.metrics.domain.進捗の検索;
import java.time.LocalDate;
import org.springframework.stereotype.Repository;

/** 進捗と指標のデータソース。 */
@Repository
public class 進捗データソース implements 進捗の検索, 納品の検索 {

    private final 進捗Mapper mapper;

    public 進捗データソース(進捗Mapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public 工程の進捗一覧 探す(進捗の条件 条件) {
        return new 工程の進捗一覧(mapper.工程(条件, 条件.週().終了()));
    }

    @Override
    public 工程の進捗一覧 ロットの工程(String ロット番号) {
        return new 工程の進捗一覧(mapper.ロットの工程(ロット番号));
    }

    @Override
    public 影響する受注明細一覧 影響する受注(String ロット番号) {
        return new 影響する受注明細一覧(mapper.影響する受注(ロット番号));
    }

    @Override
    public 工程実績日報 日報(LocalDate 日) {
        return new 工程実績日報(mapper.日報(日));
    }

    @Override
    public 絞り込みの候補一覧 設備の候補() {
        return new 絞り込みの候補一覧(mapper.設備の候補());
    }

    @Override
    public 納品した明細一覧 探す(指標の期間 期間, String 顧客コード) {
        return new 納品した明細一覧(mapper.納品(期間, 顧客コード));
    }

    @Override
    public 未納品の明細一覧 超過した未納品(LocalDate 今日, String 顧客コード) {
        return new 未納品の明細一覧(mapper.超過した未納品(今日, 顧客コード));
    }
}
