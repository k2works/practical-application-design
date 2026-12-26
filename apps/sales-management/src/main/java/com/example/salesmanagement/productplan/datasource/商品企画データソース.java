package com.example.salesmanagement.productplan.datasource;

import com.example.salesmanagement.productplan.domain.企画の状態;
import com.example.salesmanagement.productplan.domain.企画番号;
import com.example.salesmanagement.productplan.domain.商品企画;
import com.example.salesmanagement.productplan.domain.商品企画の一覧;
import com.example.salesmanagement.productplan.domain.商品企画リポジトリ;
import com.example.salesmanagement.productplan.domain.試作の記録;
import com.example.salesmanagement.productplan.domain.評価の種別;
import com.example.salesmanagement.productplan.domain.試作の記録の一覧;
import com.example.salesmanagement.shared.採番;
import com.example.salesmanagement.shared.排他の空間;
import com.example.salesmanagement.shared.操作者の提供;
import com.example.salesmanagement.shared.金額;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.stereotype.Repository;

/**
 * 商品企画のデータソース。追記だけを行う。状態は、最後の判断（採用・見送り・商品登録済・販売中）から、
 * 判断がなければ試作の有無（試作評価・企画中）から導く。理由は、採用か見送りの判断のもの。
 */
@Repository
public class 商品企画データソース implements 商品企画リポジトリ {

    private final 商品企画Mapper mapper;
    private final 採番 発番;
    private final 操作者の提供 操作者;

    public 商品企画データソース(商品企画Mapper mapper, 採番 発番, 操作者の提供 操作者) {
        this.mapper = mapper;
        this.発番 = 発番;
        this.操作者 = 操作者;
    }

    @Override
    public 企画番号 企画番号を採番する(LocalDate 日付) {
        return new 企画番号(発番.発番する("PRODUCTPLAN", 日付));
    }

    @Override
    public void 起こしを記録する(商品企画 企画) {
        mapper.企画を登録する(new 企画の行(企画.番号().値(), 企画.名称(), 企画.狙い(), 企画.想定販路()), 操作者.ログインID());
    }

    @Override
    public Optional<商品企画> 押さえて探す(企画番号 番号) {
        mapper.企画を押さえる(排他の空間.企画の操作.値(), 番号.値());
        return 探す(番号);
    }

    @Override
    public Optional<商品企画> 探す(企画番号 番号) {
        return mapper.企画を探す(番号.値()).stream().findFirst().map(行 -> 組み立てる(行, 試作と判断(番号.値())));
    }

    @Override
    public 商品企画の一覧 一覧() {
        Map<String, List<企画試作の行>> 試作 = mapper.試作を探す(null).stream()
                .collect(Collectors.groupingBy(企画試作の行::企画番号));
        Map<String, List<企画状態履歴の行>> 判断 = mapper.状態履歴を探す(null).stream()
                .collect(Collectors.groupingBy(企画状態履歴の行::企画番号));
        return new 商品企画の一覧(mapper.企画を探す(null).stream()
                .map(行 -> 組み立てる(行, new 履歴(試作.getOrDefault(行.企画番号(), List.of()),
                        判断.getOrDefault(行.企画番号(), List.of()))))
                .toList());
    }

    @Override
    public void 試作を記録する(企画番号 番号, 試作の記録 記録) {
        mapper.試作を登録する(new 企画試作の行(番号.値(), 記録.種別().name(), 記録.メモ(), 記録.原価見込み().円()), 操作者.ログインID());
    }

    @Override
    public void 状態を記録する(企画番号 番号, 企画の状態 状態, String 理由) {
        mapper.状態履歴を登録する(new 企画状態履歴の行(番号.値(), 状態.name(), 理由), 操作者.ログインID());
    }

    private 履歴 試作と判断(String 番号) {
        return new 履歴(mapper.試作を探す(番号), mapper.状態履歴を探す(番号));
    }

    private static 商品企画 組み立てる(企画の行 行, 履歴 履歴) {
        試作の記録の一覧 試作 = new 試作の記録の一覧(履歴.試作().stream()
                .map(試作の行 -> new 試作の記録(評価の種別.valueOf(試作の行.種別()), 試作の行.メモ(), new 金額(試作の行.原価見込み()))).toList());
        企画の状態 状態 = 状態を導く(履歴, 試作);
        String 理由 = 履歴.判断().stream().map(企画状態履歴の行::理由).filter(文 -> 文 != null && !文.isBlank())
                .reduce((前, 後) -> 後).orElse("");
        return new 商品企画(new 企画番号(行.企画番号()), 行.名称(), 行.狙い(), 行.想定販路(), 状態, 試作, 理由);
    }

    private static 企画の状態 状態を導く(履歴 履歴, 試作の記録の一覧 試作) {
        if (!履歴.判断().isEmpty()) {
            return 企画の状態.valueOf(履歴.判断().get(履歴.判断().size() - 1).状態());
        }
        return 試作.件数() > 0 ? 企画の状態.試作評価 : 企画の状態.企画中;
    }

    /** 1 企画の試作と判断（古い順）。組み立てるときだけ使う。 */
    private record 履歴(List<企画試作の行> 試作, List<企画状態履歴の行> 判断) {
    }
}
