package com.example.accounting.security.datasource;

import com.example.accounting.security.domain.パスワードハッシュ;
import com.example.accounting.security.domain.ログインID;
import com.example.accounting.security.domain.利用者の一覧;
import com.example.accounting.security.domain.利用者の台帳;
import com.example.accounting.security.domain.利用者の情報;
import com.example.accounting.security.domain.利用の状態;
import com.example.accounting.security.domain.利用者状態;
import com.example.accounting.security.domain.役割;
import com.example.accounting.security.domain.有効な責任者;
import com.example.accounting.security.domain.登録利用者;
import com.example.accounting.shared.操作者;
import com.example.accounting.shared.業務ルール違反;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Repository;

/**
 * 利用者の台帳のデータソース。
 */
@Repository
public class 利用者台帳データソース implements 利用者の台帳 {

    private final 利用者台帳Mapper mapper;
    private final Clock clock;

    public 利用者台帳データソース(利用者台帳Mapper mapper, Clock clock) {
        this.mapper = mapper;
        this.clock = clock;
    }

    @Override
    public 利用者の一覧 すべての利用者() {
        return new 利用者の一覧(mapper.すべて().stream().map(利用者台帳データソース::利用者にする).toList());
    }

    @Override
    public Optional<登録利用者> 変えるために読む(ログインID ログインID) {
        return Optional.ofNullable(mapper.変えるために読む(ログインID.値())).map(利用者台帳データソース::利用者にする);
    }

    @Override
    public Optional<Integer> 版を読む(ログインID ログインID) {
        return Optional.ofNullable(mapper.版を読む(ログインID.値()));
    }

    @Override
    public 有効な責任者 有効な責任者を押さえる() {
        return new 有効な責任者(mapper.有効な責任者を押さえる().stream().map(ログインID::new).toList());
    }

    @Override
    public void 新しい利用者を残す(利用者の情報 情報, パスワードハッシュ 仮のハッシュ, 操作者 操作者) {
        利用の状態 仮 = 利用の状態.仮の();
        台帳の行 行 = new 台帳の行(情報.ログインID().値(), 情報.氏名(), 情報.連絡先().orElse(null),
                情報.役割().名称(), 仮.状態().name(), 仮.初回設定済());
        try {
            mapper.足す(行, 仮のハッシュ.値(), 操作者.ログインID());
        } catch (DuplicateKeyException e) {
            throw new 業務ルール違反("この利用者 ID は使われています: " + 情報.ログインID().値(), e);
        }
    }

    @Override
    public void 仮のパスワードに戻す(ログインID ログインID, パスワードハッシュ ハッシュ, 操作者 操作者) {
        mapper.仮のパスワードに戻す(ログインID.値(), ハッシュ.値(), 操作者.ログインID());
    }

    @Override
    public void 本人のパスワードを残す(ログインID ログインID, パスワードハッシュ ハッシュ) {
        mapper.本人のパスワードを残す(ログインID.値(), ハッシュ.値());
    }

    @Override
    public void 役割を残す(ログインID ログインID, 役割 役割, 操作者 操作者) {
        mapper.役割を残す(ログインID.値(), 役割.名称(), 操作者.ログインID());
    }

    @Override
    public void 利用の再開を残す(ログインID ログインID, パスワードハッシュ 仮のハッシュ, 操作者 操作者) {
        mapper.利用の再開を残す(ログインID.値(), 仮のハッシュ.値(), 操作者.ログインID());
    }

    @Override
    public void 氏名と連絡先を残す(利用者の情報 情報, 操作者 操作者) {
        mapper.氏名と連絡先を残す(情報.ログインID().値(), 情報.氏名(), 情報.連絡先().orElse(null), 操作者.ログインID());
    }

    @Override
    public void 停止を残す(ログインID ログインID, 操作者 操作者) {
        mapper.停止を残す(ログインID.値(), LocalDateTime.now(clock).truncatedTo(ChronoUnit.MICROS), 操作者.ログインID());
    }

    private static 登録利用者 利用者にする(台帳の行 行) {
        利用者の情報 情報 = new 利用者の情報(new ログインID(行.ログインID()), 行.利用者名(),
                役割.名称から(行.役割()), Optional.ofNullable(行.連絡先()));
        return new 登録利用者(情報, new 利用の状態(利用者状態.valueOf(行.利用者状態()), 行.初回設定済()));
    }
}
