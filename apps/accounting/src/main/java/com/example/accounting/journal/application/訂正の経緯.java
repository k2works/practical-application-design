package com.example.accounting.journal.application;

import java.util.Optional;
import java.util.stream.Stream;

/**
 * 訂正の経緯。
 * この仕訳を作った訂正と、この仕訳が受けた訂正。黒伝を訂正すると、両方がある。
 */
public record 訂正の経緯(Optional<訂正の説明> 作った訂正, Optional<訂正の説明> 受けた訂正, boolean 赤伝, boolean 期首残高) {

    public Stream<訂正の説明> 古い順() {
        return Stream.concat(作った訂正.stream(), 受けた訂正.stream());
    }

    /** 期首残高は、複製すると通常の仕訳になり、残高に二重に入る。 */
    public boolean 複製できる() {
        return !期首残高;
    }

    /** 確定した仕訳について聞く。赤伝、期首残高、訂正済の仕訳は訂正できない。 */
    public boolean 訂正できる() {
        return !赤伝 && !期首残高 && 受けた訂正.isEmpty();
    }
}
