package com.example.salesmanagement.testsupport;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.ConfigDataApplicationContextInitializer;
import org.springframework.core.env.Environment;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

/**
 * テスト共通の設定が、Gradle を通さない実行（IDE のネイティブ実行）でも効くことを確かめる（IT14 M8）。
 * 共有の DB には、案内可の顧客が積み上がる。宛名一覧の上限（既定 500）に当たって別のテストが壊れないよう、
 * テストでは大きな上限にする。この値は Gradle の設定ではなく、テストの資源（config/application.properties）に置く。
 * 画面のテストが使う `dev` プロファイルで読む。プロファイル付きの設定（application-dev.yaml など）に同じ鍵が入ると、
 * そちらが勝ち、テストの値が黙って上書きされるので、その並びで確かめる（IT16 M11）。特定の機能の置き場所ではないので、testsupport に置く。
 */
@ActiveProfiles("dev")
@SpringJUnitConfig(initializers = ConfigDataApplicationContextInitializer.class)
class テストの共通設定Test {

    @Autowired
    private Environment 環境;

    @Test
    void 宛名一覧の上限は_テストでは大きな値になる() {
        assertThat(環境.getProperty("sales.proposal.list-limit", Integer.class)).isEqualTo(100000);
    }
}
