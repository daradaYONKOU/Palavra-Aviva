package com.example.data.model

import java.text.Normalizer

enum class Testament(val label: String) {
  OLD("Antigo Testamento"),
  NEW("Novo Testamento"),
}

enum class BookCategory(
  val id: String,
  val label: String,
  val testament: Testament,
  val order: Int,
) {
  LAW("law", "Lei", Testament.OLD, 1),
  OT_HISTORY("ot_history", "História", Testament.OLD, 2),
  POETRY("poetry", "Poesia", Testament.OLD, 3),
  PROPHETS("prophets", "Profetas", Testament.OLD, 4),
  GOSPELS("gospels", "Evangelho", Testament.NEW, 5),
  NT_HISTORY("nt_history", "História", Testament.NEW, 6),
  LETTERS("letters", "Cartas", Testament.NEW, 7),
  PROPHECY("prophecy", "Profecia", Testament.NEW, 8),
}

data class BibleBook(
  val id: Int, // 1..66 canonical order
  val abbrev: String, // e.g., "gn", "sl", "jo"
  val displayAbbrev: String, // e.g., "Gn", "Sl", "Jo"
  val name: String, // Portuguese name
  val testament: Testament,
  val chapters: Int,
  val aliases: List<String> = emptyList(),
) {
  val category: BookCategory
    get() = when (id) {
      in 1..5 -> BookCategory.LAW
      in 6..17 -> BookCategory.OT_HISTORY
      in 18..22 -> BookCategory.POETRY
      in 23..39 -> BookCategory.PROPHETS
      in 40..43 -> BookCategory.GOSPELS
      44 -> BookCategory.NT_HISTORY
      in 45..65 -> BookCategory.LETTERS
      else -> BookCategory.PROPHECY
    }
}

data class BibleVersionInfo(
  val id: String,
  val code: String,
  val name: String,
  val language: String,
  val description: String,
  val bollsCode: String? = null,
  val fullDownloadUrl: String? = null,
  val isBuiltInBase: Boolean = false,
  val isCustom: Boolean = false,
)

data class ReadingPlanDay(
  val dayNumber: Int,
  val title: String,
  val bookId: Int,
  val chapter: Int,
  val summary: String,
)

data class ReadingPlan(
  val id: String,
  val title: String,
  val subtitle: String,
  val category: String,
  val days: List<ReadingPlanDay>,
)

data class DailyVerseRef(
  val bookId: Int,
  val chapter: Int,
  val verse: Int,
)

data class ParsedReference(
  val book: BibleBook,
  val chapter: Int,
  val verse: Int? = null,
)

object BibleCatalog {

  val versions: List<BibleVersionInfo> = listOf(
    BibleVersionInfo(
      id = "ACF",
      code = "ACF",
      name = "Almeida Corrigida Fiel",
      language = "Português",
      description = "Tradução clássica, fiel ao Textus Receptus, amplamente usada no estudo tradicional.",
      bollsCode = "ACF",
      fullDownloadUrl = "https://raw.githubusercontent.com/thiagobodruk/bible/master/json/pt_acf.json",
      isBuiltInBase = true,
    ),
    BibleVersionInfo(
      id = "NVI",
      code = "NVI",
      name = "Nova Versão Internacional",
      language = "Português",
      description = "Linguagem clara, fluida e contemporânea, equilibrando precisão e naturalidade.",
      bollsCode = "NVI",
      fullDownloadUrl = "https://raw.githubusercontent.com/thiagobodruk/bible/master/json/pt_nvi.json",
      isBuiltInBase = true,
    ),
    BibleVersionInfo(
      id = "AA",
      code = "AA",
      name = "Almeida Revisada Imprensa Bíblica",
      language = "Português",
      description = "Edição clássica revisada com vocabulário reverente e cadência literária.",
      bollsCode = null,
      fullDownloadUrl = "https://raw.githubusercontent.com/thiagobodruk/bible/master/json/pt_aa.json",
      isBuiltInBase = true,
    ),
    BibleVersionInfo(
      id = "ARA",
      code = "ARA",
      name = "Almeida Revista e Atualizada",
      language = "Português",
      description = "Consagrada tradução brasileira com português formal e rigor textual.",
      bollsCode = "ARA",
      fullDownloadUrl = null,
    ),
    BibleVersionInfo(
      id = "NTLH",
      code = "NTLH",
      name = "Nova Tradução na Linguagem de Hoje",
      language = "Português",
      description = "Equivalência dinâmica de fácil leitura, ideal para devocionais diários.",
      bollsCode = "NTLH",
      fullDownloadUrl = null,
    ),
    BibleVersionInfo(
      id = "NVT",
      code = "NVT",
      name = "Nova Versão Transformadora",
      language = "Português",
      description = "Clareza contemporânea que preserva a força poética e narrativa do texto.",
      bollsCode = "NVT",
      fullDownloadUrl = null,
    ),
    BibleVersionInfo(
      id = "KJV",
      code = "KJV",
      name = "King James Version",
      language = "Inglês",
      description = "Clássica versão inglesa de 1611, excelente para comparação textual.",
      bollsCode = "KJV",
      fullDownloadUrl = "https://raw.githubusercontent.com/thiagobodruk/bible/master/json/en_kjv.json",
    ),
  )

