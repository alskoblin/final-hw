# Учебный магазин · проверка выпуска 1.0.0

В проекте 10 учебных тестов для Java, HTTP API, H2 и Chromium. Итоги и решение о выпуске приведены в [отчёте](Отчёт.md).

## Локальные прогоны

Среда фактических прогонов — macOS 15.6.1 (arm64), Temurin 21.0.12.1, Maven 3.9.9, Playwright Java 1.56.0 и Chromium. Для первого запуска нужны JDK 21, Maven 3.9+ и доступ к сети для скачивания зависимостей.

Из корня проекта в обычном Terminal:

```sh
mvn -version
mvn -B -ntp test-compile
mvn -B -ntp exec:java -Dexec.mainClass=com.microsoft.playwright.CLI -Dexec.args="install chromium"

java tools/RunChecks.java preflight
java tools/RunChecks.java full
java tools/RunChecks.java full
java tools/RunChecks.java smoke
```

Preflight проверяет три компонента среды. Full запускает 10 учебных и 3 технических теста. Smoke запускает UT02, API03 и UI01. Тесты сами поднимают приложение на случайном локальном порту с отдельной H2. Для UI Playwright запускает Chromium. RunChecks очищает `target/` перед каждым прогоном и сохраняет сводку, JUnit и Allure в отдельном каталоге `artifacts/`.

## Нагрузка

В первом терминале запустите приложение, во втором — LoadProbe.

```sh
mvn compile exec:java -Dexec.mainClass=ru.mts.itmo.finalwork.App -Dapp.port=18270
```

```sh
java tools/LoadProbe.java http://127.0.0.1:18270 100 2
```

После эксперимента остановите приложение через Ctrl+C. LoadProbe записывает `requests.csv` и `summary.properties` в `artifacts/load_…/`.

## GitHub Actions

Workflow [«Проверка магазина»](.github/workflows/checks.yml) использует Ubuntu 24.04, Java 21 и Playwright. При push запускается `full`. Для контролируемого падения выберите `failure` в **Actions → Проверка магазина → Run workflow**. В этом режиме намеренно падает `EnvironmentTest.pipelineSignal`, а CI сохраняет отчёты. Ссылки на оба прогона и проверенный SHA указаны в [отчёте](Отчёт.md).

## Материалы сдачи

- [Локальные прогоны](evidence/local/)
- [Артефакты GitHub Actions](evidence/ci/)
- [CSV нагрузки](evidence/load/requests.csv)
- [Заметки исследования](evidence/research/)

Для просмотра сохранённого Allure подайте папку `site/allure-maven-plugin/` выбранного прогона через локальный HTTP-сервер. Для результатов последнего прогона в `target/` можно использовать `mvn allure:serve`.
