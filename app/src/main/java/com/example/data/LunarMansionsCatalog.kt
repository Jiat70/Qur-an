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
  val functionalityEn: String,
  val functionalityAr: String,
  val cautionEn: String,
  val cautionAr: String,
)

object LunarMansionsCatalog {
  private const val SPAN = 360.0 / 28.0
  private const val START_OFFSET_DEG = 35.0 // 5° Taurus

  private fun normDeg(deg: Double): Double {
    var d = deg % 360.0
    if (d < 0.0) d += 360.0
    return d
  }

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
    funcEn: String,
    funcAr: String,
    cautionEn: String,
    cautionAr: String,
  ): LunarMansionInfo = LunarMansionInfo(
    index = idx,
    arabicName = arabic,
    transliteration = translit,
    englishTitle = title,
    arabicTitle = arabicTitle,
    startDegree = normDeg(START_OFFSET_DEG + (idx - 1) * SPAN),
    endDegree = normDeg(START_OFFSET_DEG + idx * SPAN),
    siderealSign = sign,
    element = element,
    traditionalNote = note,
    arabicNote = arabicNote,
    functionalityEn = funcEn,
    functionalityAr = funcAr,
    cautionEn = cautionEn,
    cautionAr = cautionAr,
  )

  val allMansions: List<LunarMansionInfo> = listOf(
    mansion(
      1, "الشرطين", "Ash-Sharatain", "The Two Signs (Horns of Aries)", "العلامتان (قرنا الحمل)", "Taurus", "Fire",
      "Initiation, journeys, energy and swift beginnings.", "بداية المشاريع والأسفار والحركة السريعة.",
      "Starting new ventures, embarking on journeys, renewing intentions, physical activity, and taking medicines or remedies.",
      "مناسب لبداية المشاريع والأسفار، وتجديد النيات، والحركة والنشاط، والتداوي والعلاج.",
      "Avoid impulsive arguments, haste in partnerships, or lending money carelessly.",
      "يُتجنب فيه التسرع في الخصومات والشراكات المتسرعة وإقراض المال دون توثيق."
    ),
    mansion(
      2, "البطين", "Al-Butain", "The Little Belly", "البطن الصغير", "Taurus / Gemini", "Earth",
      "Discovery, hidden matters, digging and grounding.", "الاكتشاف والأمور الخفية والثبات والتأسيس.",
      "Seeking lost items, digging wells or foundations, planting crops, uncovering hidden facts, and steady financial planning.",
      "مناسب للبحث عن المفقودات، وحفر الأساسات والآبار، والزراعة، وكشف الحقائق، والتخطيط المالي الثابت.",
      "Avoid risky sea travel or unstable speculation.",
      "يُتجنب فيه السفر البحري المحفوف بالمخاطر والمضاربات غير المضمونة."
    ),
    mansion(
      3, "الثريا", "Ath-Thurayya", "The Pleiades", "الثريا", "Gemini", "Air",
      "Blessing, study, craftsmanship, illumination.", "البركة والعلم والصناعة والإشراق.",
      "Pursuing knowledge, study, trade, craftsmanship, buying valuable goods, diplomacy, and seeking spiritual blessings.",
      "مناسب لطلب العلم والدراسة، والتجارة، والصناعات الدقيقة، وشراء النفائس، والتواصل والدعاء بالبركة.",
      "Avoid long marine voyages and major conflicts with elders.",
      "يُتجنب فيه ركوب البحر لمسافات طويلة والنزاع مع الكبار."
    ),
    mansion(
      4, "الدبران", "Ad-Dabaran", "The Follower (Aldebaran)", "الدبران", "Gemini", "Water",
      "Steadfastness, endurance, careful reflection.", "الثبات والصبر والتأمل الدقيق.",
      "Building enduring structures, digging and excavation, deep reflection, repairing things, and cultivating patience.",
      "مناسب للبناء المتين، والحفر والاستصلاح، والتأمل الهادئ، وإصلاح ما فسد، والتحلي بالصبر.",
      "Avoid hasty marriages, big commercial risks, or initiating disputes.",
      "يُتجنب فيه التسرع في الزواج أو الصفقات الكبرى أو إثارة الخلافات."
    ),
    mansion(
      5, "الهقعة", "Al-Haq'ah", "The White Spot", "الهقعة", "Gemini / Cancer", "Fire",
      "Learning, travel, clarity of intellect.", "طلب العلم والسفر وصفاء الذهن.",
      "Academic study, intellectual work, returning from journeys, counseling, writing, and refining skills.",
      "مناسب للدراسة والأعمال الفكرية، والعودة من السفر، وتقديم المشورة، والكتابة وتطوير المهارات.",
      "Avoid neglecting health checkups or postponing important promises.",
      "يُتجنب فيه إهمال الصحة أو تأجيل الوعود المهمة."
    ),
    mansion(
      6, "الهنعة", "Al-Han'ah", "The Brand Mark", "الهنعة", "Cancer", "Earth",
      "Harmony, alliances, trade and agreements.", "الألفة والتحالف والتجارة والاتفاقات.",
      "Forming friendships and alliances, reconciliation, signing agreements, community work, and peaceful negotiations.",
      "مناسب لتوطيد الصداقات والتحالفات، والإصلاح بين الناس، وتوقيع الاتفاقات، والعمل الجماعي.",
      "Avoid planting sensitive seeds or provoking rivalry.",
      "يُتجنب فيه غرس المحاصيل الحساسة أو إثارة التنافس غير الشريف."
    ),
    mansion(
      7, "الذراع", "Adh-Dhira'", "The Outstretched Arm", "الذراع المبسوطة", "Cancer / Leo", "Air",
      "Growth, mercy, abundance and hospitality.", "النمو والرحمة والسعة والكرم.",
      "Commercial growth, profit-seeking, hospitality, charity, gaining goodwill, building trust, and beneficial travel.",
      "مناسب لتنمية التجارة والربح الحلال، وإكرام الضيف، والصدقة، وكسب المودة، والسفر المبارك.",
      "Avoid pride, extravagance, or overlooking legal details.",
      "يُتجنب فيه الغرور والإسراف أو إغفال التفاصيل الرسمية."
    ),
    mansion(
      8, "النثرة", "An-Nathrah", "The Gap / Crib", "النثرة", "Leo", "Water",
      "Protection, family unity, inward peace.", "الحفظ والترابط الأسري والسكينة.",
      "Family gatherings, protecting the home, nurturing children, medical care, charity, and cultivating inward serenity.",
      "مناسب للترابط الأسري، وحفظ البيت، ورعاية الأبناء، والعلاج والصدقة، وتحقيق السكينة الداخلية.",
      "Avoid starting bitter litigation or aggressive confrontations.",
      "يُتجنب فيه بدء الخصومات القضائية الحادة أو المواجهات العنيفة."
    ),
    mansion(
      9, "الطرف", "At-Tarf", "The Glance", "الطرف", "Leo / Virgo", "Fire",
      "Vigilance, restraint, disciplined focus.", "اليقظة وضبط النفس والتركيز.",
      "Guarding property, auditing accounts, disciplined prayer and reflection, reviewing plans, and self-restraint.",
      "مناسب لحراسة الممتلكات، ومراجعة الحسابات والخطط، والعبادة والانضباط وضبط النفس.",
      "Avoid starting long trips or trusting unverified rumors.",
      "يُتجنب فيه بدء الأسفار الطويلة أو تصديق الشائعات غير الموثقة."
    ),
    mansion(
      10, "الجبهة", "Al-Jabhah", "The Forehead of the Lion", "جبهة الأسد", "Virgo", "Earth",
      "Nobility, leadership, courage and healing.", "الرفعة والقيادة والشجاعة والشفاء.",
      "Seeking support from leaders, noble enterprises, strengthening health, building courage, and cementing loyalty.",
      "مناسب لطلب العون من أهل الفضل والقيادة، والمبادرات النبيلة، وتقوية الصحة والعزيمة.",
      "Avoid arrogance or mistreating subordinates and travelers.",
      "يُتجنب فيه الكِبر أو التقصير في حق الموظفين والمسافرين."
    ),
    mansion(
      11, "الزبرة", "Az-Zubrah", "The Mane", "الزبرة", "Virgo", "Air",
      "Dignity, expansion, commerce and honour.", "الهيبة والتوسع والتجارة والكرامة.",
      "Expanding trade, travel, acquiring honours, launching public work, building reputation, and charitable leadership.",
      "مناسب لتوسيع التجارة، والسفر، ونيل الرفعة والقبول، وإطلاق الأعمال العامة والخيرات.",
      "Avoid carelessness with sensitive documents or sudden anger.",
      "يُتجنب فيه الإهمال في الوثائق المهمة أو الغضب المفاجئ."
    ),
    mansion(
      12, "الصرفة", "As-Sarfah", "The Changer", "الصرفة", "Virgo / Libra", "Water",
      "Transition of seasons, charity and cultivation.", "تبدل الفصول والصدقة والزراعة.",
      "Harvesting, farming, charity, adapting to seasonal changes, clearing debts, and organizing household affairs.",
      "مناسب للحصاد والزراعة، والصدقة، والتأقلم مع تقلب الفصول، وقضاء الديون، وتنظيم شؤون البيت.",
      "Avoid clinging rigidly to outdated plans or risky partnerships.",
      "يُتجنب فيه التمسك الأعمى بخطط قديمة أو الدخول في شراكات مخاطرة."
    ),
    mansion(
      13, "العواء", "Al-'Awwa", "The Barker / Wing", "العواء", "Libra", "Fire",
      "Benevolence, speech, travel and teaching.", "الإحسان والبيان والسفر والتعليم.",
      "Teaching, public speaking, benevolent deeds, planting vineyards/trees, making fair deals, and fruitful travel.",
      "مناسب للتعليم والبيان، وفعل الخير والإحسان، وغرس الأشجار، وعقد الصفقات العادلة، والسفر النافع.",
      "Avoid gossip, breaking confidences, or overcommitting.",
      "يُتجنب فيه الغيبة وإفشاء الأسرار أو التعهد بما يفوق الطاقة."
    ),
    mansion(
      14, "السماك", "As-Simak", "The Unarmed (Spica)", "السماك الأعزل", "Libra / Scorpio", "Earth",
      "Elevation, justice, clarity and harvest.", "العلو والعدل والوضوح والحصاد.",
      "Seeking justice, scholarly focus, reconciliation, agricultural harvest, medical treatment, and noble advocacy.",
      "مناسب لطلب العدل والإنصاف، والبحث العلمي، والإصلاح، والحصاد، والتداوي، ونصرة الحق.",
      "Avoid reckless travel during unsettled conditions or deceitful bargains.",
      "يُتجنب فيه السفر المتهور أو الصفقات القائمة على الغموض."
    ),
    mansion(
      15, "الغفر", "Al-Ghafr", "The Covering", "الغفر", "Scorpio", "Air",
      "Mercy, reconciliation, seeking forgiveness.", "الرحمة والإصلاح وطلب المغفرة.",
      "Seeking forgiveness, restoring broken ties, digging wells/resources, discovering treasure/knowledge, and humble prayer.",
      "مناسب لطلب المغفرة، وإصلاح ذات البين، وحفر الآبار، واستخراج المعارف والمنافع، والتواضع في الدعاء.",
      "Avoid holding grudges or starting hostile arguments.",
      "يُتجنب فيه حمل الضغينة أو بدء النزاعات العدائية."
    ),
    mansion(
      16, "الزبانى", "Az-Zubana", "The Claws", "الزبانى", "Scorpio / Sagittarius", "Water",
      "Balance, careful weighing, release of excess.", "التوازن والميزان والتخفف من الزوائد.",
      "Weighing decisions carefully, auditing, letting go of unhealthy habits, settling obligations, and inner balance.",
      "مناسب لوزن القرارات بعقلانية، والتدقيق، والتخلص من العادات الضارة، وتسوية الالتزامات.",
      "Avoid impulsive journeys, new high-risk debts, or hasty weddings.",
      "يُتجنب فيه السفر المفاجئ والديون العالية المخاطرة والزواج المتسرع."
    ),
    mansion(
      17, "الإكليل", "Al-Iklil", "The Crown", "الإكليل", "Sagittarius", "Fire",
      "Fortitude, honour, enduring commitment.", "القوة والشرف والثبات على العهد.",
      "Protecting achievements, strengthening buildings, leadership duties, preserving family honour, and steadfast devotion.",
      "مناسب لحفظ الإنجازات، وتقوية البناء، والقيام بالمسؤوليات القيادية، وصون العهد والثبات.",
      "Avoid risky sea travel or neglecting caution when tired.",
      "يُتجنب فيه ركوب المخاطر البحرية أو التفريط في الحذر عند الإجهاد."
    ),
    mansion(
      18, "القلب", "Al-Qalb", "The Heart (Antares)", "قلب العقرب", "Sagittarius", "Earth",
      "Sincerity, courage, inner purification.", "الإخلاص والشجاعة وتزكية القلب.",
      "Purifying intentions, building fortifications, overcoming fear, courageous truth-telling, and protecting loved ones.",
      "مناسب لتجديد الإخلاص، وتزكية القلب، والتحلي بالشجاعة، وقول الحق، وحماية الأسرة.",
      "Avoid stirring envy, vengeance, or harsh speech.",
      "يُتجنب فيه إثارة الحسد والانتقام أو القسوة في القول."
    ),
    mansion(
      19, "الشولة", "Ash-Shawlah", "The Raised Tail", "الشولة", "Sagittarius / Capricorn", "Air",
      "Determination, resolution, spiritual effort.", "العزيمة والحسم والاجتهاد الروحي.",
      "Resolving stalled matters, disciplined spiritual retreat, focused study, decisive action, and agriculture.",
      "مناسب لحسم الأمور المتوقفة، والاجتهاد في العبادة، والدراسة المركزة، والعمل الزراعي الجاد.",
      "Avoid carelessness with tools or quarreling with family.",
      "يُتجنب فيه الإهمال بالأدوات الحادة أو الشجار مع الأهل."
    ),
    mansion(
      20, "النعائم", "An-Na'a'im", "The Ostriches", "النعائم", "Capricorn", "Water",
      "Swiftness, gatherings, harmony in motion.", "السرعة والاجتماع والانسجام في الحركة.",
      "Travel, trade caravans, moving house, training and teamwork, gathering communities, and swift beneficial work.",
      "مناسب للسفر والتجارة، والانتقال، والتدريب والعمل الجماعي، واجتماع الأحبة وإنجاز المهام بسرعة.",
      "Avoid scattering attention across too many tasks at once.",
      "يُتجنب فيه تشتيت الجهد في مهام كثيرة في وقت واحد."
    ),
    mansion(
      21, "البلدة", "Al-Baldah", "The City / Vacant Space", "البلدة", "Capricorn / Aquarius", "Fire",
      "Stability, building, foundations and patience.", "الاستقرار والبناء والتأسيس والصبر.",
      "Buying land, constructing homes, planting trees, stabilizing finances, healing recovery, and long-term planning.",
      "مناسب لشراء العقار، وبناء البيوت، وغرس الأشجار، وتثبيت الأمور المالية، والتخطيط طويل المدى.",
      "Avoid hasty legal battles or breaking long-standing commitments.",
      "يُتجنب فيه التسرع في الخصومات القانونية أو نقض العهود."
    ),
    mansion(
      22, "سعد الذابح", "Sa'd adh-Dhabih", "Luck of the Slaughterer", "سعد الذابح", "Aquarius", "Earth",
      "Healing, release, quiet perseverance.", "الشفاء والفرج والمثابرة الهادئة.",
      "Medical treatment, recovery, liberating oneself from bad burdens, swift travel, and quiet charitable service.",
      "مناسب للتداوي والشفاء، والتحرر من الأعباء والعوائق، والسفر السريع، وخدمة المحتاجين.",
      "Avoid risky partnerships or overspending on luxuries.",
      "يُتجنب فيه الشراكات غير الموثوقة والإسراف في الكماليات."
    ),
    mansion(
      23, "سعد بلع", "Sa'd Bula'", "Luck of the Swallower", "سعد بلع", "Aquarius / Pisces", "Air",
      "Recovery, insight, overcoming obstacles.", "التعافي والبصيرة وتجاوز العقبات.",
      "Health recovery, spiritual insight, clearing obstacles, learning hidden lessons, and releasing old debts or worries.",
      "مناسب للتعافي الصحي، وصفاء البصيرة، وتجاوز العقبات، والتحرر من الهموم والديون القديمة.",
      "Avoid public boasting or entering unexamined contracts.",
      "يُتجنب فيه التباهي أو توقيع عقود دون دراسة دقيقة."
    ),
    mansion(
      24, "سعد السعود", "Sa'd as-Su'ud", "Luck of Lucks", "سعد السعود", "Pisces", "Water",
      "Auspiciousness, joy, warmth and flourishing.", "اليمن والسرور والبركة والازدهار.",
      "Marriages, joyful celebrations, launching major ventures, reconciliation, trade prosperity, and prayers for blessing.",
      "مناسب للزواج والأفراح، وإطلاق المشاريع الكبرى، والإصلاح، وازدهار التجارة، والدعاء بالبركة والسعة.",
      "Avoid complacency or forgetting gratitude during prosperity.",
      "يُتجنب فيه التهاون أو نسيان الشكر عند اتساع الرزق."
    ),
    mansion(
      25, "سعد الأخبية", "Sa'd al-Akhbiyah", "Luck of the Tents", "سعد الأخبية", "Pisces", "Fire",
      "Protection of home, renewal, inner shelter.", "حفظ البيت والتجدد والسكينة الداخلية.",
      "Home maintenance, protection of family, planting gardens, receiving guests, study, and recovering lost confidence.",
      "مناسب لصيانة المنزل، وحماية الأسرة، وزراعة الحدائق، واستقبال الضيوف، وتجديد العزيمة.",
      "Avoid traveling far when family matters need presence.",
      "يُتجنب فيه الابتعاد بالسفر عند حاجة الأسرة للحضور والرعاية."
    ),
    mansion(
      26, "الفرغ المقدم", "Al-Fargh al-Muqaddam", "The First Spout", "الفرغ المقدم", "Pisces / Aries", "Earth",
      "Compassion, charity, flowing grace.", "الرحمة والصدقة وتدفق الخير.",
      "Charity, water and farming work, nurturing love and peace, starting creative projects, and generous hospitality.",
      "مناسب للصدقة وأعمال الخير، والزراعة والسقي، وتنمية المحبة والسلام، وبدء الأعمال النافعة.",
      "Avoid dangerous sea voyages or wasteful arguments.",
      "يُتجنب فيه الأسفار البحرية الخطرة والجدال العقيم."
    ),
    mansion(
      27, "الفرغ المؤخر", "Al-Fargh al-Mu'akhkhar", "The Second Spout", "الفرغ المؤخر", "Aries", "Air",
      "Completion, wisdom, fruitful reflection.", "التمام والحكمة والتأمل المثمر.",
      "Completing unfinished work, commerce, farming, wise advice, studying history/scripture, and spiritual reflection.",
      "مناسب لإتمام الأعمال المعلقة، والتجارة والزراعة، وطلب الحكمة والمشورة، والتأمل الروحي المثمر.",
      "Avoid taking on brand-new burdens before closing existing ones.",
      "يُتجنب فيه فتح أعباء جديدة قبل إنهاء الالتزامات القائمة."
    ),
    mansion(
      28, "الرشاء", "Ar-Risha'", "The Cord (Batn al-Hut)", "الرشاء (بطن الحوت)", "Aries / Taurus", "Water",
      "Unity, spiritual closure, preparation for renewal.", "الوحدة والختام الروحي والاستعداد للتجديد.",
      "Harvesting, uniting families, profitable trade, spiritual closure, forgiveness, and preparing cleanly for the next cycle.",
      "مناسب للحصاد، ولمّ شمل الأسرة، والتجارة الرابحة، والمسامحة والختام الروحي والاستعداد لدورة جديدة.",
      "Avoid reckless lending or ignoring rest before a new beginning.",
      "يُتجنب فيه الإقراض المتهور أو إهمال الراحة قبل البداية الجديدة."
    ),
  )

  fun getByIndex(index: Int): LunarMansionInfo =
    allMansions.getOrElse((index - 1).coerceIn(0, 27)) { allMansions.first() }
}
