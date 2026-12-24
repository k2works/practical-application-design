// 送るときはボタンを無効にし、押し直して同じ引当・出庫・取消を二重に送らないようにする（サーバーも、状態を見て断る）。
const busyMessage = document.getElementById('busy');
const forms = document.querySelectorAll('form.once');
forms.forEach((form) => {
  form.addEventListener('submit', () => {
    busyMessage.hidden = false;
    document.querySelectorAll('form.once button[type="submit"]').forEach((button) => {
      button.disabled = true;
    });
  });
});
// 戻る操作で、送ったあとの画面がそのまま復元されたら、ボタンを押せる状態に戻す。
window.addEventListener('pageshow', (event) => {
  if (event.persisted) {
    busyMessage.hidden = true;
    document.querySelectorAll('form.once button[type="submit"]').forEach((button) => {
      button.disabled = false;
    });
  }
});
