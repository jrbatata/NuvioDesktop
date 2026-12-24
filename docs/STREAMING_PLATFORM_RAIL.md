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

## Onde aparece o rail

| Superfície | Comportamento |
|------------|----------------|
| Desktop + Sidebar | Ícones de plataforma na base do rail lateral |
| Tablet (barra superior) | Chips horizontais abaixo da barra de abas |
| Android TV / controle | Sidebar estilo desktop quando o foco por controle está ativo e a navegação está em **Sidebar**; chips na home em telefone |

## Home

Fileiras **“Netflix — continuar e destaques”** (e equivalentes) após **Continuar assistindo**:

- itens do CW filtrados por provedor TMDB (região BR quando idioma `pt*`);
- destaques populares da plataforma quando o CW é curto.

Posteres com ícone verde de **play** quando há addon/plugin compatível para aquele título (`canStream`).