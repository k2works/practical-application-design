package com.example.productionmanagement.material.datasource;

import com.example.productionmanagement.material.domain.在庫一覧;
import com.example.productionmanagement.material.domain.所要一覧;
import com.example.productionmanagement.material.domain.発注残;
import com.example.productionmanagement.material.domain.発注残一覧;
import com.example.productionmanagement.material.domain.資材コード;
import com.example.productionmanagement.material.domain.資材所要リポジトリ;
import com.example.productionmanagement.material.domain.週の所要;
import java.time.LocalDate;
import java.util.stream.Collectors;
import org.springframework.stereotype.Repository;

/** 所要の計算の元のデータソース。 */
@Repository
public class 資材所要データソース implements 資材所要リポジトリ {

    private final 資材所要Mapper mapper;

    public 資材所要データソース(資材所要Mapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public 所要一覧 所要(LocalDate 今週) {
        return new 所要一覧(mapper.所要(今週).stream()
                .map(行 -> new 週の所要(new 資材コード(行.資材コード()), 行.日付(), 行.量()))
                .toList());
    }

    @Override
    public 在庫一覧 在庫() {
        return new 在庫一覧(mapper.在庫().stream()
                .collect(Collectors.toMap(行 -> new 資材コード(行.資材コード()), 量の行::量)));
    }

    @Override
    public 発注残一覧 発注残() {
        return new 発注残一覧(mapper.発注残().stream()
                .map(行 -> new 発注残(new 資材コード(行.資材コード()), 行.日付(), 行.量()))
                .toList());
    }
}
