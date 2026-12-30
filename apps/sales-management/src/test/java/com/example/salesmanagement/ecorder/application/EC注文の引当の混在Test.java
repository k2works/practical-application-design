package com.example.salesmanagement.ecorder.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.salesmanagement.customer.application.顧客の登録;
import com.example.salesmanagement.customer.domain.電話番号;
import com.example.salesmanagement.customer.domain.顧客名;
import com.example.salesmanagement.customer.domain.顧客識別;
import com.example.salesmanagement.ecorder.domain.EC商品コード;
import com.example.salesmanagement.ecorder.domain.EC引当リポジトリ;
import com.example.salesmanagement.ecorder.domain.EC注文の内容;
import com.example.salesmanagement.ecorder.domain.EC注文の状態;
import com.example.salesmanagement.ecorder.domain.EC注文リポジトリ;
import com.example.salesmanagement.ecorder.domain.EC注文明細;
import com.example.salesmanagement.ecorder.domain.EC注文番号;
import com.example.salesmanagement.ecorder.domain.EC顧客;
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.商品の温度帯の照会;
import com.example.salesmanagement.shared.在庫の引当の窓口;
import com.example.salesmanagement.shared.引当番号の一覧;
import com.example.salesmanagement.shared.必要な商品の一覧;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.顧客番号;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Supplier;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * 冷蔵と冷凍が混ざる EC 注文は、引当の時点で断る（G10 案 B。仮の決まり：H22 が未了）。断られた注文は、状態を変えず、
 * 在庫の引当も記録も残さない。温度帯が分からない商品は、引当では断らない（梱包・出荷の段で断る）。
 */
@SpringBootTest
@ActiveProfiles("dev")
class EC注文の引当の混在Test {

    private static final 商品コード 肉 = new 商品コード("PD000001");
    private static final 商品コード 氷 = new 商品コード("PD000002");
    private static final 商品コード 缶 = new 商品コード("PD000003");

    @Autowired
    private EC注文の引当 引当;

    @Autowired
    private EC注文の一括引当 一括;

    @Autowired
    private com.example.salesmanagement.ecorder.application.EC顧客の統合 統合;

    @Autowired
    private EC注文の取込 取込;

    @Autowired
    private EC商品対応の登録 対応の登録;

    @Autowired
    private EC注文リポジトリ 注文;

    @Autowired
    private EC引当リポジトリ 引当一覧;

    @Autowired
    private 顧客の登録 顧客登録;

    @Autowired
    private PlatformTransactionManager 取引管理;

    @MockitoBean
    private 在庫の引当の窓口 窓口;

    @MockitoBean
    private 商品の温度帯の照会 温度帯;

    @BeforeEach
    void 温度帯と在庫を決める() {
        when(温度帯.温度帯(肉)).thenReturn(Optional.of("冷蔵"));
        when(温度帯.温度帯(氷)).thenReturn(Optional.of("冷凍"));
        when(温度帯.温度帯(缶)).thenReturn(Optional.of("常温"));
        when(窓口.足りる(any(必要な商品の一覧.class))).thenReturn(true);
        when(窓口.引き当てる(any(商品コード.class), anyInt(), anyString())).thenAnswer(
                呼び出し -> new 引当番号の一覧(List.of("AL-" + Integer.toHexString(UUID.randomUUID().hashCode()))));
    }

