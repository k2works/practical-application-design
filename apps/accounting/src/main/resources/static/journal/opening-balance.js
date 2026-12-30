// 期首残高の画面。合計と差額を示し、確認を挟んで確定する。
import { amountToSend, totals } from './entry-form.js';
import { registerOpeningBalance } from './journal-api.js';

const byId = (id) => document.getElementById(id);
const form = byId('opening');
const button = byId('register');
const result = byId('result');
const replaces = form?.dataset.replaces ? Number(form.dataset.replaces) : null;
/** この入力の番号。送り直しても同じ番号を使う。 */
const requestId = crypto.randomUUID();
let done = false;
let changed = false;

const inputs = (selector, root = form) => [...root?.querySelectorAll(selector) ?? []];

// field は、誤りのある行を示すためのもので、サーバーには送らない。
const toLine = (accountCode) => (field) => ({ side: field.dataset.side, accountCode, amount: field.value, field });

const filled = (field) => field.value.trim();

/** 取引先別の科目は、科目の残高の欄と、取引先ごとの内訳の行を読む。 */
const partnerAccount = (group) => {
  const accountCode = group.dataset.partnerAccount;
  const total = inputs('input[data-total-account]', group).filter(filled).map(toLine(accountCode));
  const side = total[0]?.side ?? '借方';
  const lines = inputs('tr.detail', group)
    .map((row) => ({
      partnerCode: row.querySelector('select').value,
      amount: row.querySelector('input').value,
      field: row.querySelector('input'),
    }))
    .filter((detail) => detail.partnerCode || detail.amount.trim())
    .map((detail) => ({ side, accountCode, ...detail }));
  return { group, total, lines };
};

const entered = () => {
  const partners = inputs('tbody[data-partner-account]').map(partnerAccount);
  const plain = inputs('input[data-account]').filter(filled).map((field) => toLine(field.dataset.account)(field));
  return {
    partners,
    totals: partners.flatMap((account) => account.total),
    lines: [...plain, ...partners.flatMap((account) => account.lines)],
  };
};

const showTotals = () => {
  const { partners, lines } = entered();
  const sum = totals(lines);
  byId('debit-total').value = sum.debitTotal.toLocaleString();
  byId('credit-total').value = sum.creditTotal.toLocaleString();
  byId('difference').value = sum.difference.toLocaleString();
  partners.forEach((account) => {
    const expected = totals(account.total).difference;
    account.group.querySelector('output').value = (expected - totals(account.lines).difference).toLocaleString();
  });
};

const addDetail = (button) => {
  const group = button.closest('tbody');
  group.querySelector('tr.add').before(group.querySelector('template').content.cloneNode(true));
};

const showError = (texts) => {
  const message = document.createElement('p');
  message.className = 'error';
  message.setAttribute('role', 'alert');
  message.textContent = texts.join(' ');
  result.replaceChildren(message);
};

const markError = (field) => {
  inputs('[aria-invalid]').forEach((marked) => marked.removeAttribute('aria-invalid'));
  if (field) {
    field.setAttribute('aria-invalid', 'true');
    field.focus();
  }
};

const showRegistered = ({ id, journalNumber }) => {
  const message = document.createElement('p');
  message.textContent = `期首残高を確定しました。仕訳番号 ${journalNumber}。`;
  const link = document.createElement('a');
  link.href = `/journals/${id}`;
  link.textContent = '仕訳を見る';
  result.replaceChildren(message, link);
  button.hidden = true;
};

let unsure = false;

const register = async () => {
  const question = replaces === null
    ? '期首残高を確定します。確定した仕訳は、書き換えられません。よろしいですか。'
    : '今の期首残高の仕訳 1 件を赤伝で取り消して、登録し直します。ほかの仕訳は変わりません。よろしいですか。';
  if (!window.confirm(question)) {
    return;
  }
  byId('inputs').disabled = true;
  button.disabled = true;
  result.replaceChildren();
  const { totals: accountTotals, lines } = entered();
  const toSend = ({ field, ...line }) => ({ ...line, amount: amountToSend(line.amount) });
  markError(null);
  const answer = await registerOpeningBalance(
    { requestId, replaces, totals: accountTotals.map(toSend), lines: lines.map(toSend) });
  if (answer.kind === 'done') {
    done = true;
    showRegistered(answer.journal);
    return;
  }
  // 結果が分からない間は内容を変えさせない。変えて送ると、前の登録と食い違う。
  unsure = unsure || answer.kind === 'unknown';
  byId('inputs').disabled = unsure;
  button.disabled = false;
  if (answer.kind === 'unknown') {
    showError(['確定できたか確認できません。もう一度確定を押してください。同じ登録が 2 回になることはありません。']);
  } else if (answer.kind === 'login') {
    showError(['ログインの期限が切れました。別のタブでログインしてから、もう一度確定を押してください。']);
  } else {
    showError([...new Set([answer.problem.detail, ...(answer.problem.reasons ?? [])])]);
    markError(lines[answer.problem.line - 1]?.field);
  }
};

if (form) {
  form.addEventListener('submit', (event) => event.preventDefault());
  form.addEventListener('input', () => {
    changed = true;
    showTotals();
  });
  form.addEventListener('click', (event) => {
    if (event.target.dataset.add) {
      addDetail(event.target);
    }
  });
  button.addEventListener('click', register);
  window.addEventListener('beforeunload', (event) => {
    if (!done && changed) {
      event.preventDefault();
    }
  });
  showTotals();
}
