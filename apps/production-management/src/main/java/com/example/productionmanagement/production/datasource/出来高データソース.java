package com.example.productionmanagement.production.datasource;

import com.example.productionmanagement.planning.domain.完了工順;
import java.util.Set;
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

    public 出来高データソース(工程実績Mapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public 完了工順 終わった工順(ロット番号 ロット) {
        return new 完了工順(Set.copyOf(mapper.終わった工順(ロット.値())));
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
