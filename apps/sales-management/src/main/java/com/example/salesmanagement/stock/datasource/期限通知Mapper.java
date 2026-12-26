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

    void 閾値を更新する(@Param("温度帯") String 温度帯, @Param("日数") int 日数, @Param("操作者") String 操作者);

    List<通知の取得行> 通知を探す(@Param("ログインID") String ログインID);

    int 既読を追記する(@Param("通知ID") long 通知ID, @Param("ログインID") String ログインID, @Param("操作者") String 操作者);

    long 未読の件数(@Param("ログインID") String ログインID);

    /** 同じロットの同じ状態の通知が無いときだけ追記する。追記した行数（0 か 1）を返す。 */
    int 通知を追記する(@Param("行") 通知の追記行 行, @Param("操作者") String 操作者);

    /** 取引つきの advisory lock を、待たずに取る。取れたら true。 */
    boolean 日次ジョブの排他を取る(@Param("空間") int 空間, @Param("鍵") int 鍵);

    /** 閾値を、行を押さえて読む（取引が終わるまで、ほかの取引は、同じ行を押さえられない）。 */
    List<閾値の行> 閾値を押さえて読む();
}
