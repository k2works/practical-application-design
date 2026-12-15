package com.example.salesmanagement.security.datasource;

import com.example.salesmanagement.security.domain.パスワードハッシュ;
import com.example.salesmanagement.security.domain.ログインID;
import com.example.salesmanagement.security.domain.ログインIDの一覧;
import com.example.salesmanagement.security.domain.利用者の一覧;
import com.example.salesmanagement.security.domain.利用者の内容;
import com.example.salesmanagement.security.domain.利用者の詳細;
import com.example.salesmanagement.security.domain.利用者状態;
import com.example.salesmanagement.security.domain.利用者管理リポジトリ;
import com.example.salesmanagement.security.domain.役割;
import com.example.salesmanagement.security.domain.役割の集まり;
import com.example.salesmanagement.security.domain.部門一覧;
import com.example.salesmanagement.shared.操作者の提供;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.stereotype.Repository;

/**
 * 社員と利用者の登録と変更のデータソース。
 */
@Repository
public class 利用者管理データソース implements 利用者管理リポジトリ {

    private final 利用者管理Mapper mapper;
    private final 利用者Mapper 利用者;
    private final 操作者の提供 操作者;

    public 利用者管理データソース(利用者管理Mapper mapper, 利用者Mapper 利用者, 操作者の提供 操作者) {
        this.mapper = mapper;
        this.利用者 = 利用者;
        this.操作者 = 操作者;
    }

    @Override
    public 利用者の一覧 一覧() {
        return new 利用者の一覧(mapper.利用者を読む(null).stream().map(this::詳細).toList());
    }

    @Override
    public Optional<利用者の詳細> 探す(ログインID ログインID) {
        return mapper.利用者を読む(ログインID.値()).stream().findFirst().map(this::詳細);
    }

    @Override
    public 部門一覧 部門一覧() {
        return new 部門一覧(mapper.部門を読む());
    }

    @Override
    public ログインIDの一覧 有効な管理者を排他して読む() {
        // 排他を待つ間に役割が外されても分かるよう、排他の後の新しい文で読み直す。
        mapper.有効な管理者を排他して読む();
        return new ログインIDの一覧(mapper.有効な管理者を読む().stream().map(ログインID::new).toList());
    }

    @Override
    public ログインIDの一覧 ロックした利用者(LocalDateTime より後) {
        return new ログインIDの一覧(mapper.ロックした利用者を読む(より後).stream().map(ログインID::new).toList());
    }

    @Override
    public void ロックを解除する(ログインID ログインID) {
        mapper.ロックを解除する(ログインID.値(), 操作者.ログインID());
    }

    @Override
    public void 登録する(String 社員コード, 利用者の内容 内容, パスワードハッシュ 初期ハッシュ) {
        mapper.社員を足す(社員コード, 内容, 操作者.ログインID());
        mapper.利用者を足す(社員コード, 内容.ログインID().値(), 初期ハッシュ.値(), 操作者.ログインID());
        役割を残す(内容);
    }

    @Override
    public void 変更する(利用者の内容 内容) {
        mapper.社員を変える(内容, 操作者.ログインID());
        mapper.役割を消す(内容.ログインID().値());
        役割を残す(内容);
    }

    @Override
    public void 停止する(ログインID ログインID) {
        mapper.停止する(ログインID.値(), 操作者.ログインID());
    }

    private void 役割を残す(利用者の内容 内容) {
        内容.役割().forEach(役割 -> mapper.役割を足す(内容.ログインID().値(), 役割.名称(), 操作者.ログインID()));
    }

    private 利用者の詳細 詳細(利用者管理の行 行) {
        役割の集まり 役割一覧 = new 役割の集まり(利用者.役割を探す(行.ログインID()).stream()
                .map(役割::名称から)
                .collect(Collectors.toSet()));
        return new 利用者の詳細(
                new 利用者の内容(new ログインID(行.ログインID()), 行.社員名(), 行.部門コード(), 役割一覧),
                行.部門名(),
                利用者状態.valueOf(行.利用者状態()));
    }
}
