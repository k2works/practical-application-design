'use strict';

import fs from 'fs';
import os from 'os';
import path from 'path';
import { createHash, randomBytes } from 'crypto';
import { execFileSync } from 'child_process';
import { cleanDockerEnv, isDockerAvailable } from './shared.js';

/**
 * AWS のステージング。手順は docs/operation/aws_staging_setup.md を参照。
 * infra:staging:check のほかは AWS に接続し、apply から先は費用がかかるものを作る。
 */
const TERRAFORM_DIR = path.join('ops', 'terraform');
const STAGING_DIR = path.join(TERRAFORM_DIR, 'environments', 'staging');
const GLOBAL_DIR = path.join(TERRAFORM_DIR, 'environments', 'global');
const MODULES = ['network', 'database', 'app'];
const APP_DIR = path.join('apps', 'production-management');
const REGION = 'ap-northeast-1';
const PLAN_FILE = 'staging.tfplan';
const INSTANCE_CLASS = 'db.t4g.micro';
const ENGINE_MAJOR = '18';

function run(command, args, options = {}) {
  console.log(`$ ${command} ${args.join(' ')}`);
  execFileSync(command, args, { stdio: 'inherit', env: cleanDockerEnv(), ...options });
}

function capture(command, args) {
  return execFileSync(command, args, { encoding: 'utf8', stdio: ['ignore', 'pipe', 'inherit'] }).trim();
}

function terraform(dir, ...args) {
  run('terraform', [`-chdir=${dir}`, ...args]);
}

function aws(...args) {
  return JSON.parse(capture('aws', [...args, '--region', REGION, '--output', 'json']) || 'null');
}

function output() {
  const values = JSON.parse(capture('terraform', [`-chdir=${STAGING_DIR}`, 'output', '-json']));
  if (Object.keys(values).length === 0) {
    throw new Error('ステージングはまだ作られていません');
  }
  return Object.fromEntries(Object.entries(values).map(([key, { value }]) => [key, value]));
}

/** 決めた値のファイルと、作る先のアカウントを確かめる。ファイルがなければ、AWS に接続する前に止まる。 */
function requireStagingAccount() {
  for (const file of ['terraform.tfvars', 'backend.hcl']) {
    if (!fs.existsSync(path.join(STAGING_DIR, file))) {
      throw new Error(`${file} がありません。${file}.example をコピーして、決めた値を入れてください`);
    }
  }
  const settings = fs.readFileSync(path.join(STAGING_DIR, 'terraform.tfvars'), 'utf8');
  const expected = settings.match(/^\s*account_id\s*=\s*"(\d{12})"/m)?.[1];
  if (!expected) {
    throw new Error('terraform.tfvars の account_id に、12 桁のアカウント番号を入れてください');
  }
  if (aws('sts', 'get-caller-identity').Account !== expected) {
    throw new Error('ログインしている AWS アカウントが、terraform.tfvars の account_id と違います');
  }
  return expected;
}

/** 配備するのは、コミットした版だけにする。 */
function cleanRevision() {
  if (capture('git', ['status', '--porcelain', '--', APP_DIR])) {
    throw new Error('アプリケーションに変更があります。コミットしてから実行してください');
  }
  return capture('git', ['rev-parse', 'HEAD']);
}

function imageTag() {
  return process.env.STAGING_IMAGE_TAG || cleanRevision();
}

/** 見た計画と、適用する計画が同じことを、中身のハッシュで確かめる。 */
function planHash() {
  const file = path.join(STAGING_DIR, PLAN_FILE);
  if (!fs.existsSync(file)) {
    throw new Error('計画がありません。先に `npx gulp infra:staging:plan` を実行してください');
  }
  return createHash('sha256').update(fs.readFileSync(file)).digest('hex').slice(0, 12);
}

function secretHasValue(name) {
  const versions = aws('secretsmanager', 'describe-secret', '--secret-id', name).VersionIdsToStages;
  return Object.keys(versions || {}).length > 0;
}

/** 値を画面、引数、リポジトリに出さずに登録する。 */
function registerSecret(name) {
  const dir = fs.mkdtempSync(path.join(os.tmpdir(), 'prodmgmt-'));
  const file = path.join(dir, 'value');
  try {
    fs.writeFileSync(file, randomBytes(24).toString('base64url'), { mode: 0o600 });
    aws('secretsmanager', 'put-secret-value', '--secret-id', name, '--secret-string', `file://${file}`);
  } finally {
    fs.rmSync(file, { force: true });
    fs.rmdirSync(dir);
  }
  console.log(`${name} に値を作って登録しました（値は表示しません）`);
}

/** 移行用タスクを 1 回動かし、終わりを待つ。失敗したら止まる。 */
function runMigrationTask(name) {
  const { cluster_name: cluster, task_families: families, public_subnet_ids: subnets, ...rest } = output();
  const network = {
    awsvpcConfiguration: {
      subnets,
      securityGroups: [rest.migration_security_group_id],
      assignPublicIp: 'ENABLED',
    },
  };
  const started = aws('ecs', 'run-task', '--cluster', cluster, '--task-definition', families[name],
    '--launch-type', 'FARGATE', '--network-configuration', JSON.stringify(network));
  const arn = started.tasks[0]?.taskArn;
  if (!arn) {
    throw new Error(`${name} を起動できませんでした：${JSON.stringify(started.failures)}`);
  }
  run('aws', ['ecs', 'wait', 'tasks-stopped', '--cluster', cluster, '--tasks', arn, '--region', REGION]);
  const [task] = aws('ecs', 'describe-tasks', '--cluster', cluster, '--tasks', arn).tasks;
  if (task.containers[0].exitCode !== 0) {
    throw new Error(`${name} が失敗しました（${task.stoppedReason}）。ログは CloudWatch Logs の /prodmgmt-staging/${name}`);
  }
  console.log(`${name} が終わりました`);
}

