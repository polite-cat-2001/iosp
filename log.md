# log.md — хронология проекта

Append-only журнал по методу Карпатого (LLM Wiki): **что произошло и когда** — вехи, деплои,
опровергнутые гипотезы, решения. Дополняет вики: `docs/wiki/` отвечает на «как устроено сейчас»,
лог — на «как мы сюда пришли». Записи только добавляются в конец, никогда не редактируются и не
удаляются (опечатки — новой записью-поправкой).

Формат записи (парсится unix-утилитами, `grep "^## \[" log.md | tail -5` — последние 5 событий):

```
## [YYYY-MM-DD] тип | краткое описание
```

Типы: `feat` (новая механика), `fix`, `deploy` (выкатка), `docs`, `decision` (выбор направления,
отказ от идеи), `lint` (сверка вики/констант), `session` (итог рабочей сессии, если не покрыт
другими типами).

<!-- Проектные типы дописывать сюда же: например `train` (обучение моделей), `field` (полевой
     тест), `migrate`. -->

---

## [2026-11-30] decision | база — LineageOS под Pixel 9 (`tokay`)

Чистый AOSP потребовал бы ручного bring-up `tokay` (ядро, HAL, блобы), GrapheneOS не поддерживает
форки и переписан под безопасность. LineageOS даёт готовое device tree и официальную поддержку
Pixel 9. Детали — `docs/wiki/lineageos-base.md`.

## [2026-11-30] decision | лаунчер — форк Trebuchet, «Настройки» — свой app

Рекасты и жесты живут в Launcher3/Quickstep, поэтому лаунчер строится на форке Trebuchet. AOSP
Settings переписывать дороже, чем сделать своё приложение с iOS-структурой; новые настройки
апстрима отслеживает parity-скрипт. Детали — `docs/wiki/launcher.md`, `docs/wiki/settings-app.md`.

## [2026-11-30] decision | ассеты только свои, glass — AGSL с fallback

Иконки, шрифты и обои рисуются в проекте: ассеты Apple означают takedown публичного репозитория.
Liquid Glass считается AGSL-шейдером (API 33+) с откатом на `RenderEffect` и статичный фон.
Детали — `docs/wiki/liquid-glass.md`.

## [2026-11-30] decision | тесты — эмулятор, затем б/у Pixel; Pixel 9 последним

Дневной Pixel 9 не прошивается до стабильной версии: вспышка ломает Play Integrity и банковские
приложения. Сначала эмулятор, затем дешёвый б/у Pixel для реального железа.

## [2026-11-30] docs | init-better: создание, core 0.14.1

`AGENTS.md` с командными блоками, `docs/wiki/` (`architecture`, `lineageos-base`, `launcher`,
`settings-app`, `liquid-glass`, `constants`, `open-questions`, `glossary`), `log.md`, плагин хуков
вики, `CONTEXT.md`-указатель.

## [2026-11-30] feat | лаборатория лаунчера: сетка, док и сквирклы на Compose

`apps/launcher-lab`: сетка иконок установленных приложений, док, iOS-сквирклы и блик. Проверено на
эмуляторе Pixel 10 Pro XL (Android 17). Настоящий форк Launcher3 собирается только в дереве
LineageOS — лаборатория его не заменяет.

## [2026-11-30] deploy | публичный репозиторий polite-cat-2001/iosp

Запушены `main`, `chore/init-better` и `feat/launcher-lab`, добавлен `origin`. В репозиторий
положены Apache-2.0 и README.

## [2026-11-30] docs | подключена цепочка matt-pocock: GitHub Issues, triage, domain

`docs/agents/` (`issue-tracker`, `triage-labels`, `domain`), блок `## Agent skills` в `AGENTS.md`,
пять меток triage в GitHub Issues.
