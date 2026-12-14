package com.example.salesmanagement.retail.datasource;

import com.example.salesmanagement.retail.domain.店頭販売;
import com.example.salesmanagement.retail.domain.店頭販売リポジトリ;
import com.example.salesmanagement.retail.domain.販売明細;
import com.example.salesmanagement.shared.操作者の提供;
import org.springframework.stereotype.Repository;

/**
 * 店頭販売のデータソース。追記だけを行う。
 */
@Repository
public class 店頭販売データソース implements 店頭販売リポジトリ {

    private final 店頭販売Mapper mapper;
    private final 操作者の提供 操作者;

    public 店頭販売データソース(店頭販売Mapper mapper, 操作者の提供 操作者) {
        this.mapper = mapper;
        this.操作者 = 操作者;
    }

    @Override
    public void 登録する(店頭販売 店頭販売) {
        String ログインID = 操作者.ログインID();
        mapper.販売を登録する(見出し(店頭販売), ログインID);
        int 行番号 = 0;
        for (販売明細 明細 : 店頭販売.明細()) {
            行番号++;
            mapper.明細を登録する(明細の行(店頭販売.番号().値(), 行番号, 明細), ログインID);
        }
    }

    private static 店頭販売の行 見出し(店頭販売 販売) {
        return new 店頭販売の行(
                販売.番号().値(),
                販売.記録().販売日時(),
                販売.記録().担当者コード(),
                販売.明細().金額の合計().円(),
                販売.明細().消費税の合計().円(),
                販売.明細().税込の合計().円(),
                販売.記録().確定要求ID().toString());
    }

    private static 店頭販売明細の行 明細の行(String 番号, int 行番号, 販売明細 明細) {
        return new 店頭販売明細の行(
                番号,
                行番号,
                明細.品().商品コード().値(),
                明細.品().名称(),
                明細.品().販売単位().name(),
                明細.個数(),
                明細.品().販売単位().単位(),
                明細.値付け().単価().金額().円(),
                明細.金額().円(),
                明細.値付け().税区分().name(),
                明細.値付け().税率(),
                明細.消費税額().円());
    }
}
