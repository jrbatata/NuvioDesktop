<!-- DESIGN SYSTEM -->
---
version: alpha
name: Kino Dark
description: "Interface escura, centrada no conteúdo, no estilo dos apps de TV da Apple. Fundo azul-acinzentado muito escuro, arte de ponta a ponta, texto sobre arte com contraste garantido por análise da imagem, botões em pílula e foco branco. A cor vem dos pôsteres e banners, não da moldura."
reference: "NuvioTV (Android TV, Compose for TV)"
appearance: dark-only

colors:
  background: "#0E1015"
  surface: "#1A1D24"          # cards, painéis, menus, modais, fundo elevado
  surface-variant: "#282C35"  # campos, chips
  divider: "#333333"
  overlay: "rgba(0,0,0,0.85)"
  player-overlay: "rgba(0,0,0,0.80)"
  scrim: "rgba(0,0,0,0.62)"
  image-scrim: "rgba(0,0,0,0.58)"
  text: "#FFFFFF"
  text-secondary: "#B3B3B3"
  text-tertiary: "#808080"
  text-disabled: "#4D4D4D"
  accent: "#F5F5F5"           # tema padrão (White)
  on-accent: "#111111"
  focus-ring: "#FFFFFF"
  focus-background: "#3A3A3C"
  success: "#4CAF50"
  error: "#CF6679"
  warning: "#FFB74D"
  info: "#29B6F6"
  rating: "#FFD700"
  badge-new-episode: "#1D4ED8"
  badge-new-season: "#B45309"
  badge-premiere: "#7C3AED"
  brand-trakt: "#ED1C24"
  brand-tmdb: "#01B4E4"
  brand-imdb: "#F5C518"

typography:
  fontFamily: "Inter, system-ui, sans-serif"   # DM Sans e Open Sans são opções do usuário
  displayLarge:   { size: 48, weight: 700, line: 56, tracking: -0.96 }
  displayMedium:  { size: 36, weight: 700, line: 44, tracking: -0.72 }
  headlineLarge:  { size: 28, weight: 600, line: 36, tracking: -0.56 }
  headlineMedium: { size: 24, weight: 600, line: 32, tracking: -0.36 }
  titleLarge:     { size: 20, weight: 500, line: 28, tracking: -0.2 }
  titleMedium:    { size: 16, weight: 500, line: 24, tracking: 0 }
  titleSmall:     { size: 14, weight: 500, line: 20, tracking: 0 }
  bodyLarge:      { size: 16, weight: 400, line: 24, tracking: 0 }
  bodyMedium:     { size: 14, weight: 400, line: 20, tracking: 0 }
  bodySmall:      { size: 12, weight: 400, line: 16, tracking: 0.1 }
  labelLarge:     { size: 14, weight: 500, line: 20, tracking: 0 }
  labelMedium:    { size: 12, weight: 500, line: 16, tracking: 0.1 }
  labelSmall:     { size: 10, weight: 500, line: 14, tracking: 0.2 }

spacing:
  scale: { hairline: 1, xxs: 2, xs: 4, sm: 8, md: 12, lg: 16, xl: 24, xxl: 32, xxxl: 48, huge: 56 }
  screen: { horizontal: 48, vertical: 24 }
  row: { startPadding: 52, itemGap: 12, rowGap: 24, headerBottom: 14 }

radius: { xxs: 2, xs: 4, sm: 8, md: 12, lg: 14, xl: 16, xxl: 20, panel: 28, pill: 999 }

stroke: { hairline: 1, focus: 2, progress: 4 }

elevation: { card: 2, focused: 8, menu: 8, dialog: 12, overlay: 16 }

sizes:
  icon: { xs: 14, sm: 18, md: 22, lg: 28, xl: 36 }
  button: { compact: 40, default: 52, large: 64, minWidth: 96 }
  poster: { width: 126, height: 189 }
  landscape: { width: 320, height: 180 }
  continueWatching: { width: 288, height: 162 }
  episode: { width: 320, height: 207 }
  avatar: { sm: 34, md: 48, lg: 82, xl: 112, profile: 126, profileCompact: 104 }

motion:
  duration: { quick: 125, fast: 180, medium: 350, overlay: 400, slow: 450, cardMorph: 420, heroSlide: 750, shimmer: 1200 }
  easing:
    standard: "cubic-bezier(0.4, 0, 0.2, 1)"
    morph: "cubic-bezier(0.32, 0.72, 0, 1)"
    emphasized: "cubic-bezier(0.2, 0, 0, 1)"
  heroAutoAdvance: 10000
  focusScale: 1.02
  pressedScale: 0.98
