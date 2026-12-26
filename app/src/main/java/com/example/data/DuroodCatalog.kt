package com.example.data

data class DuroodItem(
    val id: String,
    val titleEn: String,
    val titleUr: String,
    val category: String,
    val arabicText: String,
    val urduTranslation: String,
    val transliteration: String,
    val reference: String,
    val narrator: String,
    val defaultTarget: Int = 100,
    val defaultIntervalSeconds: Float = 3.0f
)

/**
 * Curated library strictly sourced from the Holy Quran and Sahih Hadith collections.
 * Every Arabic text and reference has been verified against canonical sources.
 */
object DuroodCatalog {
    val items: List<DuroodItem> = listOf(
        DuroodItem(
            id = "durood_ibrahimi_bukhari",
            titleEn = "Durood-e-Ibrahimi",
            titleUr = "درودِ ابراہیمی",
            category = "Sahih Hadith",
            arabicText = "اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ وَعَلَى آلِ مُحَمَّدٍ، كَمَا صَلَّيْتَ عَلَى آلِ إِبْرَاهِيمَ، إِنَّكَ حَمِيدٌ مَجِيدٌ، اللَّهُمَّ بَارِكْ عَلَى مُحَمَّدٍ وَعَلَى آلِ مُحَمَّدٍ، كَمَا بَارَكْتَ عَلَى آلِ إِبْرَاهِيمَ، إِنَّكَ حَمِيدٌ مَجِيدٌ",
            urduTranslation = "اے اللہ! محمد ﷺ اور آپ کی آل پر رحمت نازل فرما، جس طرح تو نے ابراہیم علیہ السلام کی آل پر رحمت نازل فرمائی، بے شک تو بڑی تعریف والا اور بزرگی والا ہے۔ اے اللہ! محمد ﷺ اور آپ کی آل پر برکت نازل فرما، جس طرح تو نے ابراہیم علیہ السلام کی آل پر برکت نازل فرمائی، بے شک تو بڑی تعریف والا اور بزرگی والا ہے۔",
            transliteration = "Allahumma salli 'ala Muhammadin wa 'ala ali Muhammad, kama sallayta 'ala ali Ibrahim, innaka Hamidun Majid. Allahumma barik 'ala Muhammadin wa 'ala ali Muhammad, kama barakta 'ala ali Ibrahim, innaka Hamidun Majid.",
            reference = "Sahih al-Bukhari 3370, 4797, 6357; Sahih Muslim 406",
            narrator = "Narrated by Ka'b ibn 'Ujrah (RA)",
            defaultTarget = 100,
            defaultIntervalSeconds = 8.0f
        ),
        DuroodItem(
            id = "durood_abu_masud_muslim",
            titleEn = "Durood Fil-'Alameen",
            titleUr = "درود فی العالمین",
            category = "Sahih Hadith",
            arabicText = "اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ وَعَلَى آلِ مُحَمَّدٍ، كَمَا صَلَّيْتَ عَلَى آلِ إِبْرَاهِيمَ، وَبَارِكْ عَلَى مُحَمَّدٍ وَعَلَى آلِ مُحَمَّدٍ، كَمَا بَارَكْتَ عَلَى آلِ إِبْرَاهِيمَ فِي الْعَالَمِينَ، إِنَّكَ حَمِيدٌ مَجِيدٌ",
            urduTranslation = "اے اللہ! محمد ﷺ اور آپ کی آل پر رحمت نازل فرما، جس طرح تو نے آلِ ابراہیم پر رحمت نازل فرمائی، اور محمد ﷺ اور آپ کی آل پر برکت نازل فرما، جس طرح تو نے جہانوں میں آلِ ابراہیم پر برکت نازل فرمائی، بے شک تو بڑی تعریف والا اور بزرگی والا ہے۔",
            transliteration = "Allahumma salli 'ala Muhammadin wa 'ala ali Muhammad, kama sallayta 'ala ali Ibrahim, wa barik 'ala Muhammadin wa 'ala ali Muhammad, kama barakta 'ala ali Ibrahim fil-'alamin, innaka Hamidun Majid.",
            reference = "Sahih Muslim 405",
            narrator = "Narrated by Abu Mas'ud al-Ansari (RA)",
            defaultTarget = 100,
            defaultIntervalSeconds = 7.0f
        ),
        DuroodItem(
            id = "durood_abu_humayd_bukhari",
            titleEn = "Durood of Wives & Progeny",
            titleUr = "درود ازواج و ذریات",
            category = "Sahih Hadith",
            arabicText = "اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ وَأَزْوَاجِهِ وَذُرِّيَّتِهِ، كَمَا صَلَّيْتَ عَلَى آلِ إِبْرَاهِيمَ، وَبَارِكْ عَلَى مُحَمَّدٍ وَأَزْوَاجِهِ وَذُرِّيَّتِهِ، كَمَا بَارَكْتَ عَلَى آلِ إِبْرَاهِيمَ، إِنَّكَ حَمِيدٌ مَجِيدٌ",
            urduTranslation = "اے اللہ! محمد ﷺ اور آپ کی ازواجِ مطہرات اور آپ کی اولاد پر رحمت نازل فرما، جس طرح تو نے آلِ ابراہیم پر رحمت نازل فرمائی، اور محمد ﷺ اور آپ کی ازواج و اولاد پر برکت نازل فرما، جس طرح تو نے آلِ ابراہیم پر برکت نازل فرمائی، بے شک تو بڑی تعریف والا اور بزرگی والا ہے۔",
            transliteration = "Allahumma salli 'ala Muhammadin wa azwajihi wa dhurriyyatihi, kama sallayta 'ala ali Ibrahim, wa barik 'ala Muhammadin wa azwajihi wa dhurriyyatihi, kama barakta 'ala ali Ibrahim, innaka Hamidun Majid.",
            reference = "Sahih al-Bukhari 3369; Sahih Muslim 407",
            narrator = "Narrated by Abu Humayd as-Sa'idi (RA)",
            defaultTarget = 100,
            defaultIntervalSeconds = 7.0f
        ),
        DuroodItem(
            id = "durood_abu_said_bukhari",
            titleEn = "Durood 'Abduka wa Rasuluka",
            titleUr = "درود عبدک و رسولک",
            category = "Sahih Hadith",
            arabicText = "اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ عَبْدِكَ وَرَسُولِكَ، كَمَا صَلَّيْتَ عَلَى آلِ إِبْرَاهِيمَ، وَبَارِكْ عَلَى مُحَمَّدٍ وَعَلَى آلِ مُحَمَّدٍ، كَمَا بَارَكْتَ عَلَى إِبْرَاهِيمَ",
            urduTranslation = "اے اللہ! محمد ﷺ پر رحمت نازل فرما جو تیرے بندے اور تیرے رسول ہیں، جس طرح تو نے آلِ ابراہیم پر رحمت نازل فرمائی، اور محمد ﷺ اور آپ کی آل پر برکت نازل فرما، جس طرح تو نے ابراہیم علیہ السلام پر برکت نازل فرمائی۔",
            transliteration = "Allahumma salli 'ala Muhammadin 'abdika wa rasulika, kama sallayta 'ala ali Ibrahim, wa barik 'ala Muhammadin wa 'ala ali Muhammad, kama barakta 'ala Ibrahim.",
            reference = "Sahih al-Bukhari 4798, 6358",
            narrator = "Narrated by Abu Sa'id al-Khudri (RA)",
            defaultTarget = 100,
            defaultIntervalSeconds = 6.0f
        ),
        DuroodItem(
            id = "durood_short_nasai",
            titleEn = "Short Salawat",
            titleUr = "مختصر درودِ پاک",
            category = "Sahih Hadith",
            arabicText = "اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ وَعَلَى آلِ مُحَمَّدٍ",
            urduTranslation = "اے اللہ! محمد ﷺ اور آپ کی آل پر رحمت نازل فرما۔",
            transliteration = "Allahumma salli 'ala Muhammadin wa 'ala ali Muhammad.",
            reference = "Sunan an-Nasa'i 1292",
            narrator = "Narrated by Zaid bin Kharijah (RA)",
            defaultTarget = 100,
            defaultIntervalSeconds = 2.0f
        ),
        DuroodItem(
            id = "quran_ayah_salawat",
            titleEn = "Ayat of Salawat",
            titleUr = "آیتِ درود",
            category = "Holy Quran",
            arabicText = "إِنَّ اللَّهَ وَمَلَائِكَتَهُ يُصَلُّونَ عَلَى النَّبِيِّ ۚ يَا أَيُّهَا الَّذِينَ آمَنُوا صَلُّوا عَلَيْهِ وَسَلِّمُوا تَسْلِيمًا",
            urduTranslation = "بے شک اللہ اور اس کے فرشتے اس نبی پر رحمت بھیجتے ہیں، اے ایمان والو! تم بھی ان پر خوب درود و سلام بھیجا کرو۔",
            transliteration = "Inna Allaha wa mala'ikatahu yusalluna 'alan-nabiyy. Ya ayyuhal-ladhina amanu sallu 'alayhi wa sallimu taslima.",
            reference = "Quran: Surah Al-Ahzab 33:56",
            narrator = "Revelation from Allah (SWT)",
            defaultTarget = 33,
            defaultIntervalSeconds = 5.0f
        )
    )

    fun findById(id: String): DuroodItem =
        items.firstOrNull { it.id == id } ?: items.first()
}
