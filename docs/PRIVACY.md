# Privacidade do Anchor

## Dados e armazenamento

O Anchor alpha guarda metas, registros, vitórias, treinos, sono, reflexões, intenções e preferências em armazenamento privado do aplicativo. As coordenadas do único local de casa são cifradas com AES-GCM usando chave criada no Android Keystore. O app desativa o backup automático Android.

O atualizador acessa GitHub somente quando a pessoa toca em “verificar atualização”. Essa chamada consulta os dados públicos da release e baixa o APK/checksum escolhido. O Anchor não envia metas, notas, localização, identificadores ou histórico para GitHub. Não há analytics, conta ou anúncios.

## Permissões

- Notificações: lembretes locais, controláveis e revogáveis nos ajustes do Android.
- Localização aproximada/precisa e em segundo plano: somente para a geocerca opcional de casa; nenhum histórico de posições é mantido.
- Internet: conferir releases públicas e links externos solicitados pela pessoa.
- Instalação de pacotes: abrir a confirmação de atualização do Android após conferência de hash e assinatura.

## Limites desta alpha

Os dados locais sensíveis não têm ainda uma camada geral de criptografia do banco, bloqueio biométrico, exportação cifrada/restauração nem botão de apagar todos os dados no app. Evite registrar informações que não queira manter sem essas funções. A tela de privacidade genérica evita conteúdo de notificações no lock screen; a gestão de canais do Android pode precisar ser ajustada no próprio sistema.

Mensagens em tom familiar são conteúdo ficcional do Anchor. Compartilhar um texto de apoio é uma ação manual; o app não acompanha amigos nem sabe se alguém está em risco. Para perigo imediato, procure os serviços locais de emergência e uma pessoa de confiança. No Brasil, CVV: 188 (gratuito, 24h).
