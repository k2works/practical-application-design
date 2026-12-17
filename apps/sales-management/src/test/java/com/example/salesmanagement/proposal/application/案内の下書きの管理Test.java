package com.example.salesmanagement.proposal.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.salesmanagement.proposal.domain.案内の下書き;
import com.example.salesmanagement.proposal.domain.案内の下書きの概要;
import com.example.salesmanagement.proposal.domain.案内の下書きの概要の一覧;
import com.example.salesmanagement.proposal.domain.案内下書きリポジトリ;
import com.example.salesmanagement.proposal.domain.案内下書き番号;
import com.example.salesmanagement.proposal.domain.案内抽出条件;
import com.example.salesmanagement.proposal.domain.最終購入からの期間;
import com.example.salesmanagement.shared.ギフト実績の指定;
import com.example.salesmanagement.shared.来店回数の範囲;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.監査の記録;
import com.example.salesmanagement.shared.監査操作;
import com.example.salesmanagement.shared.顧客番号;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class 案内の下書きの管理Test {

    private final 記憶の下書き置き場 置き場 = new 記憶の下書き置き場();
    private final List<String> 監査 = new ArrayList<>();
    private final 監査の記録 記録 = (操作, 対象, 備考) -> 監査.add(操作 + "/" + 対象.テーブル名() + "/" + 対象.レコードID() + "/" + 備考);
    private final 案内の下書きの管理 管理 = new 案内の下書きの管理(
            置き場, 記録, Clock.fixed(Instant.parse("2030-04-01T03:00:00Z"), ZoneId.of("Asia/Tokyo")));

    @Test
    void 新しく保存すると_読み直せる() {
        案内下書き番号 番号 = 管理.新しく保存する(条件(), "春のご案内", "本文です", List.of(顧客("CST000002")));

        案内の下書き 下書き = 管理.開く(番号);

        assertThat(下書き.件名().値()).isEqualTo("春のご案内");
        assertThat(下書き.本文().値()).isEqualTo("本文です");
        assertThat(下書き.条件()).isEqualTo(条件());
        assertThat(下書き.除外()).containsExactly(顧客("CST000002"));
    }

    @Test
    void 直して保存すると_件数は増えず_内容が変わる() {
        案内下書き番号 番号 = 管理.新しく保存する(条件(), "春", "本文", List.of());

        管理.直して保存する(番号, "夏", "新しい本文", List.of(顧客("CST000001")));

        assertThat(管理.一覧().概要()).hasSize(1);
        案内の下書き 下書き = 管理.開く(番号);
        assertThat(下書き.件名().値()).isEqualTo("夏");
        assertThat(下書き.除外().件数()).isEqualTo(1);
    }

    @Test
    void 入力の誤りは_保存を断り_何も残さない() {
        案内抽出条件 条件 = 条件();
        List<顧客番号> なし = List.of();
        assertThatThrownBy(() -> 管理.新しく保存する(条件, "", "本文", なし))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("件名");
        assertThatThrownBy(() -> 管理.新しく保存する(条件, "件名", " ", なし))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("本文");

        assertThat(管理.一覧().概要()).isEmpty();
        assertThat(監査).isEmpty();
    }

    @Test
    void 一覧は_更新の新しい順で_破棄した下書きを出さない() {
        案内下書き番号 古い = 管理.新しく保存する(条件(), "古い", "本文", List.of());
        案内下書き番号 新しい = 管理.新しく保存する(条件(), "新しい", "本文", List.of(顧客("CST000001")));
        案内下書き番号 破棄 = 管理.新しく保存する(条件(), "破棄する", "本文", List.of());
        管理.破棄する(破棄);

        List<案内の下書きの概要> 概要 = 管理.一覧().概要();

        assertThat(概要).extracting(案内の下書きの概要::件名).containsExactly("新しい", "古い");
        assertThat(概要.get(0).除外件数()).isEqualTo(1);
        assertThat(古い).isNotEqualTo(新しい);
    }

    @Test
    void 一覧が空のとき_空の一覧を返す() {
        assertThat(管理.一覧().概要()).isEmpty();
    }

    @Test
    void 破棄した下書きは_開けず_保存もできない() {
        案内下書き番号 番号 = 管理.新しく保存する(条件(), "春", "本文", List.of());
        管理.破棄する(番号);

        assertThatThrownBy(() -> 管理.開く(番号)).isInstanceOf(業務ルール違反.class).hasMessageContaining("見つかりません");
        List<顧客番号> なし = List.of();
        assertThatThrownBy(() -> 管理.直して保存する(番号, "夏", "本文", なし)).isInstanceOf(業務ルール違反.class);
        assertThatThrownBy(() -> 管理.破棄する(番号)).isInstanceOf(業務ルール違反.class);
    }

    @Test
    void 監査は_番号と区分だけを残し_本文や氏名を残さない() {
        案内下書き番号 番号 = 管理.新しく保存する(条件(), "秘密の件名", "秘密の本文", List.of(顧客("CST000001")));
        管理.直して保存する(番号, "秘密の件名 2", "秘密の本文 2", List.of());
        管理.破棄する(番号);

        assertThat(監査).containsExactly(
                監査操作.登録 + "/案内下書き/" + 番号.値() + "/案内の下書きを保存",
                監査操作.更新 + "/案内下書き/" + 番号.値() + "/案内の下書きを直して保存",
                監査操作.取消 + "/案内下書き/" + 番号.値() + "/案内の下書きを破棄");
        assertThat(String.join(" ", 監査)).doesNotContain("秘密").doesNotContain("CST000001");
    }

    @Test
    void 開くだけでは_監査を残さない() {
        案内下書き番号 番号 = 管理.新しく保存する(条件(), "春", "本文", List.of());
        監査.clear();

        管理.開く(番号);
        管理.一覧();

        assertThat(監査).isEmpty();
    }

    @Test
    void 存在しない番号は_見つからない() {
        案内下書き番号 無い番号 = new 案内下書き番号("nothing");
        assertThatThrownBy(() -> 管理.開く(無い番号)).isInstanceOf(業務ルール違反.class);
    }

    private static 案内抽出条件 条件() {
        return 案内抽出条件.of("PROC", 最終購入からの期間.以内(30), ギフト実績の指定.問わない, 来店回数の範囲.なし());
    }

    private static 顧客番号 顧客(String 番号) {
        return new 顧客番号(番号);
    }

    /** 実際の表の代わりに、メモリで持つ。 */
    private static final class 記憶の下書き置き場 implements 案内下書きリポジトリ {

        private final Map<案内下書き番号, 案内の下書き> 下書き = new LinkedHashMap<>();
        private final Map<案内下書き番号, LocalDateTime> 更新日時 = new LinkedHashMap<>();
        private final List<案内下書き番号> 破棄 = new ArrayList<>();
        private final java.util.concurrent.atomic.AtomicInteger 順 = new java.util.concurrent.atomic.AtomicInteger();

        @Override
        public void 登録する(案内の下書き 新しい, LocalDateTime 日時) {
            下書き.put(新しい.番号(), 新しい);
            更新日時.put(新しい.番号(), 日時.plusSeconds(順.getAndIncrement()));
        }

        @Override
        public boolean 更新する(案内の下書き 直した, LocalDateTime 日時) {
            if (!下書き.containsKey(直した.番号()) || 破棄.contains(直した.番号())) {
                return false;
            }
            下書き.put(直した.番号(), 直した);
            更新日時.put(直した.番号(), 日時.plusSeconds(順.getAndIncrement()));
            return true;
        }

        @Override
        public Optional<案内の下書き> 探す(案内下書き番号 番号) {
            return 破棄.contains(番号) ? Optional.empty() : Optional.ofNullable(下書き.get(番号));
        }

        @Override
        public 案内の下書きの概要の一覧 一覧() {
            return new 案内の下書きの概要の一覧(下書き.values().stream()
                    .filter(d -> !破棄.contains(d.番号()))
                    .map(d -> new 案内の下書きの概要(d.番号(), d.件名().値(), 更新日時.get(d.番号()), d.除外().件数()))
                    .sorted((a, b) -> b.更新日時().compareTo(a.更新日時()))
                    .toList());
        }

        @Override
        public boolean 破棄する(案内下書き番号 番号, LocalDateTime 日時) {
            if (!下書き.containsKey(番号) || 破棄.contains(番号)) {
                return false;
            }
            破棄.add(番号);
            return true;
        }
    }
}