---

Medidas em `dp`/`sp` da TV, numa tela lógica de **960 × 540**. A seção 8 diz como levar para desktop e mobile.

## 1. Princípios

1. **O conteúdo dá a cor.** A moldura é neutra: branco, cinza e vidro escuro.
2. **Texto sobre arte nunca fica solto.** Nos cards, a base da arte ganha desfoque progressivo e sombra no tom da própria imagem. No destaque, a sombra tem só a força que o contraste pede. Nunca se desfoca um rosto.
3. **Foco é branco.** O item focado vira preenchimento branco com texto preto (botões e controles) ou ganha anel branco de 2 (cards).
4. **Pílula e círculo** para todo botão de ação. Reproduzir é sempre pílula.
5. **Sem caixa alta.** Nenhum texto em uppercase/all-caps.
6. **A navegação sai do caminho.** Na TV, o rail só aparece quando é chamado. No desktop não há rail: o menu do topo fica sempre visível, sobre a arte.

## 2. Cor

| Uso | Valor |
| --- | --- |
| Fundo da tela | `#0E1015` |
| Cards, painéis, menus, modais | `#1A1D24` |
| Campos e chips | `#282C35` |
| Texto principal / secundário / terciário | `#FFFFFF` / `#B3B3B3` / `#808080` |
| Anel de foco | `#FFFFFF` |
| Fundo de item de lista focado | `#3A3A3C` |

**Temas.** White é o padrão. Há também Crimson, Ocean, Violet, Emerald, Amber, Rose, temas de apoiador (Gold, Jade, Rose Gold, Arctic Blue, Graphite) e um personalizado. O tema troca o destaque, o anel de foco e o tom das superfícies. O modo AMOLED usa preto puro no fundo e, opcionalmente, nas superfícies.

**Telas de conta.** Fundo `#0E1015`, card `#1C1C1E`, campo `#2C2C2E`, texto secundário `#AEAEB2`, link `#2997FF`, preenchimento branco 18% (10% desabilitado), borda branca 12%.

**Fundo ambiente.** Na home e na página de detalhe, o fundo recebe as **cores** do banner como luz, sem nenhuma forma da imagem. Referência: `AmbientColors`.

- A imagem é dividida em 5 × 3 áreas; cada uma vira um ponto de luz puxado pelos pixels mais coloridos, com saturação × 1,6.
- Cinzas e brancos ficam apagados, para não virarem manchas claras.
- Intensidade 76% no topo, caindo para 32% na base. Ruído leve evita faixas no degradê.
- Troca em 700 ms.

**Desfoque progressivo.** O raio cresce de zero até a borda (`BlurredArtwork`). Não se sobrepõe uma cópia toda desfocada à imagem nítida: isso mostra as duas ao mesmo tempo e fica com aspecto de fantasma. Nos cards: começa a 45% da altura, raio máximo de 5% da largura, sombra de até 78% no tom médio da imagem.

## 3. Tipografia

Inter em toda a interface. Os valores estão no topo do arquivo. Papéis:

| Papel | Estilo |
| --- | --- |
| Título de tela | headlineLarge, 700 |
| Título de seção ou fileira | headlineMedium |
| Título de card | titleMedium |
| Corpo | bodyLarge / bodyMedium |
| Metadados | labelMedium |
| Botão | labelLarge, 600 |
| Selo | labelSmall, 600 |

Títulos grandes usam tracking negativo; textos pequenos, levemente positivo. Se o título tem logo (clearlogo), no destaque e nos detalhes a logo substitui o texto; o texto é o fallback quando ela falta ou falha.

## 4. Navegação

### Menu do topo (desktop)

É a única navegação do desktop. **Fica sempre visível, em qualquer posição do scroll**, e não existe rail lateral.

- Ordem: **Início | Pesquisar | Hubs | avatar do usuário**.
- **Hubs** abre um painel com os serviços de streaming, cada um com seu logo.
- O **avatar** abre o menu de contexto com Descobrir, Biblioteca, Calendário, Configurações e Trocar de perfil.
- Mesmo desenho da barra superior abaixo: altura 72, gradiente do fundo (90% → 0%) e cápsula de vidro a 85%. É esse conjunto que garante a leitura sobre um banner claro.
- Hover e foco do teclado têm o mesmo tratamento da TV: preenchimento claro com texto preto.
- O botão "‹ Início" sobre o destaque não existe no desktop.

### Rail lateral (só TV)

