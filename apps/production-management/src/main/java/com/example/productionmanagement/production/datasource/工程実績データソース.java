package com.example.productionmanagement.production.datasource;

import com.example.productionmanagement.master.domain.担当者コード;
import com.example.productionmanagement.planning.domain.ロット番号;
import com.example.productionmanagement.production.domain.加工数;
import com.example.productionmanagement.production.domain.完了の内容;
import com.example.productionmanagement.production.domain.実績番号;
import com.example.productionmanagement.production.domain.工程実績;
import com.example.productionmanagement.production.domain.工程実績リポジトリ;
import com.example.productionmanagement.production.domain.工程実績一覧;
import com.example.productionmanagement.production.domain.段取時間;
import com.example.productionmanagement.production.domain.確定要求ID;
import com.example.productionmanagement.shared.採番;
import com.example.productionmanagement.shared.操作者の提供;
import com.example.productionmanagement.shared.登録済み;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Repository;

/** 工程実績のデータソース。 */
@Repository
public class 工程実績データソース implements 工程実績リポジトリ {

    private static final String 実績の採番コード = "PROCESS_RESULT";

    private final 工程実績Mapper mapper;
    private final 採番 発番;
    private final 操作者の提供 操作者;

    public 工程実績データソース(工程実績Mapper mapper, 採番 発番, 操作者の提供 操作者) {
        this.mapper = mapper;
        this.発番 = 発番;
        this.操作者 = 操作者;
    }

    @Override
    public 実績番号 実績番号を採番する(LocalDate 作業日) {
        return new 実績番号(発番.発番する(実績の採番コード, 作業日));
    }

    @Override
    public void 登録する(工程実績 実績) {
        try {
            mapper.完了を登録する(実績, 操作者.ログインID());
        } catch (DuplicateKeyException 例外) {
            throw (登録済み) 登録済み.違う内容().initCause(例外);
        }
    }

    @Override
    public Optional<工程実績> 要求の実績(確定要求ID 要求) {
        return mapper.要求の実績(要求.値()).map(工程実績データソース::実績にする);
    }

    @Override
    public 工程実績一覧 完了の実績(List<ロット番号> ロット) {
        if (ロット.isEmpty()) {
            return new 工程実績一覧(List.of());
        }
        return new 工程実績一覧(mapper.完了の実績(ロット.stream().map(ロット番号::値).toList()).stream()
                .map(工程実績データソース::実績にする).toList());
    }

    private static 工程実績 実績にする(実績の行 行) {
        段取時間 段取 = Optional.ofNullable(行.段取時間()).map(段取時間::new).orElse(null);
        return new 工程実績(new 実績番号(行.実績番号()), new ロット番号(行.作業指示番号()), 行.工順(), 行.発生日時(),
                new 完了の内容(new 加工数(行.加工数()), 段取, new 担当者コード(行.担当者コード()),
                        new 確定要求ID(UUID.fromString(行.確定要求ID()))));
    }
}
