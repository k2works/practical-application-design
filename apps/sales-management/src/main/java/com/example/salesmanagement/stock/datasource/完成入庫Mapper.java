package com.example.salesmanagement.stock.datasource;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 完成入庫の SQL。製造使用の履歴は、残数の確認とロット内連番の採りを 1 つの文で行う（ADR-019）。
 */
@Mapper
public interface 完成入庫Mapper {

    void 完成入庫を登録する(@Param("行") 完成入庫の行 行, @Param("操作者") String 操作者);

    void 製品ロットを登録する(@Param("行") 在庫ロットの行 行, @Param("操作者") String 操作者);

    void 製造入庫を記録する(@Param("行") 入庫の行 行, @Param("操作者") String 操作者);

    /** 残数が足りるときだけ、製造使用の履歴を追記する。追記した行数（0 なら足りない）を返す。 */
    int 製造使用を記録する(@Param("行") 製造使用の行 行, @Param("操作者") String 操作者);
}