- Largura 56. Fica fora da tela e desliza para dentro em 180 ms quando recebe foco.
- Conteúdo centralizado na vertical: Início, Pesquisar, Descobrir, Biblioteca, menu ⊞ (abre os hubs sem perder o scroll), avatar.
- Botões circulares de 40, ícone 22, avatar 28, espaço 12, escala 1,1 no foco.
- Atrás, gradiente horizontal do fundo (100% → 90% → 0%) com 2,5 vezes a largura do rail.
- Sempre entra no destino atual.

### Barra superior (hubs)

- Altura 72, com gradiente do fundo (90% → 0%).
- Cápsula de vidro `#1A1D24` a 85%, borda branca 12%, padding 4, abas com espaço 2.
- Aba: altura 36, pílula. Ociosa `#D1D1D6`; selecionada branco 18%; focada `#E5E5EA` com texto preto, escala 1,1 e borda branca 2.
- Hubs de streaming aparecem como abas com o logo, em branco ou cinza.
- Na TV, não aparece sobre o destaque da home: lá o menu é aberto pelo ⊞ do rail. No desktop, aparece sempre.

### Menu do avatar

Largura 220, raio 20, fundo `#1A1D24` a 95%, borda branca 12%, padding 6. Linhas com raio 14, ícone 18, padding 14 × 10, escala 1,03. Trocar de perfil fica aqui.

## 5. Componentes

### Destaque da home (estilo Apple TV)

O banner ocupa a **tela inteira**, por trás das fileiras, nítido de lado a lado. Referência: `HeroArtwork`.

- **Sem desfoque nas laterais.** O desfoque só começa a 76% da altura e termina atrás das fileiras.
- **Posição dinâmica.** O app mede detalhes e rostos na área do texto e empurra o banner de 0 a 25% para a direita quando há algo importante ali. A borda esquerda se dissolve nas cores do fundo em 24% da largura.
- **Contraste dinâmico.** Os pixels mais claros atrás do texto definem a sombra (30% a 88%), mirando contraste de 7:1 com o branco. A sombra é uma elipse no canto, no tom do banner.

De cima para baixo:

- **Pílula "‹ Início"** no canto superior esquerdo (margem 16 / 26): círculo de 24 com ícone de casa 15, fundo preto 30%.
- **Bloco de texto** no canto inferior esquerdo (margem 52 / 34, alinhado às fileiras):
  - Logo numa caixa de 230 × 96, alinhada embaixo à esquerda.
  - Linha de fatos (12 sp, branco): selo circular de 20 da plataforma, "Filme" ou "Programa de TV", até dois gêneros separados por "·", classificação indicativa em caixa com borda (9 sp, 700, raio 3).
  - Sinopse: 12 sp, branco 66%, 2 linhas, largura máxima 280.
  - Posição no Top 10, em negrito, só quando o título está no ranking.
  - Ações (espaço 10): Reproduzir (pílula 134 × 34), biblioteca (+ / ✓), informações, e uma seta ">" sem fundo. Redondos de 32, ícone 19. Focado: branco com ícone preto.
- **Pontos de página** dentro de uma cápsula preta 45%, centralizados embaixo. Ativo 18 × 6 branco; demais 6 × 6 branco 28%.

Comportamento: esquerda e direita andam entre os botões; na seta, direita avança o slide; em Reproduzir, esquerda volta o slide e, no primeiro, abre o rail (só na TV). Avança sozinho a cada 10 s.

Transição: o próximo slide entra pelo lado (750 ms, curva morph), o atual sai a um quarto da velocidade e vai a 30% de opacidade. O texto entra 260 ms depois, subindo um oitavo da altura. Com "Reduzir animações", só um fade de 250 ms.

### Destaque de hub

Arte com gradiente do fundo (95% → 55%), coluna de texto com 46% da largura à esquerda, botão pílula branco 18% (padding 28 × 10, ícone 20), pontos no canto inferior direito. Só o botão de play; esquerda e direita navegam no carrossel.

### Pôster e card paisagem

- Pôster 126 × 189 (2:3), raio 12. Paisagem 16:9. Raio e tamanho são ajustáveis pelo usuário.
- Foco: anel branco 2, escala 1,02.
- Rótulo no card paisagem: nome do título em texto (titleMedium, até 2 linhas, 85% da largura), canto inferior esquerdo, sobre gradiente preto até 85%. Miniaturas de catálogo não usam a logo, nem quando crescem; a logo fica no destaque.

### Card focado que se expande

O item focado cresce na própria fileira, sem popup.

