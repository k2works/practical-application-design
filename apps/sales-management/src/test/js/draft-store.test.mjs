import { test } from 'node:test';
import assert from 'node:assert/strict';
import { 下書きの保持 } from '../../main/resources/static/js/retail-sale/draft-store.js';

function 保存領域() {
  const 中身 = new Map();
  return {
    getItem: (キー) => 中身.get(キー) ?? null,
    setItem: (キー, 値) => 中身.set(キー, String(値)),
    removeItem: (キー) => 中身.delete(キー),
    値: () => 中身.values(),
  };
}

let 番号 = 0;
const 作る = (storage = 保存領域(), 利用者 = 'staff', 営業日 = '2027-02-09') =>
  new 下書きの保持({ storage, 利用者, 営業日, 新しいID: () => `id-${++番号}` });

const ハム = { productCode: 'PD000001', name: 'ハム', quantity: 2 };

test('明細を加えると確定要求 ID が新しくなる', () => {
  const 保持 = 作る();
  const 前 = 保持.下書き.requestId;

  保持.明細を加える(ハム);

  assert.equal(保持.下書き.lines.length, 1);
  assert.notEqual(保持.下書き.requestId, 前);
});

test('明細を削除できる', () => {
  const 保持 = 作る();
  保持.明細を加える(ハム);

  保持.明細を削除する(0);

  assert.equal(保持.下書き.lines.length, 0);
});

test('要求には確定要求 ID と商品コードと個数だけを含める', () => {
  const 保持 = 作る();
  保持.明細を加える(ハム);

  assert.deepEqual(保持.要求(), {
    requestId: 保持.下書き.requestId,
    lines: [{ productCode: 'PD000001', quantity: 2 }],
  });
});

test('同じ利用者と営業日なら復元する', () => {
  const storage = 保存領域();
  作る(storage).明細を加える(ハム);

  assert.equal(作る(storage).下書き.lines.length, 1);
});

test('利用者か営業日が違えば復元しない', () => {
  const storage = 保存領域();
  作る(storage).明細を加える(ハム);

  assert.equal(作る(storage, 'senmu').下書き.lines.length, 0);
  assert.equal(作る(storage, 'staff', '2027-02-10').下書き.lines.length, 0);
});

test('壊れた下書きは捨てる', () => {
  const storage = 保存領域();
  storage.setItem('retail-sale-draft', '{壊れている');

  assert.equal(作る(storage).下書き.lines.length, 0);
});

test('破棄すると空になり保存も消える', () => {
  const storage = 保存領域();
  const 保持 = 作る(storage);
  保持.明細を加える(ハム);

  保持.破棄する();

  assert.equal(保持.下書き.lines.length, 0);
  assert.equal(作る(storage).下書き.lines.length, 0);
});

test('送信すると確認中になり、内容を変えられない', () => {
  const 保持 = 作る();
  保持.明細を加える(ハム);
  const 前 = 保持.下書き.requestId;

  保持.送信する();
  保持.明細を加える(ハム);
  保持.明細を削除する(0);

  assert.equal(保持.確認中, true);
  assert.equal(保持.下書き.lines.length, 1);
  assert.equal(保持.下書き.requestId, 前);
});

test('記録していないと分かれば未送信に戻して編集できる', () => {
  const 保持 = 作る();
  保持.明細を加える(ハム);
  保持.送信する();

  保持.未送信に戻す();
  保持.明細を削除する(0);

  assert.equal(保持.確認中, false);
  assert.equal(保持.下書き.lines.length, 0);
});

test('確認中の下書きは、利用者や営業日が変わっても同じ ID で残る', () => {
  const storage = 保存領域();
  const 保持 = 作る(storage);
  保持.明細を加える(ハム);
  保持.送信する();

  const 翌日 = 作る(storage, 'senmu', '2027-02-10');

  assert.equal(翌日.確認中, true);
  assert.equal(翌日.下書き.requestId, 保持.下書き.requestId);
});

test('顧客を決めると要求に顧客番号が入り、確定要求 ID が新しくなる', () => {
  const 保持 = 作る();
  保持.明細を加える(ハム);
  const 前 = 保持.下書き.requestId;

  保持.顧客を決める({ number: 'CST000001', name: '山田 太郎' });

  assert.equal(保持.要求().customerNumber, 'CST000001');
  assert.notEqual(保持.下書き.requestId, 前);
  assert.equal(保持.下書き.lines.length, 1);
});

test('顧客をはずすと匿名に戻る', () => {
  const 保持 = 作る();
  保持.顧客を決める({ number: 'CST000001', name: '山田 太郎' });

  保持.顧客を決める(null);

  assert.equal(保持.要求().customerNumber, undefined);
});

test('支払手段を決めると要求に入り、未選択に戻せる', () => {
  const 保持 = 作る();

  保持.支払手段を決める('キャッシュレス');
  assert.equal(保持.要求().paymentMethod, 'キャッシュレス');

  保持.支払手段を決める(null);
  assert.equal(保持.要求().paymentMethod, undefined);
});

test('顧客と支払手段は、画面を移っても保存から復元される', () => {
  const 領域 = 保存領域();
  const 前 = 作る(領域);
  前.明細を加える(ハム);
  前.顧客を決める({ number: 'CST000001', name: '山田 太郎' });
  前.支払手段を決める('現金');

  const 後 = 作る(領域);

  assert.equal(後.下書き.lines.length, 1);
  assert.deepEqual(後.下書き.customer, { number: 'CST000001' });
  assert.equal(後.要求().paymentMethod, '現金');
});

test('端末の保存には、顧客の氏名を残さない（共用タブレット。NFR-S-13）', () => {
  const 領域 = 保存領域();
  const 保持 = 作る(領域);
  保持.顧客を決める({ number: 'CST000001', name: '山田 太郎' });

  const 保存 = [...領域.値()].join('');
  assert.ok(保存.includes('CST000001'));
  assert.ok(!保存.includes('山田'));
});

test('氏名つきで保存された古い下書きは、読み込むときに氏名を取り除いて保存し直す', () => {
  const 領域 = 保存領域();
  const 前 = 作る(領域);
  前.明細を加える(ハム);
  領域.setItem('retail-sale-draft', JSON.stringify({
    ...前.下書き, customer: { number: 'CST000001', name: '山田 太郎' },
  }));

  const 後 = 作る(領域);

  assert.deepEqual(後.下書き.customer, { number: 'CST000001' });
  assert.ok(![...領域.値()].join('').includes('山田'));
});

test('確認中は顧客も支払手段も変えられない', () => {
  const 保持 = 作る();
  保持.顧客を決める({ number: 'CST000001', name: '山田 太郎' });
  保持.送信する();

  保持.顧客を決める(null);
  保持.支払手段を決める('現金');

  assert.equal(保持.要求().customerNumber, 'CST000001');
  assert.equal(保持.要求().paymentMethod, undefined);
});

test('破棄すると顧客と支払手段も消える', () => {
  const 保持 = 作る();
  保持.顧客を決める({ number: 'CST000001', name: '山田 太郎' });
  保持.支払手段を決める('現金');

  保持.破棄する();

  assert.equal(保持.要求().customerNumber, undefined);
  assert.equal(保持.要求().paymentMethod, undefined);
});
