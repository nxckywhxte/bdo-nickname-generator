# BDO Nickname Generator

Desktop-приложение для генерации ников персонажей, лошадей и питомцев в игре Black Desert Online.

## Требования

- Java 25 LTS
- Gradle 9.x

## Генерация Gradle Wrapper

Выполнить:

```powershell
gradle wrapper
```

или явно:

```powershell
gradle wrapper --gradle-version 9.3.0 --distribution-type all
```

## Сборка

```powershell
.\gradlew.bat build
```

## Запуск

```powershell
.\gradlew.bat run
```

## Проверки качества

```powershell
.\gradlew.bat quality
```

## Отчеты

После сборки отчеты находятся в:

- Checkstyle: build/reports/checkstyle/
- PMD: build/reports/pmd/
- SpotBugs: build/reports/spotbugs/
- JaCoCo: build/reports/jacoco/test/html/

