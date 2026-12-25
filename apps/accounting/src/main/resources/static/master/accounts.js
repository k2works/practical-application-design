// 費用の科目でないときは、費用の区分を選べなくする。規則の判断はサーバーが行う。
const element = document.getElementById('element');
const costCategory = document.getElementById('costCategory');

const update = () => {
  costCategory.disabled = element.value !== '費用';
};

element.addEventListener('change', update);
update();
