# WebDriver

Сайт [https://the-internet.herokuapp.com](https://the-internet.herokuapp.com).

Нужны Java 21 и Maven. ChromeDriver и зависимости Maven скачивает сам, отдельно ставить драйвер не нужно.

## Первый автотест: большая форма

Сценарий открывает [/large_form](https://the-internet.herokuapp.com/large_form) в headless Chrome.

1. Логин и пароль читаются из параметров запуска. В коде их нет.
2. Пароль сверяется с подтверждением. Если они различаются, кнопка Submit не нажимается.
3. Перед вводом проверяются ограничения полей: email, возраст 0..120, опыт 0..30, страна, языки, дата и цвет.
4. Заполняются все поля формы.
5. Браузерная проверка не пропускает некорректный email и возраст больше 120.
6. После Submit таблица на странице сравнивается с отправленными значениями. Пароль сайт показывает звёздочками той же длины.

Логин — это email учётной записи. Запуск из IDE берёт значения из `src/test/resources/credentials.properties`. Параметры командной строки их перекрывают:

```bash
mvn test -Dlogin=student@example.com -Dpassword=Secret123 -DpasswordConfirm=Secret123
```

Те же значения можно передать переменными окружения `LOGIN`, `PASSWORD` и `PASSWORD_CONFIRM`. Подтверждение также принимается свойством `password.confirm`.

Логи пишутся в консоль и в файл `logs/webdriver-test.log`. Каталог `logs/` в репозиторий не входит. Сам пароль в лог не попадает.

Другой хост стенда:

```bash
mvn test -Dbase.url=https://другой-хост -Dlogin=student@example.com -Dpassword=Secret123 -DpasswordConfirm=Secret123
```

Только сценарий формы:

```bash
mvn test -Dtest=LargeFormTest -Dlogin=student@example.com -Dpassword=Secret123 -DpasswordConfirm=Secret123
```

## Сценарии режимов Chrome

1. **Headless** (`--headless=new`). На странице [/inputs](https://the-internet.herokuapp.com/inputs) в числовое поле вводится `42`, затем проверяется, что значение поля совпадает с введённым.
2. **Киоск** (`--kiosk`). На странице [/dialog](https://the-internet.herokuapp.com/dialog) нажимается «Open modal dialog», затем проверяется, что модальное окно стало видимым.
3. **Полный экран** (`--start-fullscreen`). На странице [/login](https://the-internet.herokuapp.com/login) вводятся имя `tomsmith` и пароль `SuperSecretPassword!`, форма отправляется кнопкой Login. На защищённой странице ожидается текст `Logged in as tomsmith`.

Хост стенда задаётся один раз в `BasePage` и читается из свойства `base.url`. Страницы хранят только путь.

`BasePage.open()` открывает адрес и вызывает `waitForPage()` конкретной страницы.

## Структура

- `config/TestParameters` — логин и пароль из параметров запуска
- `form/PasswordConfirmation` — совпадение пароля и подтверждения
- `form/FormConstraints`, `form/FormData` — проверка и данные полей
- `pages/LargeFormPage` — заполнение большой формы и чтение результата
- `LargeFormTest` — отправка формы и отказ при неверных данных
- `driver/ChromeDriverFactory` — опции Chrome, драйвер через WebDriver Manager
- `pages/BasePage` — хост стенда и общее открытие страницы
- `pages/InputsPage`, `pages/DialogPage`, `pages/LoginPage` — сценарии режимов Chrome
- `ChromeModesTest` — три сценария режимов Chrome
