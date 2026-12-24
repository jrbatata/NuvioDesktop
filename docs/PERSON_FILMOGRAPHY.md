# Elenco → filmografia (ator / diretor / roteirista)

## Comportamento

1. Toque em qualquer rosto do **Elenco** (ou diretor listado quando o addon não manda elenco completo).
2. O app abre a ficha da pessoa no TMDB com trilhos **Populares**, **Recentes**, **Em breve** (filmes e séries onde participou — ex.: Hailee Steinfeld → *Pitch Perfect*, *Sinners*, etc.).
3. Se o addon não enviar `tmdbId`, o módulo **`persondiscovery`** busca em `search/person` e escolhe o melhor candidato (mesma ideia do BestCine-TV `pessoa.c`).

## Requisitos

- **TMDB ativo** em Ajustes, com chave de API.
- Em TMDB, **Créditos / elenco** ligado (`useCredits`) melhora os ids no elenco sem busca extra.

## Código

| Peça | Caminho |
|------|---------|
| Resolver + ranking | `composeApp/.../persondiscovery/CastPersonResolver.kt` |
| Navegação + toast | `composeApp/.../persondiscovery/CastPersonNavigation.kt` |
| Tela de filmografia | `PersonDetailScreen.kt` + `TmdbMetadataService.fetchPersonDetail` |

## Voltar à lista manual de streams

Ver `docs/SMART_AUTOPLAY.md`.