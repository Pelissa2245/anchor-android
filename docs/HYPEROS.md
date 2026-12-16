# Configuração Xiaomi, Redmi e POCO (HyperOS)

HyperOS pode atrasar ou suspender trabalho de fundo. Lembretes do Anchor são estimativas; permissões e menus variam conforme versão/região.

1. Em **Configurações → Apps → Gerenciar apps → Anchor**, habilite notificações e permita exibição na tela bloqueada conforme sua preferência.
2. Em **Bateria/Economia de bateria**, selecione **Sem restrições** para Anchor se quiser maximizar a entrega em segundo plano.
3. Se o aparelho oferecer **Inicialização automática/Autostart**, habilite para Anchor.
4. Confira os canais de notificação do Anchor no Android. Canal já criado pode manter som/importância definidos anteriormente; altere-o nos ajustes do sistema.
5. Para a geocerca opcional, permita localização precisa e em segundo plano. O Android pode pedir que essa permissão seja concedida em telas separadas.
6. Teste com a tela bloqueada e depois de reiniciar. Atrasos podem acontecer em economia de bateria, sem rede, após revogar permissão ou após o Android forçar parada.

O Anchor usa geofence e WorkManager; não consulta GPS continuamente nem usa alarmes exatos/serviço em primeiro plano para forçar entrega. WorkManager periódico tem mínimo de 15 minutos e horário não exato; lembretes pontuais também podem ser atrasados pelo sistema. Depois de **Forçar parada**, o Android suspende componentes até o usuário abrir o app novamente.
