package com.example.productionmanagement.export.datasource;

import com.example.productionmanagement.export.domain.CSVの行;
import com.example.productionmanagement.export.domain.CSVの表;
import com.example.productionmanagement.export.domain.出力の依頼;
import com.example.productionmanagement.export.domain.出力の検索;
import java.time.LocalDate;
import java.util.Map;
import java.util.List;
import org.springframework.stereotype.Repository;

/** 出力するデータのデータソース。 */
@Repository
public class 出力データソース implements 出力の検索 {

    private final 出力Mapper mapper;

    public 出力データソース(出力Mapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public CSVの表 読む(出力の依頼 依頼) {
        LocalDate 開始 = 依頼.期間().開始();
        LocalDate 終了 = 依頼.期間().終了();
        List<Map<String, String>> 行 = switch (依頼.種類()) {
            case results -> mapper.results(開始, 終了);
            case products -> mapper.products(終了);
            case materials -> mapper.materials(開始, 終了);
        };
        return new CSVの表(行.stream().map(一行 -> new CSVの行(List.copyOf(一行.values()))).toList());
    }
}
