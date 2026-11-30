# MovieTracker

![Android CI](https://github.com/Ivan-Ivanov05/MobileApps2025-2401321051/actions/workflows/android.yml/badge.svg)

**Автор:** Иван Иванов · **ФН:** 2401321051
**Дисциплина:** Мобилни приложения (гл. ас. д-р Георги Пашев)
**Репо:** `MobileApps2025-2401321051`

---

## 1. Идея

MovieTracker е личен дневник за филми. Потребителят търси филми в онлайн каталог,
добавя ги в списък **„За гледане“**, а след като ги изгледа – ги маркира като **„Гледани“**,
поставя оценка (1–5 звезди) и лична бележка. Всеки филм може да бъде споделен с приятели.

## 2. Как работи

1. **Моят списък** (начален екран) – показва всички записани филми от локалната Room база.
   Филтрира се с чипове *Всички / За гледане / Гледани*.
   - бутон ✓ върху картата сменя статуса (За гледане ⇄ Гледан);
   - swipe наляво/надясно изтрива филма, с възможност за **Отмени** (Snackbar);
   - поле **„Търси в списъка“** филтрира по заглавие, а менюто **Сортиране** подрежда по
     последна промяна, заглавие или оценка;
   - над списъка има статистика: *общо / гледани / средна оценка*.
2. **Добави филм** (бутон „+“) – форма за ръчно добавяне: заглавие, година, жанр, описание,
   статус, оценка и бележка. Полетата се валидират (задължително заглавие, година 1888–2100).
   Ако има **незапазени промени** и потребителят натисне „Назад“, се показва потвърждение
   *Продължи / Изхвърли*.
3. **Детайли** (тап върху филм) – постер, описание, оценка и бележка + бутони
   **Редактирай**, **Сподели** и **Изтрий** (с потвърждение).
4. **Търсене** – при писане (debounce 400 ms) приложението прави REST заявка към
   iTunes Search API, показва резултатите с постери и с бутон „+“ ги добавя в списъка.
   Дубликати не се допускат. Обработени са състоянията *зареждане / празно / няма интернет / грешка*.
   Ако филтърът `media=movie` на Apple не върне нищо (известен проблем на API-то), приложението
   прави резервно търсене без филтър и показва само пълнометражните филми (`kind = feature-movie`).
5. **Сподели** – Share Intent (`ACTION_SEND`) изпраща форматиран текст за филма
   към Viber, Messenger, Gmail и др.
6. Данните се пазят в SQLite (Room) и **остават след рестарт** на приложението.
7. **Светла и тъмна тема** (Material 3 DayNight) – по подразбиране следва системата, а от менюто
   **Тема** може да се избере *Като системата / Светла / Тъмна*. Изборът се пази и след рестарт.

| Изискване | Реализация |
|---|---|
| ≥ 2 екрана + навигация | 4 фрагмента, Navigation Component + BottomNavigationView |
| UI | Material 3, light/dark тема |
| Локална БД | Room (`movies` таблица) |
| CRUD | Create (форма/търсене), Read (списък/детайли), Update (редакция, статус), Delete (swipe, бутон) |
| Допълнителна функционалност | REST (Retrofit + iTunes Search API), Share Intent, сортиране, търсене в списъка, статистика, избор на тема |
| Архитектура | MVVM + Repository + DI (AppContainer) |
| Тестове | 67 unit теста (JUnit + coroutines-test) + UI тест (Espresso) |
| Качество на кода | Android Lint + JaCoCo покритие в GitHub Actions |

## 3. Архитектура

```
UI (Fragments + ViewBinding)
   │  наблюдава StateFlow, праща действия
   ▼
ViewModel (MyList / Search / Edit / Details)
   │  извиква
   ▼
MovieRepository (interface)  ◄── DefaultMovieRepository
   │                                  │
   ├── MovieDao (Room / SQLite)       └── MovieApi (Retrofit / REST)
```

- **MVVM** – всеки екран има ViewModel, който държи UI състоянието в `StateFlow`
  и оцелява при завъртане на екрана (configuration change).
- **Repository** – единствен източник на данни; скрива дали те идват от Room или от мрежата.
- **Dependency Injection** – `AppContainer` (manual DI) създава Retrofit, Room и Repository
  веднъж в `MovieTrackerApp`; `AppViewModelProvider.Factory` ги инжектира в ViewModel-ите
  чрез конструктора. Така в тестовете се подават fake имплементации.
- **Coroutines + Flow** – Room връща `Flow`, затова списъкът се обновява автоматично.

```
app/src/main/java/bg/uni_plovdiv/fmi/movietracker/
├── MovieTrackerApp.kt
├── di/AppContainer.kt
├── data/
│   ├── local/   Movie (Entity), MovieDao, AppDatabase
│   ├── remote/  MovieApi, DTO + mapper
│   ├── repository/ MovieRepository, DefaultMovieRepository
│   └── settings/ ThemePreferences (SharedPreferences)
├── domain/      MovieStatus, SearchResult, MovieValidator, ShareTextBuilder,
│                MovieQuery, MovieSorter, SortOrder, MovieStats, ThemeMode
└── ui/          MainActivity, list/, search/, edit/, details/, common/
```

## 4. Потребителски поток

```
Старт → Моят списък ──(+)──► Добави филм ──Запази──► Моят списък
            │  ▲
            │  └──────────── Редактирай ◄── Детайли ──► Сподели (Share Intent)
            └──(тап)────────────────────────►    └────► Изтрий
Долно меню → Търсене ──(пиши)──► резултати ──(+)──► добавен в „За гледане“
```

## 5. Стъпки за стартиране

1. Клонирай репото: `git clone https://github.com/<user>/MobileApps2025-2401321051.git`
2. Отвори папката в **Android Studio** (последна стабилна версия) и изчакай Gradle Sync.
3. Избери емулатор или устройство с **Android 7.0 (API 24)** или по-нов.
4. Натисни **Run ▶**.
5. Тестове – виж секция „Тестове и покритие“ по-долу.
6. Release APK: `./gradlew assembleRelease` → `app/build/outputs/apk/release/app-release.apk`

> Не е нужен API ключ – iTunes Search API е публичен. Търсенето изисква интернет.

## 6. Тестове и покритие

| Вид | Брой | Какво покрива | Команда |
|---|---|---|---|
| Unit (JUnit + coroutines-test) | 67 | ViewModel-и (списък, търсене, форма, детайли), Repository, валидация, mapper, сортиране, търсене, статистика, тема, Share текст | `./gradlew testDebugUnitTest` |
| UI (Espresso) | 2 | Основният сценарий: добавяне на филм → вижда се в списъка | `./gradlew connectedDebugAndroidTest` |
| Room (instrumented) | 1 | CRUD върху реална in-memory база | `./gradlew connectedDebugAndroidTest` |

- **Покритие (JaCoCo):** `./gradlew createDebugUnitTestCoverageReport` →
  `app/build/reports/coverage/test/debug/index.html`
- **Android Lint:** `./gradlew lintDebug` → `app/build/reports/lint-results-debug.html`
  (грешките спират билда – `abortOnError = true`).
- **CI:** при всеки push GitHub Actions пуска unit тестовете, генерира отчета за покритие, пуска
  Android Lint и билдва APK (`.github/workflows/android.yml`). Отчетите се качват като artifact „reports“.
- В unit тестовете се ползват fake имплементации (`FakeMovieDao`, `FakeMovieApi`) – възможно е, защото
  Repository и API-то се подават през конструктора (DI).

## 7. Тестови акаунти

Не са нужни – приложението не използва вход/регистрация. Данните се пазят локално на устройството.

## 8. Скрийншотове

| Моят списък | Търсене | Детайли | Форма | Тъмна тема |
|---|---|---|---|---|
| ![list](screenshots/list.png) | ![search](screenshots/search.png) | ![details](screenshots/details.png) | ![edit](screenshots/edit.png) | ![dark](screenshots/dark.png) |

## 9. APK

Готовият файл е в [`/apk/app-release.apk`](apk/app-release.apk) (подписан, ~6 MB).
Инсталиране: копирай го на телефона и го отвори (разреши „Инсталиране от неизвестни източници“).
