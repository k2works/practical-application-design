package com.example.salesmanagement.ecorder.datasource;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/** EC 注文の引当の記録の SQL。 */
@Mapper
public interface EC引当Mapper {

    void 追記する(@Param("番号") String 番号, @Param("引当番号") String 引当番号, @Param("種類") String 種類,
            @Param("操作者") String 操作者);

    List<String> 持っている引当(@Param("番号") String 番号);
}
