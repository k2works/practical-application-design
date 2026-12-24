package com.example.salesmanagement.stock.datasource;

import com.example.salesmanagement.shared.採番;
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.操作者の提供;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.stock.domain.ロット番号;
import com.example.salesmanagement.stock.domain.同時の更新;
import com.example.salesmanagement.stock.domain.再送防止の識別子;
import com.example.salesmanagement.stock.domain.在庫ロット;
import com.example.salesmanagement.stock.domain.完成入庫;
import com.example.salesmanagement.stock.domain.完成入庫リポジトリ;
import com.example.salesmanagement.stock.domain.完成入庫の控え;
import com.example.salesmanagement.stock.domain.完成入庫番号;
import com.example.salesmanagement.stock.domain.製造使用の明細;
import com.example.salesmanagement.stock.domain.製造使用の明細の一覧;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Repository;

/**
 * 完成入庫のデータソース。追記だけを行う。残数を超える製造使用は、書く文の中で止め、同時の書き込みは一意制約で止める。
 */
@Repository
public class 完成入庫データソース implements 完成入庫リポジトリ {

    private static final String 完成入庫の伝票 = "完成入庫";

    private final 完成入庫Mapper mapper;
    private final 採番 発番;
    private final 操作者の提供 操作者;

    public 完成入庫データソース(完成入庫Mapper mapper, 採番 発番, 操作者の提供 操作者) {
        this.mapper = mapper;
        this.発番 = 発番;
        this.操作者 = 操作者;
    }

    @Override
    public 完成入庫番号 完成入庫番号を採番する(LocalDate 日付) {
        return new 完成入庫番号(発番.発番する("PRODUCTION", 日付));
    }

    @Override
    public ロット番号 ロット番号を採番する(LocalDate 日付) {
        return new ロット番号(発番.発番する("LOT", 日付));
    }

    @Override
    public void 記録する(完成入庫 完成入庫, 在庫ロット 製品ロット, List<製造使用の明細> 使った原料, LocalDateTime 日時) {
        String ログインID = 操作者.ログインID();
        String 番号 = 完成入庫.番号().値();
        try {
            mapper.完成入庫を登録する(new 完成入庫の行(
                    番号, 完成入庫.商品コード().値(), 完成入庫.完成日(), 完成入庫.数量(), 完成入庫.期限().日(),
                    完成入庫.識別子().値()), ログインID);
            製品ロットを記録する(製品ロット, 番号, 日時, ログインID);
            for (製造使用の明細 明細 : 使った原料) {
                製造使用を記録する(明細, 番号, 日時, ログインID);
            }
        } catch (DuplicateKeyException e) {
            throw new 同時の更新(e);
        }
    }

    @Override
    public Optional<完成入庫の控え> 識別子で探す(再送防止の識別子 識別子) {
        if (!識別子.ある()) {
            return Optional.empty();
        }
        return mapper.番号を識別子で探す(識別子.値()).stream().findFirst().map(this::控え);
    }

    private 完成入庫の控え 控え(String 番号) {
        ロット番号 ロット = new ロット番号(mapper.製品ロット番号を探す(番号).getFirst());
        List<製造使用の明細> 原料 = mapper.使った原料を探す(番号).stream()
                .map(行 -> new 製造使用の明細(new 商品コード(行.商品コード()), new ロット番号(行.ロット番号()), 行.数量()))
                .toList();
        return new 完成入庫の控え(new 完成入庫番号(番号), ロット, new 製造使用の明細の一覧(原料));
    }

    private void 製品ロットを記録する(在庫ロット ロット, String 完成入庫番号, LocalDateTime 日時, String ログインID) {
        String 商品 = ロット.商品コード().値();
        String 番号 = ロット.ロット番号().値();
        try {
            mapper.製品ロットを登録する(new 在庫ロットの行(
                    商品, 番号, 完成入庫の伝票, 完成入庫番号, ロット.在庫区分().name(), ロット.温度帯().name(),
                    ロット.保管場所().コード(), ロット.期限().日()), ログインID);
        } catch (DuplicateKeyException e) {
            throw new 業務ルール違反("この商品には、同じロット番号が記録済みです: " + 番号, e);
        }
        mapper.製造入庫を記録する(new 入庫の行(商品, 番号, ロット.入庫数量(), 日時, 完成入庫番号), ログインID);
    }

    private void 製造使用を記録する(製造使用の明細 明細, String 完成入庫番号, LocalDateTime 日時, String ログインID) {
        String ロット = 明細.ロット().値();
        int 件数 = mapper.製造使用を記録する(
                new 製造使用の行(明細.原料().値(), ロット, 明細.数量(), 日時, 完成入庫番号), ログインID);
        if (件数 == 0) {
            throw new 業務ルール違反("ロット " + ロット + " の残数が足りません。もう一度、確かめてください");
        }
    }
}
