package com.example.salesmanagement.security.datasource;

import com.example.salesmanagement.security.domain.対象の表の一覧;
import com.example.salesmanagement.security.domain.監査の絞り込み;
import com.example.salesmanagement.security.domain.監査対象の設定;
import com.example.salesmanagement.security.domain.監査ログの一覧;
import com.example.salesmanagement.security.domain.監査記録;
import com.example.salesmanagement.security.domain.監査記録リポジトリ;
import com.example.salesmanagement.security.domain.記録の結果;
import com.example.salesmanagement.shared.監査操作;
import com.example.salesmanagement.shared.記録の対象;
import java.time.LocalDate;
import java.util.stream.Collectors;
import org.springframework.stereotype.Repository;

/**
 * 監査ログと監査対象設定のデータソース。
 */
@Repository
public class 監査データソース implements 監査記録リポジトリ {

    private final 監査Mapper mapper;

    public 監査データソース(監査Mapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public void 記録する(監査記録 記録) {
        mapper.追記する(記録);
    }

    @Override
    public 監査ログの一覧 絞り込む(監査の絞り込み 条件) {
        return new 監査ログの一覧(mapper.絞り込む(条件, 条件.以降(), 条件.より前(), 監査ログの一覧.問い合わせる件数).stream()
                .map(行 -> new 監査記録(行.ログインID(), 監査操作.valueOf(行.操作()), 記録の結果.valueOf(行.結果()),
                        new 記録の対象(行.テーブル名(), 行.レコードID()), 行.操作日時(), 行.備考()))
                .toList());
    }

    @Override
    public 対象の表の一覧 対象の表(LocalDate 開始, LocalDate 終了) {
        return new 対象の表の一覧(mapper.対象の表(開始.atStartOfDay(), 終了.plusDays(1).atStartOfDay()));
    }

    @Override
    public 監査対象の設定 監査対象の設定を読む() {
        return new 監査対象の設定(mapper.記録しない操作を読む().stream()
                .map(監査操作::valueOf)
                .collect(Collectors.toSet()));
    }
}
