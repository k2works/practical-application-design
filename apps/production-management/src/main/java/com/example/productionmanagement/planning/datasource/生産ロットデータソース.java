package com.example.productionmanagement.planning.datasource;

import com.example.productionmanagement.master.domain.工程;
import com.example.productionmanagement.master.domain.製品コード;
import com.example.productionmanagement.planning.domain.ロット番号;
import com.example.productionmanagement.planning.domain.生産ロット;
import com.example.productionmanagement.planning.domain.生産ロットリポジトリ;
import com.example.productionmanagement.planning.domain.製品ごとの数量;
import com.example.productionmanagement.shared.採番;
import com.example.productionmanagement.shared.操作者の提供;
import java.time.LocalDate;
import java.util.stream.Collectors;
import org.springframework.stereotype.Repository;

/** 生産ロットのデータソース。 */
@Repository
public class 生産ロットデータソース implements 生産ロットリポジトリ {

    private static final String ロットの採番コード = "WORK_ORDER";

    private final 生産ロットMapper mapper;
    private final 採番 発番;
    private final 操作者の提供 操作者;

    public 生産ロットデータソース(生産ロットMapper mapper, 採番 発番, 操作者の提供 操作者) {
        this.mapper = mapper;
        this.発番 = 発番;
        this.操作者 = 操作者;
    }

    @Override
    public ロット番号 ロット番号を採番する(LocalDate 作成日) {
        return new ロット番号(発番.発番する(ロットの採番コード, 作成日));
    }

    @Override
    public void 登録する(生産ロット ロット) {
        String 登録者 = 操作者.ログインID();
        mapper.ロットを登録する(ロット, 登録者);
        ロット.工程().値().forEach(工程 -> mapper.工程を登録する(ロット.番号(), 工程, 登録者));
        mapper.対応を登録する(ロット, 登録者);
    }

    @Override
    public 製品ごとの数量 未完成ロットの対応数量() {
        return new 製品ごとの数量(mapper.未完成ロットの対応数量().stream()
                .collect(Collectors.toMap(行 -> new 製品コード(行.品目コード()), 対応数量の行::数量)));
    }
}
