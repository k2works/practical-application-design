'use strict';

import fs from 'fs';
import os from 'os';
import path from 'path';
import { createHash, randomBytes } from 'crypto';
import { execFileSync } from 'child_process';
import { cleanDockerEnv, isDockerAvailable } from './shared.js';

/**
 * AWS のステージングと本番。手順は docs/operation/ の aws_staging_setup.md と aws_production_setup.md を参照。
 * infra:check のほかは AWS に接続し、apply から先は費用がかかるものを作る。
 */
const TERRAFORM_DIR = path.join('ops', 'terraform');
const GLOBAL_DIR = path.join(TERRAFORM_DIR, 'environments', 'global');
const MODULES = ['network', 'database', 'app', 'monitoring'];
const APP_DIR = path.join('apps', 'production-management');
const REGION = 'ap-northeast-1';
const ENGINE_MAJOR = '18';
const ENVIRONMENTS = {
  staging: { label: 'ステージング', instanceClass: 'db.t4g.micro' },
  production: { label: '本番', instanceClass: 'db.t4g.medium' },
};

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

/** 環境ごとに変わる値と操作。 */
function environment(name) {
  const { label, instanceClass } = ENVIRONMENTS[name];
  const dir = path.join(TERRAFORM_DIR, 'environments', name);
  const planFile = `${name}.tfplan`;
  const variable = (suffix) => `${name.toUpperCase()}_${suffix}`;

  function output() {
    const values = JSON.parse(capture('terraform', [`-chdir=${dir}`, 'output', '-json']));
    if (Object.keys(values).length === 0) {
      throw new Error(`${label}はまだ作られていません`);
    }
    return Object.fromEntries(Object.entries(values).map(([key, { value }]) => [key, value]));
  }

  /** 決めた値のファイルと、作る先のアカウントを確かめる。ファイルがなければ、AWS に接続する前に止まる。 */
  function requireAccount() {
    for (const file of ['terraform.tfvars', 'backend.hcl']) {
      if (!fs.existsSync(path.join(dir, file))) {
        throw new Error(`${dir} に ${file} がありません。${file}.example をコピーして、決めた値を入れてください`);
      }
    }
    const settings = fs.readFileSync(path.join(dir, 'terraform.tfvars'), 'utf8');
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
    return process.env[variable('IMAGE_TAG')] || cleanRevision();
  }

  /** 見た計画と、適用する計画が同じことを、中身のハッシュで確かめる。 */
  function planHash() {
    const file = path.join(dir, planFile);
    if (!fs.existsSync(file)) {
      throw new Error(`計画がありません。先に \`npx gulp infra:${name}:plan\` を実行してください`);
    }
    return createHash('sha256').update(fs.readFileSync(file)).digest('hex').slice(0, 12);
  }

  /** 移行用タスクを 1 回動かし、終わりを待つ。失敗したら止まる。 */
  function runMigrationTask(taskName) {
    const { cluster_name: cluster, task_families: families, public_subnet_ids: subnets, ...rest } = output();
    const network = {
      awsvpcConfiguration: {
        subnets,
        securityGroups: [rest.migration_security_group_id],
        assignPublicIp: 'ENABLED',
      },
    };
    const started = aws('ecs', 'run-task', '--cluster', cluster, '--task-definition', families[taskName],
      '--launch-type', 'FARGATE', '--network-configuration', JSON.stringify(network));
    const arn = started.tasks[0]?.taskArn;
    if (!arn) {
      throw new Error(`${taskName} を起動できませんでした：${JSON.stringify(started.failures)}`);
    }
    run('aws', ['ecs', 'wait', 'tasks-stopped', '--cluster', cluster, '--tasks', arn, '--region', REGION]);
    const [task] = aws('ecs', 'describe-tasks', '--cluster', cluster, '--tasks', arn).tasks;
    if (task.containers[0].exitCode !== 0) {
      throw new Error(
        `${taskName} が失敗しました（${task.stoppedReason}）。ログは CloudWatch Logs の /prodmgmt-${name}/${taskName}`);
    }
    console.log(`${taskName} が終わりました`);
  }

  return { name, label, instanceClass, dir, planFile, variable, output, requireAccount, imageTag, planHash, runMigrationTask };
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

export default function (gulp) {
  // 構文と模擬の検査。AWS に接続せず、何も作らない
  gulp.task('infra:check', (done) => {
    run('terraform', ['fmt', '-check', '-recursive', '-diff', TERRAFORM_DIR]);
    for (const dir of [GLOBAL_DIR, ...Object.keys(ENVIRONMENTS).map((name) => environment(name).dir)]) {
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

  for (const name of Object.keys(ENVIRONMENTS)) {
    registerTasks(gulp, environment(name));
  }
}

function registerTasks(gulp, env) {
  const { name, instanceClass, dir, planFile, variable, output, requireAccount, imageTag, planHash, runMigrationTask } = env;

  // 読み取りだけ。アカウントと、DB の版とインスタンスの組み合わせを使えるかを確かめる
  gulp.task(`infra:${name}:preflight`, (done) => {
    requireAccount();
    const versions = aws('rds', 'describe-orderable-db-instance-options', '--engine', 'postgres',
      '--db-instance-class', instanceClass, '--query', 'OrderableDBInstanceOptions[].EngineVersion');
    const usable = [...new Set(versions)].filter((version) => version.startsWith(`${ENGINE_MAJOR}.`));
    if (usable.length === 0) {
      throw new Error(`${instanceClass} で PostgreSQL ${ENGINE_MAJOR} を使えません。ステージングの手順書の「使えないとき」を見てください`);
    }
    console.log(`${instanceClass} で使える PostgreSQL ${ENGINE_MAJOR}：${usable.join('、')}`);
    done();
  });

  // 状態の保存先（S3 と DynamoDB）を作る。計画を見せて、yes と入力されるまで作らない
  gulp.task(`infra:${name}:state`, (done) => {
    const account = requireAccount();
    terraform(GLOBAL_DIR, 'init', '-lockfile=readonly', '-input=false');
    terraform(GLOBAL_DIR, 'apply', `-var=account_id=${account}`, `-var=environment=${name}`, `-state=${name}.tfstate`);
    done();
  });

  // 作るものと変えるものの一覧を出し、計画をファイルに残す。何も作らない
  gulp.task(`infra:${name}:plan`, (done) => {
    requireAccount();
    terraform(dir, 'init', '-backend-config=backend.hcl', '-lockfile=readonly', '-input=false');
    terraform(dir, 'plan', '-input=false', `-out=${planFile}`, `-var=image_tag=${imageTag()}`,
      `-var=desired_count=${process.env[variable('DESIRED_COUNT')] || '0'}`);
    console.log(`計画の番号：${planHash()}`);
    done();
  });

  // 見た計画だけを適用する。番号が合わなければ何もしない
  gulp.task(`infra:${name}:apply`, (done) => {
    const hash = planHash();
    if (process.env[variable('APPROVED_PLAN')] !== hash) {
      throw new Error(`${variable('APPROVED_PLAN')} に、承認した計画の番号を入れてください。費用がかかるものを作ります`);
    }
    requireAccount();
    terraform(dir, 'apply', '-input=false', planFile);
    fs.rmSync(path.join(dir, planFile));
    done();
  });

  // 値のない秘密情報にだけ、値を作って登録する
  gulp.task(`infra:${name}:secrets`, (done) => {
    requireAccount();
    for (const name of Object.values(output().secret_names)) {
      if (secretHasValue(name)) {
        console.log(`${name} は登録済みです`);
      } else {
        registerSecret(name);
      }
    }
    done();
  });

  gulp.task(`infra:${name}:image`, (done) => {
    if (!isDockerAvailable()) {
      throw new Error('Docker が動いていません');
    }
    requireAccount();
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
  gulp.task(`infra:${name}:db:init`, (done) => {
    requireAccount();
    runMigrationTask('init');
    done();
  });

  gulp.task(`infra:${name}:db:migrate`, (done) => {
    requireAccount();
    runMigrationTask('migrate');
    done();
  });

  gulp.task(`infra:${name}:status`, async () => {
    requireAccount();
    const { cluster_name: cluster, url } = output();
    const [service] = aws('ecs', 'describe-services', '--cluster', cluster, '--services', 'app').services;
    console.log(`タスク：${service.runningCount} / ${service.desiredCount}`);
    if (service.desiredCount === 0) {
      return;
    }
    const response = await fetch(new URL('/actuator/health', url), { signal: AbortSignal.timeout(30_000) });
    console.log(`${url} ${response.status} ${await response.text()}`);
  });
  // 時点復旧（インフラ設計 8.4）。元の DB は変えず、別の名前の新しい DB へ復元する。費用がかかる
  gulp.task(`infra:${name}:db:restore`, (done) => {
    requireAccount();
    const source = `prodmgmt-${name}`;
    const target = process.env.RESTORE_TARGET;
    const time = process.env.RESTORE_TIME;
    if (!target?.startsWith(`${source}-restore-`)) {
      throw new Error(`RESTORE_TARGET に、${source}-restore-<日付> の形の名前を入れてください`);
    }
    if (!time) {
      throw new Error('RESTORE_TIME に、戻す時点（例：2027-03-01T00:00:00Z）か、latest を入れてください');
    }
    const [db] = aws('rds', 'describe-db-instances', '--db-instance-identifier', source).DBInstances;
    aws('rds', 'restore-db-instance-to-point-in-time',
      '--source-db-instance-identifier', source,
      '--target-db-instance-identifier', target,
      ...(time === 'latest' ? ['--use-latest-restorable-time'] : ['--restore-time', time]),
      '--db-instance-class', db.DBInstanceClass,
      '--db-subnet-group-name', db.DBSubnetGroup.DBSubnetGroupName,
      '--db-parameter-group-name', db.DBParameterGroups[0].DBParameterGroupName,
      '--vpc-security-group-ids', ...db.VpcSecurityGroups.map((group) => group.VpcSecurityGroupId),
      '--no-publicly-accessible', '--deletion-protection', '--copy-tags-to-snapshot');
    run('aws', ['rds', 'wait', 'db-instance-available', '--db-instance-identifier', target, '--region', REGION]);
    const [restored] = aws('rds', 'describe-db-instances', '--db-instance-identifier', target).DBInstances;
    console.log(`復元しました：${restored.Endpoint.Address}`);
    console.log('接続先の切り替えは、手順書の「復元した DB への切り替え」を見てください');
    done();
  });

  // 時点復旧で戻せる、いちばん新しい時刻を表示する（RPO の確認）
  gulp.task(`infra:${name}:db:restorable`, (done) => {
    requireAccount();
    const [db] = aws('rds', 'describe-db-instances', '--db-instance-identifier', `prodmgmt-${name}`).DBInstances;
    const delay = Math.round((Date.now() - Date.parse(db.LatestRestorableTime)) / 60_000);
    console.log(`戻せる最新の時刻：${db.LatestRestorableTime}（${delay} 分前）`);
    done();
  });
}
