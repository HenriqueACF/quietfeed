# QuietFeed

**Versão 1.1.0** — que interrompe o consumo de vídeos curtos: YouTube Shorts e Instagram Reels. Um `AccessibilityService` detecta a tela de Shorts/Reels e dispara `GLOBAL_ACTION_BACK` para tirar o usuário de lá.

## O que faz

- Bloqueia YouTube Shorts e Instagram Reels, com toggles separados por app e um bloqueio geral
- Onboarding com ativação do serviço de acessibilidade e da otimização de bateria
- Cooldown de 1,5 s entre bloqueios para evitar `BACK` em cascata
- Log em memória dos últimos 20 bloqueios (tela de log)
- Bloqueio por horário: janela diária início/fim; fora dela o serviço não age
- Estatísticas persistidas: total e bloqueios de hoje por app
- Limite diário do Instagram: mede o tempo em primeiro plano e manda para a tela inicial ao atingir o limite
- Quick Settings tile para ligar/desligar o serviço de acessibilidade em um toque (útil em bancos que recusam rodar com acessibilidade ativa)

## Stack e decisões

| Decisão | Escolha |
|---|---|
| Plataforma | Android exclusivamente |
| Linguagem e interface | Kotlin + Jetpack Compose |
| Mecanismo de bloqueio | `AccessibilityService` (sem root) |
| Detecção | View IDs visíveis em tela cheia; sem heurística de texto |
| Medição de uso | `UsageStatsManager` |
| Persistência | `DataStore` (Preferences) |
| Build | Gradle com scripts Kotlin (`.gradle.kts`), minSdk 26 (Android 8.0), targetSdk 35, JDK (Java Development Kit) 17+ |
| Módulos | Um módulo `app` |
| Pacote | `com.henriqueacf.quietfeed` |

Rejeitados: root, Shizuku, VPN (Virtual Private Network) local, clientes modificados (ReVanced/AeroInsta).

## Como funciona

```
BlockingService.onAccessibilityEvent(event)
  ├─ ignora pacotes fora de YouTube/Instagram
  ├─ lê Prefs (DataStore): ligado? cooldown? limite diário? horário?
  ├─ limite diário do Instagram estourado → GLOBAL_ACTION_HOME
  ├─ fora da janela de horário → ignora
  ├─ Detector: procura View ID de Shorts/Reels visível e cobrindo a tela
  └─ encontrou → cooldown.mark() + BlockLog + Stats + GLOBAL_ACTION_BACK
```

O `Detector` exige que o nó seja `isVisibleToUser` e ocupe pelo menos 50% da largura e 35% da altura da tela. Isso evita falsos positivos com views pré-carregadas fora da tela (o feed do Instagram carrega o pager de Reels) e com a prateleira de Shorts no feed do YouTube.

## Estrutura

```
app/src/main/
├── AndroidManifest.xml
├── java/com/henriqueacf/quietfeed/
│   ├── MainActivity.kt
│   ├── ui/
│   │   ├── Theme.kt            ← paleta claro/escuro e tipografia
│   │   ├── Components.kt       ← cards, badges, cabeçalho
│   │   ├── MainScreen.kt
│   │   ├── OnboardingScreen.kt
│   │   ├── LogScreen.kt
│   │   ├── StatsScreen.kt
│   │   ├── ScheduleScreen.kt
│   │   └── LimitScreen.kt
│   ├── service/
│   │   ├── BlockingService.kt
│   │   ├── QuietFeedTileService.kt
│   │   ├── Detector.kt         ← View IDs de Shorts e Reels
│   │   ├── CooldownManager.kt
│   │   └── UsageTracker.kt
│   ├── data/
│   │   ├── PrefsRepository.kt
│   │   ├── BlockLog.kt
│   │   ├── StatsRepository.kt
│   │   └── Schedule.kt
│   └── util/
│       └── AccessibilityUtils.kt
└── res/
    ├── xml/accessibility_service_config.xml
    ├── drawable/ic_launcher_foreground.xml, ic_tile.xml
    ├── mipmap-anydpi-v26/ic_launcher.xml, ic_launcher_round.xml
    └── values/ e values-night/
app/src/test/                    ← testes unitários (JVM)
```

## Build e instalação

Pré-requisitos: Android Studio recente (ou JDK 17+ com o Gradle wrapper incluído), Android SDK (Software Development Kit) com o platform `android-35` e build-tools instalados.

```bash
./gradlew assembleDebug
./gradlew testDebugUnitTest
```

