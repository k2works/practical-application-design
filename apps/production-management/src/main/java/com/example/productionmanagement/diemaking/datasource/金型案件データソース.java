package com.example.productionmanagement.diemaking.datasource;

import com.example.productionmanagement.diemaking.domain.変更の影響;
import com.example.productionmanagement.diemaking.domain.変更の発生元;
import com.example.productionmanagement.diemaking.domain.工程の日程;
import com.example.productionmanagement.diemaking.domain.工程の日程一覧;
import com.example.productionmanagement.diemaking.domain.新しい金型;
import com.example.productionmanagement.diemaking.domain.案件の内容;
import com.example.productionmanagement.diemaking.domain.案件の工程;
import com.example.productionmanagement.diemaking.domain.案件の状態;
import com.example.productionmanagement.diemaking.domain.案件の納期;
import com.example.productionmanagement.diemaking.domain.案件の記録;
import com.example.productionmanagement.diemaking.domain.案件の記録一覧;
import com.example.productionmanagement.diemaking.domain.案件の進み;
import com.example.productionmanagement.diemaking.domain.案件番号;
import com.example.productionmanagement.diemaking.domain.記録の区分;
import com.example.productionmanagement.diemaking.domain.試作の結果;
import com.example.productionmanagement.diemaking.domain.金型案件;
import com.example.productionmanagement.diemaking.domain.金型案件リポジトリ;
import com.example.productionmanagement.diemaking.domain.金型案件一覧;
import com.example.productionmanagement.master.domain.担当者コード;
import com.example.productionmanagement.master.domain.製品コード;
import com.example.productionmanagement.master.domain.金型コード;
import com.example.productionmanagement.master.domain.顧客コード;
import com.example.productionmanagement.shared.操作者の提供;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.stereotype.Repository;

/** 金型製作案件のデータソース。 */
@Repository
public class 金型案件データソース implements 金型案件リポジトリ {

    private final 金型案件Mapper mapper;
    private final 操作者の提供 操作者;

    public 金型案件データソース(金型案件Mapper mapper, 操作者の提供 操作者) {
        this.mapper = mapper;
        this.操作者 = 操作者;
    }

    @Override
    public 金型案件一覧 すべての案件() {
        return new 金型案件一覧(読む(null));
    }

    @Override
    public Optional<金型案件> 探す(案件番号 番号) {
        return 読む(番号.値()).stream().findFirst();
    }

    @Override
    public 案件の記録一覧 記録(案件番号 番号) {
        return new 案件の記録一覧(mapper.記録(番号.値()).stream()
                .map(行 -> new 案件の記録(記録の区分.valueOf(行.区分()), 行.日付(), 行.内容(), 影響(行)))
                .toList());
    }

    @Override
    public void 受け付ける(金型案件 案件) {
        String 登録者 = 操作者.ログインID();
        mapper.案件を足す(案件, 登録者);
        案件.日程().値().forEach(日程 -> mapper.工程を足す(案件.番号().値(), 日程.工程().name(), 登録者));
    }

    @Override
    public boolean 保存する(金型案件 案件) {
        String 更新者 = 操作者.ログインID();
        if (mapper.案件を直す(案件, 案件.状態().name(), 更新者) == 0) {
            return false;
        }
        案件.日程().値().forEach(日程 -> mapper.工程を直す(案件.番号().値(), 行にする(案件, 日程), 更新者));
        return true;
    }

    @Override
    public void 記録する(案件番号 番号, 案件の記録 記録) {
        変更の影響 影響 = 記録.影響();
        mapper.記録を足す(番号.値(), new 記録の行(記録.区分().name(), 記録.日付(), 記録.内容(),
                影響.発生元() == null ? null : 影響.発生元().name(),
                影響.工程() == null ? null : 影響.工程().name(), 影響.追加日数()), 操作者.ログインID());
    }

    @Override
    public void 金型を台帳に登録する(新しい金型 金型) {
        mapper.金型を足す(金型, 操作者.ログインID());
    }

    @Override
    public boolean 金型を使う(製品コード 製品, 金型コード 金型) {
        return mapper.金型を使う工程の数(製品.値(), 金型.値()) > 0;
    }

    private List<金型案件> 読む(String 番号) {
        Map<String, List<日程の行>> 日程 = mapper.日程(番号).stream().collect(Collectors.groupingBy(日程の行::案件番号));
        return mapper.案件(番号).stream().map(行 -> 案件にする(行, 日程.getOrDefault(行.案件番号(), List.of()))).toList();
    }

    private static 金型案件 案件にする(案件の行 行, List<日程の行> 日程) {
        return new 金型案件(new 案件番号(行.案件番号()),
                new 案件の内容(new 顧客コード(行.取引先コード()), 行.製品名(), 行.デザイン図(),
                        new 案件の納期(行.受領日(), 行.希望納期())),
                new 案件の進み(案件の状態.valueOf(行.状態()), new 試作の結果(行.品質確認日(),
                        行.金型コード() == null ? null : new 金型コード(行.金型コード()),
                        行.製品コード() == null ? null : new 製品コード(行.製品コード())), 行.版()),
                new 工程の日程一覧(日程.stream()
                        .map(一つ -> new 工程の日程(案件の工程.valueOf(一つ.工程()), 一つ.予定日(),
                                一つ.担当者コード() == null ? null : new 担当者コード(一つ.担当者コード()), 一つ.実績日()))
                        .sorted(Comparator.comparing(工程の日程::工程))
                        .toList()));
    }

    private static 日程の行 行にする(金型案件 案件, 工程の日程 日程) {
        return new 日程の行(案件.番号().値(), 日程.工程().name(), 日程.予定日(),
                日程.担当() == null ? null : 日程.担当().値(), 日程.実績日());
    }

    private static 変更の影響 影響(記録の行 行) {
        return new 変更の影響(行.発生元() == null ? null : 変更の発生元.valueOf(行.発生元()),
                行.工程() == null ? null : 案件の工程.valueOf(行.工程()), 行.追加日数());
    }
}
