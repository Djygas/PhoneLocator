# PhoneLocator

📱 Android-приложение для определения местоположения по номеру телефона.

## Возможности

- 🔍 **Поиск по номеру телефона** — введите номер и получите примерное местоположение
- 🗺️ **Карта Google Maps** — отображение результата на интерактивной карте
- 📡 **Определение оператора** — автоматическое определение оператора связи по префиксу номера
- 🌍 **Геолокация по коду региона** — примерные координаты для российских регионов
- 📋 **История поиска** — сохранение последних запросов с возможностью повторного поиска
- 📤 **Поделиться/Копировать** — экспорт результатов поиска
- 🎯 **Моё местоположение** — определение текущей позиции устройства

## Технологии

| Компонент | Технология |
|-----------|-----------|
| Язык | Kotlin |
| UI | XML + Material Design 3 |
| Архитектура | MVVM |
| Асинхронность | Kotlin Coroutines |
| Сеть | Retrofit 2 + OkHttp |
| Карты | Google Maps SDK |
| Мин. Android | API 24 (Android 7.0) |
| Целевой Android | API 34 (Android 14) |

## Структура проекта

```
PhoneLocatorApp/
├── app/
│   ├── src/main/
│   │   ├── java/com/example/phonelocator/
│   │   │   ├── MainActivity.kt          # Главный экран
│   │   │   ├── models/
│   │   │   │   └── PhoneLocation.kt     # Модели данных
│   │   │   ├── services/
│   │   │   │   ├── LocationService.kt   # Сервис геолокации
│   │   │   │   └── HlrApiService.kt     # API для HLR-запросов
│   │   │   ├── adapters/
│   │   │   │   └── LocationHistoryAdapter.kt  # Адаптер истории
│   │   │   └── utils/
│   │   │       └── PhoneFormatter.kt    # Утилиты форматирования
│   │   ├── res/
│   │   │   ├── layout/
│   │   │   │   └── activity_main.xml    # Главный layout
│   │   │   ├── values/
│   │   │   │   ├── strings.xml          # Строки
│   │   │   │   ├── colors.xml           # Цвета
│   │   │   │   └── themes.xml           # Стили
│   │   │   ├── menu/
│   │   │   │   └── main_menu.xml        # Меню
│   │   │   └── xml/
│   │   │       └── profile.xml          # Профиль
│   │   └── AndroidManifest.xml          # Манифест
│   └── build.gradle.kts                 # Сборка приложения
├── build.gradle.kts                     # Корневая сборка
├── settings.gradle.kts                  # Настройки проекта
├── gradle.properties                    # Свойства Gradle
└── README.md                            # Документация
```

## Сборка

### Требования
- Android Studio Hedgehog (2023.1.1) или новее
- JDK 17
- Android SDK 34

### Команды

```bash
# Debug сборка
./gradlew assembleDebug

# Release сборка (подписанный APK)
./gradlew assembleRelease

# Установить на устройство
./gradlew installDebug
```

## Разрешения

| Разрешение | Назначение |
|-----------|-----------|
| `ACCESS_FINE_LOCATION` | Точная геолокация устройства |
| `ACCESS_COARSE_LOCATION` | Приблизительная геолокация |
| `INTERNET` | Запросы к API |
| `ACCESS_NETWORK_STATE` | Проверка доступности сети |

## Лицензия

MIT License