package com.anchor.app.content

/** Localizes book names while preserving the reference's chapter and verse numbers. */
object BibleReferenceLabels {
    private val portugueseBooks = mapOf(
        "1 Corinthians" to "1 Coríntios",
        "1 John" to "1 João",
        "1 Peter" to "1 Pedro",
        "1 Thessalonians" to "1 Tessalonicenses",
        "2 Corinthians" to "2 Coríntios",
        "2 Timothy" to "2 Timóteo",
        "Colossians" to "Colossenses",
        "Ecclesiastes" to "Eclesiastes",
        "Ephesians" to "Efésios",
        "Esther" to "Ester",
        "Galatians" to "Gálatas",
        "Hebrews" to "Hebreus",
        "Isaiah" to "Isaías",
        "James" to "Tiago",
        "Job" to "Jó",
        "John" to "João",
        "Joshua" to "Josué",
        "Lamentations" to "Lamentações",
        "Luke" to "Lucas",
        "Mark" to "Marcos",
        "Matthew" to "Mateus",
        "Micah" to "Miqueias",
        "Philippians" to "Filipenses",
        "Proverbs" to "Provérbios",
        "Psalm" to "Salmo",
        "Romans" to "Romanos",
        "Sirach" to "Eclesiástico",
        "Tobit" to "Tobias",
    )

    fun localized(reference: String, portuguese: Boolean): String {
        if (!portuguese) return reference
        val book = portugueseBooks.keys.firstOrNull { reference.startsWith("$it ") } ?: return reference
        return portugueseBooks.getValue(book) + reference.removePrefix(book)
    }
}
