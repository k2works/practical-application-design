package com.example.productionmanagement.demand.datasource;

import com.example.productionmanagement.demand.domain.予測の版;
import com.example.productionmanagement.demand.domain.発注超過一覧;
import com.example.productionmanagement.demand.domain.確定の内容;
import com.example.productionmanagement.demand.domain.需要;
import com.example.productionmanagement.demand.domain.需要一覧;
import com.example.productionmanagement.demand.domain.需要計画リポジトリ;
import com.example.productionmanagement.master.domain.製品コード;
import com.example.productionmanagement.shared.操作者の提供;
import java.time.LocalDate;
import org.springframework.stereotype.Repository;

/** 販売予測と需要計画のデータソース。 */
@Repository
public class 需要計画データソース implements 需要計画リポジトリ {

    private final 需要計画Mapper mapper;
    private final 操作者の提供 操作者;

    public 需要計画データソース(需要計画Mapper mapper, 操作者の提供 操作者) {
        this.mapper = mapper;
        this.操作者 = 操作者;
    }

    @Override
    public boolean 予測を登録する(予測の版 版) {
        String 登録者 = 操作者.ログインID();
        if (mapper.版を登録する(版, 登録者) == 0) {
            return false;
        }
        版.明細().値().forEach(明細 -> mapper.明細を登録する(版, 明細, 登録者));
        return true;
    }

    @Override
    public 需要一覧 需要(LocalDate 今月) {
        return new 需要一覧(mapper.需要(今月).stream()
                .map(行 -> new 需要(new 製品コード(行.製品コード()), 行.月(), 行.予測数(),
                        new 確定の内容(行.数量(), 行.根拠予測数(), 行.版())))
                .toList());
    }

    @Override
    public boolean 確定する(需要 対象, int 数量) {
        String 登録者 = 操作者.ログインID();
        if (対象.確定().版() == 0) {
            return mapper.確定を足す(対象, 数量, 登録者) == 1;
        }
        return mapper.確定を直す(対象, 数量, 登録者) == 1;
    }

    @Override
    public 発注超過一覧 発注超過(LocalDate 今月) {
        return new 発注超過一覧(mapper.発注超過(今月));
    }
}
