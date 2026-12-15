package com.example.salesmanagement.shared.annotation.livingdocument;

/** 順路の型どうしの呼び出し。経由は、呼ぶ側が型として知っている相手（インターフェースか実装）。 */
record 呼び出し(String 元, String 先, String 経由, String 操作) {
}
