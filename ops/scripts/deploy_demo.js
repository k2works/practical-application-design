'use strict';

import path from 'path';
import { randomBytes } from 'crypto';
import { execSync } from 'child_process';
import { cleanDockerEnv, isDockerAvailable, openUrl } from './shared.js';

/**
 * Heroku のデモ環境（ADR-011）。dev プロファイル（H2）のまま、Container Registry へ手元から配備する。
 * 手順は docs/operation/heroku_demo_setup.md を参照。
 */
const APP = process.env.DEMO_HEROKU_APP || 'b-sales-management-demo';
const REGION = process.env.DEMO_HEROKU_REGION || 'us';
const DYNO_TYPE = process.env.DEMO_HEROKU_DYNO_TYPE || 'eco';
const APP_DIR = path.join('apps', 'sales-management');
const IMAGE = `registry.heroku.com/${APP}/web`;
const REVISION_LABEL = 'org.opencontainers.image.revision';

/** 秘密でない Config Vars。プロファイルは dev だけにする。 */
const CONFIG_VARS = {
  SPRING_PROFILES_ACTIVE: 'dev',
  // 公開の環境では、初期パスワードをランダムに作ってログに出す dev の動きを止める
  SALES_INITIAL_PASSWORDS_RANDOM: 'false',
  // 関係者がすぐ試せるように、ログインの画面に ID とパスワードを入力しておく（URL を開いた人は誰でも入れる）
  SALES_LOGIN_PREFILL_GIVEN_PASSWORD: 'true',
  // デモ環境は HTTPS なので、dev でもセッションの Cookie は HTTPS だけで送る
  SALES_SESSION_COOKIE_SECURE: 'true',
  // Heroku のルーターの後ろで、リダイレクト先を https にする
  SERVER_FORWARD_HEADERS_STRATEGY: 'native',
  // Eco dyno（512 MB）に合わせてヒープを固定する
  JAVA_TOOL_OPTIONS:
    process.env.DEMO_JAVA_TOOL_OPTIONS ||
    '-Xmx300m -XX:+UseSerialGC -Xss512k -XX:ReservedCodeCacheSize=64m -XX:MaxMetaspaceSize=192m',
};

/** 初期パスワードの Config Vars。値は作成のときに作り、Heroku の外に置かない。 */
const PASSWORD_VARS = ['SALES_INITIAL_PASSWORDS_SENMU', 'SALES_INITIAL_PASSWORDS_STAFF'];

function run(cmd) {
  console.log(`$ ${cmd}`);
  execSync(cmd, { stdio: 'inherit', env: cleanDockerEnv() });
}

function capture(cmd) {
  return execSync(cmd, { encoding: 'utf8', stdio: ['ignore', 'pipe', 'pipe'], env: cleanDockerEnv() }).trim();
}

function requireHerokuLogin() {
  try {
    capture('heroku auth:whoami');
  } catch {
    throw new Error('Heroku CLI にログインしていません。`heroku login` と `heroku container:login` を実行してください');
  }
}

function appExists() {
  try {
    capture(`heroku apps:info -a ${APP} --json`);
    return true;
  } catch {
    return false;
  }
}

/** 値を画面に出さずに Config Vars を設定する。失敗の内容にも値を含めない。 */
function setSecret(key, value) {
  try {
    execSync(`heroku config:set ${key}=${value} -a ${APP}`, { stdio: 'ignore' });
  } catch {
    throw new Error(`${key} を設定できませんでした`);
  }
  console.log(`${key} を作って設定しました（値は表示しません）`);
}

/** 作業ツリーに変更がないことを確かめ、HEAD の SHA を返す。 */
function cleanRevision() {
  if (capture('git status --porcelain --untracked-files=no') || capture(`git status --porcelain -- ${APP_DIR}`)) {
    throw new Error('作業ツリーに変更があります。コミットしてから配備してください');
  }
  return capture('git rev-parse HEAD');
}

function imageRevision() {
  try {
    return capture(`docker image inspect ${IMAGE} --format "{{index .Config.Labels \\"${REVISION_LABEL}\\"}}"`);
  } catch {
    return '';
  }
}

function webUrl() {
  const url = JSON.parse(capture(`heroku apps:info -a ${APP} --json`))?.app?.web_url;
  if (!url) {
    throw new Error(`アプリ ${APP} の URL が取れません。\`npx gulp deploy:demo:setup\` を実行したか確かめてください`);
  }
  return url;
}

