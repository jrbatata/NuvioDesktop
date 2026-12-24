# Play direto (sem tela de fontes)

## No fork (este repo)

1. Compile no seu PC: `./gradlew :composeApp:run` (Windows: `.\gradlew.bat :composeApp:run`).
2. **Reproduzir T1 E1** → loading → player (sem grade FSHD / Vidlink / Castle).
3. Padrão: **Escolha inteligente de qualidade** em Configurações → Reprodução → reprodução automática de stream.

## Se ainda abre a lista

O Nuvio que você já usa pode ter **Manual** salvo nas preferências:

- Configurações → Reprodução → **Escolha inteligente de qualidade** (ou "Smart quality pick").
- Ative **Usar a próxima fonte em caso de falha** para tentar Castle se FSHD cair.

## Escolher fonte à mão

Com auto-play ativo, o detalhe do título costuma mostrar **Escolher fonte** / play manual no menu (long-press ou submenu do botão Reproduzir).

## Heurística (SMART)

Prioridade aproximada: 1080p/4K > 720p > 480p/360p; bônus por tamanho de arquivo informado; penalidade para cam/ts/screener.

Ajuste fino em `composeApp/src/commonMain/kotlin/com/nuvio/app/features/streams/StreamSmartRanker.kt`.

Com idioma TMDB em português (`pt*`), o modo **SMART** prioriza releases com **dublado PT** no título/descrição (ex.: “Dublado”, “PT-BR”) e penaliza só legenda ou áudio inglês explícito.