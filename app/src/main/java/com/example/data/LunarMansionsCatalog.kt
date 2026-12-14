package com.example.data

data class LunarMansionInfo(
  val index: Int, // 1..28
  val arabicName: String,
  val transliteration: String,
  val englishTitle: String,
  val arabicTitle: String,
  val startDegree: Double,
  val endDegree: Double,
  val siderealSign: String,
  val element: String,
  val traditionalNote: String,
  val arabicNote: String,
)

object LunarMansionsCatalog {
  private const val SPAN = 360.0 / 28.0

  private fun mansion(
    idx: Int,
    arabic: String,
    translit: String,
    title: String,
    arabicTitle: String,
    sign: String,
    element: String,
    note: String,
    arabicNote: String,
  ): LunarMansionInfo = LunarMansionInfo(
    index = idx,
    arabicName = arabic,
    transliteration = translit,
    englishTitle = title,
    arabicTitle = arabicTitle,
    startDegree = (idx - 1) * SPAN,
    endDegree = idx * SPAN,
    siderealSign = sign,
    element = element,
    traditionalNote = note,
    arabicNote = arabicNote,
  )

  val allMansions: List<LunarMansionInfo> = listOf(
    mansion(1, "الشرطين", "Ash-Sharatain", "The Two Signs (Horns of Aries)", "العلامتان (قرنا الحمل)", "Aries", "Fire", "Initiation, journeys, energy and swift beginnings.", "بداية المشاريع والأسفار والحركة السريعة."),
    mansion(2, "البطين", "Al-Butain", "The Little Belly", "البطن الصغير", "Aries", "Earth", "Discovery, hidden matters, digging and grounding.", "الاكتشاف والأمور الخفية والثبات والتأسيس."),
    mansion(3, "الثريا", "Ath-Thurayya", "The Pleiades", "الثريا", "Aries / Taurus", "Air", "Blessing, study, craftsmanship, illumination.", "البركة والعلم والصناعة والإشراق."),
    mansion(4, "الدبران", "Ad-Dabaran", "The Follower (Aldebaran)", "الدبران", "Taurus", "Water", "Steadfastness, endurance, careful reflection.", "الثبات والصبر والتأمل الدقيق."),
    mansion(5, "الهقعة", "Al-Haq'ah", "The White Spot", "الهقعة", "Taurus / Gemini", "Fire", "Learning, travel, clarity of intellect.", "طلب العلم والسفر وصفاء الذهن."),
    mansion(6, "الهنعة", "Al-Han'ah", "The Brand Mark", "الهنعة", "Gemini", "Earth", "Harmony, alliances, trade and agreements.", "الألفة والتحالف والتجارة والاتفاقات."),
    mansion(7, "الذراع", "Adh-Dhira'", "The Outstretched Arm", "الذراع المبسوطة", "Gemini / Cancer", "Air", "Growth, mercy, abundance and hospitality.", "النمو والرحمة والسعة والكرم."),
    mansion(8, "النثرة", "An-Nathrah", "The Gap / Crib", "النثرة", "Cancer", "Water", "Protection, family unity, inward peace.", "الحفظ والترابط الأسري والسكينة."),
    mansion(9, "الطرف", "At-Tarf", "The Glance", "الطرف", "Cancer / Leo", "Fire", "Vigilance, restraint, disciplined focus.", "اليقظة وضبط النفس والتركيز."),
    mansion(10, "الجبهة", "Al-Jabhah", "The Forehead of the Lion", "جبهة الأسد", "Leo", "Earth", "Nobility, leadership, courage and healing.", "الرفعة والقيادة والشجاعة والشفاء."),
    mansion(11, "الزبرة", "Az-Zubrah", "The Mane", "الزبرة", "Leo", "Air", "Dignity, expansion, commerce and honour.", "الهيبة والتوسع والتجارة والكرامة."),
    mansion(12, "الصرفة", "As-Sarfah", "The Changer", "الصرفة", "Leo / Virgo", "Water", "Transition of seasons, charity and cultivation.", "تبدل الفصول والصدقة والزراعة."),
    mansion(13, "العواء", "Al-'Awwa", "The Barker / Wing", "العواء", "Virgo", "Fire", "Benevolence, speech, travel and teaching.", "الإحسان والبيان والسفر والتعليم."),
    mansion(14, "السماك", "As-Simak", "The Unarmed (Spica)", "السماك الأعزل", "Virgo / Libra", "Earth", "Elevation, justice, clarity and harvest.", "العلو والعدل والوضوح والحصاد."),
    mansion(15, "الغفر", "Al-Ghafr", "The Covering", "الغفر", "Libra", "Air", "Mercy, reconciliation, seeking forgiveness.", "الرحمة والإصلاح وطلب المغفرة."),
    mansion(16, "الزبانى", "Az-Zubana", "The Claws", "الزبانى", "Libra / Scorpio", "Water", "Balance, careful weighing, release of excess.", "التوازن والميزان والتخفف من الزوائد."),
    mansion(17, "الإكليل", "Al-Iklil", "The Crown", "الإكليل", "Scorpio", "Fire", "Fortitude, honour, enduring commitment.", "القوة والشرف والثبات على العهد."),
    mansion(18, "القلب", "Al-Qalb", "The Heart (Antares)", "قلب العقرب", "Scorpio", "Earth", "Sincerity, courage, inner purification.", "الإخلاص والشجاعة وتزكية القلب."),
    mansion(19, "الشولة", "Ash-Shawlah", "The Raised Tail", "الشولة", "Scorpio / Sagittarius", "Air", "Determination, resolution, spiritual effort.", "العزيمة والحسم والاجتهاد الروحي."),
    mansion(20, "النعائم", "An-Na'a'im", "The Ostriches", "النعائم", "Sagittarius", "Water", "Swiftness, gatherings, harmony in motion.", "السرعة والاجتماع والانسجام في الحركة."),
    mansion(21, "البلدة", "Al-Baldah", "The City / Vacant Space", "البلدة", "Sagittarius / Capricorn", "Fire", "Stability, building, foundations and patience.", "الاستقرار والبناء والتأسيس والصبر."),
    mansion(22, "سعد الذابح", "Sa'd adh-Dhabih", "Luck of the Slaughterer", "سعد الذابح", "Capricorn", "Earth", "Healing, release, quiet perseverance.", "الشفاء والفرج والمثابرة الهادئة."),
    mansion(23, "سعد بلع", "Sa'd Bula'", "Luck of the Swallower", "سعد بلع", "Capricorn / Aquarius", "Air", "Recovery, insight, overcoming obstacles.", "التعافي والبصيرة وتجاوز العقبات."),
    mansion(24, "سعد السعود", "Sa'd as-Su'ud", "Luck of Lucks", "سعد السعود", "Aquarius", "Water", "Auspiciousness, joy, warmth and flourishing.", "اليمن والسرور والبركة والازدهار."),
    mansion(25, "سعد الأخبية", "Sa'd al-Akhbiyah", "Luck of the Tents", "سعد الأخبية", "Aquarius / Pisces", "Fire", "Protection of home, renewal, inner shelter.", "حفظ البيت والتجدد والسكينة الداخلية."),
    mansion(26, "الفرغ المقدم", "Al-Fargh al-Muqaddam", "The First Spout", "الفرغ المقدم", "Pisces", "Earth", "Compassion, charity, flowing grace.", "الرحمة والصدقة وتدفق الخير."),
    mansion(27, "الفرغ المؤخر", "Al-Fargh al-Mu'akhkhar", "The Second Spout", "الفرغ المؤخر", "Pisces", "Air", "Completion, wisdom, fruitful reflection.", "التمام والحكمة والتأمل المثمر."),
    mansion(28, "الرشاء", "Ar-Risha'", "The Cord (Batn al-Hut)", "الرشاء (بطن الحوت)", "Pisces", "Water", "Unity, spiritual closure, preparation for renewal.", "الوحدة والختام الروحي والاستعداد للتجديد."),
  )

  fun getByIndex(index: Int): LunarMansionInfo =
    allMansions.getOrElse((index - 1).coerceIn(0, 27)) { allMansions.first() }
}
