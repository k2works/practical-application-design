package com.example.productionmanagement.production.datasource;

import java.util.Objects;
import java.time.LocalDateTime;
import com.example.productionmanagement.production.domain.実績の履歴一覧;
import com.example.productionmanagement.production.domain.実績の履歴;
import com.example.productionmanagement.production.domain.訂正の元;
import java.util.stream.Stream;
import com.example.productionmanagement.production.domain.工程の記録;
import com.example.productionmanagement.production.domain.不足理由;
import com.example.productionmanagement.production.domain.工程の着手;
import com.example.productionmanagement.master.domain.担当者コード;
import com.example.productionmanagement.planning.domain.ロット番号;
import com.example.productionmanagement.production.domain.加工数;
import com.example.productionmanagement.production.domain.完了の内容;
import com.example.productionmanagement.production.domain.完了が記録された;
import com.example.productionmanagement.production.domain.実績番号;
import com.example.productionmanagement.production.domain.工程実績;
import com.example.productionmanagement.production.domain.工程実績リポジトリ;
import com.example.productionmanagement.production.domain.工程実績一覧;
import com.example.productionmanagement.production.domain.段取時間;
import com.example.productionmanagement.shared.採番;
import com.example.productionmanagement.shared.操作者の提供;
import com.example.productionmanagement.shared.登録済み;
import com.example.productionmanagement.shared.確定要求ID;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Repository;

/** 工程実績のデータソース。 */
@Repository
public class 工程実績データソース implements 工程実績リポジトリ {

    private static final String 実績の採番コード = "PROCESS_RESULT";

    private final 工程実績Mapper mapper;
    private final 採番 発番;
    private final 操作者の提供 操作者;

    private final ApplicationEventPublisher 知らせ先;

    public 工程実績データソース(工程実績Mapper mapper, 採番 発番, 操作者の提供 操作者, ApplicationEventPublisher 知らせ先) {
        this.知らせ先 = 知らせ先;
        this.mapper = mapper;
        this.発番 = 発番;
        this.操作者 = 操作者;
    }

    @Override
    public 実績番号 実績番号を採番する(LocalDate 作業日) {
        return new 実績番号(発番.発番する(実績の採番コード, 作業日));
    }

    @Override
    public void 登録する(工程実績 実績, LocalDateTime 入力日時) {
        try {
            mapper.完了を登録する(実績, 入力日時, 操作者.ログインID());
            知らせ先.publishEvent(new 完了が記録された(実績.番号(), Optional.empty()));
        } catch (DuplicateKeyException 例外) {
            throw (登録済み) 登録済み.違う内容().initCause(例外);
        }
    }

    /** 同じ行の訂正が同時に届くと、表の制約で後の人が断られる。 */
    @Override
    public void 訂正を登録する(工程実績 実績, 訂正の元 元, LocalDateTime 入力日時) {
        try {
            mapper.訂正を登録する(実績, 元, 入力日時, 操作者.ログインID());
            知らせ先.publishEvent(new 完了が記録された(実績.番号(), Optional.of(元.番号())));
        } catch (DuplicateKeyException 例外) {
            throw (登録済み) new 登録済み("この実績は、すでに訂正されています。画面を開き直してください").initCause(例外);
        }
    }

    @Override
    public 実績の履歴一覧 履歴(ロット番号 ロット, int 工順) {
        return new 実績の履歴一覧(mapper.履歴(ロット.値(), 工順).stream()
                .map(行 -> new 実績の履歴(new 実績番号(行.実績番号()), 行.加工数(), new 担当者コード(行.担当者コード()),
                        Objects.toString(行.不足理由(), ""), 行.入力日時(), 行.作成者(), Objects.toString(行.訂正理由(), ""),
                        行.訂正済(), 行.発生日時()))
                .toList());
    }

    @Override
    public void 着手を登録する(工程の着手 着手) {
        try {
            mapper.着手を登録する(着手, 操作者.ログインID());
        } catch (DuplicateKeyException 例外) {
            throw (登録済み) 登録済み.違う内容().initCause(例外);
        }
    }

    @Override
    public void 着手の取消を登録する(工程の着手 取消) {
        try {
            mapper.着手の取消を登録する(取消, 操作者.ログインID());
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
        List<String> 番号 = ロット.stream().map(ロット番号::値).toList();
        return new 工程実績一覧(Stream.<工程の記録>concat(
                mapper.完了の実績(番号).stream().map(工程実績データソース::実績にする),
                mapper.着手の実績(番号).stream().map(工程実績データソース::着手にする)).toList());
    }

    private static 工程の着手 着手にする(着手の行 行) {
        return new 工程の着手(new 実績番号(行.実績番号()), new ロット番号(行.作業指示番号()), 行.工順(), 行.発生日時(),
                new 担当者コード(行.担当者コード()), new 確定要求ID(UUID.fromString(行.確定要求ID())));
    }

    private static 工程実績 実績にする(実績の行 行) {
        段取時間 段取 = Optional.ofNullable(行.段取時間()).map(段取時間::new).orElse(null);
        return new 工程実績(new 実績番号(行.実績番号()), new ロット番号(行.作業指示番号()), 行.工順(), 行.発生日時(),
                new 完了の内容(new 加工数(行.加工数()), 段取, new 担当者コード(行.担当者コード()),
                        new 確定要求ID(UUID.fromString(行.確定要求ID())),
                        Optional.ofNullable(行.不足理由()).map(不足理由::valueOf).orElse(null)), 行.手直し());
    }
}
