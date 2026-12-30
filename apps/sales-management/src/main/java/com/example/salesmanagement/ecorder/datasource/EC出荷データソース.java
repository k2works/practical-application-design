package com.example.salesmanagement.ecorder.datasource;

import com.example.salesmanagement.ecorder.domain.EC出荷;
import com.example.salesmanagement.ecorder.domain.EC出荷の一覧;
import com.example.salesmanagement.ecorder.domain.EC出荷リポジトリ;
import com.example.salesmanagement.ecorder.domain.EC注文番号;
import com.example.salesmanagement.ecorder.domain.配送方法;
import com.example.salesmanagement.ecorder.domain.配送番号;
import com.example.salesmanagement.shared.操作者の提供;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

/** EC 注文の出荷の記録のデータソース。追記だけを行う。 */
@Repository
public class EC出荷データソース implements EC出荷リポジトリ {

    private final EC出荷Mapper mapper;
    private final 操作者の提供 操作者;

    public EC出荷データソース(EC出荷Mapper mapper, 操作者の提供 操作者) {
        this.mapper = mapper;
        this.操作者 = 操作者;
    }

    @Override
    public void 記録する(EC出荷 出荷) {
        mapper.追記する(new EC出荷の追記(
                出荷.注文().値(), 出荷.配送方法().name(), 出荷.配送番号().値(), 出荷.出荷日時(), 操作者.ログインID()));
    }

    @Override
    public Optional<EC出荷> 探す(EC注文番号 注文) {
        return Optional.ofNullable(mapper.探す(注文.値()))
                .map(行 -> new EC出荷(注文, 配送方法.valueOf(行.配送方法()), new 配送番号(行.配送番号()), 行.出荷日時()));
    }

    @Override
    public EC出荷の一覧 直近の出荷(int 件数) {
        return new EC出荷の一覧(mapper.直近の出荷(件数).stream()
                .map(行 -> new EC出荷(new EC注文番号(行.番号()), 配送方法.valueOf(行.配送方法()), new 配送番号(行.配送番号()), 行.出荷日時()))
                .toList());
    }

    @Override
    public EC出荷の一覧 検索する(String 検索語, int 件数) {
        String パターン = "%" + 検索語.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_") + "%";
        return new EC出荷の一覧(mapper.検索する(パターン, 件数).stream()
                .map(行 -> new EC出荷(new EC注文番号(行.番号()), 配送方法.valueOf(行.配送方法()), new 配送番号(行.配送番号()), 行.出荷日時()))
                .toList());
    }

    @Override
    public void 配送番号を訂正する(EC注文番号 注文, 配送番号 元, 配送番号 後, java.time.LocalDateTime 訂正日時) {
        mapper.訂正を追記する(new EC配送番号訂正の追記(注文.値(), 元.値(), 後.値(), 訂正日時, 操作者.ログインID()));
    }

    @Override
    public EC出荷の一覧 まとめて探す(List<EC注文番号> 注文) {
        if (注文.isEmpty()) {
            return new EC出荷の一覧(List.of());
        }
        return new EC出荷の一覧(mapper.まとめて探す(注文.stream().map(EC注文番号::値).toList()).stream()
                .map(行 -> new EC出荷(new EC注文番号(行.番号()), 配送方法.valueOf(行.配送方法()), new 配送番号(行.配送番号()), 行.出荷日時()))
                .toList());
    }
}
