package com.example.productionmanagement.inventory.datasource;

import com.example.productionmanagement.inventory.domain.在庫の点検;
import com.example.productionmanagement.inventory.domain.在庫のロット;
import com.example.productionmanagement.inventory.domain.在庫の鍵;
import com.example.productionmanagement.inventory.domain.引き当てられる在庫;
import com.example.productionmanagement.inventory.domain.引当の残り;
import com.example.productionmanagement.inventory.domain.引当の残り一覧;
import com.example.productionmanagement.inventory.domain.引当先;
import com.example.productionmanagement.inventory.domain.引当数一覧;
import com.example.productionmanagement.inventory.domain.検査入庫;
import com.example.productionmanagement.inventory.domain.在庫引当;
import com.example.productionmanagement.inventory.domain.製品出庫;
import com.example.productionmanagement.inventory.domain.製品別在庫;
import com.example.productionmanagement.inventory.domain.製品別在庫一覧;
import com.example.productionmanagement.inventory.domain.製品在庫;
import com.example.productionmanagement.inventory.domain.製品在庫リポジトリ;
import com.example.productionmanagement.master.domain.製品コード;
import com.example.productionmanagement.shared.操作者の提供;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.stereotype.Repository;

/** 製品在庫のデータソース。 */
@Repository
public class 製品在庫データソース implements 製品在庫リポジトリ {

    private final 製品在庫Mapper mapper;
    private final 操作者の提供 操作者;

    public 製品在庫データソース(製品在庫Mapper mapper, 操作者の提供 操作者) {
        this.mapper = mapper;
        this.操作者 = 操作者;
    }

    /** 押さえた後に合計を読むので、待っている間に他の人が足した増減も入る。 */
    @Override
    public 製品在庫 押さえて読む(在庫の鍵 鍵, LocalDate 開始日) {
        mapper.なければ作る(鍵, 開始日, 操作者.ログインID());
        在庫の数 数 = mapper.数を読む(mapper.押さえる(鍵));
        return new 製品在庫(鍵, 数.在庫数(), 数.引当済数());
    }

    @Override
    public void 入庫を記録する(検査入庫 入庫) {
        mapper.入庫を記録する(入庫, 操作者.ログインID());
    }

    @Override
    public void 引当を記録する(在庫引当 引当) {
        String 登録者 = 操作者.ログインID();
        mapper.引当を登録する(引当, 登録者);
        mapper.引当を受払に記録する(引当, 登録者);
    }

    @Override
    public void 引当の取消を記録する(引当の残り 引当, LocalDateTime 日時) {
        mapper.引当の取消を記録する(引当, 日時, 操作者.ログインID());
    }

    /** 押さえた後に読むので、待っている間に他の人が足した増減も入る。 */
    @Override
    public 引き当てられる在庫 押さえて探す(製品コード 製品) {
        mapper.製品の在庫を押さえる(製品);
        return 引き当てられる在庫(製品);
    }

    @Override
    public 引き当てられる在庫 引き当てられる在庫(製品コード 製品) {
        return new 引き当てられる在庫(mapper.引き当てられる在庫(製品).stream()
                .map(行 -> new 製品在庫(new 在庫の鍵(製品, new 在庫のロット(行.作業指示番号())), 行.在庫数(), 行.引当済数()))
                .toList());
    }

    @Override
    public boolean 引当を記録済み(UUID 要求) {
        return mapper.引当を記録済み(要求);
    }

    @Override
    public void 出庫を記録する(製品出庫 出庫) {
        mapper.出庫を記録する(出庫, 操作者.ログインID());
    }

    @Override
    public int 引当数(引当先 先) {
        return mapper.引当数(先);
    }

    @Override
    public 引当の残り一覧 引当の内訳(引当先 先) {
        return new 引当の残り一覧(mapper.引当の内訳(先).stream()
                .map(行 -> new 引当の残り(UUID.fromString(行.引当要求ID()),
                        new 在庫の鍵(new 製品コード(行.品目コード()), new 在庫のロット(行.作業指示番号())), 行.残り()))
                .toList());
    }

    @Override
    public 引当数一覧 受注明細ごとの引当数() {
        return new 引当数一覧(mapper.受注明細ごとの引当数().stream()
                .collect(Collectors.toMap(行 -> new 引当先(行.受注番号(), 行.受注行番号()), 引当数の行::引当数)));
    }

    @Override
    public 製品別在庫一覧 製品別の在庫() {
        return new 製品別在庫一覧(mapper.製品別の在庫().stream()
                .map(行 -> new 製品別在庫(new 製品コード(行.品目コード()), 行.在庫数(), 行.引当済数(), 行.最終入出庫日()))
                .toList());
    }

    @Override
    public 在庫の点検 点検する() {
        return mapper.点検する();
    }
}
