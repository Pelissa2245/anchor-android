# Anchor — Fé, Disciplina e Propósito

Aplicativo Android nativo, offline-first, para acompanhar hábitos, fé, bem-estar, treino e pequenas vitórias. O Anchor evita placares sociais e linguagem de culpa: progresso é pessoal e registros passados não são apagados por um dia difícil.

> **Status: alpha 0.2.1.** Esta versão adiciona a navegação flutuante, cartões com aparência de vidro e lembretes de água acionáveis. Ela ainda não representa todos os itens da visão completa. Leia [limitações conhecidas](docs/ARCHITECTURE.md#escopo-da-alpha-010) antes de compartilhar.

## O que esta alpha já traz

- Cinco áreas de navegação, metas editáveis, rotinas diárias/semanais e registro de vitórias.
- Jornada sequencial dos 150 Salmos, com progresso manual e reflexões originais em português e inglês. Não inclui texto de Bíblia protegido por direitos autorais.
- Treinos com planos, exercícios, séries, repetições, carga em kg, RPE opcional e histórico.
- Registro de sono com horário e duração definidos pela própria pessoa; tokens cosméticos opcionais por progresso real.
- Temas cosméticos internos, mensagens de incentivo fictícias em tom familiar, Refocus e compartilhamento manual de uma mensagem de apoio.
- Registro de água em mililitros e lembrete com ação para registrar um copo diretamente na notificação. Veja [como configurar](docs/water-reminders.md).
- Navegação flutuante e superfícies translúcidas nos temas claro e escuro, com opção de reduzir transparência.
- Lembretes locais com perfil, horário silencioso, privacidade de tela bloqueada, localização opcional e ajuste de notificações no Android.
- Verificação manual de novas versões publicadas neste repositório; o Android sempre pede confirmação antes de instalar.

## Instalar

Baixe `anchor-release.apk` na seção **Releases** do repositório e abra-o no Android. Se solicitado, autorize temporariamente a instalação para o navegador/gerenciador de arquivos. O pacote deve ser atualizado pela opção Anchor → Configurações → Atualização; o Android mostrará a confirmação final. Não desinstale entre versões, pois isso apagaria os dados locais.

## Compilar

Requisitos: Android Studio com SDK 36, JDK 17 ou 21 e Gradle Wrapper incluído.

```bash
./gradlew assembleDebug
./gradlew testDebugUnitTest
```

O APK de desenvolvimento fica em `app/build/outputs/apk/debug/app-debug.apk`. Para release assinada, configure o keystore fora do repositório; veja [documentação de arquitetura](docs/ARCHITECTURE.md#assinatura-e-atualizações).

## Documentação

- [Arquitetura, escopo e limitações](docs/ARCHITECTURE.md)
- [Privacidade](docs/PRIVACY.md)
- [Configuração em Xiaomi, Redmi e POCO / HyperOS](docs/HYPEROS.md)
- [Histórico de versões](CHANGELOG.md)
- [Testes no Redmi Note 12 Pro 5G](docs/DEVICE_QA_2026-12-16.md)

Para apoio em crise no Brasil, o CVV oferece atendimento gratuito pelo **188**, 24 horas. O Anchor não monitora risco, não envia alertas a terceiros e não substitui ajuda profissional ou emergencial.
