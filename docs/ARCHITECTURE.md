# Arquitetura e escopo

## Estrutura

- `ui`: Compose Material 3, cinco destinos e componentes visuais.
- `ui/AnchorViewModel`: estado e operações por `StateFlow`/coroutines.
- `domain/GoalEngine`: cálculos puros para metas, sequência dos Salmos, marcos e metas de sono.
- `data/local`: Room, DAOs, entidades, sementes e migrações explícitas (sem fallback destrutivo).
- `data/settings`: preferências em DataStore e reconciliação do agendador.
- `notifications`: lembretes locais via WorkManager e receiver de reinicialização/mudança de data.
- `location`: geofence de casa via Google Play Services; a coordenada salva é cifrada com AES-GCM e chave Android Keystore.
- `update`: consulta manual ao GitHub, SHA-256, identidade do pacote/assinante e instalação mediada pelo Android.

Dados de metas, vitórias, treinos, sono, diário e Salmos ficam no banco privado local. O conteúdo espiritual embutido é original; a Bíblia Ave Maria é apenas uma preferência/link, sem texto protegido dentro do APK.

## Atualização 0.2.0

A interface usa gradientes, bordas e iluminação desenhados em Compose para representar o vidro. A barra flutua sobre a área rolável. O efeito usa camadas translúcidas e não aplica desfoque em tempo real ao conteúdo que passa atrás. A opção de reduzir transparência usa superfícies opacas.

O registro de água usa eventos locais com identificadores únicos. Uma ação de notificação registra o volume configurado, e o Room ignora identificadores repetidos. A migração 4 → 5 acrescenta a tabela de água. O agendador respeita o limite diário compartilhado e os horários de silêncio. Consulte [lembretes de água](water-reminders.md).

## Escopo da alpha 0.1.0

Implementado no código: criação/edição/pausa/arquivamento de metas, registro binário e numérico, vitórias deduplicadas por origem, tela de treino e cargas por série, avanço manual dos Salmos, biblioteca de reflexões originais, registro de sono, catálogo local de cosméticos, controles de lembretes e atualizador de releases.

Esta alpha ainda não implementa todos os requisitos da visão. Em especial, não tratar como prontos: exportação/restauração criptografada, bloqueio biométrico e bloqueio automático, proteção completa de screenshots/preview recente, editor completo para todos os tipos de medição, lembretes individuais de cada rotina e Salmo às 7:30/23:00, gráficos semanais/mensais completos, resumo automático de revisão, editor de desafios sociais, catálogo infinito de skins gerado por conteúdo remoto, perfil automático de local de trabalho/sono, som de prévia na interface e testes de integração/instrumentação cobrindo todos os cenários. Não há análise clínica, alertas automáticos a contatos ou suporte em crise dentro do app.

Os lembretes WorkManager são aproximados; modo foco de 5–10 minutos é melhor esforço e pode atrasar. A entrega exata em segundo plano não é garantida. Android impõe confirmação para instalação de APK externo; o Anchor não atualiza silenciosamente nem altera configurações globais do aparelho.

## Assinatura e atualizações

Atualizações Android precisam conservar o mesmo `applicationId` e certificado de assinatura. Guarde o keystore de release e sua senha em local seguro fora do GitHub. Se perder a chave, versões futuras não poderão atualizar por cima desta instalação. O workflow atualizador procura uma release pública em `Pelissa2245/anchor-android`, baixa os assets `anchor-release.apk` e `checksums.txt`, confere o hash e a assinatura, e então chama a tela de instalação do Android.

## Decisões

- API mínima 29 (Android 10), alvo/compilação API 36.
- Compose BOM estável 2025.12, alinhado ao AGP 8.13 e SDK 36 disponíveis no ambiente de build.
- Sem conta, servidor de dados, anúncios ou analytics.
- Geofence por eventos, sem trilha de localização; intervalos e quiet hours são best effort.
- O nome de mãe/pai/avós é apenas o tom de uma mensagem ficcional escolhida pela pessoa; o app não finge que familiares reais enviaram algo.