async function healthStatus() {
  try {
    const response = await fetch(new URL('actuator/health', webUrl()), { signal: AbortSignal.timeout(60_000) });
    return `${response.status} ${await response.text()}`;
  } catch (error) {
    return `応答がありません（${error.message}）`;
  }
}

export default function (gulp) {
  // 2 回目以降は、作成を飛ばして Config Vars を合わせる。設定済みのパスワードは変えない
  gulp.task('deploy:demo:setup', (done) => {
    requireHerokuLogin();
    if (appExists()) {
      console.log(`アプリ ${APP} はあります。作成を飛ばします`);
    } else {
      run(`heroku apps:create ${APP} --stack container --region ${REGION}`);
    }
    const vars = Object.entries(CONFIG_VARS)
      .map(([key, value]) => `${key}="${value}"`)
      .join(' ');
    run(`heroku config:set ${vars} -a ${APP}`);
    for (const key of PASSWORD_VARS) {
      if (capture(`heroku config:get ${key} -a ${APP}`)) {
        console.log(`${key} は設定済みです`);
      } else {
        setSecret(key, randomBytes(18).toString('base64url'));
      }
    }
    // メモリの値（sample#memory_total）をログに出す
    run(`heroku labs:enable log-runtime-metrics -a ${APP}`);
    done();
  });

  // Heroku の Container Registry は Docker v2 の manifest だけを受けるため、
  // attestation を外し、OCI の media type を使わない
  gulp.task('deploy:demo:build', (done) => {
    if (!isDockerAvailable()) {
      throw new Error('Docker が動いていません');
    }
    const revision = cleanRevision();
    run(
      `docker buildx build --platform linux/amd64 --provenance=false --sbom=false --target demo ` +
        `--label ${REVISION_LABEL}=${revision} ` +
        `--output type=image,name=${IMAGE},oci-mediatypes=false ${APP_DIR}`,
    );
    done();
  });

  gulp.task('deploy:demo:push', (done) => {
    requireHerokuLogin();
    const revision = cleanRevision();
    if (imageRevision() !== revision) {
      throw new Error('手元のイメージが HEAD から作ったものではありません。deploy:demo:build を先に実行してください');
    }
    run(`docker push ${IMAGE}`);
    done();
  });

  gulp.task('deploy:demo:release', (done) => {
    requireHerokuLogin();
    const revision = imageRevision();
    run(`heroku container:release web -a ${APP}`);
    run(`heroku ps:type web=${DYNO_TYPE} -a ${APP}`);
    if (revision) {
      run(`heroku config:set DEMO_REVISION=${revision} -a ${APP}`);
    }
    done();
  });

  gulp.task('deploy:demo', gulp.series('deploy:demo:build', 'deploy:demo:push', 'deploy:demo:release'));

  gulp.task('deploy:demo:status', async () => {
    requireHerokuLogin();
    run(`heroku ps -a ${APP}`);
    run(`heroku releases -n 5 -a ${APP}`);
    console.log(`プロファイル: ${capture(`heroku config:get SPRING_PROFILES_ACTIVE -a ${APP}`)}`);
    console.log(`動いているコミット: ${capture(`heroku config:get DEMO_REVISION -a ${APP}`) || '不明'}`);
    console.log(`URL: ${webUrl()}`);
    console.log(`稼働の確認: ${await healthStatus()}`);
  });

  gulp.task('deploy:demo:logs', (done) => {
    requireHerokuLogin();
    run(`heroku logs --tail -a ${APP}`);
    done();
  });

  // 再起動すると、H2 のデータは初期状態に戻る
  gulp.task('deploy:demo:restart', (done) => {
    requireHerokuLogin();
    run(`heroku ps:restart web -a ${APP}`);
    done();
  });

  gulp.task('deploy:demo:open', (done) => {
    requireHerokuLogin();
    openUrl(new URL('actuator/health', webUrl()).toString());
    done();
  });

  // アプリの削除は取り消せないため、タスクにしない（手順書の手で行う）
  gulp.task('deploy:demo:stop', (done) => {
    requireHerokuLogin();
    run(`heroku ps:scale web=0 -a ${APP}`);
    done();
  });

  gulp.task('deploy:demo:start', (done) => {
    requireHerokuLogin();
    run(`heroku ps:scale web=1 -a ${APP}`);
    done();
  });
}
