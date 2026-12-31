'use strict';

import { randomBytes } from 'crypto';
import { execFileSync } from 'child_process';
import path from 'path';
import { cleanDockerEnv } from './shared.js';

/**
 * ステージングと本番の準備（docs/operation/aws_environment_setup.md）。
 * ここのタスクはクラウドを変更しない。適用（terraform apply）はタスクにしていない。
 */
const COMPOSE = path.join('ops', 'docker', 'accounting-rehearsal', 'compose.yml');
const TERRAFORM = path.join('ops', 'terraform');
const ROOTS = ['global', 'environments/staging', 'environments/production'];
const APP_URL = 'http://127.0.0.1:18080';

function terraform(dir, ...args) {
  execFileSync('terraform', [`-chdir=${path.join(TERRAFORM, dir)}`, ...args], { stdio: 'inherit' });
}

/** 構成のコードの書式と文法を確かめる。AWS の認証情報は要らない。 */
function validate(done) {
  execFileSync('terraform', ['fmt', '-check', '-recursive', TERRAFORM], { stdio: 'inherit' });
  ROOTS.forEach((root) => {
    terraform(root, 'init', '-backend=false', '-input=false');
    terraform(root, 'validate');
  });
  done();
}

function secret() {
  return randomBytes(24).toString('base64url');
}

async function waitFor(url, seconds) {
  for (let i = 0; i < seconds; i += 1) {
    // 起動の途中は応答が返らないことがある。タイマーを持っておかないと、Node が先に終わる。
    const abort = new AbortController();
    const timer = setTimeout(() => abort.abort(), 2000);
    try {
      const response = await fetch(url, { signal: abort.signal });
      if (response.ok) return await response.json();
    } catch {
      // 起動を待つ
    } finally {
      clearTimeout(timer);
    }
    await new Promise((resolve) => setTimeout(resolve, 1000));
  }
  throw new Error(`${url} が ${seconds} 秒以内に応答しませんでした`);
}

/**
 * 本番の手順を手元の PostgreSQL で通し、整合の確認と、ダンプからの復元を稽古する。
 * RDS の時点復旧そのものは、ステージングができてから訓練する。
 */
async function rehearse() {
  const env = {
    ...cleanDockerEnv(),
    MASTER_PASSWORD: secret(),
    OWNER_PASSWORD: secret(),
    APP_PASSWORD: secret(),
    INITIAL_PASSWORD: secret(),
  };
  const compose = (...args) => execFileSync('docker', ['compose', '-f', COMPOSE, ...args], { stdio: 'inherit', env });
  const psql = (db, ...args) =>
    compose('exec', '-T', 'postgres', 'psql', '-v', 'ON_ERROR_STOP=1', '-U', 'master', '-d', db, ...args);
  const sh = (command) => compose('exec', '-T', 'postgres', 'sh', '-c', command);
  try {
    compose('up', '-d', '--build', 'app');
    const health = await waitFor(`${APP_URL}/actuator/health`, 120);
    if (health.status !== 'UP') throw new Error(`稼働の確認が ${health.status} です`);
    console.log('起動の確認: UP（アプリケーション用の利用者で接続）');

    compose('cp', path.join('ops', 'sql', 'verify_restore.sql'), 'postgres:/tmp/verify.sql');
    // 空の DB では確かめにならないので、確定した仕訳を入れてから確認する。
    compose('cp', path.join('ops', 'sql', 'rehearsal_data.sql'), 'postgres:/tmp/data.sql');
    psql('accounting', '-f', '/tmp/data.sql');
    psql('accounting', '-f', '/tmp/verify.sql');
    sh('pg_dump -U master -Fc -f /tmp/accounting.dump accounting && createdb -U master restored'
      + ' && pg_restore -U master -d restored --exit-on-error /tmp/accounting.dump');
    psql('restored', '-f', '/tmp/verify.sql');
    console.log('稽古が終わりました: 利用者の作成、移行、起動、整合の確認、復元');
  } catch (error) {
    // 片付けの前に、失敗した理由を残す。
    compose('logs', '--tail', '40');
    throw error;
  } finally {
    compose('down', '-v');
  }
}

export default function (gulp) {
  gulp.task('infra:validate', validate);
  gulp.task('infra:rehearse', rehearse);
}
