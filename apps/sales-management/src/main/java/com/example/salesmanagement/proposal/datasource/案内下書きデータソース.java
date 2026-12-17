package com.example.salesmanagement.proposal.datasource;

import com.example.salesmanagement.proposal.domain.案内の下書き;
import com.example.salesmanagement.proposal.domain.案内の下書きの概要;
import com.example.salesmanagement.proposal.domain.案内の下書きの概要の一覧;
import com.example.salesmanagement.proposal.domain.案内の件名;
import com.example.salesmanagement.proposal.domain.案内の本文;
import com.example.salesmanagement.proposal.domain.案内下書きリポジトリ;
import com.example.salesmanagement.proposal.domain.案内下書き番号;
import com.example.salesmanagement.proposal.domain.案内抽出条件;
import com.example.salesmanagement.proposal.domain.最終購入からの期間;
import com.example.salesmanagement.proposal.domain.最終購入からの期間.期間の向き;
import com.example.salesmanagement.proposal.domain.除外した顧客の一覧;
import com.example.salesmanagement.shared.ギフト実績の指定;
import com.example.salesmanagement.shared.来店回数の範囲;
import com.example.salesmanagement.shared.操作者の提供;
import com.example.salesmanagement.shared.顧客番号;
import java.time.LocalDateTime;
import java.util.Optional;
import org.springframework.stereotype.Repository;

/**
 * 案内の下書きのデータソース。条件・件名・本文・除外した顧客の番号だけを書く。氏名・住所・電話番号は、書かない。
 * 破棄は、削除ではなく破棄日時を入れる。
 */
@Repository
public class 案内下書きデータソース implements 案内下書きリポジトリ {

    private final 案内下書きMapper mapper;
    private final 操作者の提供 操作者;

    public 案内下書きデータソース(案内下書きMapper mapper, 操作者の提供 操作者) {
        this.mapper = mapper;
        this.操作者 = 操作者;
    }

    @Override
    public void 登録する(案内の下書き 下書き, LocalDateTime 日時) {
        mapper.登録する(行にする(下書き), 日時, 操作者.ログインID());
        除外を書く(下書き);
    }

    @Override
    public boolean 更新する(案内の下書き 下書き, LocalDateTime 日時) {
        if (mapper.更新する(行にする(下書き), 日時, 操作者.ログインID()) == 0) {
            return false;
        }
        mapper.除外を消す(下書き.番号().値());
        除外を書く(下書き);
        return true;
    }

    @Override
    public Optional<案内の下書き> 探す(案内下書き番号 番号) {
        return mapper.探す(番号.値()).stream().findFirst().map(行 -> 下書きにする(行, 番号));
    }

    @Override
    public 案内の下書きの概要の一覧 一覧() {
        return new 案内の下書きの概要の一覧(mapper.一覧().stream()
                .map(行 -> new 案内の下書きの概要(new 案内下書き番号(行.番号()), 行.件名(), 行.更新日時(), 行.除外件数()))
                .toList());
    }

    @Override
    public boolean 破棄する(案内下書き番号 番号, LocalDateTime 日時) {
        return mapper.破棄する(番号.値(), 日時, 操作者.ログインID()) > 0;
    }

    private void 除外を書く(案内の下書き 下書き) {
        下書き.除外().forEach(顧客 -> mapper.除外を足す(下書き.番号().値(), 顧客.値()));
    }

    private static 案内下書きの行 行にする(案内の下書き 下書き) {
        案内抽出条件 条件 = 下書き.条件();
        return new 案内下書きの行(
                下書き.番号().値(), 条件.商品分類コード(), 条件.期間().向き().name(), 条件.期間().日数(),
                条件.ギフト実績().name(), 条件.来店回数().最小(), 条件.来店回数().最大(),
                下書き.件名().値(), 下書き.本文().値());
    }

    private 案内の下書き 下書きにする(案内下書きの行 行, 案内下書き番号 番号) {
        案内抽出条件 条件 = 案内抽出条件.of(
                行.商品分類コード(),
                new 最終購入からの期間(期間の向き.valueOf(行.期間の向き()), 行.期間の日数()),
                ギフト実績の指定.valueOf(行.ギフト実績()),
                new 来店回数の範囲(行.来店回数の最小(), 行.来店回数の最大()));
        除外した顧客の一覧 除外 = new 除外した顧客の一覧(mapper.除外の顧客(番号.値()).stream().map(顧客番号::new).toList());
        return new 案内の下書き(番号, 条件, new 案内の件名(行.件名()), new 案内の本文(行.本文()), 除外);
    }
}
