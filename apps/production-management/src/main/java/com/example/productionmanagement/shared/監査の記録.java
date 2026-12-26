package com.example.productionmanagement.shared;

import org.jmolecules.ddd.annotation.Service;

/**
 * 業務の操作を監査ログに残す窓口。操作の種類は、記録を始めるときに足す。
 * 業務の保存が終わった後に書くので、取り消した操作は残らない。書けなくても業務は止めない（NFR-A-21）。
 */
@Service
public interface 監査の記録 {

    /** 確定の操作を残す。業務の保存と同じ処理の中で呼ぶ。 */
    void 確定した(監査の対象 対象, String 備考);

    void 訂正した(監査の対象 対象, String 備考);

    void 取り消した(監査の対象 対象, String 備考);
}