  val books: List<BibleBook> = listOf(
    // Antigo Testamento (39 livros)
    BibleBook(1, "gn", "Gn", "Gênesis", Testament.OLD, 50, listOf("gen", "genesis")),
    BibleBook(2, "ex", "Êx", "Êxodo", Testament.OLD, 40, listOf("ex", "exodo")),
    BibleBook(3, "lv", "Lv", "Levítico", Testament.OLD, 27, listOf("lev", "levitico")),
    BibleBook(4, "nm", "Nm", "Números", Testament.OLD, 36, listOf("num", "numeros")),
    BibleBook(5, "dt", "Dt", "Deuteronômio", Testament.OLD, 34, listOf("deut", "deuteronomio")),
    BibleBook(6, "js", "Js", "Josué", Testament.OLD, 24, listOf("jos", "josue")),
    BibleBook(7, "jz", "Jz", "Juízes", Testament.OLD, 21, listOf("jui", "juizes")),
    BibleBook(8, "rt", "Rt", "Rute", Testament.OLD, 4, listOf("rut", "rute")),
    BibleBook(9, "1sm", "1Sm", "1 Samuel", Testament.OLD, 31, listOf("1sam", "1 sm", "i samuel")),
    BibleBook(10, "2sm", "2Sm", "2 Samuel", Testament.OLD, 24, listOf("2sam", "2 sm", "ii samuel")),
    BibleBook(11, "1rs", "1Rs", "1 Reis", Testament.OLD, 22, listOf("1rs", "1 rs", "i reis")),
    BibleBook(12, "2rs", "2Rs", "2 Reis", Testament.OLD, 25, listOf("2rs", "2 rs", "ii reis")),
    BibleBook(13, "1cr", "1Cr", "1 Crônicas", Testament.OLD, 29, listOf("1cr", "1 cr", "1 cronicas")),
    BibleBook(14, "2cr", "2Cr", "2 Crônicas", Testament.OLD, 36, listOf("2cr", "2 cr", "2 cronicas")),
    BibleBook(15, "ed", "Ed", "Esdras", Testament.OLD, 10, listOf("esd", "esdras")),
    BibleBook(16, "ne", "Ne", "Neemias", Testament.OLD, 13, listOf("nee", "neemias")),
    BibleBook(17, "et", "Et", "Ester", Testament.OLD, 10, listOf("est", "ester")),
    BibleBook(18, "job", "Jó", "Jó", Testament.OLD, 42, listOf("jo", "jó")),
    BibleBook(19, "sl", "Sl", "Salmos", Testament.OLD, 150, listOf("sal", "sl", "salmo", "ps")),
    BibleBook(20, "pv", "Pv", "Provérbios", Testament.OLD, 31, listOf("prov", "pv", "proverbios")),
    BibleBook(21, "ec", "Ec", "Eclesiastes", Testament.OLD, 12, listOf("ecl", "eclesiastes")),
    BibleBook(22, "ct", "Ct", "Cânticos", Testament.OLD, 8, listOf("cant", "canticos", "cantares")),
    BibleBook(23, "is", "Is", "Isaías", Testament.OLD, 66, listOf("isa", "isaias")),
    BibleBook(24, "jr", "Jr", "Jeremias", Testament.OLD, 52, listOf("jer", "jeremias")),
    BibleBook(25, "lm", "Lm", "Lamentações", Testament.OLD, 5, listOf("lam", "lamentacoes")),
    BibleBook(26, "ez", "Ez", "Ezequiel", Testament.OLD, 48, listOf("eze", "ezequiel")),
    BibleBook(27, "dn", "Dn", "Daniel", Testament.OLD, 12, listOf("dan", "daniel")),
    BibleBook(28, "os", "Os", "Oséias", Testament.OLD, 14, listOf("ose", "oseias")),
    BibleBook(29, "jl", "Jl", "Joel", Testament.OLD, 3, listOf("joe", "joel")),
    BibleBook(30, "am", "Am", "Amós", Testament.OLD, 9, listOf("amo", "amos")),
    BibleBook(31, "ob", "Ob", "Obadias", Testament.OLD, 1, listOf("oba", "obadias")),
    BibleBook(32, "jn", "Jn", "Jonas", Testament.OLD, 4, listOf("jon", "jonas")),
    BibleBook(33, "mq", "Mq", "Miquéias", Testament.OLD, 7, listOf("miq", "miqueias")),
    BibleBook(34, "na", "Na", "Naum", Testament.OLD, 3, listOf("nau", "naum")),
    BibleBook(35, "hc", "Hc", "Habacuque", Testament.OLD, 3, listOf("hab", "habacuque")),
    BibleBook(36, "sf", "Sf", "Sofonias", Testament.OLD, 3, listOf("sof", "sofonias")),
    BibleBook(37, "ag", "Ag", "Ageu", Testament.OLD, 2, listOf("age", "ageu")),
    BibleBook(38, "zc", "Zc", "Zacarias", Testament.OLD, 14, listOf("zac", "zacarias")),
    BibleBook(39, "ml", "Ml", "Malaquias", Testament.OLD, 4, listOf("mal", "malaquias")),
    // Novo Testamento (27 livros)
    BibleBook(40, "mt", "Mt", "Mateus", Testament.NEW, 28, listOf("mat", "mateus")),
    BibleBook(41, "mc", "Mc", "Marcos", Testament.NEW, 16, listOf("mar", "marcos")),
    BibleBook(42, "lc", "Lc", "Lucas", Testament.NEW, 24, listOf("luc", "lucas")),
    BibleBook(43, "jo", "Jo", "João", Testament.NEW, 21, listOf("joao", "joa", "jn")),
    BibleBook(44, "at", "At", "Atos", Testament.NEW, 28, listOf("ato", "atos")),
    BibleBook(45, "rm", "Rm", "Romanos", Testament.NEW, 16, listOf("rom", "romanos")),
    BibleBook(46, "1co", "1Co", "1 Coríntios", Testament.NEW, 16, listOf("1cor", "1 co", "1 corintios")),
    BibleBook(47, "2co", "2Co", "2 Coríntios", Testament.NEW, 13, listOf("2cor", "2 co", "2 corintios")),
    BibleBook(48, "gl", "Gl", "Gálatas", Testament.NEW, 6, listOf("gal", "galatas")),
    BibleBook(49, "ef", "Ef", "Efésios", Testament.NEW, 6, listOf("efe", "efesios")),
    BibleBook(50, "fp", "Fp", "Filipenses", Testament.NEW, 4, listOf("fil", "fp", "filipenses")),
    BibleBook(51, "cl", "Cl", "Colossenses", Testament.NEW, 4, listOf("col", "colossenses")),
    BibleBook(52, "1ts", "1Ts", "1 Tessalonicenses", Testament.NEW, 5, listOf("1tes", "1 ts")),
    BibleBook(53, "2ts", "2Ts", "2 Tessalonicenses", Testament.NEW, 3, listOf("2tes", "2 ts")),
    BibleBook(54, "1tm", "1Tm", "1 Timóteo", Testament.NEW, 6, listOf("1tim", "1 tm", "1 timoteo")),
    BibleBook(55, "2tm", "2Tm", "2 Timóteo", Testament.NEW, 4, listOf("2tim", "2 tm", "2 timoteo")),
    BibleBook(56, "tt", "Tt", "Tito", Testament.NEW, 3, listOf("tit", "tito")),
    BibleBook(57, "fm", "Fm", "Filemom", Testament.NEW, 1, listOf("flm", "filemom")),
    BibleBook(58, "hb", "Hb", "Hebreus", Testament.NEW, 13, listOf("heb", "hebreus")),
    BibleBook(59, "tg", "Tg", "Tiago", Testament.NEW, 5, listOf("tia", "tiago")),
    BibleBook(60, "1pe", "1Pe", "1 Pedro", Testament.NEW, 5, listOf("1ped", "1 pe", "1 pedro")),
    BibleBook(61, "2pe", "2Pe", "2 Pedro", Testament.NEW, 3, listOf("2ped", "2 pe", "2 pedro")),
    BibleBook(62, "1jo", "1Jo", "1 João", Testament.NEW, 5, listOf("1joao", "1 jo", "1 joão")),
    BibleBook(63, "2jo", "2Jo", "2 João", Testament.NEW, 1, listOf("2joao", "2 jo", "2 joão")),
    BibleBook(64, "3jo", "3Jo", "3 João", Testament.NEW, 1, listOf("3joao", "3 jo", "3 joão")),
    BibleBook(65, "jd", "Jd", "Judas", Testament.NEW, 1, listOf("jud", "judas")),
    BibleBook(66, "ap", "Ap", "Apocalipse", Testament.NEW, 22, listOf("apoc", "apocalipse", "rev")),
  )