    private <T> T 操作者として(Supplier<T> 処理) {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("senmu", null, List.of()));
        try {
            return new TransactionTemplate(取引管理).execute(状態 -> 処理.get());
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    /** 一括引当は、注文ごとに別の取引を持つので、外側の取引は作らない。 */
    private <T> T 取引なしで操作者として(Supplier<T> 処理) {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("senmu", null, List.of()));
        try {
            return 処理.get();
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    /** 自社の商品ごとに、EC の商品を 1 つずつ対応させた明細の注文を、顧客を結んで用意する。 */
    private EC注文番号 結んだ注文(商品コード... 自社の商品) {
        List<EC注文明細> 明細 = java.util.Arrays.stream(自社の商品).map(自社 -> {
            String 商品 = "SKU-" + UUID.randomUUID();
            操作者として(() -> 対応の登録.登録する(new EC商品コード(商品), 自社));
            return EC注文明細.作る(商品, 1, 500);
        }).toList();
        EC注文番号 番号 = new EC注文番号("EC-" + UUID.randomUUID());
        String 電話 = "090" + String.format("%08d", ThreadLocalRandom.current().nextInt(100_000_000));
        EC注文の内容 内容 = EC注文の内容.作る(LocalDateTime.parse("2030-04-01T09:00:00"), "東京都千代田区1-1",
                EC顧客.作る("混在 太郎", "m-" + UUID.randomUUID() + "@example.com", 電話, true), 明細);
        操作者として(() -> 取込.取り込む(番号, 内容));
        String 相手電話 = "080" + String.format("%08d", ThreadLocalRandom.current().nextInt(100_000_000));
        顧客番号 相手 = 操作者として(
                () -> 顧客登録.登録する(new 顧客名("既存 顧客"), new 顧客識別(new 電話番号(相手電話), null)).顧客番号());
        操作者として(() -> {
            統合.統合する(番号, 相手);
            return true;
        });
        return 番号;
    }

    private EC注文の状態 状態(EC注文番号 番号) {
        return 注文.探す(番号).orElseThrow().状態();
    }

    @Test
    void 冷蔵と冷凍が混ざる注文は_引当で断られ_状態も引当も変わらない() {
        EC注文番号 番号 = 結んだ注文(肉, 氷);

        assertThatThrownBy(() -> 操作者として(() -> 引当.引き当てる(番号)))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("冷蔵と冷凍が混ざる");

        assertThat(状態(番号)).isEqualTo(EC注文の状態.取込済);
        assertThat(引当一覧.持っている引当(番号).番号の並び()).isEmpty();
        verify(窓口, never()).引き当てる(any(商品コード.class), anyInt(), anyString());
    }

    @Test
    void 一括引当では_混在の注文だけが対象外になり_ほかの注文は引き当てられる() {
        EC注文番号 混在 = 結んだ注文(肉, 氷);
        EC注文番号 冷蔵だけ = 結んだ注文(肉, 缶);

        List<引当の行結果> 結果 = 取引なしで操作者として(() -> 一括.引き当てる(List.of(混在, 冷蔵だけ)).並び());

        assertThat(結果).hasSize(2);
        assertThat(結果.get(0).結果()).startsWith("対象外：").contains("人が分けて扱ってください");
        assertThat(結果.get(1).結果()).isEqualTo("引当済");
        assertThat(状態(混在)).isEqualTo(EC注文の状態.取込済);
        assertThat(状態(冷蔵だけ)).isEqualTo(EC注文の状態.引当済);
    }

    @Test
    void 冷蔵と常温_冷凍と常温の注文は_これまでどおり引き当てられる() {
        EC注文番号 冷蔵と常温 = 結んだ注文(肉, 缶);
        EC注文番号 冷凍と常温 = 結んだ注文(氷, 缶);

        assertThat(操作者として(() -> 引当.引き当てる(冷蔵と常温))).isEqualTo(EC引当の結果.引当済);
        assertThat(操作者として(() -> 引当.引き当てる(冷凍と常温))).isEqualTo(EC引当の結果.引当済);
    }

    @Test
    void 温度帯が分からない商品があっても_引当では断らない() {
        when(温度帯.温度帯(氷)).thenReturn(Optional.empty());
        EC注文番号 番号 = 結んだ注文(肉, 氷);

        assertThat(操作者として(() -> 引当.引き当てる(番号))).isEqualTo(EC引当の結果.引当済);
    }
}
