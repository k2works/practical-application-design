package com.example.salesmanagement.customer.datasource;

import com.example.salesmanagement.customer.domain.会員番号;
import com.example.salesmanagement.customer.domain.案内可否;
import com.example.salesmanagement.customer.domain.電話番号;
import com.example.salesmanagement.customer.domain.顧客;
import com.example.salesmanagement.customer.domain.顧客リポジトリ;
import com.example.salesmanagement.customer.domain.顧客の一覧;
import com.example.salesmanagement.customer.domain.顧客の検索語;
import com.example.salesmanagement.customer.domain.顧客名;
import com.example.salesmanagement.customer.domain.顧客識別;
import com.example.salesmanagement.shared.仕入先;
import com.example.salesmanagement.shared.仕入先の一覧;
import com.example.salesmanagement.shared.採番;
import com.example.salesmanagement.shared.操作者の提供;
import com.example.salesmanagement.shared.顧客番号;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class 顧客データソース implements 顧客リポジトリ {

    private static final String 採番コード = "CONSUMER";

    private final 顧客Mapper mapper;
    private final 操作者の提供 操作者;
    private final 採番 発番;
    private final Clock 時計;

    public 顧客データソース(顧客Mapper mapper, 操作者の提供 操作者, 採番 発番, Clock 時計) {
        this.mapper = mapper;
        this.操作者 = 操作者;
        this.発番 = 発番;
        this.時計 = 時計;
    }

    @Override
    public 顧客番号 顧客番号を採番する() {
        return new 顧客番号(発番.発番する(採番コード, LocalDate.now(時計)));
    }

    @Override
    public void 登録する(顧客 顧客) {
        顧客の行 行 = new 顧客の行(
                顧客.顧客番号().値(),
                顧客.顧客名().値(),
                Optional.ofNullable(顧客.識別().電話番号()).map(電話番号::値).orElse(null),
                Optional.ofNullable(顧客.識別().会員番号()).map(会員番号::値).orElse(null),
                顧客.案内().name());
        mapper.取引先を登録する(行, 操作者.ログインID());
        mapper.顧客を登録する(行, 操作者.ログインID());
    }

    @Override
    public void 案内可否を変える(顧客番号 顧客番号, 案内可否 値) {
        mapper.案内可否を変える(顧客番号.値(), 値 == 案内可否.可, 操作者.ログインID());
    }

    @Override
    public 仕入先の一覧 仕入先の一覧() {
        return new 仕入先の一覧(mapper.仕入先を探す().stream().map(行 -> new 仕入先(行.コード(), 行.名称())).toList());
    }

    @Override
    public Optional<顧客> 顧客番号で探す(顧客番号 顧客番号) {
        return mapper.顧客番号で探す(顧客番号.値()).stream().findFirst().map(顧客データソース::顧客にする);
    }

    @Override
    public Optional<String> 読みを探す(顧客番号 顧客番号) {
        return mapper.読みを探す(顧客番号.値()).stream().filter(読み -> !読み.isBlank()).findFirst();
    }

    @Override
    public 顧客の一覧 探す(顧客の検索語 検索語) {
        return new 顧客の一覧(mapper.探す(検索語.種類().name(), 検索語.値()).stream().map(顧客データソース::顧客にする).toList());
    }

    @Override
    public 顧客の一覧 案内可の顧客を探す(List<顧客番号> 候補) {
        if (候補.isEmpty()) {
            return new 顧客の一覧(List.of());
        }
        return new 顧客の一覧(mapper.案内可の顧客を探す(候補.stream().map(顧客番号::値).toList()).stream()
                .map(顧客データソース::顧客にする).toList());
    }

    @Override
    public 顧客の一覧 同じ識別の顧客を探す(顧客識別 識別) {
        String 電話 = Optional.ofNullable(識別.電話番号()).map(電話番号::値).orElse(null);
        String 会員 = Optional.ofNullable(識別.会員番号()).map(会員番号::値).orElse(null);
        return new 顧客の一覧(mapper.同じ識別を探す(電話, 会員).stream().map(顧客データソース::顧客にする).toList());
    }

    private static 顧客 顧客にする(顧客の行 行) {
        return new 顧客(
                new 顧客番号(行.顧客番号()),
                new 顧客名(行.顧客名()),
                new 顧客識別(
                        Optional.ofNullable(行.電話番号()).map(電話番号::new).orElse(null),
                        Optional.ofNullable(行.会員番号()).map(会員番号::new).orElse(null)),
                案内可否.から(行.案内可否()));
    }
}
