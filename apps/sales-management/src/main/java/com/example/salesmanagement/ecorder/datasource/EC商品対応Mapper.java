package com.example.salesmanagement.ecorder.datasource;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/** EC 商品対応の SQL。EC 商品対応データだけを書く。 */
@Mapper
public interface EC商品対応Mapper {

    void 登録する(@Param("EC商品コード") String EC商品コード, @Param("商品コード") String 商品コード, @Param("操作者") String 操作者);

    List<EC商品対応の行> 現在の対応();
}
