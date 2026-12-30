package com.example.productionmanagement.quality.datasource;

import com.example.productionmanagement.quality.domain.不良;
import com.example.productionmanagement.quality.domain.不良の傾向;
import com.example.productionmanagement.quality.domain.不良の傾向一覧;
import com.example.productionmanagement.quality.domain.不良の残り一覧;
import com.example.productionmanagement.quality.domain.不良の分類;
import com.example.productionmanagement.quality.domain.不良の残り;
import com.example.productionmanagement.quality.domain.不良リポジトリ;
import com.example.productionmanagement.quality.domain.検査番号;
import com.example.productionmanagement.shared.操作者の提供;
import com.example.productionmanagement.shared.確定要求ID;
import java.time.LocalDate;
import java.util.Optional;
import org.springframework.stereotype.Repository;

/** 不良の記録のデータソース。 */
@Repository
public class 不良データソース implements 不良リポジトリ {

    private final 不良Mapper mapper;
    private final 操作者の提供 操作者;

    public 不良データソース(不良Mapper mapper, 操作者の提供 操作者) {
        this.mapper = mapper;
        this.操作者 = 操作者;
    }

    @Override
    public 不良の残り一覧 記録を待つ検査() {
        return new 不良の残り一覧(mapper.検査(null));
    }

    @Override
    public Optional<不良の残り> 押さえて読む(検査番号 番号) {
        mapper.押さえる(番号.値());
        return mapper.検査(番号.値()).stream().findFirst();
    }

    @Override
    public boolean 記録済みの要求(確定要求ID 要求) {
        return mapper.要求の数(要求.値().toString()) > 0;
    }

    @Override
    public void 記録する(不良 記録) {
        mapper.足す(記録, 記録.原因().区分().name(), 記録.要求().値().toString(), 操作者.ログインID());
    }

    @Override
    public 不良の傾向一覧 傾向(LocalDate から) {
        return new 不良の傾向一覧(mapper.傾向(から).stream()
                .map(行 -> new 不良の傾向(new 不良の分類(行.製品名(), 行.工程名(), 行.区分()), 行.数量(), 行.内容()))
                .toList());
    }
}
