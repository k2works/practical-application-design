package com.example.salesmanagement.proposal.datasource;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/** 提案の SQL。 */
@Mapper
public interface 提案Mapper {

    List<String> 要求の提案(@Param("要求ID") String 要求ID);

    void 提案を登録する(@Param("行") 提案の行 行, @Param("操作者") String 操作者);

    void 商品を登録する(
            @Param("提案番号") String 提案番号, @Param("商品コード") String 商品コード, @Param("操作者") String 操作者);

    int 反応を追記する(@Param("行") 反応の行 行, @Param("操作者") String 操作者);

    boolean 追記済み(@Param("提案番号") String 提案番号, @Param("追記要求ID") String 追記要求ID);

    boolean 存在する(@Param("提案番号") String 提案番号);

    List<提案の概要の行> 顧客の提案(@Param("顧客コード") String 顧客コード, @Param("件数") int 件数);

    List<反応の件数の行> 商品への反応(@Param("商品コード") String 商品コード);

    List<提案の商品の行> 提案の商品(@Param("提案番号") List<String> 提案番号);
}
