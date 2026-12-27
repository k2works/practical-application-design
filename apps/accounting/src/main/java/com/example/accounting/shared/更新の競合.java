package com.example.accounting.shared;

/**
 * 更新の競合。
 */
public class 更新の競合 extends 業務ルール違反 {

    private static final long serialVersionUID = 1L;

    /** 操作に合わせた言葉で、直し方を伝える。 */
    public 更新の競合(String 理由) {
        super(理由);
    }

    public 更新の競合() {
        super("他の人が先に更新しました。今の内容を確かめて、もう一度操作してください。");
    }
}
