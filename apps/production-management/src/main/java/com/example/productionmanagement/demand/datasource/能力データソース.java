package com.example.productionmanagement.demand.datasource;

import com.example.productionmanagement.demand.domain.ロット済の数;
import com.example.productionmanagement.demand.domain.ロット済一覧;
import com.example.productionmanagement.demand.domain.仕事;
import com.example.productionmanagement.demand.domain.仕事一覧;
import com.example.productionmanagement.demand.domain.工程の標準;
import com.example.productionmanagement.demand.domain.工程の標準一覧;
import com.example.productionmanagement.demand.domain.能力の材料;
import com.example.productionmanagement.demand.domain.能力の材料の照会;
import com.example.productionmanagement.master.domain.工程コード;
import com.example.productionmanagement.master.domain.製品コード;
import com.example.productionmanagement.master.domain.設備コード;
import java.time.LocalDate;
import org.springframework.stereotype.Repository;

/** 能力計画の材料のデータソース。 */
@Repository
public class 能力データソース implements 能力の材料の照会 {

    private final 能力Mapper mapper;

    public 能力データソース(能力Mapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public 能力の材料 読む(LocalDate 今週, LocalDate 今月) {
        return new 能力の材料(
                new 工程の標準一覧(mapper.標準().stream()
                        .map(行 -> new 工程の標準(new 製品コード(行.製品コード()), 行.製品名(), 工程(行.工程コード()), 設備(行.設備コード()),
                                行.加工数(), 行.段取分()))
                        .toList()),
                new 仕事一覧(mapper.ロットの残り(今週).stream()
                        .map(行 -> new 仕事(new 製品コード(行.製品コード()), 工程(行.工程コード()), 設備(行.設備コード()), 行.週(), 行.数()))
                        .toList()),
                new ロット済一覧(mapper.ロット済(今月).stream()
                        .map(行 -> new ロット済の数(new 製品コード(行.製品コード()), 行.数量()))
                        .toList()));
    }

    private static 工程コード 工程(String コード) {
        return コード == null ? null : new 工程コード(コード);
    }

    private static 設備コード 設備(String コード) {
        return コード == null ? null : new 設備コード(コード);
    }
}