Instalar no aparelho conectado:

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Se `adb` (Android Debug Bridge) não estiver no `PATH`, use `~/Android/Sdk/platform-tools/adb`.

## Ativar no aparelho

1. Abra o QuietFeed e conclua o onboarding: ative o serviço em Acessibilidade e desative a otimização de bateria.
2. Alternativa para ativar o serviço via ADB (Android Debug Bridge):

```bash
adb shell settings put secure enabled_accessibility_services com.henriqueacf.quietfeed/com.henriqueacf.quietfeed.service.BlockingService
adb shell settings put secure accessibility_enabled 1
```

3. Para o limite diário do Instagram, conceda "Acesso ao uso" (tela Limite diário → Abrir Acesso ao uso), ou:

```bash
adb shell appops set com.henriqueacf.quietfeed GET_USAGE_STATS allow
```

4. Para o Quick Settings tile, adicione o tile "QuietFeed" na barra de configurações rápidas. Para ele alternar o serviço sem abrir as Configurações, conceda a permissão de desenvolvimento uma vez:

```bash
adb shell pm grant com.henriqueacf.quietfeed android.permission.WRITE_SECURE_SETTINGS
```

Sem essa concessão, o tile apenas abre as Configurações de Acessibilidade.

## Atualizar View IDs quando YouTube/Instagram mudarem a tela

1. Com o bloqueio desligado, abra a tela no aparelho e rode:

```bash
adb shell uiautomator dump /sdcard/ui.xml
adb pull /sdcard/ui.xml
```

2. Procure no XML o `resource-id` do container raiz da tela (ex.: `com.google.android.youtube:id/reel_player_page_container`). Compare o dump do feed com o dump do Short/Reel para escolher um ID que só exista na tela de vídeo curto.
3. Adicione o ID em `SHORTS_IDS` ou `REELS_IDS` em `app/src/main/java/com/henriqueacf/quietfeed/service/Detector.kt`.
4. Rode `./gradlew testDebugUnitTest`, reinstale e confirme que o feed não fecha e o Short/Reel fecha.

Se adicionar outro app (ex.: TikTok), inclua o pacote em `res/xml/accessibility_service_config.xml` (`packageNames`), em `BlockingService.kt` e em `Detector.kt`.

## Testes

Automáticos (JVM, `./gradlew testDebugUnitTest` — 22 testes):

- `DetectorTest` (5): IDs de Shorts/Reels e regra de cobertura da tela
- `ScheduleTest` (5): janela normal, bordas, cruzamento de meia-noite, início igual ao fim
- `StatsRepositoryTest` (2): codificação e decodificação das contagens diárias
- `UsageTrackerTest` (5): soma de sessões em primeiro plano
- `AccessibilityUtilsTest` (5): atualização da lista de serviços de acessibilidade

Manuais, em aparelho real:

- YouTube: feed normal, Shorts, player normal, comentários, busca, perfil
- Instagram: feed, Reels, Stories, mensagens diretas, Explorar, perfil, comentários
- Casos de borda: Short vindo de notificação, voltar do Short para o feed, rotação de tela, link externo para Short/Reel, split-screen, tela bloqueada, limite diário após atingir o tempo, tile com o Nubank aberto

## Limitações e riscos

- YouTube e Instagram mudam View IDs com frequência; a detecção para de funcionar até o ID novo ser adicionado em `Detector.kt`.
- A detecção usa só View IDs (sem heurística de texto) para não expulsar o usuário de comentários e mensagens; se um app mudar de estrutura, o bloqueio simplesmente não dispara.
- Bancos como o Nubank verificam se existe serviço de acessibilidade ativo; use o tile para desligar o serviço antes de abrir o banco e religar depois.
- O tempo do limite diário vem do `UsageStatsManager`, que é uma estimativa do sistema e exige a permissão de Acesso ao uso.
- A escrita direta em `Settings.Secure` pelo tile pode ser ignorada por alguma versão do sistema do fabricante; nesse caso o tile não altera o serviço.
- Alguns fabricantes encerram serviços em segundo plano; o onboarding pede para desativar a otimização de bateria.
- O log guarda apenas os últimos 20 bloqueios em memória e zera quando o serviço reinicia; as estatísticas persistem.

## Fora do escopo (backlog)

Esconder a prateleira de Shorts no feed, widget de quick toggle, suporte a TikTok/Kwai, perfis de configuração.

## Referências

- AntiScroll — app Android open-source com o mesmo propósito
- Focsy — alternativa open-source
- Documentação oficial do `AccessibilityService` (developer.android.com)
