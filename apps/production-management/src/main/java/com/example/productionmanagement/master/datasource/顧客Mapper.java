package com.example.productionmanagement.master.datasource;

import com.example.productionmanagement.master.domain.納品先;
import com.example.productionmanagement.master.domain.顧客;
import com.example.productionmanagement.master.domain.顧客の内容;
import com.example.productionmanagement.master.domain.顧客コード;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/** 顧客のマッパー。顧客は、取引先マスタと顧客マスタの 2 つの表に分かれる。 */
@Mapper
public interface 顧客Mapper {

    List<顧客の行> すべての顧客();

    List<納品先の行> すべての納品先();

    void 取引先を登録する(@Param("顧客") 顧客 顧客, @Param("操作者") String 操作者);

    void 顧客を登録する(@Param("顧客") 顧客 顧客, @Param("操作者") String 操作者);

    int 名称を変える(@Param("顧客コード") 顧客コード コード, @Param("名称") String 名称, @Param("版") int 版,
            @Param("操作者") String 操作者);

    void 発注条件を変える(@Param("顧客コード") 顧客コード コード, @Param("内容") 顧客の内容 内容,
            @Param("既定の番号") int 既定の番号, @Param("操作者") String 操作者);

    int 版を進める(@Param("顧客コード") 顧客コード コード, @Param("版") int 版, @Param("操作者") String 操作者);

    void 納品先を足す(@Param("顧客コード") 顧客コード コード, @Param("納品先") 納品先 納品先,
            @Param("操作者") String 操作者);

    void 納品先を変える(@Param("顧客コード") 顧客コード コード, @Param("納品先") 納品先 納品先,
            @Param("操作者") String 操作者);
}
