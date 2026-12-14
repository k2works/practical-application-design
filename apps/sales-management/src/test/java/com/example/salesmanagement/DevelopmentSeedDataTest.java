package com.example.salesmanagement;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.salesmanagement.product.domain.商品;
import com.example.salesmanagement.product.domain.商品リポジトリ;
import com.example.salesmanagement.shared.商品コード;
import java.time.LocalDate;
import java.time.ZoneId;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

/** 開発環境とデモ環境は、商品を登録しなくても、すぐ検索して販売を試せる。 */
@SpringBootTest
@ActiveProfiles("dev")
class DevelopmentSeedDataTest {

    @Autowired
    private 商品リポジトリ 商品一覧;

    @Test
    void 起動した日から販売できるサンプル商品がある() {
        LocalDate 今日 = LocalDate.now(ZoneId.of("Asia/Tokyo"));

        assertThat(商品一覧.店頭で販売できる商品を探す("ハム", 今日))
                .extracting(商品 -> 商品.内容().名称().名称())
                .contains("ロースハム");
    }

    /** サンプル商品の分だけ採番が進んでいないと、最初の商品登録がコードの重複で失敗する。 */
    @Test
    @Transactional
    void 次の採番はサンプル商品の続きになる() {
        商品コード 次 = 商品一覧.商品コードを採番する();

        assertThat(商品一覧.商品コードで探す(次)).isEmpty();
        assertThat(商品一覧.商品コードで探す(new 商品コード("PD000001"))).map(商品::商品コード).isPresent();
    }
}
