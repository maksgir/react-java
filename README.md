## Barsuk Music – аналитика рекомендаций

Стриминговая музыкальная платформа **«Barsuk Music»** (аналог Spotify).  
Проект решает две связанные задачи:
- **Лаба №1** – моделирование предметной области, генерация данных и сравнение трёх способов расчёта аналитики.
- **Лаба №2** – ускорение расчётов с помощью параллельных стримов, кастомного `Spliterator` и JMH.

---

## Структура модулей

```text
barsuk-music-dao-api/              # Доменные модели (чистые сущности)
  src/main/java/org/maksgir/dao/
    domain/                        # Классы сущностей
    enums/                         # Перечисления
    records/                       # Java records

barsuk-music-factory-api/          # Генерация тестовых данных
  src/main/java/org/maksgir/
    factory/                       # Фабрики сущностей
    generator/                     # Генераторы (template method)
    catalog/                       # Кэши и справочники

barsuk-music-analytics-service/    # Аналитика и бенчмарки
  src/main/java/org/maksgir/analytics/
    service/impl/                  # Реализации аналитических сервисов
    collector/                     # Собственные коллекторы + аккумуляторы
    spliterator/                   # Кастомный Spliterator
  src/test/java/org/maksgir/analytics/    # JUnit‑тесты для Лабы №1
  src/jmh/java/org/maksgir/bench/         # JMH‑бенчмарки для Лабы №2
```

---

## Лаба №1. Моделирование и сравнение трёх подходов

### 1. Предметная область и модели

**Массовая сущность (playback‑событие):**
- `PlaybackEvent` – сессия прослушивания пользователя  
  `src/main/java/org/maksgir/dao/domain/PlaybackEvent.java`
  - примитив: `int playbackDuration`
  - `String eventId`, `String location`
  - дата/время: `LocalDateTime sessionStart`, `sessionEnd`
  - `enum`: `DeviceType deviceType`
  - `record`: `UserPreferences`, `TrackMetadata` (через связанные сущности)
  - коллекция: `List<Track> relatedTracks`

**Вспомогательные сущности:**
- `Track` – трек, включая метаданные  
  `src/main/java/org/maksgir/dao/domain/Track.java`
- `User` – пользователь платформы  
  `src/main/java/org/maksgir/dao/domain/User.java`

**Records и enum’ы:**
- `UserPreferences` – предпочтения пользователя  
  `src/main/java/org/maksgir/dao/records/UserPreferences.java`
- `TrackMetadata` – метаданные трека  
  `src/main/java/org/maksgir/dao/records/TrackMetadata.java`
- Перечисления: `Genre`, `SubscriptionType`, `DeviceType`, `AudioQuality`, `Theme`  
  `src/main/java/org/maksgir/dao/enums/`

### 2. Генераторы объектов

**Фабрики и генераторы (template method):**
- Пользователи:
  - `AUserGenerator` (абстрактный шаблон)  
    `barsuk-music-factory-api/src/main/java/org/maksgir/generator/user/abs/AUserGenerator.java`
  - `UserFakerGenerator`, `UserStaticGenerator`  
    `.../generator/user/impl/`
- Треки:
  - `ATrackGenerator` (абстрактный шаблон)  
    `.../generator/track/abs/ATrackGenerator.java`
  - `TrackFakerGenerator`, `TrackGeneratorImpl`  
    `.../generator/track/impl/`
- Playback‑события:
  - `PlaybackEventGenerator` + реализация на основе каталогов треков и пользователей  
    `.../generator/playback/`

**Кэши и справочники (ленивая инициализация):**
- `UserCatalogStore` – пул пользователей (примерно 100)  
  `.../catalog/UserCatalogStore.java`
- `TrackCatalogStore` – пул треков  
  `.../catalog/TrackCatalogStore.java`

Все генераторы умеют создавать коллекции заданного размера (5 000, 50 000, 250 000) с валидными случайными данными.

### 3. Аналитические задачи Лабы №1

