package com.example.salesmanagement.customer.domain;

import com.example.salesmanagement.shared.業務ルール違反;

/** 登録しようとした顧客と、同一人物かもしれない顧客がいる。最終判断は人が行う。 */
public class 重複の候補がある extends 業務ルール違反 {

    private static final long serialVersionUID = 1L;

    private final transient 顧客の一覧 該当する顧客;

    public 重複の候補がある(顧客の一覧 候補) {
        super("同じ電話番号か会員番号の顧客がいます。同一人物なら、その顧客を選んでください。別人なら、会員番号を入力して登録してください");
        this.該当する顧客 = 候補;
    }

    public 顧客の一覧 候補() {
        return 該当する顧客;
    }
}
