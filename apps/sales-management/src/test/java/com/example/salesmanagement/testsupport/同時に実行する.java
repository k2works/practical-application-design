package com.example.salesmanagement.testsupport;

import java.util.Collections;
import java.util.concurrent.Callable;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.springframework.security.core.context.SecurityContextHolder;

/** 同じ処理を、同時に始めて競わせる。呼び出し側と同じ利用者で動かし、成功した数を返す。 */
public final class 同時に実行する {

    private 同時に実行する() {
    }

    /** 処理が例外なく終わった数。例外は失敗として数える。 */
    public static long 成功した数(int 本数, Runnable 処理) throws InterruptedException {
        var 認証 = SecurityContextHolder.getContext().getAuthentication();
        var 揃う = new CyclicBarrier(本数);
        Callable<Boolean> 仕事 = () -> {
            SecurityContextHolder.getContext().setAuthentication(認証);
            try {
                揃う.await();
                処理.run();
                return true;
            } finally {
                SecurityContextHolder.clearContext();
            }
        };
        try (var 実行者 = Executors.newFixedThreadPool(本数)) {
            return 実行者.invokeAll(Collections.nCopies(本数, 仕事)).stream()
                    .filter(同時に実行する::成功した).count();
        }
    }

    private static boolean 成功した(Future<Boolean> 結果) {
        try {
            return 結果.get();
        } catch (ExecutionException _) {
            return false;
        } catch (InterruptedException 中断) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(中断);
        }
    }
}