В проекте реализованы несколько бизнес‑метрик. Базовая (используется также в Лабе №2):

- **Эффективность рекомендательной системы**  
  Интерфейс:  
  `barsuk-music-analytics-service/src/main/java/org/maksgir/analytics/service/RecommendationEffectivenessAnalyzer.java`  
  **Результат:**  
  `Map<SubscriptionType, Double>` – доля треков, попавших в любимые жанры пользователя, по каждому типу подписки.

Дополнительные метрики (также реализованы тремя способами):
- **Интенсивность прослушивания по странам**  
  `Map<String, Double>` – среднее число треков в сессии на страну.
- **Жанровый почасовой heatmap**  
  `Map<Integer, Map<Genre, Long>>` – количество прослушиваний жанров по часам суток.

### 4. Три реализации расчёта статистики

Для каждой метрики реализованы три подхода:

- **Итерационный сервис** – обычные циклы `for` / `for-each`  
  Пример:  
  `.../service/impl/IterativeRecommendationAnalyzer.java`

- **Stream API с стандартными коллекторами**  
  Пример:  
  `.../service/impl/StreamRecommendationAnalyzer.java`

- **Stream API с собственным коллектором**  
  - Коллектор: `RecommendationEffectivenessCollector`  
    `.../collector/RecommendationEffectivenessCollector.java`
  - Аккумулятор: `EffectivenessAccumulator`  
    `.../collector/EffectivenessAccumulator.java`
  - Сервис:  
    `.../service/impl/CustomStreamRecommendationAnalyzer.java`

### 5. Измерение производительности (Лаба №1)

Для Лабы №1 время выполнения измеряется через `System.currentTimeMillis()` / `Instant` внутри JUnit‑тестов:

- Сравнение трёх реализаций анализатора рекомендаций:  
  `barsuk-music-analytics-service/src/test/java/org/maksgir/analytics/PerformanceComparisonTest.java`  
  (создаёт выборки на 5 000, 50 000 и 250 000 `PlaybackEvent`, замеряет время, сверяет, что результаты всех трёх реализаций совпадают).

---

## Лаба №2. Параллельные стримы, Spliterator и JMH

В Лабе №2 мы фокусируемся **только на метрике эффективности рекомендаций** и исследуем производительность при последовательной и параллельной обработке.

### 1. Искусственная задержка

В треке добавлен метод с задержкой:
- `Track#getGenre(long delayMs)`  
  `barsuk-music-dao-api/src/main/java/org/maksgir/dao/domain/Track.java`

Метод имитирует задержку (например, обращение к базе данных) через `Thread.sleep(delayMs)` и используется в специальных версиях коллектора.

### 2. Переход на параллельные стримы и потокобезопасные структуры

Базовый кастомный коллектор:
- `RecommendationEffectivenessCollector`  
  `barsuk-music-analytics-service/src/main/java/org/maksgir/analytics/collector/RecommendationEffectivenessCollector.java`
  - использует `ConcurrentHashMap` и характеристики `CONCURRENT`, `UNORDERED`
  - корректно работает как с последовательными, так и с параллельными стримами.

Вариант с задержкой:
- `RecommendationEffectivenessCollectorWithDelay`  
  `.../collector/RecommendationEffectivenessCollectorWithDelay.java`  
  – тот же алгоритм, но жанр берётся через `track.getGenre(delayMs)`.

Сервисы для разных вариантов стримов:
- **Кастомный последовательный стрим без задержки**  
  `CustomStreamRecommendationAnalyzer`  
  `.../service/impl/CustomStreamRecommendationAnalyzer.java`
- **Кастомный последовательный стрим с задержкой**  
  `CustomStreamWithDelayRecommendationAnalyzer`  
  `.../service/impl/CustomStreamWithDelayRecommendationAnalyzer.java`
- **Кастомный parallel stream без задержки**  
  `CustomParallelStreamRecommendationAnalyzer`  
  `.../service/impl/CustomParallelStreamRecommendationAnalyzer.java`