  private val booksById = books.associateBy { it.id }

  fun bookById(id: Int): BibleBook = booksById[id] ?: books.first()

  fun bookByAbbrev(abbrev: String): BibleBook? {
    val norm = normalize(abbrev)
    return books.find {
      normalize(it.abbrev) == norm ||
        normalize(it.displayAbbrev) == norm ||
        it.aliases.any { a -> normalize(a) == norm }
    }
  }

  val dailyVerses: List<DailyVerseRef> = listOf(
    DailyVerseRef(19, 23, 1),
    DailyVerseRef(43, 3, 16),
    DailyVerseRef(50, 4, 13),
    DailyVerseRef(19, 121, 1),
    DailyVerseRef(43, 14, 6),
    DailyVerseRef(19, 91, 1),
    DailyVerseRef(46, 13, 13),
    DailyVerseRef(1, 1, 1),
    DailyVerseRef(43, 14, 27),
    DailyVerseRef(50, 4, 6),
    DailyVerseRef(19, 23, 4),
    DailyVerseRef(46, 13, 4),
  )

  val readingPlans: List<ReadingPlan> = listOf(
    ReadingPlan(
      id = "psalms_comfort",
      title = "Salmos de Consolo e Confiança",
      subtitle = "Leituras serenas para fortalecer a fé no dia a dia",
      category = "Devocional",
      days = listOf(
        ReadingPlanDay(1, "O Senhor é o meu Pastor", 19, 23, "Descanso e cuidado sob a direção de Deus."),
        ReadingPlanDay(2, "À sombra do Onipotente", 19, 91, "Refúgio e proteção em tempos difíceis."),
        ReadingPlanDay(3, "De onde vem o socorro", 19, 121, "O guarda de Israel nunca dorme."),
        ReadingPlanDay(4, "A minha luz e salvação", 19, 27, "Coragem diante do medo e da incerteza."),
        ReadingPlanDay(5, "Deus é o nosso refúgio", 19, 46, "Quietude e firmeza mesmo quando tudo muda."),
        ReadingPlanDay(6, "Oração de renovação", 19, 51, "Arrependimento sincero e coração novo."),
        ReadingPlanDay(7, "Ações de graças", 19, 103, "Bendize, ó minha alma, ao Senhor."),
      ),
    ),
    ReadingPlan(
      id = "essentials_grace",
      title = "Essenciais da Graça e do Amor",
      subtitle = "Passagens fundamentais já inclusas offline no app",
      category = "Offline",
      days = listOf(
        ReadingPlanDay(1, "No princípio", 1, 1, "A criação dos céus e da terra pela Palavra."),
        ReadingPlanDay(2, "O novo nascimento", 43, 3, "O amor de Deus revelado ao mundo."),
        ReadingPlanDay(3, "O Caminho, a Verdade e a Vida", 43, 14, "Consolo e promessa aos discípulos."),
        ReadingPlanDay(4, "O caminho mais excelente", 46, 13, "O hino eterno ao amor."),
        ReadingPlanDay(5, "A paz que excede o entendimento", 50, 4, "Alegria e contentamento em toda circunstância."),
        ReadingPlanDay(6, "O Bom Pastor", 19, 23, "Confiança plena no cuidado divino."),
        ReadingPlanDay(7, "Sob as asas do Altíssimo", 19, 91, "Segurança e promessa de livramento."),
      ),
    ),
    ReadingPlan(
      id = "john_journey",
      title = "Jornada pelo Evangelho de João",
      subtitle = "Conheça os sinais e ensinos de Jesus em 10 leituras",
      category = "Evangelhos",
      days = listOf(
        ReadingPlanDay(1, "O Verbo se fez carne", 43, 1, "A luz que brilha nas trevas."),
        ReadingPlanDay(2, "As bodas de Caná", 43, 2, "O primeiro sinal em Galileia."),
        ReadingPlanDay(3, "Nicodemos e a vida eterna", 43, 3, "Nascer da água e do Espírito."),
        ReadingPlanDay(4, "A mulher samaritana", 43, 4, "A água viva que sacia para sempre."),
        ReadingPlanDay(5, "O pão da vida", 43, 6, "Alimentando a multidão e ensinando a fé."),
        ReadingPlanDay(6, "O Bom Pastor", 43, 10, "As minhas ovelhas ouvem a minha voz."),
        ReadingPlanDay(7, "A videira verdadeira", 43, 15, "Permanecendo em Cristo para dar fruto."),
        ReadingPlanDay(8, "A oração sacerdotal", 43, 17, "Unidade e glória dos discípulos."),
        ReadingPlanDay(9, "A ressurreição", 43, 20, "A paz seja convosco."),
        ReadingPlanDay(10, "Restauração à beira-mar", 43, 21, "Amas-me mais do que estes?"),
      ),
    ),
    ReadingPlan(
      id = "proverbs_wisdom",
      title = "Sabedoria de Provérbios",
      subtitle = "Princípios práticos para decisões, palavras e caráter",
      category = "Sabedoria",
      days = listOf(
        ReadingPlanDay(1, "O temor do Senhor", 20, 1, "O princípio do conhecimento."),
        ReadingPlanDay(2, "Confia no Senhor", 20, 3, "Direção para os teus caminhos."),
        ReadingPlanDay(3, "Guarda o teu coração", 20, 4, "Dele procedem as fontes da vida."),
        ReadingPlanDay(4, "Sabedoria que clama", 20, 8, "Mais preciosa que o ouro fino."),
        ReadingPlanDay(5, "Palavras que curam", 20, 15, "A resposta branda desvia o furor."),
        ReadingPlanDay(6, "Planos e propósitos", 20, 16, "O coração planeja, mas Deus dirige."),
        ReadingPlanDay(7, "Caráter virtuoso", 20, 31, "Sabedoria, bondade e temor do Senhor."),
      ),
    ),
  )

