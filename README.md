# blespam

Scanner BLE com seleção de vítima e flood de advertising.
Varre dispositivos, classifica o fabricante pelo company ID e aplica
a família de payloads correspondente (Apple Continuity, Fast Pair, Samsung).

## Build
1. Suba o repositório e vá em Actions > build-apk > Run workflow.
2. Baixe o artefato `blespam-debug` ao final. O APK é assinado em debug.
3. Instale com "fontes desconhecidas" liberado.

## Limites reais
- Advertising é broadcast: "vítima" define o perfil, não o alvo físico.
  Só aparece popup em quem estiver no alcance (uns 10-20 m).
- O popup precisa da tela ligada e Bluetooth ativo no alvo.
- Fast Pair aceita os 3 bytes de endereço BLE no payload; sem eles
  alguns Androids mostram só "dispositivo próximo" em vez do cartão.
- Android não deixa fixar o MAC do advertising. Swift Pair (Windows)
  depende dele, por isso não está incluído.
- Alguns aparelhos falham com ADVERTISE_FAILED_TOO_MANY_ADVERTISERS.
  O motor ignora e segue no próximo tick.