export default function (gulp) {
  // 構文と模擬の検査。AWS に接続せず、何も作らない
  gulp.task('infra:staging:check', (done) => {
    run('terraform', ['fmt', '-check', '-recursive', '-diff', TERRAFORM_DIR]);
    for (const dir of [GLOBAL_DIR, STAGING_DIR]) {
      terraform(dir, 'init', '-backend=false', '-lockfile=readonly', '-input=false');
      terraform(dir, 'validate');
    }
    for (const name of MODULES) {
      const dir = path.join(TERRAFORM_DIR, 'modules', name);
      terraform(dir, 'init', '-backend=false', '-input=false');
      terraform(dir, 'test');
    }
    done();
  });

  // 読み取りだけ。アカウントと、DB の版とインスタンスの組み合わせを使えるかを確かめる
  gulp.task('infra:staging:preflight', (done) => {
    requireStagingAccount();
    const versions = aws('rds', 'describe-orderable-db-instance-options', '--engine', 'postgres',
      '--db-instance-class', INSTANCE_CLASS, '--query', 'OrderableDBInstanceOptions[].EngineVersion');
    const usable = [...new Set(versions)].filter((version) => version.startsWith(`${ENGINE_MAJOR}.`));
    if (usable.length === 0) {
      throw new Error(`${INSTANCE_CLASS} で PostgreSQL ${ENGINE_MAJOR} を使えません。手順書の「使えないとき」を見てください`);
    }
    console.log(`${INSTANCE_CLASS} で使える PostgreSQL ${ENGINE_MAJOR}：${usable.join('、')}`);
    done();
  });

  // 状態の保存先（S3 と DynamoDB）を作る。計画を見せて、yes と入力されるまで作らない
  gulp.task('infra:staging:state', (done) => {
    const account = requireStagingAccount();
    terraform(GLOBAL_DIR, 'init', '-lockfile=readonly', '-input=false');
    terraform(GLOBAL_DIR, 'apply', `-var=account_id=${account}`);
    done();
  });

  // 作るものと変えるものの一覧を出し、計画をファイルに残す。何も作らない
  gulp.task('infra:staging:plan', (done) => {
    requireStagingAccount();
    terraform(STAGING_DIR, 'init', '-backend-config=backend.hcl', '-lockfile=readonly', '-input=false');
    terraform(STAGING_DIR, 'plan', '-input=false', `-out=${PLAN_FILE}`, `-var=image_tag=${imageTag()}`,
      `-var=desired_count=${process.env.STAGING_DESIRED_COUNT || '0'}`);
    console.log(`計画の番号：${planHash()}`);
    done();
  });

  // 見た計画だけを適用する。番号が合わなければ何もしない
  gulp.task('infra:staging:apply', (done) => {
    const hash = planHash();
    if (process.env.STAGING_APPROVED_PLAN !== hash) {
      throw new Error('STAGING_APPROVED_PLAN に、承認した計画の番号を入れてください。費用がかかるものを作ります');
    }
    requireStagingAccount();
    terraform(STAGING_DIR, 'apply', '-input=false', PLAN_FILE);
    fs.rmSync(path.join(STAGING_DIR, PLAN_FILE));
    done();
  });

  // 値のない秘密情報にだけ、値を作って登録する
  gulp.task('infra:staging:secrets', (done) => {
    requireStagingAccount();
    for (const name of Object.values(output().secret_names)) {
      if (secretHasValue(name)) {
        console.log(`${name} は登録済みです`);
      } else {
        registerSecret(name);
      }
    }
    done();
  });

  gulp.task('infra:staging:image', (done) => {
    if (!isDockerAvailable()) {
      throw new Error('Docker が動いていません');
    }
    requireStagingAccount();
    const tag = cleanRevision();
    const repository = output().repository_url;
    run('docker', ['build', '--platform', 'linux/amd64', '--target', 'app', '-t', `${repository}:${tag}`, APP_DIR]);
    const password = capture('aws', ['ecr', 'get-login-password', '--region', REGION]);
    execFileSync('docker', ['login', '--username', 'AWS', '--password-stdin', repository.split('/')[0]],
      { input: password, stdio: ['pipe', 'inherit', 'inherit'], env: cleanDockerEnv() });
    run('docker', ['push', `${repository}:${tag}`]);
    done();
  });

  // DB の利用者を用意する。パスワードを変えたときは、続けてアプリケーションを入れ替える
  gulp.task('infra:staging:db:init', (done) => {
    requireStagingAccount();
    runMigrationTask('init');
    done();
  });

  gulp.task('infra:staging:db:migrate', (done) => {
    requireStagingAccount();
    runMigrationTask('migrate');
    done();
  });

  gulp.task('infra:staging:status', async () => {
    requireStagingAccount();
    const { cluster_name: cluster, url } = output();
    const [service] = aws('ecs', 'describe-services', '--cluster', cluster, '--services', 'app').services;
    console.log(`タスク：${service.runningCount} / ${service.desiredCount}`);
    if (service.desiredCount === 0) {
      return;
    }
    const response = await fetch(new URL('/actuator/health', url), { signal: AbortSignal.timeout(30_000) });
    console.log(`${url} ${response.status} ${await response.text()}`);
  });
}
