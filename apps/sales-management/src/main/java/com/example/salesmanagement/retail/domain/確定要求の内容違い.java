package com.example.salesmanagement.retail.domain;

/**
 * 記録済みの確定要求 ID で、違う内容の確定を受け取った。
 */
public class 確定要求の内容違い extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final String 番号;

    public 確定要求の内容違い(店頭販売番号 記録済み) {
        super("この確定は、違う内容で記録されています。記録済みの販売番号は " + 記録済み.値() + " です");
        this.番号 = 記録済み.値();
    }

    public String 記録済みの番号() {
        return 番号;
    }
}
