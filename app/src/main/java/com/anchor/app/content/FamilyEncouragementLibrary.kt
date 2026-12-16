package com.anchor.app.content

import java.time.LocalDate

object FamilyEncouragementLibrary {
    private val messages = listOf(
        "MATERNAL" to Pair("Filho, você não precisa resolver tudo hoje. Cuida de você e faz só o próximo passo. Você é amado.", "You don't have to solve everything today. Take care of yourself and choose only the next step. You are loved."),
        "MATERNAL" to Pair("Meu filho, estou torcendo por você. Beba uma água, respire e siga no seu ritmo.", "I'm cheering you on. Drink some water, breathe, and keep going at your own pace."),
        "MATERNAL" to Pair("Hoje pode ser difícil e você continua merecendo carinho. Faça uma coisa de cada vez.", "Today can be hard and you still deserve care. Do one thing at a time."),
        "MATERNAL" to Pair("Filho, fico feliz por você estar aqui. Peça ajuda quando precisar e não carregue tudo sozinho.", "I'm glad you're here. Ask for help when you need it; you don't have to carry everything alone."),
        "MATERNAL" to Pair("Você não precisa ser perfeito para ser querido. Tente de novo com gentileza.", "You don't need to be perfect to be loved. Try again with kindness."),
        "MATERNAL" to Pair("Meu filho, descanse um pouco se estiver cansado. Seu valor não depende do quanto produziu.", "Rest for a little while if you're tired. Your worth isn't measured by how much you did."),
        "MATERNAL" to Pair("Estou aqui em pensamento, torcendo por você. Mande uma mensagem a alguém de confiança se precisar.", "I'm thinking of you and cheering you on. Reach out to someone you trust if you need to."),
        "MATERNAL" to Pair("Filho, o próximo passo já basta por agora. Você é amado nos dias bons e nos difíceis.", "The next step is enough for now. You are loved on good days and difficult ones."),
        "FATHERLY" to Pair("Filho, reconheça o esforço que fez. Ajuste o plano, retome e siga um passo por vez.", "Recognize the effort you made. Adjust the plan, return, and take one step at a time."),
        "FATHERLY" to Pair("Você pode pedir apoio e continuar sendo forte. Não precisa enfrentar tudo sozinho.", "You can ask for support and still be strong. You don't have to face everything alone."),
        "FATHERLY" to Pair("Faça o que está ao seu alcance hoje; depois, permita-se descansar.", "Do what is within reach today; then give yourself permission to rest."),
        "FATHERLY" to Pair("Um contratempo não define você. Veja o que aprendeu e escolha o próximo passo.", "A setback doesn't define you. Notice what you learned and choose the next step."),
        "FATHERLY" to Pair("Tenho orgulho do cuidado que você está tentando ter consigo e com os outros.", "I'm proud of the care you're trying to show yourself and the people around you."),
        "FATHERLY" to Pair("Você não precisa provar nada agora. Seja honesto sobre o que precisa e procure apoio.", "You don't have to prove anything right now. Be honest about what you need and reach for support."),
        "FATHERLY" to Pair("Respire, confira o que é urgente de verdade e cuide de uma coisa por vez.", "Breathe, check what truly needs attention, and handle one thing at a time."),
        "FATHERLY" to Pair("Seu caminho é seu. Compare menos, cuide do básico e siga no ritmo possível.", "Your path is your own. Compare less, care for the basics, and keep a manageable pace."),
        "GRANDMOTHERLY" to Pair("Meu querido, que bom que você chegou até aqui. Se cuide com carinho hoje.", "Dear one, I'm glad you made it to this moment. Be gentle with yourself today."),
        "GRANDMOTHERLY" to Pair("Meu filho, coma algo que lhe faça bem, descanse e fale com alguém querido.", "Take care of yourself, rest, and talk with someone you care about."),
        "GRANDMOTHERLY" to Pair("Você é muito querido. Um dia difícil não muda o carinho que você merece.", "You are deeply loved. A hard day doesn't change the care you deserve."),
        "GRANDMOTHERLY" to Pair("Vá devagar, meu bem. Até um pequeno gesto de cuidado tem valor.", "Take it slowly, dear. Even a small act of care matters."),
        "GRANDMOTHERLY" to Pair("Se o coração estiver pesado, procure companhia. Você não precisa ficar sozinho.", "If your heart feels heavy, seek company. You don't have to be alone."),
        "GRANDMOTHERLY" to Pair("Lembre-se de respirar e de beber água. Depois você decide o próximo passo.", "Remember to breathe and drink some water. Then you can decide on the next step."),
        "GRANDMOTHERLY" to Pair("Meu querido, seu valor não muda quando você erra. Recomece com calma.", "Your worth doesn't change when you make a mistake. Begin again gently."),
        "GRANDMOTHERLY" to Pair("Estou mandando um abraço imaginário. Se puder, procure hoje alguém que lhe faça bem.", "Sending an imagined hug. If you can, reach out today to someone who cares for you."),
        "GRANDFATHERLY" to Pair("Meu filho, cuide do que importa e não tenha vergonha de pedir uma mão.", "Take care of what matters, and don't be ashamed to ask for a hand."),
        "GRANDFATHERLY" to Pair("Você não precisa vencer a semana inteira hoje. Basta o próximo passo.", "You don't have to win the whole week today. Just take the next step."),
        "GRANDFATHERLY" to Pair("Tenha paciência consigo. O progresso também aparece quando você retorna.", "Be patient with yourself. Progress also shows up when you come back."),
        "GRANDFATHERLY" to Pair("Faça uma pausa, organize a próxima tarefa e continue sem se maltratar.", "Pause, plan the next task, and keep going without being harsh with yourself."),
        "GRANDFATHERLY" to Pair("Estou torcendo por você. Seja firme com o que importa e gentil com as pessoas.", "I'm cheering for you. Stay steady about what matters and kind toward people."),
        "GRANDFATHERLY" to Pair("Se hoje for pesado demais, chame alguém de confiança e atravesse acompanhado.", "If today feels too heavy, call someone you trust and get through it together."),
        "GRANDFATHERLY" to Pair("Seu esforço conta, mas você também pode descansar. Cuide do corpo e da mente.", "Your effort matters, and you can rest too. Care for your body and mind."),
        "GRANDFATHERLY" to Pair("Um dia de cada vez, meu filho. Há pessoas que se importam com você.", "One day at a time. There are people who care about you."),
    )

    fun forDay(date: LocalDate, style: String, portuguese: Boolean): String {
        val group = messages.filter { it.first == style }.ifEmpty { messages.filter { it.first == "MATERNAL" } }
        val pair = group[Math.floorMod(date.toEpochDay().toInt(), group.size)].second
        return if (portuguese) pair.first else pair.second
    }
}
