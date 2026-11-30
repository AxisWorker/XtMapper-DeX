# XtMapper DeX 2.6.1-dex.2

Primeira versão voltada ao Samsung DeX em monitor externo. Base GPL-3.0 do
XtMapper v2.6.1. Alvo inicial Galaxy S9 SM-G9600, Android 10 e KernelSU.

## Roblox com teclado e mouse nativos

O fork declara toque opcional e permite janelas redimensionáveis. A versão
dex.2 remove o registro de teclado virtual, que pode impedir a abertura em
versões antigas do DeX. A captura de periféricos do mapeador usa o serviço
próprio. O atalho nativo também pode ser usado pelo celular enquanto o DeX
estiver ativo no monitor.

1. Encerre a captura do XtMapper original se ele estiver em execução.
2. Abra **XtMapper DeX** no monitor e escolha **Abrir Roblox com controles nativos**.
   O atalho encerra a sessão de mapeamento deste app e abre o Roblox no monitor.
   O atalho funciona sem root. O mapeador tem sua própria autorização de root ou Shizuku.
3. No jogo em que o problema aparece, mova a câmera enquanto usa WASD e
   teste clique esquerdo, clique direito, rolagem e menu. Confira se os
   botões e avisos de entrada continuam no modo teclado e mouse.
4. Repita em primeira pessoa e em terceira pessoa. Se a câmera parar ao chegar
   à borda da tela ou a interface ainda alternar, registre o nome da experiência,
   o modo de câmera e a versão do Roblox. A captura nativa e os controles
   disponíveis dependem do cliente Roblox e da experiência.

## Mapeamento por toque no monitor

Abra o mapper pelo monitor e use o botão de serviço. As coordenadas do perfil
são relativas à tela inteira. Maximize o jogo antes de posicionar os mapeamentos
no editor. Para verificar a rota de entrada, configure um toque simples no
monitor e confira se chega ao jogo. Desconecte o monitor com o mapeador ativo
e confira se o serviço para e libera os periféricos.

O modo mapeado envia toques e pode fazer o Roblox usar a interface mobile.
Use o atalho nativo para comparar o comportamento na mesma experiência.

## Compilar

Siga [BUILDING.md](../BUILDING.md). Use `./gradlew :app:assembleDebug` para
gerar o APK e `./gradlew :app:connectedDebugAndroidTest` com um dispositivo
conectado para executar a verificação de roteamento de eventos.
