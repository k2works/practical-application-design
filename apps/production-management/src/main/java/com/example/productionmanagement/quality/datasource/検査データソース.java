package com.example.productionmanagement.quality.datasource;

import com.example.productionmanagement.quality.domain.不合格の処置;
import com.example.productionmanagement.master.domain.工程コード;
import com.example.productionmanagement.master.domain.担当者コード;
import com.example.productionmanagement.master.domain.製品コード;
import com.example.productionmanagement.planning.domain.ロット番号;
import com.example.productionmanagement.quality.domain.検査;
import com.example.productionmanagement.quality.domain.検査の内容;
import com.example.productionmanagement.quality.domain.検査リポジトリ;
import com.example.productionmanagement.quality.domain.検査数;
import com.example.productionmanagement.quality.domain.検査番号;
import com.example.productionmanagement.shared.採番;
import com.example.productionmanagement.shared.操作者の提供;
import com.example.productionmanagement.shared.登録済み;
import com.example.productionmanagement.shared.確定要求ID;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Repository;

/** 検査のデータソース。 */
@Repository
public class 検査データソース implements 検査リポジトリ {

    private static final String 検査の採番コード = "INSPECTION";

    private final 検査Mapper mapper;
    private final 採番 発番;
    private final 操作者の提供 操作者;

    public 検査データソース(検査Mapper mapper, 採番 発番, 操作者の提供 操作者) {
        this.mapper = mapper;
        this.発番 = 発番;
        this.操作者 = 操作者;
    }

    @Override
    public 検査番号 検査番号を採番する(LocalDate 検査日) {
        return new 検査番号(発番.発番する(検査の採番コード, 検査日));
    }

    /** 同じ要求が別のロットに同時に届くと、ロットを押さえても重なるので、表の制約で見つける。 */
    @Override
    public void 登録する(検査 検査) {
        try {
            mapper.登録する(検査, 操作者.ログインID());
        } catch (DuplicateKeyException 例外) {
            throw (登録済み) 登録済み.違う内容().initCause(例外);
        }
    }

    @Override
    public void 処置を登録する(不合格の処置 処置) {
        mapper.処置を登録する(処置, 操作者.ログインID());
    }

    @Override
    public Optional<検査> 要求の検査(確定要求ID 要求) {
        return mapper.要求の検査(要求.値()).map(検査データソース::検査にする);
    }

    @Override
    public Optional<検査> ロットの検査(ロット番号 ロット) {
        return mapper.ロットの検査(ロット.値()).map(検査データソース::検査にする);
    }

    private static 検査 検査にする(検査の行 行) {
        return new 検査(new 検査番号(行.工程検査番号()), new ロット番号(行.作業指示番号()), new 製品コード(行.品目コード()),
                new 工程コード(行.工程コード()), 行.検査日(),
                new 検査の内容(new 検査数(行.合格数(), 行.不合格数()), new 担当者コード(行.検査担当者コード()),
                        new 確定要求ID(UUID.fromString(行.確定要求ID()))));
    }
}
