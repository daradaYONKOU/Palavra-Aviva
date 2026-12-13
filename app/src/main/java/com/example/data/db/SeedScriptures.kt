package com.example.data.db

/**
 * Built-in authentic multi-version seed passages so the app works immediately offline
 * on first launch for classic devotional chapters and version comparisons (ACF, NVI, AA).
 * Users can download the complete 66-book Bible versions offline from the Versões tab.
 */
object SeedScriptures {

  private fun chapter(
    versionId: String,
    bookId: Int,
    chapterNum: Int,
    verses: List<String>,
  ): List<VerseEntity> = verses.mapIndexed { idx, text ->
    VerseEntity(
      versionId = versionId,
      bookId = bookId,
      chapter = chapterNum,
      verse = idx + 1,
      text = text,
    )
  }

  private fun keyedVerses(
    versionId: String,
    bookId: Int,
    chapterNum: Int,
    verses: List<Pair<Int, String>>,
  ): List<VerseEntity> = verses.map { (v, text) ->
    VerseEntity(
      versionId = versionId,
      bookId = bookId,
      chapter = chapterNum,
      verse = v,
      text = text,
    )
  }

  fun allSeedVerses(): List<VerseEntity> = buildList {
    // =========================================================================
    // SALMOS 23 (Completo - 6 versículos) em ACF, NVI e AA
    // =========================================================================
    addAll(
      chapter(
        "ACF", 19, 23, listOf(
          "O Senhor é o meu pastor, nada me faltará.",
          "Deitar-me faz em verdes pastos, guia-me mansamente a águas tranquilas.",
          "Refrigera a minha alma; guia-me pelas veredas da justiça, por amor do seu nome.",
          "Ainda que eu andasse pelo vale da sombra da morte, não temeria mal algum, porque tu estás comigo; a tua vara e o teu cajado me consolam.",
          "Preparas uma mesa perante mim na presença dos meus inimigos, unges a minha cabeça com óleo, o meu cálice transborda.",
          "Certamente que a bondade e a misericórdia me seguirão todos os dias da minha vida; e habitarei na casa do Senhor por longos dias.",
        )
      )
    )
    addAll(
      chapter(
        "NVI", 19, 23, listOf(
          "O Senhor é o meu pastor; de nada terei falta.",
          "Em verdes pastagens me faz repousar e me conduz a águas tranquilas;",
          "restaura-me o vigor. Guia-me nas veredas da justiça por amor do seu nome.",
          "Mesmo quando eu andar por um vale de trevas e morte, não temerei perigo algum, pois tu estás comigo; a tua vara e o teu cajado me protegem.",
          "Preparas um banquete para mim à vista dos meus inimigos. Tu me honras, ungindo a minha cabeça com óleo e fazendo transbordar o meu cálice.",
          "Sei que a bondade e a fidelidade me acompanharão todos os dias da minha vida, e voltarei à casa do Senhor enquanto eu viver.",
        )
      )
    )
    addAll(
      chapter(
        "AA", 19, 23, listOf(
          "O Senhor é o meu pastor; nada me faltará.",
          "Deitar-me faz em pastos verdejantes; guia-me mansamente a águas tranquilas.",
          "Refrigera a minha alma; guia-me pelas veredas da justiça por amor do seu nome.",
          "Ainda que eu ande pelo vale da sombra da morte, não temerei mal algum, porque tu estás comigo; a tua vara e o teu cajado me consolam.",
          "Preparas uma mesa perante mim na presença dos meus inimigos; unges com óleo a minha cabeça, o meu cálice transborda.",
          "Certamente que a bondade e a misericórdia me seguirão todos os dias da minha vida, e habitarei na casa do Senhor por longos dias.",
        )
      )
    )

    // =========================================================================
    // SALMOS 121 (Completo - 8 versículos) em ACF, NVI e AA
    // =========================================================================
    addAll(
      chapter(
        "ACF", 19, 121, listOf(
          "Levantarei os meus olhos para os montes, de onde vem o meu socorro.",
          "O meu socorro vem do Senhor que fez o céu e a terra.",
          "Não deixará vacilar o teu pé; aquele que te guarda não tosquanejará.",
          "Eis que não tosquanejará nem dormirá o guarda de Israel.",
          "O Senhor é quem te guarda; o Senhor é a tua sombra à tua direita.",
          "O sol não te molestará de dia nem a lua de noite.",
          "O Senhor te guardará de todo o mal; guardará a tua alma.",
          "O Senhor guardará a tua entrada e a tua saída, desde agora e para sempre.",
        )
      )
    )
    addAll(
      chapter(
        "NVI", 19, 121, listOf(
          "Levanto os meus olhos para os montes e pergunto: De onde me vem o socorro?",
          "O meu socorro vem do Senhor, que fez os céus e a terra.",
          "Ele não permitirá que você tropece; o seu protetor se manterá alerta,",
          "sim, o protetor de Israel não dormirá; ele está sempre alerta!",
          "O Senhor é o seu protetor; como sombra que o protege, ele está à sua direita.",
          "De dia o sol não o ferirá, nem a lua, de noite.",
          "O Senhor o protegerá de todo o mal, protegerá a sua vida.",
          "O Senhor protegerá a sua saída e a sua chegada, desde agora e para sempre.",
        )
      )
    )
    addAll(
      chapter(
        "AA", 19, 121, listOf(
          "Elevo os meus olhos para os montes; de onde me vem o socorro?",
          "O meu socorro vem do Senhor, que fez os céus e a terra.",
          "Não deixará vacilar o teu pé; aquele que te guarda não dormitará.",
          "Eis que não dormitará nem dormirá aquele que guarda a Israel.",
          "O Senhor é quem te guarda; o Senhor é a tua sombra à tua mão direita.",
          "De dia o sol não te ferirá, nem a lua de noite.",
          "O Senhor te guardará de todo o mal; ele guardará a tua vida.",
          "O Senhor guardará a tua saída e a tua entrada, desde agora e para sempre.",
        )
      )
    )

    // =========================================================================
    // SALMOS 91 (Completo - 16 versículos) em ACF, NVI e AA
    // =========================================================================
    addAll(
      chapter(
        "ACF", 19, 91, listOf(
          "Aquele que habita no esconderijo do Altíssimo, à sombra do Onipotente descansará.",
          "Direi do Senhor: Ele é o meu Deus, o meu refúgio, a minha fortaleza, e nele confiarei.",
          "Porque ele te livrará do laço do passarinheiro, e da peste perniciosa.",
          "Ele te cobrirá com as suas penas, e debaixo das suas asas te confiarás; a sua verdade será o teu escudo e broquel.",
          "Não terás medo do terror de noite nem da seta que voa de dia,",
          "Nem da peste que anda na escuridão, nem da mortandade que assola ao meio-dia.",
          "Mil cairão ao teu lado, e dez mil à tua direita, mas não chegará a ti.",
          "Somente com os teus olhos contemplarás, e verás a recompensa dos ímpios.",
          "Porque tu, ó Senhor, és o meu refúgio. No Altíssimo fizeste a tua habitação.",
          "Nenhum mal te sucederá, nem praga alguma chegará à tua tenda.",
          "Porque aos seus anjos dará ordem a teu respeito, para te guardarem em todos os teus caminhos.",
          "Eles te sustentarão nas suas mãos, para que não tropeces com o teu pé em pedra.",
          "Pisarás o leão e a cobra; calcarás aos pés o filho do leão e a serpente.",
          "Porquanto tão encarecidamente me amou, também eu o livrarei; pô-lo-ei em retiro alto, porque conheceu o meu nome.",
          "Ele me invocará, e eu lhe responderei; estarei com ele na angústia; dela o retirarei, e o glorificarei.",
          "Fartá-lo-ei com longura de dias, e lhe mostrarei a minha salvação.",
        )
      )
    )
    addAll(
      chapter(
        "NVI", 19, 91, listOf(
          "Aquele que habita no abrigo do Altíssimo e descansa à sombra do Todo-poderoso",
          "pode dizer ao Senhor: Tu és o meu refúgio e a minha fortaleza, o meu Deus, em quem confio.",
          "Ele o livrará do laço do caçador e do veneno mortal.",
          "Ele o cobrirá com as suas penas, e sob as suas asas você encontrará refúgio; a fidelidade dele será o seu escudo protetor.",
          "Você não temerá o pavor da noite, nem a flecha que voa de dia,",
          "nem a peste que se move sorrateira nas trevas, nem a praga que devasta ao meio-dia.",
          "Mil poderão cair ao seu lado, dez mil à sua direita, mas nada o atingirá.",
          "Você simplesmente olhará, e verá o castigo dos ímpios.",
          "Se você fizer do Altíssimo o seu refúgio, do Senhor o seu abrigo,",
          "nenhum mal o atingirá, desgraça alguma chegará à sua tenda.",
          "Porque a seus anjos ele dará ordens a seu respeito, para que o protejam em todos os seus caminhos;",
          "com as mãos eles o segurarão, para que você não tropece em alguma pedra.",
          "Você pisará o leão e a cobra; pisoteará o leão forte e a serpente.",
          "Porque ele me ama, eu o resgatarei; eu o protegerei, pois conhece o meu nome.",
          "Ele clamará a mim, e eu lhe responderei, e na adversidade estarei com ele; vou livrá-lo e cobri-lo de honra.",
          "Vida longa eu lhe darei, e lhe mostrarei a minha salvação.",
        )
      )
    )
    addAll(
      chapter(
        "AA", 19, 91, listOf(
          "Aquele que habita no esconderijo do Altíssimo, à sombra do Todo-Poderoso descansará.",
          "Direi do Senhor: Ele é o meu refúgio e a minha fortaleza, o meu Deus, em quem confio.",
          "Porque ele te livra do laço do passarinho, e da peste perniciosa.",
          "Ele te cobre com as suas penas, e debaixo das suas asas encontras refúgio; a sua verdade é escudo e broquel.",
          "Não temerás espanto noturno, nem seta que voe de dia,",
          "nem peste que ande na escuridão, nem mortandade que assole ao meio-dia.",
          "Mil cairão ao teu lado, e dez mil à tua direita, mas tu não serás atingido.",
          "Somente com os teus olhos olharás, e verás a recompensa dos ímpios.",
          "Porquanto fizeste do Senhor o teu refúgio, e do Altíssimo a tua habitação,",
          "nenhum mal te sucederá, nem praga alguma chegará à tua tenda.",
          "Porque aos seus anjos dará ordem a teu respeito, para te guardarem em todos os teus caminhos.",
          "Eles te sustentarão nas suas mãos, para que não tropeces em alguma pedra.",
          "Pisarás o leão e a áspide; calcarás aos pés o filho do leão e a serpente.",
          "Pois que tanto me amou, eu o livrarei; pô-lo-ei num alto retiro, porque conheceu o meu nome.",
          "Ele me invocará, e eu lhe responderei; estarei com ele na angústia; livrá-lo-ei, e o glorificarei.",
          "Com longura de dias fartá-lo-ei, e lhe mostrarei a minha salvação.",
        )
      )
    )

    // =========================================================================
    // 1 CORÍNTIOS 13 (Completo - 13 versículos) em ACF, NVI e AA
    // =========================================================================
    addAll(
      chapter(
        "ACF", 46, 13, listOf(
          "Ainda que eu falasse as línguas dos homens e dos anjos, e não tivesse amor, seria como o metal que soa ou como o sino que tine.",
          "E ainda que tivesse o dom de profecia, e conhecesse todos os mistérios e toda a ciência, e ainda que tivesse toda a fé, de maneira tal que transportasse os montes, e não tivesse amor, nada seria.",
          "E ainda que distribuísse toda a minha fortuna para sustento dos pobres, e ainda que entregasse o meu corpo para ser queimado, e não tivesse amor, nada disso me aproveitaria.",
          "O amor é sofredor, é benigno; o amor não é invejoso; o amor não trata com leviandade, não se ensoberbece.",
          "Não se porta com indecência, não busca os seus interesses, não se irrita, não suspeita mal;",
          "Não folga com a injustiça, mas folga com a verdade;",
          "Tudo sofre, tudo crê, tudo espera, tudo suporta.",
          "O amor nunca falha; mas havendo profecias, serão aniquiladas; havendo línguas, cessarão; havendo ciência, desaparecerá;",
          "Porque, em parte, conhecemos, e em parte profetizamos;",
          "Mas, quando vier o que é perfeito, então o que o é em parte será aniquilado.",
          "Quando eu era menino, falava como menino, sentia como menino, discorria como menino, mas, logo que cheguei a ser homem, acabei com as coisas de menino.",
          "Porque agora vemos por espelho em enigma, mas então veremos face a face; agora conheço em parte, mas então conhecerei como também sou conhecido.",
          "Agora, pois, permanecem a fé, a esperança e o amor, estes três, mas o maior destes é o amor.",
        )
      )
    )
    addAll(
      chapter(
        "NVI", 46, 13, listOf(
          "Ainda que eu fale as línguas dos homens e dos anjos, se não tiver amor, serei como o sino que ressoa ou como o prato que retine.",
          "Ainda que eu tenha o dom de profecia e saiba todos os mistérios e todo o conhecimento, e tenha uma fé capaz de mover montanhas, se não tiver amor, nada serei.",
          "Ainda que eu dê aos pobres tudo o que possuo e entregue o meu corpo para ser queimado, se não tiver amor, nada disso me valerá.",
          "O amor é paciente, o amor é bondoso. Não inveja, não se vangloria, não se orgulha.",
          "Não maltrata, não procura seus interesses, não se ira facilmente, não guarda rancor.",
          "O amor não se alegra com a injustiça, mas se alegra com a verdade.",
          "Tudo sofre, tudo crê, tudo espera, tudo suporta.",
          "O amor nunca perece; mas as profecias desaparecerão, as línguas cessarão, o conhecimento passará.",
          "Pois em parte conhecemos e em parte profetizamos;",
          "quando, porém, vier o que é perfeito, o que é imperfeito desaparecerá.",
          "Quando eu era menino, falava como menino, pensava como menino e raciocinava como menino. Quando me tornei homem, deixei para trás as coisas de menino.",
          "Agora, pois, vemos apenas um reflexo obscuro, como em espelho; mas, então, veremos face a face. Agora conheço em parte; então, conhecerei plenamente, da mesma forma como sou plenamente conhecido.",
          "Assim, permanecem agora estes três: a fé, a esperança e o amor. O maior deles, porém, é o amor.",
        )
      )
    )
    addAll(
      chapter(
        "AA", 46, 13, listOf(
          "Ainda que eu falasse as línguas dos homens e dos anjos, e não tivesse amor, seria como o metal que soa ou como o címbalo que retine.",
          "E ainda que tivesse o dom de profecia, e conhecesse todos os mistérios e toda a ciência, e ainda que tivesse toda a fé, de maneira tal que transportasse os montes, e não tivesse amor, nada seria.",
          "E ainda que distribuísse todos os meus bens para sustento dos pobres, e ainda que entregasse o meu corpo para ser queimado, e não tivesse amor, nada disso me aproveitaria.",
          "O amor é sofredor, é benigno; o amor não é invejoso; o amor não se vangloria, não se ensoberbece,",
          "não se porta inconvenientemente, não busca os seus próprios interesses, não se irrita, não suspeita mal;",
          "não se regozija com a injustiça, mas se regozija com a verdade;",
          "tudo sofre, tudo crê, tudo espera, tudo suporta.",
          "O amor jamais acaba; mas havendo profecias, serão aniquiladas; havendo línguas, cessarão; havendo ciência, desaparecerá;",
          "porque, em parte conhecemos, e em parte profetizamos;",
          "mas, quando vier o que é perfeito, então o que é em parte será aniquilado.",
          "Quando eu era menino, pensava como menino; mas, logo que cheguei a ser homem, acabei com as coisas de menino.",
          "Porque agora vemos como por espelho, em enigma, mas então veremos face a face; agora conheço em parte, mas então conhecerei plenamente, como também sou plenamente conhecido.",
          "Agora, pois, permanecem a fé, a esperança e o amor, estes três; mas o maior destes é o amor.",
        )
      )
    )

    // =========================================================================
    // GÊNESIS 1 (Versículos iniciais 1–5) em ACF, NVI e AA
    // =========================================================================
    addAll(
      chapter(
        "ACF", 1, 1, listOf(
          "No princípio criou Deus os céus e a terra.",
          "E a terra era sem forma e vazia; e havia trevas sobre a face do abismo; e o Espírito de Deus se movia sobre a face das águas.",
          "E disse Deus: Haja luz; e houve luz.",
          "E viu Deus que era boa a luz; e fez Deus separação entre a luz e as trevas.",
          "E Deus chamou à luz Dia; e às trevas chamou Noite. E foi a tarde e a manhã, o dia primeiro.",
        )
      )
    )
    addAll(
      chapter(
        "NVI", 1, 1, listOf(
          "No princípio Deus criou os céus e a terra.",
          "Era a terra sem forma e vazia; trevas cobriam a face do abismo, e o Espírito de Deus se movia sobre a face das águas.",
          "Disse Deus: Haja luz, e houve luz.",
          "Deus viu que a luz era boa, e separou a luz das trevas.",
          "Deus chamou à luz dia, e às trevas chamou noite. Passaram-se a tarde e a manhã; esse foi o primeiro dia.",
        )
      )
    )
    addAll(
      chapter(
        "AA", 1, 1, listOf(
          "No princípio criou Deus os céus e a terra.",
          "A terra era sem forma e vazia; e havia trevas sobre a face do abismo, mas o Espírito de Deus pairava sobre a face das águas.",
          "Disse Deus: haja luz. E houve luz.",
          "Viu Deus que a luz era boa; e fez separação entre a luz e as trevas.",
          "E Deus chamou à luz dia, e às trevas noite. E foi a tarde e a manhã, o dia primeiro.",
        )
      )
    )

    // =========================================================================
    // JOÃO 3 (Versículos-chave 16–18) em ACF, NVI e AA
    // =========================================================================
    addAll(
      keyedVerses(
        "ACF", 43, 3, listOf(
          16 to "Porque Deus amou o mundo de tal maneira que deu o seu Filho unigênito, para que todo aquele que nele crê não pereça, mas tenha a vida eterna.",
          17 to "Porque Deus enviou o seu Filho ao mundo, não para que condenasse o mundo, mas para que o mundo fosse salvo por ele.",
          18 to "Quem crê nele não é condenado; mas quem não crê já está condenado, porquanto não crê no nome do unigênito Filho de Deus.",
        )
      )
    )
    addAll(
      keyedVerses(
        "NVI", 43, 3, listOf(
          16 to "Porque Deus tanto amou o mundo que deu o seu Filho Unigênito, para que todo o que nele crer não pereça, mas tenha a vida eterna.",
          17 to "Pois Deus enviou o seu Filho ao mundo, não para condenar o mundo, mas para que este fosse salvo por meio dele.",
          18 to "Quem nele crê não é condenado, mas quem não crê já está condenado, por não crer no nome do Filho Unigênito de Deus.",
        )
      )
    )
    addAll(
      keyedVerses(
        "AA", 43, 3, listOf(
          16 to "Porque Deus amou o mundo de tal maneira que deu o seu Filho unigênito, para que todo aquele que nele crê não pereça, mas tenha a vida eterna.",
          17 to "Porque Deus enviou o seu Filho ao mundo, não para que julgasse o mundo, mas para que o mundo fosse salvo por ele.",
          18 to "Quem crê nele não é julgado; mas quem não crê, já está julgado; porquanto não crê no nome do unigênito Filho de Deus.",
        )
      )
    )

    // =========================================================================
    // JOÃO 14 (Versículos-chave 1–6 e 27) em ACF, NVI e AA
    // =========================================================================
    addAll(
      keyedVerses(
        "ACF", 43, 14, listOf(
          1 to "Não se turbe o vosso coração; credes em Deus, crede também em mim.",
          2 to "Na casa de meu Pai há muitas moradas; se não fosse assim, eu vo-lo teria dito. Vou preparar-vos lugar.",
          3 to "E quando eu for, e vos preparar lugar, virei outra vez, e vos levarei para mim mesmo, para que onde eu estiver estejais vós também.",
          4 to "Mesmo vós sabeis para onde vou, e conheceis o caminho.",
          5 to "Disse-lhe Tomé: Senhor, nós não sabemos para onde vais; e como podemos saber o caminho?",
          6 to "Disse-lhe Jesus: Eu sou o caminho, e a verdade e a vida; ninguém vem ao Pai, senão por mim.",
          27 to "Deixo-vos a paz, a minha paz vos dou; não vo-la dou como o mundo a dá. Não se turbe o vosso coração, nem se atemorize.",
        )
      )
    )
    addAll(
      keyedVerses(
        "NVI", 43, 14, listOf(
          1 to "Não se perturbe o coração de vocês. Creiam em Deus; creiam também em mim.",
          2 to "Na casa de meu Pai há muitos aposentos; se não fosse assim, eu teria dito a vocês. Vou preparar lugar para vocês.",
          3 to "E se eu for e preparar lugar para vocês, voltarei e os levarei para mim, para que vocês estejam onde eu estiver.",
          4 to "Vocês conhecem o caminho para onde vou.",
          5 to "Disse-lhe Tomé: Senhor, não sabemos para onde vais; como então podemos saber o caminho?",
          6 to "Respondeu Jesus: Eu sou o caminho, a verdade e a vida. Ninguém vem ao Pai, a não ser por mim.",
          27 to "Deixo a paz a vocês; a minha paz dou a vocês. Não a dou como o mundo a dá. Não se perturbe o seu coração, nem tenham medo.",
        )
      )
    )
    addAll(
      keyedVerses(
        "AA", 43, 14, listOf(
          1 to "Não se turbe o vosso coração; credes em Deus, crede também em mim.",
          2 to "Na casa de meu Pai há muitas moradas; se não fosse assim, eu vo-lo teria dito; vou preparar-vos lugar.",
          3 to "E, se eu for e vos preparar lugar, virei outra vez, e vos tomarei para mim mesmo, para que onde eu estiver estejais vós também.",
          4 to "E para onde eu vou vós conheceis o caminho.",
          5 to "Disse-lhe Tomé: Senhor, não sabemos para onde vais; e como podemos saber o caminho?",
          6 to "Respondeu-lhe Jesus: Eu sou o caminho, e a verdade, e a vida; ninguém vem ao Pai, senão por mim.",
          27 to "Deixo-vos a paz, a minha paz vos dou; eu não vo-la dou como o mundo a dá. Não se turbe o vosso coração, nem se atemorize.",
        )
      )
    )

    // =========================================================================
    // FILIPENSES 4 (Versículos 4–13) em ACF, NVI e AA
    // =========================================================================
    addAll(
      keyedVerses(
        "ACF", 50, 4, listOf(
          4 to "Regozijai-vos sempre no Senhor; outra vez digo, regozijai-vos.",
          5 to "Seja a vossa equidade notória a todos os homens. Perto está o Senhor.",
          6 to "Não estejais inquietos por coisa alguma; antes as vossas petições sejam em tudo conhecidas diante de Deus pela oração e súplica, com ação de graças.",
          7 to "E a paz de Deus, que excede todo o entendimento, guardará os vossos corações e os vossos sentimentos em Cristo Jesus.",
          8 to "Quanto ao mais, irmãos, tudo o que é verdadeiro, tudo o que é honesto, tudo o que é justo, tudo o que é puro, tudo o que é amável, tudo o que é de boa fama, se há alguma virtude, e se há algum louvor, nisso pensai.",
          9 to "O que também aprendestes, e recebestes, e ouvistes, e vistes em mim, isso fazei; e o Deus de paz será convosco.",
          10 to "Ora, muito me regozijei no Senhor por finalmente reviver a vossa lembrança de mim; pois já vos tínheis lembrado, mas não tínheis tido oportunidade.",
          11 to "Não digo isto como por necessidade, porque já aprendi a contentar-me com o que tenho.",
          12 to "Sei estar abatido, e sei também ter abundância; em toda a maneira, e em todas as coisas estou instruído, tanto a ter fartura, como a ter fome; tanto a ter abundância, como a padecer necessidade.",
          13 to "Posso todas as coisas em Cristo que me fortalece.",
        )
      )
    )
    addAll(
      keyedVerses(
        "NVI", 50, 4, listOf(
          4 to "Alegrem-se sempre no Senhor. Novamente direi: alegrem-se!",
          5 to "Seja a amabilidade de vocês conhecida por todos. Perto está o Senhor.",
          6 to "Não andem ansiosos por coisa alguma, mas em tudo, pela oração e súplicas, e com ação de graças, apresentem seus pedidos a Deus.",
          7 to "E a paz de Deus, que excede todo o entendimento, guardará o coração e a mente de vocês em Cristo Jesus.",
          8 to "Finalmente, irmãos, tudo o que for verdadeiro, tudo o que for nobre, tudo o que for correto, tudo o que for puro, tudo o que for amável, tudo o que for de boa fama, se houver algo de excelente ou digno de louvor, pensem nessas coisas.",
          9 to "Tudo o que vocês aprenderam, receberam, ouviram e viram em mim, ponham-no em prática. E o Deus da paz estará com vocês.",
          10 to "Alegro-me grandemente no Senhor, porque finalmente vocês renovaram o seu interesse por mim. De fato, vocês já se interessavam, mas não tinham oportunidade para demonstrá-lo.",
          11 to "Não estou dizendo isso porque esteja necessitado, pois aprendi a adaptar-me a toda e qualquer circunstância.",
          12 to "Sei o que é passar necessidade e sei o que é ter fartura. Aprendi o segredo de viver contente em toda e qualquer situação, seja bem alimentado, seja com fome, tendo muito, ou passando necessidade.",
          13 to "Tudo posso naquele que me fortalece.",
        )
      )
    )
    addAll(
      keyedVerses(
        "AA", 50, 4, listOf(
          4 to "Regozijai-vos sempre no Senhor; outra vez digo, regozijai-vos.",
          5 to "Seja a vossa moderação conhecida de todos os homens. Perto está o Senhor.",
          6 to "Não andeis ansiosos por coisa alguma; antes em tudo sejam os vossos pedidos conhecidos diante de Deus pela oração e súplica com ações de graças;",
          7 to "e a paz de Deus, que excede todo o entendimento, guardará os vossos corações e os vossos pensamentos em Cristo Jesus.",
          8 to "Quanto ao mais, irmãos, tudo o que é verdadeiro, tudo o que é honesto, tudo o que é justo, tudo o que é puro, tudo o que é amável, tudo o que é de boa fama, se há alguma virtude, e se há algum louvor, nisso pensai.",
          9 to "O que também aprendestes, e recebestes, e ouvistes, e vistes em mim, isso praticai; e o Deus de paz será convosco.",
          10 to "Ora, muito me regozijo no Senhor por terdes finalmente renovado o vosso cuidado para comigo; do qual na verdade já estáveis lembrados, mas vos faltava oportunidade.",
          11 to "Não digo isto por causa de necessidade, porque já aprendi a contentar-me com as circunstâncias em que me encontre.",
          12 to "Sei passar falta, e sei também ter abundância; em toda maneira e em todas as coisas estou experimentado, tanto em ter fartura, como em passar fome; tanto em ter abundância, como em padecer necessidade.",
          13 to "Posso todas as coisas naquele que me fortalece.",
        )
      )
    )
  }
}
