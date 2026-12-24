# Rail de plataformas (sidebar desktop)

Atalhos no **sidebar** (Aparência → Navegação desktop → **Sidebar**) para:

- Disney+
- HBO Max
- Netflix
- Prime Video
- Paramount+
- Telecine

## Comportamento

1. **Catálogo TMDB** — fileiras de filmes e séries disponíveis no provedor na região (padrão **BR** quando o idioma TMDB é `pt*`).
2. **Addons** — no topo do hub, botões para catálogos de addon cuja linha ou nome do addon contém palavras-chave da plataforma (ex.: “Netflix” no nome do catálogo).
3. **Reprodução** — ao abrir um título, o fluxo é o do Nuvio normal (addons/plugins + smart autoplay se ativo).

## Requisitos

- TMDB ligado em **Ajustes** com chave de API.
- Addons com catálogos próprios da plataforma aparecem automaticamente; não é necessário manifest BestCine.

## IDs TMDB (região BR)

| Plataforma    | Provider ID |
|---------------|-------------|
| Netflix       | 8           |
| Prime Video   | 119         |
| Disney+       | 337         |
| HBO Max       | 384         |
| Paramount+    | 531         |
| Telecine Play | 227         |

Ajuste em `StreamingPlatformDefinitions.kt` se a TMDB mudar ids na sua região.