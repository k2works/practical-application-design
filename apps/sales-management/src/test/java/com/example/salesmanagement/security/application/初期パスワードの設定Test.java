package com.example.salesmanagement.security.application;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.salesmanagement.security.domain.パスワードの暗号化;
import com.example.salesmanagement.security.domain.パスワードハッシュ;
import com.example.salesmanagement.security.domain.ログインID;
import com.example.salesmanagement.security.domain.ログインIDの一覧;
import com.example.salesmanagement.security.domain.ログインの失敗;
import com.example.salesmanagement.security.domain.パスワード;
import com.example.salesmanagement.security.domain.利用者;
import com.example.salesmanagement.security.domain.利用者リポジトリ;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class 初期パスワードの設定Test {

    private final ログインID 専務 = new ログインID("senmu");
    private final ログインID 店舗 = new ログインID("staff");
    private final Map<ログインID, パスワードハッシュ> 残したハッシュ = new LinkedHashMap<>();

    private final 利用者リポジトリ 利用者 = new 利用者リポジトリ() {
        @Override
        public Optional<利用者> 利用者を探す(ログインID ログインID) {
            return Optional.empty();
        }

        @Override
        public Optional<ログインの失敗> ログインの失敗を排他して読む(ログインID ログインID) {
            return Optional.empty();
        }

        @Override
        public void ログインの失敗を残す(ログインID ログインID, ログインの失敗 失敗) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void パスワードを決めて残す(ログインID ログインID, パスワードハッシュ ハッシュ) {
            throw new UnsupportedOperationException();
        }

        @Override
        public ログインIDの一覧 パスワード未設定の利用者() {
            List<ログインID> 未設定 = new ArrayList<>(List.of(専務, 店舗));
            未設定.removeAll(残したハッシュ.keySet());
            return new ログインIDの一覧(未設定);
        }

        @Override
        public void パスワードのハッシュを残す(ログインID ログインID, パスワードハッシュ ハッシュ) {
            残したハッシュ.put(ログインID, ハッシュ);
        }
    };

    private final パスワードの暗号化 暗号化 = new パスワードの暗号化() {
        @Override
        public パスワードハッシュ 暗号化する(パスワード パスワード) {
            return new パスワードハッシュ("hashed:" + パスワード.値());
        }

        @Override
        public boolean 一致する(パスワード パスワード, パスワードハッシュ ハッシュ) {
            throw new UnsupportedOperationException();
        }
    };

    private final 初期パスワードの設定 service = new 初期パスワードの設定(利用者, 暗号化);

    @Test
    void 値が渡された利用者にはハッシュを残し_渡されない利用者は未設定のままにする() {
        ログインIDの一覧 未設定のまま = service.設定する(
                id -> Optional.of(id).filter(専務::equals).map(対象 -> new パスワード(対象, "correct-horse")));

        assertThat(残したハッシュ).containsOnly(Map.entry(専務, new パスワードハッシュ("hashed:correct-horse")));
        assertThat(未設定のまま).containsExactly(店舗);
    }
}