  fun normalize(input: String): String {
    val decomposed = Normalizer.normalize(input.trim().lowercase(), Normalizer.Form.NFD)
    return decomposed.replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
  }

  /**
   * Parses natural Portuguese Bible references like:
   * "João 3:16", "jo 3 16", "Sl 23", "1 Coríntios 13:4", "gn1", "ap 21:4"
   */
  fun parseReference(raw: String): ParsedReference? {
    val cleaned = raw.trim()
      .replace(Regex("\\s+"), " ")
    if (cleaned.isBlank()) return null

    val regex = Regex("^([1-3]?\\s*[A-Za-zÀ-ÿ]+)\\s*(\\d+)(?:\\s*[:.,\\s]\\s*(\\d+))?$")
    val match = regex.matchEntire(cleaned) ?: return null
    val bookPart = normalize(match.groupValues[1].replace(" ", ""))
    val chapterNum = match.groupValues[2].toIntOrNull() ?: return null
    val verseNum = match.groupValues[3].takeIf { it.isNotBlank() }?.toIntOrNull()

    val book = books.find { b ->
      val nName = normalize(b.name.replace(" ", ""))
      val nAbbrev = normalize(b.abbrev)
      val nDisp = normalize(b.displayAbbrev)
      nName == bookPart ||
        nAbbrev == bookPart ||
        nDisp == bookPart ||
        b.aliases.any { normalize(it.replace(" ", "")) == bookPart } ||
        (bookPart.length >= 3 && nName.startsWith(bookPart))
    } ?: return null

    if (chapterNum !in 1..book.chapters) return null
    return ParsedReference(book = book, chapter = chapterNum, verse = verseNum)
  }

  fun formatReference(bookId: Int, chapter: Int, verse: Int? = null): String {
    val book = bookById(bookId)
    return if (verse != null) "${book.name} $chapter:$verse" else "${book.name} $chapter"
  }
}
