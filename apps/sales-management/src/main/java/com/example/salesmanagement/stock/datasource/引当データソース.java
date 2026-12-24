package com.example.salesmanagement.stock.datasource;
import com.example.salesmanagement.shared.採番;
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.操作者の提供;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.stock.domain.ロット番号;
import com.example.salesmanagement.stock.domain.同時の更新;
import com.example.salesmanagement.stock.domain.再送防止の識別子;
import com.example.salesmanagement.stock.domain.呼び出し元;
import com.example.salesmanagement.stock.domain.引当;
import com.example.salesmanagement.stock.domain.引当リポジトリ;
import com.example.salesmanagement.stock.domain.引当の状態;
import com.example.salesmanagement.stock.domain.引当候補;
import com.example.salesmanagement.stock.domain.引当候補の一覧;
import com.example.salesmanagement.stock.domain.引当明細;
import com.example.salesmanagement.stock.domain.引当明細の一覧;
import com.example.salesmanagement.stock.domain.引当番号;
import com.example.salesmanagement.stock.domain.期限;
import com.example.salesmanagement.stock.domain.残数;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Repository;

/**
 * 引当のデータソース。追記だけを行う。残数を超える引当は、書く文の中で止め、同時の書き込みは一意制約で止める。
 */
@Repository
public class 引当データソース implements 引当リポジトリ {

    private static final String 出庫 = "出庫";
    private static final String 引当取消 = "引当取消";

    private final 引当Mapper mapper;
    private final 採番 発番;
    private final 操作者の提供 操作者;

    public 引当データソース(引当Mapper mapper, 採番 発番, 操作者の提供 操作者) {
        this.mapper = mapper;
        this.発番 = 発番;
        this.操作者 = 操作者;
    }

    @Override
    public 引当番号 引当番号を採番する(LocalDate 日付) {
        return new 引当番号(発番.発番する("ALLOC", 日付));
    }

    @Override
    public 引当候補の一覧 候補を探す(商品コード 商品コード) {
        return 候補にする(mapper.候補を探す(商品コード.値(), null));
    }

    @Override
    public 引当候補の一覧 期限内の候補を探す(商品コード 商品コード, LocalDate 今日) {
        return 候補にする(mapper.候補を探す(商品コード.値(), 今日));
    }

    private static 引当候補の一覧 候補にする(List<引当候補の行> 行一覧) {
        return new 引当候補の一覧(行一覧.stream()
                .map(行 -> new 引当候補(new ロット番号(行.ロット番号()), new 期限(行.期限()), new 残数(行.残数())))
                .toList());
    }

    @Override
    public void 記録する(引当 引当, 再送防止の識別子 識別子, LocalDateTime 日時) {
        String ログインID = 操作者.ログインID();
        String 番号 = 引当.番号().値();
        String 商品 = 引当.商品コード().値();
        try {
            mapper.引当を登録する(new 引当の登録行(
                    番号, 商品, 引当.呼び出し元().種別(), 引当.呼び出し元().番号(), 識別子.値()), ログインID);
            for (引当明細 明細 : 引当.明細().明細()) {
                String ロット = 明細.ロット().値();
                引当の追記行 行 = new 引当の追記行(番号, 商品, ロット, 明細.数量(), 日時);
                mapper.明細を登録する(行, ログインID);
                if (mapper.引当を履歴に追記する(行, ログインID) == 0) {
                    throw new 業務ルール違反("ロット " + ロット + " の残数が足りません。もう一度、候補を確かめてください");
                }
            }
        } catch (DuplicateKeyException e) {
            throw new 同時の更新(e);
        }
    }

    @Override
    public Optional<引当> 識別子で探す(再送防止の識別子 識別子, 商品コード 商品コード) {
        if (!識別子.ある()) {
            return Optional.empty();
        }
        return mapper.引当番号を識別子で探す(識別子.値(), 商品コード.値()).stream().findFirst()
                .flatMap(番号 -> 探す(new 引当番号(番号)));
    }

    @Override
    public Optional<引当> 探す(引当番号 番号) {
        return mapper.引当を探す(番号.値()).stream().findFirst().map(行 -> new 引当(
                番号, new 商品コード(行.商品コード()), new 呼び出し元(行.呼び出し元の種別(), 行.呼び出し元の番号()),
                明細(番号), 引当の状態.valueOf(行.状態())));
    }

    @Override
    public void 出庫を記録する(引当 引当, LocalDateTime 日時) {
        続きを追記する(引当, 出庫, 日時);
    }

    @Override
    public void 取消を記録する(引当 引当, LocalDateTime 日時) {
        続きを追記する(引当, 引当取消, 日時);
    }

    private void 続きを追記する(引当 引当, String 移動区分, LocalDateTime 日時) {
        try {
            if (mapper.引当の続きを追記する(引当.番号().値(), 移動区分, 日時, 操作者.ログインID()) == 0) {
                throw new 同時の更新(new IllegalStateException("すでに出庫か取消が記録されています: " + 引当.番号().値()));
            }
        } catch (DuplicateKeyException e) {
            throw new 同時の更新(e);
        }
    }

    private 引当明細の一覧 明細(引当番号 番号) {
        List<引当明細> 明細 = mapper.明細を探す(番号.値()).stream()
                .map(行 -> new 引当明細(new ロット番号(行.ロット番号()), 行.数量()))
                .toList();
        return new 引当明細の一覧(明細);
    }
}
