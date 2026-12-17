# QuietFeed

App Android pessoal que bloqueia YouTube Shorts e Instagram Reels usando um `AccessibilityService`: ao detectar a tela de Shorts/Reels, dispara `GLOBAL_ACTION_BACK`.

- Pacote: `com.henriqueacf.quietfeed`
- minSdk 26 (Android 8.0), targetSdk 35, JDK (Java Development Kit) 17
- Kotlin + Jetpack Compose, preferências em `DataStore`

## Estrutura

- `service/BlockingService.kt` — serviço de acessibilidade; lê as preferências e dá `BACK` quando o `Detector` reconhece a tela
- `service/Detector.kt` — **lista de View IDs** de Shorts e Reels (ponto único de manutenção)
- `service/CooldownManager.kt` — evita `BACK` em cascata (1,5 s)
- `data/PrefsRepository.kt` — toggles (`enabled`, `blockYoutube`, `blockInstagram`, `onboarded`) e janela de horário
- `data/BlockLog.kt` — últimos 20 bloqueios em memória
- `data/StatsRepository.kt` — contadores persistidos (total e hoje por app)
- `data/Schedule.kt` — regra da janela de horário (inclui intervalo que cruza meia-noite)
- `ui/` — `MainScreen` (toggles + status), `OnboardingScreen`, `LogScreen`, `StatsScreen`, `ScheduleScreen`

## Build

Abra a pasta no Android Studio (Ladybug+) com JDK (Java Development Kit) 17 e rode a configuração `app` (ou `assembleDebug`), ou, com Gradle instalado, gere o wrapper uma vez e use:

```bash
gradle wrapper
./gradlew assembleDebug
./gradlew testDebugUnitTest
```

O SDK precisa ter o platform `android-35` instalado.

Instalar:

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

## Ativar o serviço via ADB (Android Debug Bridge)

```bash
adb shell settings put secure enabled_accessibility_services com.henriqueacf.quietfeed/com.henriqueacf.quietfeed.service.BlockingService
adb shell settings put secure accessibility_enabled 1
```

No uso normal, a tela de onboarding do app abre as Configurações de Acessibilidade e de bateria.

## Atualizar View IDs quando YouTube/Instagram mudarem a tela

1. Abra o Short/Reel no device e rode:

```bash
adb shell uiautomator dump /sdcard/ui.xml
adb pull /sdcard/ui.xml
```

2. Procure no XML o `resource-id` do container raiz da tela de Shorts/Reels (ex.: `com.google.android.youtube:id/reel_player_page_container`).
3. Adicione o ID em `SHORTS_IDS` ou `REELS_IDS` em `app/src/main/java/com/henriqueacf/quietfeed/service/Detector.kt`.
4. Rode `./gradlew testDebugUnitTest` e reinstale.

Se adicionar um app novo (ex.: TikTok), inclua o pacote em `accessibility_service_config.xml` (`packageNames`), em `BlockingService.kt` e em `Detector.kt`.

## Recursos além do bloqueio

- **Estatísticas**: total e bloqueios de hoje por app, persistidos em `DataStore` ("stats"); acesse pela tela principal.
- **Bloqueio por horário**: janela diária (início/fim por hora) na tela `bloqueio por horário`; fora do intervalo o serviço não age. Início igual ao fim deixa ativo o dia todo.

## Fora do escopo (backlog)

Prateleira de Shorts no feed, widget, outros apps, perfis.
