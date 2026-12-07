# IceTpsList

Плагин для серверов Paper и Folia (Java 21), который оценивает текущий TPS сервера по настраиваемым порогам (например, `Отлично`, `Нормально`, `Плохо`, `Критично`), выводит подробную сводку производительности, отправляет оповещения администраторам при просадках и предоставляет плейсхолдеры для PlaceholderAPI.

## Возможности

- Гибкая система порогов TPS в `config.yml` и настраиваемые названия статусов в `messages.yml`
- Команда `/icetps` со сводкой по TPS (1м / 5м / 15м), MSPT и онлайну
- Автоматические оповещения в чат, Actionbar и звуком при падении TPS до критических значений с настраиваемым кулдауном
- Опциональное отображение TPS и MSPT в Tab-листе (`tab-list.enabled`)
- Полная поддержка **Folia** (`folia-supported: true`) и региональных планировщиков
- Опциональная интеграция с **PlaceholderAPI**
- Перезагрузка конфигурации без перезапуска сервера (`/icetps reload`)

## Установка

1. Скачайте готовый `.jar` файл плагина из раздела [Releases](https://github.com/pluginsfix/IceTpsList/releases).
2. Поместите файл в папку `plugins/` вашего сервера (Paper 1.21+ или Folia).
3. Перезапустите сервер.
4. При необходимости настройте пороги и сообщения в `plugins/IceTpsList/config.yml` и `plugins/IceTpsList/messages.yml` и выполните `/icetps reload`.

## Команды

| Команда | Алиасы | Описание | Право |
|---|---|---|---|
| `/icetps` | `/tpslist`, `/itps` | Показать статус и список TPS сервера | `icetpslist.use` |
| `/icetps help` | — | Показать справку по командам | `icetpslist.use` |
| `/icetps reload` | — | Перезагрузить `config.yml` и `messages.yml` | `icetpslist.admin` |

## Права (Permissions)

- `icetpslist.use` — доступ к просмотру TPS через `/icetps` и `/icetps help` (по умолчанию: `op`)
- `icetpslist.notify` — получение автоматических оповещений о падении TPS (по умолчанию: `op`)
- `icetpslist.admin` — доступ к перезагрузке конфигурации `/icetps reload` (по умолчанию: `op`)

## Плейсхолдеры (PlaceholderAPI)

| Плейсхолдер | Описание |
|---|---|
| `%icetpslist_status%` | Текущий статус TPS за 1 минуту с форматированием |
| `%icetpslist_status_1m%` | Статус TPS за 1 минуту с форматированием |
| `%icetpslist_status_5m%` | Статус TPS за 5 минут с форматированием |
| `%icetpslist_status_15m%` | Статус TPS за 15 минут с форматированием |
| `%icetpslist_status_raw_1m%` | Ключ статуса за 1 минуту (`excellent`, `normal`, `low`, `critical`) |
| `%icetpslist_status_raw_5m%` | Ключ статуса за 5 минут |
| `%icetpslist_status_raw_15m%` | Ключ статуса за 15 минут |
| `%icetpslist_tps_1m%` | Значение TPS за 1 минуту |
| `%icetpslist_tps_5m%` | Значение TPS за 5 минут |
| `%icetpslist_tps_15m%` | Значение TPS за 15 минут |
| `%icetpslist_mspt%` | Среднее время тика (MSPT) |
