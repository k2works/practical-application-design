package com.example.salesmanagement.stock.datasource;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 期限の閾値と、期限の通知の履歴の SQL。
 */
@Mapper
public interface 期限通知Mapper {

    List<閾値の行> 閾値を読む();

    /** 同じロットの同じ状態の通知が無いときだけ追記する。追記した行数（0 か 1）を返す。 */
    int 通知を追記する(@Param("行") 通知の行 行, @Param("操作者") String 操作者);
}