- Card paisagem: 1,5× na largura e na altura. A proporção 16:9 não muda, então mostra a mesma imagem da miniatura, inteira, sem cortar rostos.
- Card retrato: mantém a altura e vira 16:9.
- Crescimento em 420 ms com a curva morph.
- A fileira abre espaço para o card e mantém a altura enquanto o foco estiver nela: andar para o lado não move as fileiras de baixo. Os vizinhos ficam centralizados na altura.
- Na TV, a fileira abre em 260 ms ao receber o foco, e o card que perde o foco encolhe em 180 ms.
- A informação aparece 180 ms depois, em 280 ms, subindo 10.
- Desfoque progressivo de card (seção 2).
- Padding 12 × 10, espaço 4. A sinopse só entra no card retrato, com 170 de altura ou mais; no paisagem cobriria os rostos.
- Com "Reduzir animações": largura sem animação e fade de 150 ms.

### Fileira Top 10

Número atrás da borda esquerda do card: 96 sp, peso 900, só contorno (4 px), branco 55%, tracking −6. O card recua 44 (1 a 9) ou 88 (10).

### Card "Continuar assistindo"

> Conferido na TV com um filme. A cena do episódio ainda não foi conferida na tela.

- Cena do episódio, 16:9. Filmes, ou episódios sem imagem, usam a arte do título. A opção "usar imagem do episódio" desliga a cena.
- Desfoque progressivo de card (seção 2).
- Nome do título em texto, logo acima da barra inferior: `titleMedium` em negrito, branco, até 2 linhas, 85% da largura. Sem logo.
- Barra inferior (padding 10 × 8, espaço 6): ▶ 14, cápsula de progresso 30 × 4, legenda "S1, E1 · 42m" (11 sp, branco 82%), "•••" 16.
- O progresso mostra no mínimo 14%, para continuar visível.

### Card de episódio

- 320 × 207, raio 16.
- **Número** no canto superior esquerdo, em selo branco com texto preto.
- **Título** embaixo, sobre o desfoque progressivo de card (seção 2).
- Sem sinopse na lista.
- Assistido: marcador no canto superior direito. Indisponível: selo marrom `#5D4037` a 80%.

### Botões

| Tipo | Forma | Ocioso | Focado |
| --- | --- | --- | --- |
| Reproduzir (detalhe) | pílula, altura 48 | branco, texto preto | igual, com anel 2; sem escala |
| Ícone (detalhe) | círculo 48, ícone 22 | superfície | anel 2 |
| Primário (perfil, conta) | pílula, mín. 46 | branco 18–24% | branco, texto preto |
| Secundário | pílula | branco 10% ou transparente com borda 12% | branco, texto preto |
| Destrutivo | pílula | texto `#FF6961` | texto `#C62828` |

Botões lado a lado têm a mesma altura. Quando não há fonte disponível, Reproduzir vira **"Configurar"**, com ícone de engrenagem, e leva aos addons e plugins; não existe botão "indisponível".

### Abas e filtros

Abas em pílula (ex.: Todos, Filmes, Séries), texto labelLarge, padding 16 × 4. A mesma aparência em filmografia, elenco, avaliações, semelhantes e trailers. Abas de temporada: raio 20, padding 20 × 10, borda branca 25% quando selecionada e anel no foco.

### Selos

Altura 20, raio 4. Classificação indicativa colorida por faixa nas telas de detalhe; no destaque, caixa com borda.

### Diálogos e painéis

- Diálogo: largura 520 (máximo 720), padding 24, raio 16, borda `#333333`.
- Painel lateral: máximo 420, raio 20. No player, 360.

### Chips

Altura 32, pílula.

### Carregamento

Esqueletos com raio 10 e shimmer de 1200 ms (alfa 8% → 18%). Na reprodução, tela com o banner e a logo.

## 6. Telas

### Home

Destaque em carrossel em cima; "Continuar assistindo" é a primeira fileira. Ao descer, o destaque sobe e sai (520 ms) e a fileira focada fica centralizada. Fileiras começam a 52 da borda.

### Detalhe de filme ou série

- Banner inteiro no canto superior direito, com 74% da largura, em 16:9, dissolvendo para o texto (transparente → opaco em 40%) e para baixo (a partir de 60%).
- Fundo com as cores do banner, como na home.
- Coluna de texto à esquerda, margem 48; **sinopse limitada a 34% da largura** e 4 linhas, abrindo o texto completo ao selecionar.
- Ordem: logo, ações, direção ou roteiro, avaliações, sinopse, metadados.
- Trailer é opcional e nunca é um segundo botão de play.

