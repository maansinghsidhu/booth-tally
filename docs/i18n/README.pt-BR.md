# BoothTally — POS de feira artesanal e rastreador de equilíbrio ao vivo

**Registre cada venda offline. Veja as taxas da barraca se pagarem em tempo real.**

O BoothTally é um aplicativo Android desenvolvido especificamente para artesãos, ceramistas, fabricantes de velas, joalheiros e feirantes que trabalham em feiras sem sinal de celular.

## Principais recursos
- **Grade de toques de um polegar**: Matriz de blocos de SKU táteis de alto contraste com decréscimo atômico de estoque e desfazer com 1 toque.
- **Termómetro de equilíbrio da barraca ao vivo**: Medidor Compose `Canvas` personalizado rastreando marcos de `Taxa e viagem cobertas` -> `COGS coberto` -> `Zona de lucro líquido`.
- **Versão gratuita 100% offline**: Zero login forçado, zero anúncios, inicialização a frio instantânea, divisão de pagamentos em Dinheiro, Cartão e Pix, avisos de estoque baixo e exportação CSV/texto.
- **Versão Pro (Google Play Billing v8)**:
  - **Consultor de reposição e preços Gemini 2.5 Flash** (analisa a velocidade de vendas e foto opcional da mesa, com alternativa offline determinística).
  - **Login opcional com Google e sincronização em nuvem multitenant** entre dispositivos de auxílio.
  - **PDF de DRE de temporada e imposto sobre vendas pronto para o contador**.
- **Superpoderes nativos do Android**: Widget de tela inicial/bloqueio Jetpack Glance + atalhos de aplicativos.

## Compilação e verificação
O CI na nuvem executa `./gradlew spotlessCheck detekt lintDebug testDebugUnitTest` e KVM Maestro E2E no GitHub Actions.
