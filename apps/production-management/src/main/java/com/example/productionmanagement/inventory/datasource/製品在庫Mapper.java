package com.example.productionmanagement.inventory.datasource;

import com.example.productionmanagement.inventory.domain.在庫の点検;
import com.example.productionmanagement.inventory.domain.在庫の鍵;
import com.example.productionmanagement.inventory.domain.引当の残り;
import com.example.productionmanagement.inventory.domain.引当先;
import com.example.productionmanagement.inventory.domain.検査入庫;
import com.example.productionmanagement.inventory.domain.在庫引当;
import com.example.productionmanagement.inventory.domain.製品出庫;
import com.example.productionmanagement.master.domain.製品コード;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/** 製品在庫のマッパー。 */
@Mapper
public interface 製品在庫Mapper {

    void なければ作る(@Param("鍵") 在庫の鍵 鍵, @Param("開始日") LocalDate 開始日, @Param("操作者") String 操作者);

    int 押さえる(@Param("鍵") 在庫の鍵 鍵);

    在庫の数 数を読む(@Param("在庫ID") int 在庫ID);

    void 入庫を記録する(@Param("入庫") 検査入庫 入庫, @Param("操作者") String 操作者);

    void 引当を登録する(@Param("引当") 在庫引当 引当, @Param("操作者") String 操作者);

    void 引当を受払に記録する(@Param("引当") 在庫引当 引当, @Param("操作者") String 操作者);

    void 引当の取消を記録する(@Param("引当") 引当の残り 引当, @Param("日時") LocalDateTime 日時, @Param("操作者") String 操作者);

    List<Integer> 製品の在庫を押さえる(@Param("製品") 製品コード 製品);

    List<未引当の行> 引き当てられる在庫(@Param("製品") 製品コード 製品);

    boolean 引当を記録済み(@Param("要求") UUID 要求);

    void 出庫を記録する(@Param("出庫") 製品出庫 出庫, @Param("操作者") String 操作者);

    int 引当数(@Param("先") 引当先 先);

    List<引当の残りの行> 引当の内訳(@Param("先") 引当先 先);

    List<引当数の行> 受注明細ごとの引当数();

    List<製品別在庫の行> 製品別の在庫();

    在庫の点検 点検する();
}