### Pessoa (ator, direção, produção)

Cabeçalho com foto 160 × 240 (raio 16), nome e biografia; degradê do tom de destaque na lateral (26% → 0% até 60% da largura). Filmografia em **grade**: 6 colunas de pôster ou 4 de paisagem, espaço 12, margem 48. Só títulos já lançados.

### Perfis

Título 40 sp, subtítulo 17 sp branco 70%. Avatares circulares de 126 (104 compacto); foco com anel branco e escala 1,1 em mola sem quique. Nome 18 sp (16 compacto), branco focado e 65% ocioso. Avatar sempre é uma das imagens do app; a azul é o padrão.

### Entrar

Card central (máximo 780, raio 28, padding 28), QR de 168 sobre branco com raio 16, ações **empilhadas** em coluna de 300. Pouco texto.

### Onboarding de fontes

Sem escolha "essencial ou avançado". Sem nada configurado, vai direto para "o que você quer adicionar?": addon antes de plugin, cada um explicado em linguagem simples. Cards de 300, raio 20, padding 24, ícone 36, espaço 32, escala 1,05. "Atualizar" é um botão com ícone à esquerda de "Continuar".

O layout Moderno é o padrão, sem tela de escolha.

### Player

- Gradientes em cima (150) e embaixo (200, preto até 80%). Padding 32 × 24.
- Título; **ano e duração na mesma linha**, acima da barra de progresso.
- Barra de progresso com a cor de destaque, buffer e marcas de capítulo.
- Uma linha de controles:
  - **Esquerda:** transporte.
  - **Centro:** até 3 atalhos de idioma ("Áudio original", "Dublado em português", "Legendas em inglês"), conforme preferências e faixas disponíveis. Só aparecem com 2 ou mais opções. Chip de 32: branco 10%, selecionado 32%, focado branco.
  - **Direita:** ações. Se todas cabem, ficam expostas; senão, as secundárias (velocidade, proporção, trocar player, player externo, informações, reportar) vão para "…".
- Botão: círculo de 32, a mesma altura dos atalhos, ícone 18, sem escala. Focado vira **pílula branca** com o rótulo ao lado, na mesma altura.
- **Volume (só desktop):** um botão no fim da fila abre um popover vertical de 44 de largura, opaco, com trilho branco de 120 e o botão de mudo embaixo. Sem gradiente. Fecha com Esc, clique fora ou quando os controles somem.
- Autoplay por padrão, dublado quando houver. Não há tela de escolha de fonte antes de tocar.

### Configurações

Trilho de seções (260) e área de conteúdo; linhas de no mínimo 62, raio 10–12, foco com branco 10%. Ícone 18.

## 7. Movimento e acessibilidade

- Foco: 180 ms na curva padrão, ou mola sem quique.
- Troca de conteúdo: 350–450 ms.
- Só o que ajuda a entender a mudança se move.
- "Reduzir animações" (configuração de layout, na TV e no desktop) troca deslizes e morphs por fades curtos ou corte seco. Vem desligado por padrão, ou seja, as animações completas ficam ativas.
- **Assistir em grupo não existe no Kino**, nem na TV nem no desktop: o servidor não tem as tabelas.
- Estado nunca é só cor: foco muda preenchimento ou anel, e a página ativa do carrossel muda de formato.
- Todo botão só de ícone tem rótulo acessível.

## 8. Levando para desktop e mobile

A TV é a referência visual. O que muda é a entrada e a escala.

| Na TV | No desktop | No mobile |
| --- | --- | --- |
| Foco por D-pad | hover com o mesmo tratamento; anel branco para teclado | pressionado com escala 0,98 |
| Rail escondido | sem rail: menu do topo sempre visível (Início, Pesquisar, Hubs, avatar) | barra inferior em cápsula de vidro |
| Esquerda/direita no destaque | setas ao passar o mouse, clique nos pontos, teclado | arrastar |
| Card expande no foco | expande no hover, após um pequeno atraso | toque abre o detalhe |
| Margem 48 | 24–32 | 20 |
| Alvo mínimo 40 | 32 | 44 |

Breakpoints: mobile abaixo de 768, tablet de 768 a 1023, desktop a partir de 1024. Em janelas largas, a sinopse continua limitada a cerca de um terço e a grade de filmografia ganha colunas em vez de aumentar os cards. Em janelas baixas, reduza tipografia e altura do destaque antes de criar scroll.

<!-- END DESIGN SYSTEM -->
