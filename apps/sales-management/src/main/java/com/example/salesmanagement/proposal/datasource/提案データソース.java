package com.example.salesmanagement.proposal.datasource;

import com.example.salesmanagement.product.domain.商品リポジトリ;
import com.example.salesmanagement.proposal.domain.反応;
import com.example.salesmanagement.proposal.domain.反応の件数;
import com.example.salesmanagement.proposal.domain.反応の記録;
import com.example.salesmanagement.proposal.domain.提案した商品;
import com.example.salesmanagement.proposal.domain.提案した商品の表示;
import com.example.salesmanagement.proposal.domain.提案の概要;
import com.example.salesmanagement.proposal.domain.提案の概要の一覧;
import com.example.salesmanagement.proposal.domain.提案リポジトリ;
import com.example.salesmanagement.proposal.domain.提案履歴;
import com.example.salesmanagement.proposal.domain.提案番号;
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.操作者の提供;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.顧客番号;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Repository;

/** 提案のデータソース。書くのは追記だけ。連番の重複（同時の追記）は、利用者が直せる内容として返す。 */
@Repository
public class 提案データソース implements 提案リポジトリ {

    private final 提案Mapper mapper;
    private final 操作者の提供 操作者;
    private final 商品リポジトリ 商品一覧;

    public 提案データソース(提案Mapper mapper, 操作者の提供 操作者, 商品リポジトリ 商品一覧) {
        this.mapper = mapper;
        this.操作者 = 操作者;
        this.商品一覧 = 商品一覧;
    }

    @Override
    public Optional<提案番号> 要求の提案(UUID 記録要求ID) {
        return mapper.要求の提案(記録要求ID.toString()).stream().findFirst().map(提案番号::new);
    }

    @Override
    public void 記録する(提案履歴 提案, UUID 記録要求ID) {
        String 番号 = 提案.番号().値();
        mapper.提案を登録する(
                new 提案の行(
                        番号, 提案.提案日時(), 提案.顧客().値(), 提案.担当者コード(),
                        提案.調理法().orElse(null), 提案.販売番号().orElse(null), 記録要求ID.toString()),
                操作者.ログインID());
        提案.内容().商品().forEach(商品 -> mapper.商品を登録する(番号, 商品.値(), 操作者.ログインID()));
        追記する(提案.番号(), 提案.最初の反応(), 提案.提案日時(), null);
    }

    @Override
    public boolean 存在する(提案番号 番号) {
        return mapper.存在する(番号.値());
    }

    @Override
    public boolean 反応を追記する(提案番号 番号, 反応の記録 記録, LocalDateTime 日時, UUID 追記要求ID) {
        return 追記する(番号, 記録, 日時, 追記要求ID.toString());
    }

    private boolean 追記する(提案番号 番号, 反応の記録 記録, LocalDateTime 日時, String 追記要求ID) {
        int 追記した行数;
        try {
            追記した行数 = mapper.反応を追記する(
                    new 反応の行(番号.値(), 記録.反応().name(), 記録.メモの値(), 日時, 追記要求ID), 操作者.ログインID());
        } catch (DuplicateKeyException _) { // H2 の同時送信（NOT EXISTS は競合を防げない）。PostgreSQL では ON CONFLICT が 0 行で返す
            throw 同時に追記された();
        }
        if (追記した行数 > 0) {
            return true;
        }
        // 0 行：同じ追記要求 ID がすでに入っているなら追記済み。そうでなければ、別の要求と連番が競合している。
        if (追記要求ID != null && mapper.追記済み(番号.値(), 追記要求ID)) {
            return false;
        }
        throw 同時に追記された();
    }

    private static 業務ルール違反 同時に追記された() {
        return new 業務ルール違反("ほかの端末が同時に追記しました。開き直して、もう一度記録してください");
    }

    /** 商品の名称は、商品のコンテキストの口から引く（表は読まない）。同じ商品は 1 度だけ引く。 */
    private String 名称(Map<String, String> 引いた名称, String コード) {
        return 引いた名称.computeIfAbsent(コード, 商品コード -> 商品一覧.商品名を探す(new 商品コード(商品コード)).orElse(商品コード));
    }

    @Override
    public 反応の件数 商品への反応(商品コード 商品) {
        Map<String, Integer> 件数 = mapper.商品への反応(商品.値()).stream()
                .collect(Collectors.toMap(反応の件数の行::反応, 反応の件数の行::件数));
        return new 反応の件数(件数.getOrDefault(反応.喜んだ.name(), 0), 件数.getOrDefault(反応.ふつう.name(), 0),
                件数.getOrDefault(反応.合わなかった.name(), 0), 件数.getOrDefault(反応.未確認.name(), 0));
    }

    @Override
    public 提案の概要の一覧 顧客の提案(顧客番号 顧客, int 件数) {
        List<提案の概要の行> 行一覧 = mapper.顧客の提案(顧客.値(), 件数);
        if (行一覧.isEmpty()) {
            return new 提案の概要の一覧(List.of());
        }
        Map<String, String> 名称 = new HashMap<>();
        Map<String, List<提案した商品>> 商品 = mapper.提案の商品(行一覧.stream().map(提案の概要の行::番号).toList()).stream()
                .collect(Collectors.groupingBy(
                        提案の商品の行::提案番号,
                        Collectors.mapping(
                                行 -> new 提案した商品(new 商品コード(行.商品コード()), 名称(名称, 行.商品コード())),
                                Collectors.toList())));
        return new 提案の概要の一覧(行一覧.stream()
                .map(行 -> new 提案の概要(
                        new 提案番号(行.番号()),
                        行.提案日時(),
                        new 提案した商品の表示(商品.getOrDefault(行.番号(), List.of())),
                        行.調理法(),
                        行.販売番号(),
                        new 反応の記録(反応.名称から(行.反応()), 行.メモ()),
                        行.反応の回数()))
                .toList());
    }
}
