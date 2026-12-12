# Расчёт стоимости доставки

HTTP-сервис на Java 21. Запрос `GET /api/shipping?grams=1500&zone=remote` возвращает `{"priceRub":390}`. Цена складывается из 150 ₽ и ставки за каждый начатый килограмм. Ставки составляют 70 ₽ для `local` и 120 ₽ для `remote`. Допустимый вес от 1 до 30 000 г. Ошибочные параметры дают HTTP 400.

## Запуск

```sh
mvn -B --no-transfer-progress verify
java -jar target/parcel-rate.jar
```

Команда `bash tests/e2e.sh http://127.0.0.1:8080` проверяет API запущенного сервиса.

## CI/CD

1. Изменения в `main` запускают модульные тесты, SAST Semgrep, SCA Trivy по Maven SBOM и поиск секретов Gitleaks. Логи и JUnit XML сохраняются в артефактах.
2. После успешных проверок GitHub Actions собирает образ для Linux ARM64, запускает контейнер и проверяет API. Тот же образ публикуется в GHCR с тегом `sha-<commit>`.
3. При доступной учебной VM этап поставки получает digest образа и запускает Ansible с отдельного runner. На сервере проверяются расчёт цены и отказ на неверный вес. Второй запуск playbook проверяет `changed=0`.

Для поставки нужны Linux ARM64 с Docker Engine, SSH-доступ с runner и коллекция из `deploy/requirements.yml`. Настройте `DEPLOY_HOST`, `DEPLOY_USER`, `DEPLOY_SSH_KEY`, `DEPLOY_KNOWN_HOSTS` в GitHub Actions Secrets и включите переменную `DEPLOY_READY` после запуска одноразового runner с меткой `sf-ci-capstone`. Сервис слушает порт 8080 на loopback сервера.
