// 送るときはボタンを無効にし、押し直して同じ補充入庫を二重に記録しないようにする（サーバーも同じロット番号を断る）。
const form = document.getElementById('production-form');
const button = form.querySelector('button[type="submit"]');
const busyMessage = document.getElementById('busy');
form.addEventListener('submit', () => {
  busyMessage.hidden = false;
  button.disabled = true;
});
// 戻る操作で、送ったあとの画面がそのまま復元されたら、ボタンを押せる状態に戻す。
window.addEventListener('pageshow', (event) => {
  if (event.persisted) {
    busyMessage.hidden = true;
    button.disabled = false;
  }
});
