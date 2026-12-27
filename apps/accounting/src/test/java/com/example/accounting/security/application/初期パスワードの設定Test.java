package com.example.accounting.security.application;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.accounting.security.domain.パスワード;
import com.example.accounting.security.domain.パスワードの暗号化;
import com.example.accounting.security.domain.パスワードハッシュ;
import com.example.accounting.security.domain.ログインID;
import com.example.accounting.security.domain.ログインIDの一覧;
import com.example.accounting.security.domain.ログインの失敗;
import com.example.accounting.security.domain.初期パスワード;
import com.example.accounting.security.domain.利用者;
import com.example.accounting.security.domain.利用者リポジトリ;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class 初期パスワードの設定Test {

    private final ログインID 経理 = new ログインID("keiri");
    private final ログインID 責任者 = new ログインID("sekinin");
    private final Map<ログインID, パスワードハッシュ> 残したハッシュ = new LinkedHashMap<>();

    private final 利用者リポジトリ 利用者 = new 利用者リポジトリ() {
        @Override
        public Optional<利用者> 利用者を探す(ログインID ログインID) {
            return Optional.empty();
        }

        @Override
        public Optional<利用者> 変えるために探す(ログインID ログインID) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void ログインの失敗を残す(ログインID ログインID, ログインの失敗 失敗) {
            throw new UnsupportedOperationException();
        }

        @Override
        public ログインIDの一覧 パスワード未設定の利用者() {
            List<ログインID> 未設定 = new ArrayList<>(List.of(経理, 責任者));
            未設定.removeAll(残したハッシュ.keySet());
            return new ログインIDの一覧(未設定);
        }

        @Override
        public void 初期パスワードを残す(ログインID ログインID, パスワードハッシュ ハッシュ, boolean 初回の変更を求める) {
            残したハッシュ.put(ログインID, ハッシュ);
        }
    };

    private final 初期パスワードの設定 service =
            new 初期パスワードの設定(利用者, new パスワードの暗号化() {
                @Override
                public パスワードハッシュ 暗号化する(パスワード password) {
                    return new パスワードハッシュ("hashed:" + password.値());
                }

                @Override
                public boolean 一致する(String 値, パスワードハッシュ ハッシュ) {
                    throw new UnsupportedOperationException();
                }
            });

    @Test
    void 値が渡された利用者にはハッシュを残し_渡されない利用者は未設定のままにする() {
        ログインIDの一覧 未設定のまま = service.設定する(
                id -> Optional.of(id).filter(経理::equals).map(対象 -> new 初期パスワード(対象, "correct-horse")), true);

        assertThat(残したハッシュ).containsOnly(Map.entry(経理, new パスワードハッシュ("hashed:correct-horse")));
        assertThat(未設定のまま.値()).containsExactly(責任者);
    }
}
