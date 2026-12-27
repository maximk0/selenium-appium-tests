# Web & Android UI Tests — Selenium & Appium

Автотесты пользовательских сценариев публичного веб-сайта [The Internet](https://the-internet.herokuapp.com/) и официального приложения Wikipedia для Android. Авторизация и тестовые аккаунты не нужны.

## Покрытие

Каждый тест запускается независимо; параметризация создаёт отдельные прогоны для разных наборов данных. Подробные шаги и ожидаемые результаты — в [docs/test-cases.md](docs/test-cases.md).

| Набор | Сценариев | Запусков |
|---|---:|---:|
| Веб | 7 | 8 |
| Android | 4 | 5 |
| Всего | 11 | 13 |

**Веб:** главная страница, навигация, чекбоксы, выпадающий список, добавление/удаление элементов, динамическая загрузка, ввод чисел.

**Android:** главный экран и открытие поиска, поиск двух статей, открытие статьи с проверкой заголовка, очистка поискового запроса.

## Стек и окружение

| Компонент | Версия / назначение |
|---|---|
| JDK | 17 или выше (рекомендуется 17) |
| Maven | 3.9.x |
| Selenium WebDriver | 4.33.0 |
| TestNG | 7.11.0 |
| Appium Java Client | 9.4.0, совместимый с указанной версией Selenium |
| Appium Server | 2.19.0 |
| UiAutomator2 Driver | 4.2.9 (для Appium 2) |
| Node.js / npm | Node.js 22 LTS, npm |
| Браузер | Chrome; Firefox как дополнительный вариант |
| Android Studio / SDK | Platform-Tools (adb), Emulator, Android 13 / API 33, Build-Tools |
| Wikipedia APK | официальная стабильная сборка 50564 от 15.12.2025, рекомендуемая фиксированная версия |

Selenium Manager (встроенный в Selenium) автоматически подбирает драйвер браузера. Вместо отдельной библиотеки WebDriverManager используется он. При первом запуске необходим интернет для Maven, npm, загрузки драйвера, APK и обращений приложения к Wikipedia.

> **Результат проверки от 27.12.2026:** полный локальный прогон `mvn -Pall test` завершился с `BUILD SUCCESS`. Все 13 тестовых запусков выполнены успешно: 8 веб и 5 Android, без падений или пропусков. Окружение: macOS (Apple Silicon), JDK 17.0.16, Chrome 159.0.8154.113 и Android 13 (API 33). Подробности — в [docs/verification.md](docs/verification.md).

## Структура

```text
web-android-ui-tests/
├── pom.xml
├── README.md
├── .github/workflows/web-tests.yml
├── docs/
│   ├── test-cases.md
│   └── verification.md
└── src/test/
    ├── java/portfolio/
    │   ├── config/          # Чтение конфигурации
    │   ├── driver/          # Создание WebDriver / AndroidDriver
    │   ├── pages/
    │   │   ├── web/         # Selenium Page Objects
    │   │   └── mobile/      # Экраны Wikipedia
    │   ├── tests/
    │   │   ├── web/         # InternetTests
    │   │   └── mobile/      # WikipediaTests
    │   └── utils/           # Артефакты ошибок
    └── resources/
        ├── config.properties
        └── suites/          # web.xml, mobile.xml, all.xml
```

Используются явные ожидания WebDriverWait; неявное ожидание равно нулю. Локаторы и взаимодействия размещены в Page Object, проверки результата — в тестовых классах. Драйвер создаётся в `@BeforeMethod` и закрывается в `@AfterMethod(alwaysRun = true)`. Параллельное исполнение отключено, чтобы не конфликтовали сессии на одном Android-устройстве. На экране статьи Wikipedia опциональные диалоги Introducing Wikipedia games и Customize your toolbar закрываются при их появлении, после чего проверяется заголовок открытой статьи.

## 1. Запуск веб-тестов

1. Установите [JDK 17](https://adoptium.net/temurin/releases/), [Maven](https://maven.apache.org/download.cgi) и Google Chrome.
2. Убедитесь, что команды доступны из терминала:

   ```bash
   java -version
   mvn -version
   ```

   Для macOS с Homebrew Maven можно установить командой `brew install maven`. В IntelliJ IDEA также можно импортировать `pom.xml` и использовать встроенный Maven.
3. Откройте корневую папку проекта с `pom.xml`.
4. Выполните одну из команд:

   ```bash
   mvn clean test
   mvn -Pweb test
   mvn -Pweb test -Dweb.headless=true
   mvn -Pweb test -Dweb.browser=firefox
   ```

Последняя команда требует установленный Firefox. Для запуска по умолчанию используется только веб-набор, поэтому эмулятор и Appium не требуются.

Из IntelliJ IDEA можно запустить `src/test/resources/suites/web.xml` как TestNG suite.

## 2. Подготовка мобильного окружения

### 2.1. Android SDK и эмулятор

1. Установите [Android Studio](https://developer.android.com/studio) и через SDK Manager добавьте Android SDK Platform-Tools, Build-Tools, Android Emulator и системный образ Android 13 / API 33.
2. В Device Manager создайте эмулятор, например Pixel 6 / Android 13, с образом соответствующей архитектуры (ARM64 для Apple Silicon или x86_64 для большинства Intel/AMD).
3. Запустите эмулятор и дождитесь появления рабочего стола. В системных настройках эмулятора выберите английский язык (English – United States). Устройство должно иметь доступ в интернет. Проверьте доступ к Wikipedia из браузера эмулятора; VPN или прокси на хосте могут мешать сетевому подключению Android.

Настройте переменные окружения (для macOS, путь может отличаться):

```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 17)
export ANDROID_HOME="$HOME/Library/Android/sdk"
export ANDROID_SDK_ROOT="$ANDROID_HOME"
export PATH="$JAVA_HOME/bin:$ANDROID_HOME/platform-tools:$ANDROID_HOME/emulator:$PATH"
adb devices
```

Переменные необходимо экспортировать **в том же терминале, из которого запускается Appium Server**, до его запуска. Если сервер уже запущен, остановите его и запустите заново после настройки. Для сохранения переменных между сессиями можно добавить эти команды в `~/.zshrc`.

В Linux SDK обычно находится в `$HOME/Android/Sdk`. В Windows задайте в системных переменных `JAVA_HOME` и `ANDROID_HOME` (обычно `%LOCALAPPDATA%\Android\Sdk`), добавьте каталоги `platform-tools` и `emulator` в PATH.

В списке `adb devices` должно быть устройство со статусом `device`, например `emulator-5554`. Для реального Android-устройства включите отладку по USB и подтвердите RSA-ключ на устройстве.

**Важно:** используйте выделенный тестовый эмулятор или тестовое устройство. Для изоляции тестов Appium использует `noReset=false`: данные и настройки приложения Wikipedia могут сбрасываться. Не запускайте мобильный набор на устройстве с важными личными данными Wikipedia.

### 2.2. Установка официального APK

Скачайте файл
[wikipedia-50564-r-2025-12-15.apk](https://releases.wikimedia.org/mobile/android/wikipedia/stable/wikipedia-50564-r-2025-12-15.apk)
из [официального каталога Wikimedia](https://releases.wikimedia.org/mobile/android/wikipedia/stable/). APK не хранится в Git.

```bash
adb install -r /path/to/wikipedia-50564-r-2025-12-15.apk
adb shell pm list packages org.wikipedia
adb shell cmd package resolve-activity --brief org.wikipedia
```

Замените путь к файлу на фактический. При наличии нескольких устройств укажите `adb -s emulator-5554` (с вашим идентификатором). Если установлена другая сборка с несовместимой подписью, используйте чистый эмулятор. Не удаляйте существующее приложение с личного телефона.

Тесты рассчитаны на английские статьи и английскую локаль приложения. Onboarding пропускается через кнопку Skip при её появлении. При открытии статьи также обрабатываются опциональные подсказки первого запуска. Проверить локаторы конкретного APK можно в Appium Inspector.

### 2.3. Appium Server

Установите [Node.js](https://nodejs.org/) и выполните:

```bash
npm install -g appium@2.19.0
appium driver install uiautomator2@4.2.9
appium driver list --installed
appium driver doctor uiautomator2
appium --address 127.0.0.1 --port 4723
```

Оставьте сервер запущенным. В отдельном терминале проверьте его доступность:

```bash
curl http://127.0.0.1:4723/status
```

Appium 2 по умолчанию использует URL без `/wd/hub`. Сервер должен быть запущен на том же компьютере, где находится SDK и эмулятор.

### 2.4. Запуск мобильных тестов

В новом терминале, в корне проекта:

```bash
mvn -Pmobile test -Dmobile.udid=emulator-5554
```

Для передачи APK самому Appium (необязательно, если приложение уже установлено):

```bash
mvn -Pmobile test -Dmobile.udid=emulator-5554 -Dmobile.apkPath="/absolute/path/wikipedia.apk"
```

Если Appium не определил launcher activity автоматически, получите её через `adb shell cmd package resolve-activity --brief org.wikipedia` и передайте фактическое имя:

```bash
mvn -Pmobile test -Dmobile.udid=emulator-5554 -Dmobile.appActivity=org.wikipedia.main.MainActivity
```

Из IntelliJ IDEA можно запустить suite `src/test/resources/suites/mobile.xml`. Системные параметры задаются в VM options, например `-Dmobile.udid=emulator-5554`.

## 3. Запуск обоих наборов

Запустите Appium, эмулятор с APK и выполните:

```bash
mvn -Pall test
```

При необходимости можно добавить `-Dweb.headless=true` и `-Dmobile.udid=emulator-5554` (с фактическим ID устройства). Не включайте несколько Maven-профилей одновременно. Альтернатива — запустить `all.xml` из IDE.

## 4. Параметры

По умолчанию значения берутся из `src/test/resources/config.properties`. Параметры `-Dключ=значение` имеют приоритет.

| Ключ | По умолчанию | Назначение |
|---|---|---|
| web.baseUrl | https://the-internet.herokuapp.com/ | Адрес сайта |
| web.browser | chrome | chrome / firefox |
| web.headless | false | Запуск без окна |
| web.timeoutSeconds | 20 | Явное ожидание |
| mobile.serverUrl | http://127.0.0.1:4723 | Appium Server |
| mobile.deviceName | Android Emulator | Имя устройства |
| mobile.udid | пусто | Серийный номер из adb devices; обязателен при нескольких устройствах |
| mobile.appPackage | org.wikipedia | Пакет приложения Wikipedia |
| mobile.appActivity | пусто | Автоматическое определение launcher activity |
| mobile.apkPath | пусто | Путь к APK; иначе используется установленное приложение |
| mobile.timeoutSeconds | 40 | Явное ожидание |

При изменении версий приложения или интерфейса сайта локаторы необходимо перепроверить.

## 5. Отчёт и непрерывная интеграция

После успешного выполнения или падения тестов Maven Surefire / TestNG сохраняет результаты в:

- `target/surefire-reports/` — XML и текстовые отчёты, HTML-отчёт TestNG при его генерации;
- `target/failure-artifacts/` — скриншоты PNG и XML/HTML-дерево элементов при ошибках, если сессия драйвера уже существует.

**Фактические результаты локального прогона 27.12.2026:**

```text
Tests run: 13, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
Total time: 01:15 min
```

| Набор | Успешно | Падения | Ошибки | Пропуски |
|---|---:|---:|---:|---:|
| Веб | 8 | 0 | 0 | 0 |
| Android | 5 | 0 | 0 | 0 |
| Всего | 13 | 0 | 0 | 0 |

Сводка приведена из вывода Maven Surefire полного прогона. Детали окружения, отдельного веб-прогона и устранённых проблем — в [docs/verification.md](docs/verification.md).

Workflow [.github/workflows/web-tests.yml](.github/workflows/web-tests.yml) запускает веб-тесты в headless Chrome на GitHub Actions при push, pull request либо вручную, сохраняет отчёты в artifacts. Мобильный набор запускается локально. Выполнение workflow на GitHub Actions отдельно не подтверждено.

## 6. Устранение ошибок

| Проблема | Что проверить |
|---|---|
| Maven: Unknown host / Could not resolve artifact | Интернет, DNS, корпоративный прокси; при необходимости настройки Maven |
| SessionNotCreatedException в Selenium | Версию браузера, наличие Chrome/Firefox, доступ Selenium Manager к загрузкам |
| Connection refused :4723 | Appium Server запущен и доступен по mobile.serverUrl |
| Neither ANDROID_HOME nor ANDROID_SDK_ROOT environment variable was exported | Экспортировать переменные SDK в терминале Appium и перезапустить сервер |
| Wikipedia: Content cannot be loaded when offline | Проверить интернет в браузере эмулятора; исправить настройки VPN, прокси или DNS на хосте. В проверенном окружении помогло отключение VPN |
| WARNING: Unable to find CDP implementation | Предупреждение Selenium о версии Chrome DevTools Protocol; в проверенном окружении не мешало обычным WebDriver-тестам |
| Maven: No sources to compile | Нормально для тестового проекта: код находится в src/test/java, а не src/main/java |
| More than one device | Передать mobile.udid из adb devices |
| App not installed | APK установлен, пакет org.wikipedia доступен; проверить activity |
| TimeoutException в мобильном тесте | Английскую локаль, интернет, версию APK и locator; открыть артефакты ошибки и Appium Inspector |
| Appium driver not found | Проверить appium driver list --installed; установить UiAutomator2 4.2.9 для Appium 2 |

## 7. Публикация на GitHub

Для публикации проекта создайте пустой репозиторий в GitHub, например `web-android-ui-tests`, затем выполните из корня проекта:

```bash
git init -b main
git add .
git commit -m "Add Selenium and Appium UI tests"
git remote add origin https://github.com/YOUR_USERNAME/web-android-ui-tests.git
git push -u origin main
```

Замените YOUR_USERNAME на ваш логин, а имя репозитория — на фактическое. Если GitHub запросит авторизацию, воспользуйтесь Git Credential Manager, GitHub CLI или SSH. Не публикуйте токены и пароли. После проверки CI отправьте действительную ссылку на репозиторий ментору.

## Источники и документация

- [The Internet](https://the-internet.herokuapp.com/)
- [Selenium](https://www.selenium.dev/documentation/) и [Selenium Manager](https://www.selenium.dev/documentation/selenium_manager/)
- [TestNG](https://testng.org/)
- [Appium Java Client](https://github.com/appium/java-client) — в том числе матрица совместимости Selenium
- [UiAutomator2 Driver](https://appium.github.io/appium-uiautomator2-driver/)
- [Wikipedia for Android, исходный код](https://github.com/wikimedia/apps-android-wikipedia)
- [Официальные APK Wikimedia](https://releases.wikimedia.org/mobile/android/wikipedia/stable/)
- [Android native locators, пример Wikipedia](https://nightwatchjs.org/guide/mobile-app-testing/selectors.html)