- **Кастомный parallel stream с задержкой**  
  `CustomParallelStreamWithDelayRecommendationAnalyzer`  
  `.../service/impl/CustomParallelStreamWithDelayRecommendationAnalyzer.java`

### 3. Собственный Spliterator

Для оптимизации работы параллельного стрима реализован Spliterator:

- `PlaybackEventSpliterator`  
  `barsuk-music-analytics-service/src/main/java/org/maksgir/analytics/spliterator/PlaybackEventSpliterator.java`
  - делит список `PlaybackEvent` на крупные батчи (`MIN_SPLIT_BATCH`) для более предсказуемой загрузки потоков.

Анализаторы, использующие Spliterator:
- **Parallel stream со Spliterator без задержки**  
  `CustomParallelStreamWithSpliteratorRecommendationAnalyzer`  
  `.../service/impl/CustomParallelStreamWithSpliteratorRecommendationAnalyzer.java`
- **Parallel stream со Spliterator c задержкой**  
  `CustomParallelStreamWithSpliteratorAndDelayRecommendationAnalyzer`  
  `.../service/impl/CustomParallelStreamWithSpliteratorAndDelayRecommendationAnalyzer.java`

### 4. JMH‑бенчмарки

Все измерения производительности Лабы №2 выполняются через **JMH**:

- Класс бенчмарков:  
  `barsuk-music-analytics-service/src/jmh/java/org/maksgir/bench/RecommendationJmhBench.java`

В бенчмарке задаются параметры:
- `@Param({"5000", "50000", "250000"}) int size` – размер выборки `PlaybackEvent`.
- `@Param({"0", "1"}) long delayMs` – задержка в `getGenre` (0 мс и 1 мс).

Реализованы 6 сценариев (каждый – отдельный `@Benchmark`‑метод):

1. **Кастомный stream без задержки**
2. **Кастомный stream с задержкой**
3. **Кастомный parallel stream без задержки**
4. **Кастомный parallel stream с задержкой**
5. **Кастомный parallel stream со Spliterator без задержки**
6. **Кастомный parallel stream со Spliterator с задержкой**

JMH считает среднее время выполнения (Mode.AverageTime, миллисекунды) с прогревом и несколькими измерениями, что позволяет:
- сравнить последовательные и параллельные реализации;
- найти размер коллекции, при котором скорости последовательной и параллельной обработки выравниваются, как для случая с задержкой, так и без неё.

**Как JMH добавлен в проект:**
- Зависимости в `barsuk-music-analytics-service/pom.xml`: `jmh-core` (рантайм) и `jmh-generator-annprocess` (аннотации, `provided`).
- Исходники бенчмарков лежат в **отдельной** папке `src/jmh/java` (а не в `src/main/java`), чтобы не смешивать продакшен‑код и бенчмарки. Эта папка подключается к компиляции через **build-helper-maven-plugin** (дополнительный source root) — тогда при `mvn compile` классы из `src/jmh/java` компилируются с тем же classpath, что и `src/main/java`, и видят все зависимости модуля (в т.ч. `barsuk-music-factory-api`).
- Запуск: собирается fat‑JAR плагином **maven-shade-plugin** с точкой входа `org.openjdk.jmh.Main`; бенчмарки запускаются командой `java -jar target/benchmarks.jar`.

---

## Как запустить

### Сборка проекта

```bash
mvn clean install
```

### Запуск JUnit‑тестов (Лаба №1)

```bash
cd barsuk-music-analytics-service
mvn test
```

### Запуск JMH‑бенчмарков (Лаба №2)

Сборка fat‑JAR с JMH (через `maven-shade-plugin` в модуле `barsuk-music-analytics-service`), затем:

```bash
cd barsuk-music-analytics-service
mvn clean package
java -jar target/benchmarks.jar
```

Можно фильтровать конкретные бенчмарки по имени, например:

```bash
java -jar target/benchmarks.jar RecommendationJmhBench
```
