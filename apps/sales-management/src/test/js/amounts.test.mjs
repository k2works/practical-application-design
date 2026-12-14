import { test } from 'node:test';
import assert from 'node:assert/strict';
import { 行の金額 } from '../../main/resources/static/js/retail-sale/amounts.js';

const 下書き = [
  { productCode: 'PD000009', name: '販売を終えた品', quantity: 1 },
  { productCode: 'PD000001', name: 'ロースハム', quantity: 2 },
  { productCode: 'PD000001', name: 'ロースハム', quantity: 3 },
];

test('販売できない行が応答から抜けても、金額は別の行にずれない', () => {
  const 評価 = [
    { productCode: 'PD000001', quantity: 2, amount: 2400 },
    { productCode: 'PD000001', quantity: 3, amount: 3600 },
  ];

  assert.deepEqual(行の金額(下書き, 評価), [null, 2400, 3600]);
});
