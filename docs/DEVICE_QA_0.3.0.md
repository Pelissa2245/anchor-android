# Verificação da versão 0.3.0

## Ambiente

Redmi Note 12 Pro 5G, modelo 22101316G, Android 14. O APK release assinado foi instalado por atualização sobre a versão 0.2.1 via ADB USB, preservando os dados do aplicativo.

## Verificações executadas

- Compilação release e verificação da assinatura do APK concluídas.
- Dez testes unitários executados, sem falhas ou erros.
- Abertura das 11 categorias de Ajustes e retorno pela interface.
- Abertura e fechamento dos diálogos de informação de lembretes, localização, água, sono, privacidade, atualizações e diagnóstico.
- Diálogo de edição de pilar aberto e cancelado. Opções de apoio abertas e fechadas.
- Temas claro e escuro e idiomas inglês e português selecionados. As preferências anteriores foram restauradas.
- As cinco abas principais abriram. O botão Voltar do Android retornou de uma categoria à lista de ajustes.
- A consulta de atualização respondeu que a versão instalada era a mais recente no momento do teste.
- A consulta ao buffer de crashes não encontrou entradas do processo com.anchor.app.

## Limitações

A instalação de uma versão mais nova pelo atualizador e seu diálogo de disponibilidade exigem uma release posterior à versão instalada. Esse fluxo completo não foi exercitado nesta verificação. Também não foram repetidos testes prolongados de notificações com tela bloqueada, geocerca, biometria ou restauração de backup. A verificação de permissões em cada categoria não alterou as permissões do aparelho.
