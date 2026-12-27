package com.example.productionmanagement.identity.application;

import com.example.productionmanagement.shared.監視の出来事;
import com.example.productionmanagement.shared.監視の記録;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/** 監視の出来事を、ログの event の値にする。 */
@Service
public class 監視のログ implements 監視の記録 {

    private static final Logger LOG = LoggerFactory.getLogger(監視のログ.class);

    @Override
    public void 残す(監視の出来事 出来事) {
        LOG.atWarn().addKeyValue("event", 出来事.name()).log("監視の出来事 event={}", 出来事.name());
    }
}
