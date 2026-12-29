package com.example.productionmanagement.inventory.datasource;

import com.example.productionmanagement.inventory.domain.在庫のロット;
import com.example.productionmanagement.inventory.domain.在庫の調整一覧;
import com.example.productionmanagement.inventory.domain.在庫の鍵;
import com.example.productionmanagement.inventory.domain.棚卸;
import com.example.productionmanagement.inventory.domain.棚卸リポジトリ;
import com.example.productionmanagement.inventory.domain.棚卸一覧;
import com.example.productionmanagement.inventory.domain.棚卸明細;
import com.example.productionmanagement.inventory.domain.棚卸明細一覧;
import com.example.productionmanagement.inventory.domain.棚卸状態;
import com.example.productionmanagement.inventory.domain.製品在庫;
import com.example.productionmanagement.inventory.domain.調整する在庫;
import com.example.productionmanagement.master.domain.製品コード;
import com.example.productionmanagement.shared.採番;
import com.example.productionmanagement.shared.操作者の提供;
import com.example.productionmanagement.shared.業務ルール違反;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Repository;

/** 棚卸のデータソース。 */
@Repository
public class 棚卸データソース implements 棚卸リポジトリ {

    private final 棚卸Mapper mapper;
    private final 採番 発番;
    private final 操作者の提供 操作者;

    public 棚卸データソース(棚卸Mapper mapper, 採番 発番, 操作者の提供 操作者) {
        this.mapper = mapper;
        this.発番 = 発番;
        this.操作者 = 操作者;
    }

    @Override
    public 棚卸 始める(LocalDate 棚卸日) {
        String 番号 = 発番.発番する("STOCKTAKING", 棚卸日);
        try {
            mapper.棚卸を登録する(番号, 棚卸日, 操作者.ログインID());
        } catch (DuplicateKeyException _) {
            throw new 業務ルール違反("確定していない棚卸があります。先に確定してください");
        }
        mapper.明細を写す(番号, 操作者.ログインID());
        return 読む(番号).orElseThrow();
    }

    @Override
    public Optional<棚卸> 読む(String 番号) {
        return mapper.棚卸(番号).stream().findFirst().map(this::棚卸にする);
    }

    @Override
    public 棚卸一覧 すべての棚卸() {
        return new 棚卸一覧(mapper.すべての棚卸().stream().map(this::棚卸にする).toList());
    }

    @Override
    public void 保存する(棚卸 棚卸) {
        if (mapper.棚卸を更新する(棚卸, 操作者.ログインID()) == 0) {
            throw new 業務ルール違反("他の人が先に更新しました。開き直してください");
        }
        棚卸.明細().値().forEach(明細 -> mapper.明細を更新する(棚卸.番号(), 明細, 操作者.ログインID()));
    }

    @Override
    public int 押さえて数える(製品コード 製品) {
        mapper.製品の在庫を押さえる(製品);
        return mapper.在庫数(製品);
    }

    @Override
    public 調整する在庫 押さえて読む(製品コード 製品) {
        mapper.製品の在庫を押さえる(製品);
        return new 調整する在庫(mapper.製品の在庫(製品).stream()
                .map(行 -> new 製品在庫(new 在庫の鍵(new 製品コード(行.品目コード()), new 在庫のロット(行.作業指示番号())),
                        行.在庫数(), 行.引当済数()))
                .toList());
    }

    @Override
    public void 調整を記録する(棚卸 棚卸, 棚卸明細 明細, 在庫の調整一覧 調整, LocalDateTime 日時) {
        String 調整番号 = 発番.発番する("STOCK_ADJUSTMENT", 日時.toLocalDate());
        mapper.調整を登録する(new 調整の記録(調整番号, 棚卸.番号(), 日時.toLocalDate()), 明細, 操作者.ログインID());
        調整.値().forEach(一つ -> mapper.調整を受払に記録する(調整番号, 一つ, 日時, 操作者.ログインID()));
    }

    @Override
    public int 引当済数(製品コード 製品) {
        return mapper.引当済数(製品);
    }

    @Override
    public int 出荷の指示中の数(製品コード 製品) {
        return mapper.出荷の指示中の数(製品);
    }

    private 棚卸 棚卸にする(棚卸の行 行) {
        return new 棚卸(行.番号(), 行.棚卸日(), 棚卸状態.valueOf(行.状態()), 行.版(),
                new 棚卸明細一覧(mapper.明細(行.番号()).stream()
                        .map(明細 -> new 棚卸明細(new 製品コード(明細.品目コード()), 明細.帳簿数(), 明細.実数(), 明細.理由()))
                        .toList()));
    }
}
