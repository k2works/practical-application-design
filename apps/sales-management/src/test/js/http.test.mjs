import { test } from 'node:test';
import assert from 'node:assert/strict';
import { 呼び出す } from '../../main/resources/static/js/shared/http.js';

globalThis.document = { querySelector: () => null };

function 応答する(status, body) {
  globalThis.fetch = async () => new Response(JSON.stringify(body), { status });
}

const 失敗 = () => 呼び出す('/x', { timeoutMs: 1000 }).then(() => assert.fail('失敗するはず'), (e) => e);

test('通信できないときは、記録されたか分からない', async () => {
  globalThis.fetch = async () => {
    throw new TypeError('network');
  };
  assert.equal((await 失敗()).kind, 'unknown');
});

test('サーバーの失敗は、記録されたか分からない', async () => {
  応答する(500, {});
  assert.equal((await 失敗()).kind, 'unknown');
});

test('401 と 403 はログインの期限切れ', async () => {
  応答する(403, {});
  assert.equal((await 失敗()).kind, 'auth');
});

test('業務ルール違反は、記録していない', async () => {
  応答する(422, { code: 'BUSINESS_RULE_VIOLATION', detail: '個数は 1 以上で入力してください' });
  const e = await 失敗();
  assert.equal(e.kind, 'rule');
  assert.equal(e.message, '個数は 1 以上で入力してください');
});

test('内容違いは、記録済みの販売番号を持つ', async () => {
  応答する(409, { code: 'REQUEST_CONTENT_MISMATCH', saleNumber: 'TS-20270209-0001' });
  const e = await 失敗();
  assert.equal(e.kind, 'recorded');
  assert.equal(e.saleNumber, 'TS-20270209-0001');
});
