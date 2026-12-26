package com.example.productionmanagement.identity.presentation;

import com.example.productionmanagement.identity.domain.ログインID;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;
import org.springframework.boot.context.properties.ConfigurationProperties;

/** 手元とデモ環境のログインの画面に載せる、役割ごとの利用者（ログイン ID と役割の名前）。ほかの環境では空。 */
@ConfigurationProperties("prodmgmt.login.demo")
public record デモの利用者(Map<String, String> users) {

    public デモの利用者 {
        // 画面に、設定に書いた順で並べる。
        users = Collections.unmodifiableMap(new LinkedHashMap<>(Optional.ofNullable(users).orElseGet(Map::of)));
    }

    /** 最初の管理者を加えた、パスワードを起動のときに決める利用者。 */
    Stream<ログインID> 管理者と一緒に() {
        return Stream.concat(Stream.of(ログインID.最初の管理者), users.keySet().stream().map(ログインID::new));
    }
}
