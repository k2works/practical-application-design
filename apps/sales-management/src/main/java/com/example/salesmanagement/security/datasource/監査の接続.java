package com.example.salesmanagement.security.datasource;

import com.zaxxer.hikari.HikariDataSource;
import java.sql.SQLException;
import javax.sql.DataSource;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * 監査の書き込みだけが使う、小さな専用の接続プール（ADR-021）。
 *
 * <p>監査は、業務の取引がコミットした後に書く。そのとき業務の接続はまだ返っていないので、
 * 同じプールから 2 本目を取ると、同時の書き込みが多いときに全員が 2 本目を待って行き詰まる。
 * 専用のプールなら、待ちは「業務の接続 → 監査の接続」の一方向で、循環しない。
 * 監査の接続を持つ処理は、ほかの何も待たない（1 回の書き込みだけ）。
 *
 * <p>{@code DataSource} の Bean にはしない。Bean にすると、自動構成が業務のデータソースを作らなくなる。
 * 接続の先と利用者は、業務のプールと同じにする。
 */
@Component
public final class 監査の接続 implements DisposableBean {

    private final HikariDataSource プール;
    private final JdbcTemplate テンプレート;

    // プールは destroy() で閉じる。コンストラクタの中で作るため、静的解析には閉じ忘れに見える。
    @SuppressWarnings("PMD.CloseResource")
    public 監査の接続(
            DataSource 業務のデータソース,
            @Value("${sales.audit.pool-size:3}") int 接続の数,
            @Value("${sales.audit.connection-timeout-ms:5000}") long 待つ上限のミリ秒) throws SQLException {
        HikariDataSource 業務 = 業務のデータソース.unwrap(HikariDataSource.class);
        this.プール = new HikariDataSource();
        プール.setPoolName("監査");
        プール.setJdbcUrl(業務.getJdbcUrl());
        プール.setUsername(業務.getUsername());
        プール.setPassword(業務.getPassword());
        プール.setMaximumPoolSize(接続の数);
        プール.setMinimumIdle(0);
        プール.setConnectionTimeout(待つ上限のミリ秒);
        // 起動のとき、DB に着かなくても止めない。最初に書くときに接続する。
        プール.setInitializationFailTimeout(-1);
        this.テンプレート = new JdbcTemplate(プール);
    }

    /** 自動コミットの接続で 1 文ずつ実行する。取引は張らない（業務のプールの接続を取らないため）。 */
    JdbcTemplate jdbc() {
        return テンプレート;
    }

    @Override
    public void destroy() {
        プール.close();
    }
}
