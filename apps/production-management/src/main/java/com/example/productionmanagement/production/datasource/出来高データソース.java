package com.example.productionmanagement.production.datasource;

import com.example.productionmanagement.production.domain.工程実績リポジトリ;
import com.example.productionmanagement.planning.domain.生産ロット;
import java.util.Optional;
import com.example.productionmanagement.planning.domain.完了工順;
import com.example.productionmanagement.planning.domain.完了工順一覧;
import com.example.productionmanagement.planning.domain.ロット番号;
import com.example.productionmanagement.planning.domain.出来高の照会;
import com.example.productionmanagement.planning.domain.出来高一覧;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Repository;

/** 工程実績から、ロットの出来高を数える。 */
@Repository
public class 出来高データソース implements 出来高の照会 {

    private final 工程実績Mapper mapper;
    private final 工程実績リポジトリ 実績の保管庫;

    public 出来高データソース(工程実績Mapper mapper, 工程実績リポジトリ 実績の保管庫) {
        this.mapper = mapper;
        this.実績の保管庫 = 実績の保管庫;
    }

    @Override
    public Optional<Integer> 続行できる工順(生産ロット ロット) {
        return 実績の保管庫.完了の実績(List.of(ロット.番号())).続行できる工順(ロット);
    }

    @Override
    public 完了工順一覧 終わった工順(List<ロット番号> ロット) {
        if (ロット.isEmpty()) {
            return new 完了工順一覧(Map.of());
        }
        return new 完了工順一覧(mapper.終わった工順(ロット.stream().map(ロット番号::値).toList()).stream()
                .collect(Collectors.groupingBy(行 -> new ロット番号(行.作業指示番号()), Collectors.collectingAndThen(
                        Collectors.mapping(終わった工順の行::工順, Collectors.toSet()), 完了工順::new))));
    }

    @Override
    public 出来高一覧 出来高(List<ロット番号> ロット) {
        if (ロット.isEmpty()) {
            return new 出来高一覧(Map.of());
        }
        return new 出来高一覧(mapper.出来高(ロット.stream().map(ロット番号::値).toList()).stream()
                .collect(Collectors.toMap(行 -> new ロット番号(行.作業指示番号()), 出来高の行::できた数)));
    }
}
