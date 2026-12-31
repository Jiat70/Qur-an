package com.example.localization

import com.example.data.DivineName
import com.example.data.LunarMansionInfo
import com.example.data.SurahInfo
import com.example.domain.AspectType
import com.example.domain.CycleStartAnchor
import com.example.domain.Planet

data class AppLanguage(
  val code: String,
  val nativeName: String,
  val englishName: String,
  val isRtl: Boolean = false,
)

data class LocalizedStrings(
  val languageCode: String,
  val tabToday: String,
  val tabSurahs: String,
  val tabNames: String,
  val tabCosmos: String,
  val liveNow: String,
  val customTime: String,
  val resetToLive: String,
  val selectLanguage: String,
  val selectCountryCity: String,
  val selectDateTime: String,
  val countryLabel: String,
  val cityLabel: String,
  val dateLabel: String,
  val timeLabel: String,
  val dailySurahMovement: String,
  val yearlySurahMovement: String,
  val dailyNameMovement: String,
  val yearlyNameMovement: String,
  val startTimeLabel: String,
  val endTimeLabel: String,
  val countdownLabel: String,
  val tapToReadFullSurah: String,
  val selectAnySurahDropdown: String,
  val ayahsLabel: String,
  val surahValueLabel: String,
  val makkiLabel: String,
  val madaniLabel: String,
  val dailyLabel: String,
  val yearlyLabel: String,
  val abjadShortLabel: String,
  val abjadValueExcludingAl: String,
  val abjadBreakdownTitle: String,
  val customAbjadCalculator: String,
  val enterArabicTextHint: String,
  val planetaryDayRuler: String,
  val planetaryHourRuler: String,
  val all24PlanetaryHours: String,
  val sunriseLabel: String,
  val sunsetLabel: String,
  val dayHourLabel: String,
  val nightHourLabel: String,
  val siderealLunarMansion: String,
  val siderealLongitudeLabel: String,
  val ayanamsaLabel: String,
  val illuminationLabel: String,
  val waxingLabel: String,
  val waningLabel: String,
  val spanLabel: String,
  val all28LunarMansionsDropdown: String,
  val all99NamesDropdown: String,
  val fontSizeLabel: String,
  val loadingSurahText: String,
  val retryLabel: String,
  val searchHint: String,
  val closeLabel: String,
  val applyLabel: String,
  val hourShort: String,
  val dayShort: String,
  val muharramLabel: String,
  val ahLabel: String,
  val toggleThemeLabel: String,
  val selectedLabel: String,
  val divineNameLabel: String,
  val moonriseLabel: String,
  val moonsetLabel: String,
  val nextMoonriseLabel: String,
  val noMoonriseTodayLabel: String,
  val mansionOrigin5TaurusLabel: String,
  val surahAspectTableTitle: String,
  val namesAspectTableTitle: String,
  val waxingAspectLabel: String,
  val waningAspectLabel: String,
  val aspectLabel: String,
  val degreesLabel: String,
  val cycleStartAnchorLabel: String,
  val searchAspectHint: String,
  val inspectAnyLabel: String,
  val resetToActiveLabel: String,
  val noMatchingAspectsLabel: String,
  val clearSearchLabel: String,
  val searchingLocationsLabel: String,
  val worldwideResultsLabel: String,
  val noLocationsFoundLabel: String,
  val onlineSearchOfflineHint: String,
  val allCountriesLabel: String,
  val decreaseFontSizeLabel: String,
  val increaseFontSizeLabel: String,
  val sacredHeaderDesc: String,
  val loadSurahErrorLabel: String,
  val emptySurahResponseLabel: String,
  val meaningLabel: String,
  val functionalityLabel: String,
  val favorableForLabel: String,
  val cautionLabel: String,
  val zoomInLabel: String,
  val zoomOutLabel: String,
  val resetZoomLabel: String,
) {
  fun revelationLabel(isMakki: Boolean): String = if (isMakki) makkiLabel else madaniLabel

  fun dailyOriginLabel(anchor: CycleStartAnchor = CycleStartAnchor.SUNRISE): String =
    if (anchor == CycleStartAnchor.MOONRISE) {
      "🌙 $moonriseLabel → $moonriseLabel"
    } else {
      "☀ $sunriseLabel → $sunriseLabel"
    }

  fun yearlyOriginLabel(
    hijriYear: Int,
    startDate: String,
    anchor: CycleStartAnchor = CycleStartAnchor.SUNRISE,
  ): String {
    val icon = if (anchor == CycleStartAnchor.MOONRISE) "🌙" else "☀"
    val anchorName = if (anchor == CycleStartAnchor.MOONRISE) moonriseLabel else sunriseLabel
    return "$icon 1 $muharramLabel $hijriYear $ahLabel ($startDate • $anchorName)"
  }

  fun planetName(planet: Planet): String = AppLocalization.planetNameFor(planet, languageCode)

  fun elementName(rawElement: String): String = AppLocalization.elementNameFor(rawElement, languageCode)

  fun zodiacSignName(rawSign: String): String = AppLocalization.zodiacSignFor(rawSign, languageCode)

  fun aspectName(aspect: AspectType): String = AppLocalization.aspectNameFor(aspect, languageCode)

  fun surahHeaderTitle(surah: SurahInfo): String = when (languageCode) {
    "ar" -> "سورة ${surah.arabicName}"
    else -> surah.transliteration
  }

  fun surahHeaderSubtitle(surah: SurahInfo): String = when (languageCode) {
    "en" -> "${surah.englishName} (${revelationLabel(surah.isMakki)})"
    else -> "${revelationLabel(surah.isMakki)} • ${surah.ayahCount} $ayahsLabel"
  }

  fun divineNameHeadline(name: DivineName): String = when (languageCode) {
    "ar", "ur" -> name.arabic
    else -> name.transliteration
  }

  fun divineNameMeaning(name: DivineName): String = when (languageCode) {
    "ar", "ur" -> name.meaningAr
    "ha" -> com.example.data.HausaDivineNameMeanings.meaningFor(name.number)
    else -> name.meaningEn
  }

  fun divineNameSubline(name: DivineName): String = divineNameMeaning(name)

  fun mansionHeadline(mansion: LunarMansionInfo): String = when (languageCode) {
    "ar" -> mansion.arabicName
    else -> mansion.transliteration
  }

  fun mansionSubline(mansion: LunarMansionInfo): String = when (languageCode) {
    "ar", "ur" -> "${mansion.arabicTitle} • ${zodiacSignName(mansion.siderealSign)} (${elementName(mansion.element)})"
    else -> "${mansion.englishTitle} • ${zodiacSignName(mansion.siderealSign)} (${elementName(mansion.element)})"
  }

  fun mansionNote(mansion: LunarMansionInfo): String = when (languageCode) {
    "ar", "ur" -> mansion.arabicNote
    else -> mansion.traditionalNote
  }

  fun mansionFunctionality(mansion: LunarMansionInfo): String = when (languageCode) {
    "ar", "ur" -> mansion.functionalityAr
    else -> mansion.functionalityEn
  }

  fun mansionCaution(mansion: LunarMansionInfo): String = when (languageCode) {
    "ar", "ur" -> mansion.cautionAr
    else -> mansion.cautionEn
  }
}

object AppLocalization {
  val supportedLanguages: List<AppLanguage> = listOf(
    AppLanguage("en", "English", "English", false),
    AppLanguage("ar", "العربية", "Arabic", true),
    AppLanguage("fr", "Français", "French", false),
    AppLanguage("es", "Español", "Spanish", false),
    AppLanguage("tr", "Türkçe", "Turkish", false),
    AppLanguage("ms", "Bahasa Melayu", "Malay / Indonesian", false),
    AppLanguage("ur", "اردو", "Urdu", true),
    AppLanguage("ha", "Hausa", "Hausa", false),
    AppLanguage("yo", "Yorùbá", "Yoruba", false),
    AppLanguage("zh", "中文", "Chinese", false),
  )

  fun planetNameFor(planet: Planet, code: String): String = when (code) {
    "ar" -> planet.arabicName
    "fr" -> when (planet) {
      Planet.SUN -> "Soleil"
      Planet.MOON -> "Lune"
      Planet.MARS -> "Mars"
      Planet.MERCURY -> "Mercure"
      Planet.JUPITER -> "Jupiter"
      Planet.VENUS -> "Vénus"
      Planet.SATURN -> "Saturne"
    }
    "es" -> when (planet) {
      Planet.SUN -> "Sol"
      Planet.MOON -> "Luna"
      Planet.MARS -> "Marte"
      Planet.MERCURY -> "Mercurio"
      Planet.JUPITER -> "Júpiter"
      Planet.VENUS -> "Venus"
      Planet.SATURN -> "Saturno"
    }
    "tr" -> when (planet) {
      Planet.SUN -> "Güneş (Şems)"
      Planet.MOON -> "Ay (Kamer)"
      Planet.MARS -> "Merih (Mars)"
      Planet.MERCURY -> "Utarid (Merkür)"
      Planet.JUPITER -> "Müşteri (Jüpiter)"
      Planet.VENUS -> "Zühre (Venüs)"
      Planet.SATURN -> "Zühal (Satürn)"
    }
    "ms" -> when (planet) {
      Planet.SUN -> "Matahari (Syams)"
      Planet.MOON -> "Bulan (Qamar)"
      Planet.MARS -> "Marikh"
      Planet.MERCURY -> "Utarid"
      Planet.JUPITER -> "Musytari"
      Planet.VENUS -> "Zuhrah"
      Planet.SATURN -> "Zuhal"
    }
    "ur" -> when (planet) {
      Planet.SUN -> "شمس (سورج)"
      Planet.MOON -> "قمر (چاند)"
      Planet.MARS -> "مریخ"
      Planet.MERCURY -> "عطارد"
      Planet.JUPITER -> "مشتری"
      Planet.VENUS -> "زہرہ"
      Planet.SATURN -> "زحل"
    }
    "ha" -> when (planet) {
      Planet.SUN -> "Rana (Shams)"
      Planet.MOON -> "Wata (Qamar)"
      Planet.MARS -> "Mirrikh"
      Planet.MERCURY -> "Udarid"
      Planet.JUPITER -> "Mushtari"
      Planet.VENUS -> "Zuhra"
      Planet.SATURN -> "Zuhal"
    }
    "yo" -> when (planet) {
      Planet.SUN -> "Oòrùn"
      Planet.MOON -> "Oṣùpá"
      Planet.MARS -> "Mársì"
      Planet.MERCURY -> "Mẹ́kúrì"
      Planet.JUPITER -> "Júpítà"
      Planet.VENUS -> "Fénọ́sì"
      Planet.SATURN -> "Sátọ̀nù"
    }
    "zh" -> when (planet) {
      Planet.SUN -> "太阳"
      Planet.MOON -> "月亮"
      Planet.MARS -> "火星"
      Planet.MERCURY -> "水星"
      Planet.JUPITER -> "木星"
      Planet.VENUS -> "金星"
      Planet.SATURN -> "土星"
    }
    else -> planet.englishName
  }

  fun elementNameFor(rawElement: String, code: String): String {
    val parts = rawElement.split("/").map { it.trim() }
    val translated = parts.map { single ->
      when (code) {
        "ar" -> when (single) {
          "Fire" -> "ناري"
          "Water" -> "مائي"
          "Air" -> "هوائي"
          "Earth" -> "ترابي"
          else -> single
        }
        "fr" -> when (single) {
          "Fire" -> "Feu"
          "Water" -> "Eau"
          "Air" -> "Air"
          "Earth" -> "Terre"
          else -> single
        }
        "es" -> when (single) {
          "Fire" -> "Fuego"
          "Water" -> "Agua"
          "Air" -> "Aire"
          "Earth" -> "Tierra"
          else -> single
        }
        "tr" -> when (single) {
          "Fire" -> "Ateş"
          "Water" -> "Su"
          "Air" -> "Hava"
          "Earth" -> "Toprak"
          else -> single
        }
        "ms" -> when (single) {
          "Fire" -> "Api"
          "Water" -> "Air"
          "Air" -> "Angin"
          "Earth" -> "Tanah"
          else -> single
        }
        "ur" -> when (single) {
          "Fire" -> "آتش (آگ)"
          "Water" -> "آب (پانی)"
          "Air" -> "باد (ہوا)"
          "Earth" -> "خاک (مٹی)"
          else -> single
        }
        "ha" -> when (single) {
          "Fire" -> "Wuta"
          "Water" -> "Ruwa"
          "Air" -> "Iska"
          "Earth" -> "Ƙasa"
          else -> single
        }
        "yo" -> when (single) {
          "Fire" -> "Iná"
          "Water" -> "Omi"
          "Air" -> "Afẹ́fẹ́"
          "Earth" -> "Ilẹ̀"
          else -> single
        }
        "zh" -> when (single) {
          "Fire" -> "火"
          "Water" -> "水"
          "Air" -> "风"
          "Earth" -> "土"
          else -> single
        }
        else -> single
      }
    }
    return translated.joinToString(" / ")
  }

  fun zodiacSignFor(rawSign: String, code: String): String {
    val parts = rawSign.split("/").map { it.trim() }
    val translated = parts.map { sign ->
      when (code) {
        "ar" -> when (sign) {
          "Aries" -> "الحمل"
          "Taurus" -> "الثور"
          "Gemini" -> "الجوزاء"
          "Cancer" -> "السرطان"
          "Leo" -> "الأسد"
          "Virgo" -> "العذراء"
          "Libra" -> "الميزان"
          "Scorpio" -> "العقرب"
          "Sagittarius" -> "القوس"
          "Capricorn" -> "الجدي"
          "Aquarius" -> "الدلو"
          "Pisces" -> "الحوت"
          else -> sign
        }
        "fr" -> when (sign) {
          "Aries" -> "Bélier"
          "Taurus" -> "Taureau"
          "Gemini" -> "Gémeaux"
          "Cancer" -> "Cancer"
          "Leo" -> "Lion"
          "Virgo" -> "Vierge"
          "Libra" -> "Balance"
          "Scorpio" -> "Scorpion"
          "Sagittarius" -> "Sagittaire"
          "Capricorn" -> "Capricorne"
          "Aquarius" -> "Verseau"
          "Pisces" -> "Poissons"
          else -> sign
        }
        "es" -> when (sign) {
          "Aries" -> "Aries"
          "Taurus" -> "Tauro"
          "Gemini" -> "Géminis"
          "Cancer" -> "Cáncer"
          "Leo" -> "Leo"
          "Virgo" -> "Virgo"
          "Libra" -> "Libra"
          "Scorpio" -> "Escorpio"
          "Sagittarius" -> "Sagitario"
          "Capricorn" -> "Capricornio"
          "Aquarius" -> "Acuario"
          "Pisces" -> "Piscis"
          else -> sign
        }
        "tr" -> when (sign) {
          "Aries" -> "Koç"
          "Taurus" -> "Boğa"
          "Gemini" -> "İkizler"
          "Cancer" -> "Yengeç"
          "Leo" -> "Aslan"
          "Virgo" -> "Başak"
          "Libra" -> "Terazi"
          "Scorpio" -> "Akrep"
          "Sagittarius" -> "Yay"
          "Capricorn" -> "Oğlak"
          "Aquarius" -> "Kova"
          "Pisces" -> "Balık"
          else -> sign
        }
        "ur" -> when (sign) {
          "Aries" -> "حمل"
          "Taurus" -> "ثور"
          "Gemini" -> "جوزا"
          "Cancer" -> "سرطان"
          "Leo" -> "اسد"
          "Virgo" -> "سنبلہ"
          "Libra" -> "میزان"
          "Scorpio" -> "عقرب"
          "Sagittarius" -> "قوس"
          "Capricorn" -> "جدی"
          "Aquarius" -> "دلو"
          "Pisces" -> "حوت"
          else -> sign
        }
        "zh" -> when (sign) {
          "Aries" -> "白羊座"
          "Taurus" -> "金牛座"
          "Gemini" -> "双子座"
          "Cancer" -> "巨蟹座"
          "Leo" -> "狮子座"
          "Virgo" -> "室女座"
          "Libra" -> "天秤座"
          "Scorpio" -> "天蝎座"
          "Sagittarius" -> "人马座"
          "Capricorn" -> "摩羯座"
          "Aquarius" -> "宝瓶座"
          "Pisces" -> "双鱼座"
          else -> sign
        }
        else -> sign
      }
    }
    return translated.joinToString(" / ")
  }

  fun aspectNameFor(aspect: AspectType, code: String): String = when (code) {
    "ar" -> when (aspect) {
      AspectType.CONJUNCTION -> "اقتران"
      AspectType.SEXTILE -> "تسديس"
      AspectType.SQUARE -> "تربيع"
      AspectType.TRINE -> "تثليث"
      AspectType.OPPOSITION -> "مقابلة"
    }
    "fr" -> when (aspect) {
      AspectType.CONJUNCTION -> "Conjonction"
      AspectType.SEXTILE -> "Sextile"
      AspectType.SQUARE -> "Carré"
      AspectType.TRINE -> "Trigone"
      AspectType.OPPOSITION -> "Opposition"
    }
    "es" -> when (aspect) {
      AspectType.CONJUNCTION -> "Conjunción"
      AspectType.SEXTILE -> "Sextil"
      AspectType.SQUARE -> "Cuadratura"
      AspectType.TRINE -> "Trígono"
      AspectType.OPPOSITION -> "Oposición"
    }
    "tr" -> when (aspect) {
      AspectType.CONJUNCTION -> "Kavuşum"
      AspectType.SEXTILE -> "Altmışlık"
      AspectType.SQUARE -> "Kare"
      AspectType.TRINE -> "Üçgen"
      AspectType.OPPOSITION -> "Karşıt"
    }
    "ms" -> when (aspect) {
      AspectType.CONJUNCTION -> "Iqtiran"
      AspectType.SEXTILE -> "Tasdis (60°)"
      AspectType.SQUARE -> "Tarbi' (90°)"
      AspectType.TRINE -> "Tathlith (120°)"
      AspectType.OPPOSITION -> "Muqabalah (180°)"
    }
    "ur" -> when (aspect) {
      AspectType.CONJUNCTION -> "قران"
      AspectType.SEXTILE -> "تسدیس"
      AspectType.SQUARE -> "تربیع"
      AspectType.TRINE -> "تثلیث"
      AspectType.OPPOSITION -> "مقابلہ"
    }
    "ha" -> when (aspect) {
      AspectType.CONJUNCTION -> "Haɗuwa (0°)"
      AspectType.SEXTILE -> "Tasdis (60°)"
      AspectType.SQUARE -> "Tarbi'i (90°)"
      AspectType.TRINE -> "Taslis (120°)"
      AspectType.OPPOSITION -> "Muqabala (180°)"
    }
    "yo" -> when (aspect) {
      AspectType.CONJUNCTION -> "Ìpàdé (0°)"
      AspectType.SEXTILE -> "Sextile (60°)"
      AspectType.SQUARE -> "Square (90°)"
      AspectType.TRINE -> "Trine (120°)"
      AspectType.OPPOSITION -> "Ìdojúkọ (180°)"
    }
    "zh" -> when (aspect) {
      AspectType.CONJUNCTION -> "合相"
      AspectType.SEXTILE -> "六分相"
      AspectType.SQUARE -> "四分相"
      AspectType.TRINE -> "三分相"
      AspectType.OPPOSITION -> "对分相"
    }
    else -> when (aspect) {
      AspectType.CONJUNCTION -> "Conjunction"
      AspectType.SEXTILE -> "Sextile"
      AspectType.SQUARE -> "Square"
      AspectType.TRINE -> "Trine"
      AspectType.OPPOSITION -> "Opposition"
    }
  }

  fun stringsFor(code: String): LocalizedStrings = when (code) {
    "ar" -> LocalizedStrings(
      languageCode = "ar",
      tabToday = "الرئيسية",
      tabSurahs = "السور",
      tabNames = "الأسماء الحسنى",
      tabCosmos = "الفلك والمنازل",
      liveNow = "مباشر الآن",
      customTime = "وقت مخصص",
      resetToLive = "العودة للوقت الحالي",
      selectLanguage = "اختر اللغة العالمية",
      selectCountryCity = "اختر الدولة والمدينة",
      selectDateTime = "تحديد التاريخ والوقت",
      countryLabel = "الدولة",
      cityLabel = "المدينة",
      dateLabel = "التاريخ",
      timeLabel = "الوقت",
      dailySurahMovement = "حركة السورة اليومية",
      yearlySurahMovement = "حركة السورة السنوية",
      dailyNameMovement = "حركة الاسم اليومي",
      yearlyNameMovement = "حركة الاسم السنوي",
      startTimeLabel = "وقت البداية",
      endTimeLabel = "وقت النهاية",
      countdownLabel = "العد التنازلي",
      tapToReadFullSurah = "اضغط لعرض النص العربي الكامل للسورة",
      selectAnySurahDropdown = "قائمة السور المنسدلة (١١٤ سورة)",
      ayahsLabel = "آية",
      surahValueLabel = "قيمة السورة",
      makkiLabel = "مكية",
      madaniLabel = "مدنية",
      dailyLabel = "يومي",
      yearlyLabel = "سنوي",
      abjadShortLabel = "أبجد",
      abjadValueExcludingAl = "القيمة الأبجدية (بدون ال)",
      abjadBreakdownTitle = "تفصيل الحروف (مع احتساب ال)",
      customAbjadCalculator = "حاسبة الجمل (تحتسب ال)",
      enterArabicTextHint = "أدخل اسماً أو نصاً عربياً",
      planetaryDayRuler = "حاكم اليوم الفلكي",
      planetaryHourRuler = "حاكم الساعة الفلكية",
      all24PlanetaryHours = "الساعات الفلكية (٢٤ ساعة)",
      sunriseLabel = "الشروق",
      sunsetLabel = "الغروب",
      dayHourLabel = "ساعة نهارية",
      nightHourLabel = "ساعة ليلية",
      siderealLunarMansion = "منزلة القمر النجمية (السيدريال)",
      siderealLongitudeLabel = "الطول النجمي",
      ayanamsaLabel = "أيانامشا لاهيري",
      illuminationLabel = "الإضاءة",
      waxingLabel = "متزايد",
      waningLabel = "متناقص",
      spanLabel = "النطاق",
      all28LunarMansionsDropdown = "منازل القمر النجمية (٢٨ منزلة)",
      all99NamesDropdown = "أسماء الله الحسنى (٩٩ اسماً)",
      fontSizeLabel = "حجم الخط",
      loadingSurahText = "جاري تحميل نص السورة الكامل...",
      retryLabel = "إعادة المحاولة",
      searchHint = "بحث...",
      closeLabel = "إغلاق",
      applyLabel = "تطبيق",
      hourShort = "ساعة",
      dayShort = "ي",
      muharramLabel = "محرم",
      ahLabel = "هـ",
      toggleThemeLabel = "تبديل المظهر الفاتح/الداكن",
      selectedLabel = "محدد",
      divineNameLabel = "الاسم",
      moonriseLabel = "شروق القمر",
      moonsetLabel = "غروب القمر",
      nextMoonriseLabel = "شروق القمر القادم",
      noMoonriseTodayLabel = "لا شروق للقمر اليوم",
      mansionOrigin5TaurusLabel = "يبدأ من ٥° الثور (٣٥°)",
      surahAspectTableTitle = "جدول الاتصالات الفلكية للسور (١١٤)",
      namesAspectTableTitle = "جدول الاتصالات الفلكية للأسماء الحسنى (٩٩)",
      waxingAspectLabel = "متقدم (+)",
      waningAspectLabel = "متراجع (-)",
      aspectLabel = "الاتصال",
      degreesLabel = "الدرجات",
      cycleStartAnchorLabel = "بداية الدورة اليومية",
      searchAspectHint = "ابحث عن اتصال، درجة، رقم، سورة أو اسم...",
      inspectAnyLabel = "عرض اتصالات:",
      resetToActiveLabel = "العودة للنشط",
      noMatchingAspectsLabel = "لا توجد اتصالات مطابقة لبحثك.",
      clearSearchLabel = "مسح البحث",
      searchingLocationsLabel = "جاري البحث عن المدن حول العالم...",
      worldwideResultsLabel = "نتائج عالمية مباشرة",
      noLocationsFoundLabel = "لم يتم العثور على مدينة مطابقة.",
      onlineSearchOfflineHint = "البحث العالمي غير متاح الآن؛ يتم عرض القائمة المحلية.",
      allCountriesLabel = "الكل",
      decreaseFontSizeLabel = "تصغير حجم الخط العربي",
      increaseFontSizeLabel = "تكبير حجم الخط العربي",
      sacredHeaderDesc = "ترويسة هندسية سماوية",
      loadSurahErrorLabel = "تعذّر تحميل نص السورة. تحقق من اتصال الإنترنت.",
      emptySurahResponseLabel = "تم استلام استجابة فارغة للسورة.",
      meaningLabel = "المعنى",
      functionalityLabel = "الوظيفة والخواص",
      favorableForLabel = "مناسب لـ",
      cautionLabel = "تنبيه",
      zoomInLabel = "تكبير",
      zoomOutLabel = "تصغير",
      resetZoomLabel = "إعادة تعيين التكبير",
    )
    "fr" -> LocalizedStrings(
      languageCode = "fr",
      tabToday = "Aujourd'hui",
      tabSurahs = "Sourates",
      tabNames = "99 Noms",
      tabCosmos = "Astres & Mansions",
      liveNow = "En direct",
      customTime = "Date choisie",
      resetToLive = "Revenir au direct",
      selectLanguage = "Langue universelle",
      selectCountryCity = "Pays et Ville",
      selectDateTime = "Date et Heure",
      countryLabel = "Pays",
      cityLabel = "Ville",
      dateLabel = "Date",
      timeLabel = "Heure",
      dailySurahMovement = "Mouvement Quotidien de Sourate",
      yearlySurahMovement = "Mouvement Annuel de Sourate",
      dailyNameMovement = "Mouvement Quotidien (99 Noms)",
      yearlyNameMovement = "Mouvement Annuel (99 Noms)",
      startTimeLabel = "Début",
      endTimeLabel = "Fin",
      countdownLabel = "Compte à rebours",
      tapToReadFullSurah = "Appuyer pour lire le texte arabe complet",
      selectAnySurahDropdown = "Liste des Sourates (114)",
      ayahsLabel = "Versets",
      surahValueLabel = "Valeur de Sourate",
      makkiLabel = "Mecquoise",
      madaniLabel = "Médinoise",
      dailyLabel = "Quotidien",
      yearlyLabel = "Annuel",
      abjadShortLabel = "Abjad",
      abjadValueExcludingAl = "Valeur Abjad (sans ال)",
      abjadBreakdownTitle = "Détail des lettres (avec ال)",
      customAbjadCalculator = "Calculateur Abjad (avec ال)",
      enterArabicTextHint = "Saisir un texte arabe",
      planetaryDayRuler = "Maître du Jour Planétaire",
      planetaryHourRuler = "Maître de l'Heure Planétaire",
      all24PlanetaryHours = "Les 24 Heures Planétaires",
      sunriseLabel = "Lever",
      sunsetLabel = "Coucher",
      dayHourLabel = "Heure de Jour",
      nightHourLabel = "Heure de Nuit",
      siderealLunarMansion = "Mansion Lunaire Sidérale",
      siderealLongitudeLabel = "Longitude Sidérale",
      ayanamsaLabel = "Ayanamsa Lahiri",
      illuminationLabel = "Illumination",
      waxingLabel = "Croissante",
      waningLabel = "Décroissante",
      spanLabel = "Plage",
      all28LunarMansionsDropdown = "28 Mansions Lunaires Sidérales",
      all99NamesDropdown = "Les 99 Noms d'Allah",
      fontSizeLabel = "Taille du texte",
      loadingSurahText = "Chargement du texte arabe...",
      retryLabel = "Réessayer",
      searchHint = "Rechercher...",
      closeLabel = "Fermer",
      applyLabel = "Appliquer",
      hourShort = "Hr",
      dayShort = "j",
      muharramLabel = "Mouharram",
      ahLabel = "H",
      toggleThemeLabel = "Changer le thème",
      selectedLabel = "Sélectionné",
      divineNameLabel = "Nom",
      moonriseLabel = "Lever de Lune",
      moonsetLabel = "Coucher de Lune",
      nextMoonriseLabel = "Prochain lever de Lune",
      noMoonriseTodayLabel = "Pas de lever aujourd'hui",
      mansionOrigin5TaurusLabel = "Début à 5° Taureau (35°)",
      surahAspectTableTitle = "Table des Aspects des Sourates (114)",
      namesAspectTableTitle = "Table des Aspects des 99 Noms (99)",
      waxingAspectLabel = "Avant (+)",
      waningAspectLabel = "Arrière (-)",
      aspectLabel = "Aspect",
      degreesLabel = "Degrés",
      cycleStartAnchorLabel = "Début du cycle",
      searchAspectHint = "Chercher aspect, degré, #, sourate ou nom...",
      inspectAnyLabel = "Voir les aspects de :",
      resetToActiveLabel = "Revenir à l'actif",
      noMatchingAspectsLabel = "Aucun aspect correspondant.",
      clearSearchLabel = "Effacer",
      searchingLocationsLabel = "Recherche mondiale de villes...",
      worldwideResultsLabel = "Résultats mondiaux en direct",
      noLocationsFoundLabel = "Aucune ville trouvée.",
      onlineSearchOfflineHint = "Recherche en ligne indisponible ; liste hors ligne affichée.",
      allCountriesLabel = "Tous",
      decreaseFontSizeLabel = "Réduire la taille du texte arabe",
      increaseFontSizeLabel = "Augmenter la taille du texte arabe",
      sacredHeaderDesc = "Bannière céleste géométrique",
      loadSurahErrorLabel = "Impossible de charger la sourate. Vérifiez votre connexion.",
      emptySurahResponseLabel = "Réponse vide reçue pour la sourate.",
      meaningLabel = "Signification",
      functionalityLabel = "Fonction et usage",
      favorableForLabel = "Favorable pour",
      cautionLabel = "Prudence",
      zoomInLabel = "Zoom avant",
      zoomOutLabel = "Zoom arrière",
      resetZoomLabel = "Réinitialiser le zoom",
    )
    "es" -> LocalizedStrings(
      languageCode = "es",
      tabToday = "Hoy",
      tabSurahs = "Suras",
      tabNames = "99 Nombres",
      tabCosmos = "Planetas y Mansiones",
      liveNow = "En vivo",
      customTime = "Hora elegida",
      resetToLive = "Volver a En vivo",
      selectLanguage = "Idioma universal",
      selectCountryCity = "País y Ciudad",
      selectDateTime = "Fecha y Hora",
      countryLabel = "País",
      cityLabel = "Ciudad",
      dateLabel = "Fecha",
      timeLabel = "Hora",
      dailySurahMovement = "Movimiento Diario de Sura",
      yearlySurahMovement = "Movimiento Anual de Sura",
      dailyNameMovement = "Movimiento Diario (99 Nombres)",
      yearlyNameMovement = "Movimiento Anual (99 Nombres)",
      startTimeLabel = "Inicio",
      endTimeLabel = "Fin",
      countdownLabel = "Cuenta regresiva",
      tapToReadFullSurah = "Toca para ver el texto árabe completo",
      selectAnySurahDropdown = "Desplegable de Suras (114)",
      ayahsLabel = "Aleyas",
      surahValueLabel = "Valor de Sura",
      makkiLabel = "Mequí",
      madaniLabel = "Mediní",
      dailyLabel = "Diario",
      yearlyLabel = "Anual",
      abjadShortLabel = "Abjad",
      abjadValueExcludingAl = "Valor Abjad (sin ال)",
      abjadBreakdownTitle = "Desglose por letra (con ال)",
      customAbjadCalculator = "Calculadora Abjad (con ال)",
      enterArabicTextHint = "Escribe texto en árabe",
      planetaryDayRuler = "Regente del Día Planetario",
      planetaryHourRuler = "Regente de la Hora Planetaria",
      all24PlanetaryHours = "24 Horas Planetarias",
      sunriseLabel = "Amanecer",
      sunsetLabel = "Atardecer",
      dayHourLabel = "Hora Diurna",
      nightHourLabel = "Hora Nocturna",
      siderealLunarMansion = "Mansión Lunar Sidérea",
      siderealLongitudeLabel = "Longitud Sidérea",
      ayanamsaLabel = "Ayanamsa Lahiri",
      illuminationLabel = "Iluminación",
      waxingLabel = "Creciente",
      waningLabel = "Menguante",
      spanLabel = "Rango",
      all28LunarMansionsDropdown = "28 Mansiones Lunares Sidéreas",
      all99NamesDropdown = "99 Nombres de Allah",
      fontSizeLabel = "Tamaño de fuente",
      loadingSurahText = "Cargando texto árabe...",
      retryLabel = "Reintentar",
      searchHint = "Buscar...",
      closeLabel = "Cerrar",
      applyLabel = "Aplicar",
      hourShort = "Hr",
      dayShort = "d",
      muharramLabel = "Muharram",
      ahLabel = "H",
      toggleThemeLabel = "Cambiar tema claro/oscuro",
      selectedLabel = "Seleccionado",
      divineNameLabel = "Nombre",
      moonriseLabel = "Salida lunar",
      moonsetLabel = "Puesta lunar",
      nextMoonriseLabel = "Próxima salida lunar",
      noMoonriseTodayLabel = "Sin salida hoy",
      mansionOrigin5TaurusLabel = "Inicia en 5° Tauro (35°)",
      surahAspectTableTitle = "Tabla de Aspectos de Suras (114)",
      namesAspectTableTitle = "Tabla de Aspectos de 99 Nombres (99)",
      waxingAspectLabel = "Avance (+)",
      waningAspectLabel = "Retroceso (-)",
      aspectLabel = "Aspecto",
      degreesLabel = "Grados",
      cycleStartAnchorLabel = "Inicio del ciclo",
      searchAspectHint = "Buscar aspecto, grado, #, sura o nombre...",
      inspectAnyLabel = "Ver aspectos de:",
      resetToActiveLabel = "Volver al activo",
      noMatchingAspectsLabel = "No hay aspectos que coincidan.",
      clearSearchLabel = "Borrar",
      searchingLocationsLabel = "Buscando ciudades en todo el mundo...",
      worldwideResultsLabel = "Resultados mundiales en vivo",
      noLocationsFoundLabel = "No se encontraron ciudades.",
      onlineSearchOfflineHint = "Búsqueda en línea no disponible; mostrando lista local.",
      allCountriesLabel = "Todos",
      decreaseFontSizeLabel = "Reducir tamaño de fuente árabe",
      increaseFontSizeLabel = "Aumentar tamaño de fuente árabe",
      sacredHeaderDesc = "Encabezado celestial geométrico",
      loadSurahErrorLabel = "No se pudo cargar la sura. Revisa tu conexión.",
      emptySurahResponseLabel = "Se recibió una respuesta vacía de la sura.",
      meaningLabel = "Significado",
      functionalityLabel = "Función y propósito",
      favorableForLabel = "Favorable para",
      cautionLabel = "Precaución",
      zoomInLabel = "Acercar",
      zoomOutLabel = "Alejar",
      resetZoomLabel = "Restablecer zoom",
    )
    "tr" -> LocalizedStrings(
      languageCode = "tr",
      tabToday = "Bugün",
      tabSurahs = "Sureler",
      tabNames = "Esmaül Hüsna",
      tabCosmos = "Felek & Menziller",
      liveNow = "Canlı",
      customTime = "Özel Tarih",
      resetToLive = "Canlıya Dön",
      selectLanguage = "Evrensel Dil Seçimi",
      selectCountryCity = "Ülke ve Şehir",
      selectDateTime = "Tarih ve Saat",
      countryLabel = "Ülke",
      cityLabel = "Şehir",
      dateLabel = "Tarih",
      timeLabel = "Saat",
      dailySurahMovement = "Günlük Sure Hareketi",
      yearlySurahMovement = "Yıllık Sure Hareketi",
      dailyNameMovement = "Günlük Esma Hareketi",
      yearlyNameMovement = "Yıllık Esma Hareketi",
      startTimeLabel = "Başlangıç",
      endTimeLabel = "Bitiş",
      countdownLabel = "Geri Sayım",
      tapToReadFullSurah = "Tam Arapça metni okumak için dokunun",
      selectAnySurahDropdown = "114 Sure Açılır Listesi",
      ayahsLabel = "Ayet",
      surahValueLabel = "Sure Değeri",
      makkiLabel = "Mekki",
      madaniLabel = "Medeni",
      dailyLabel = "Günlük",
      yearlyLabel = "Yıllık",
      abjadShortLabel = "Ebced",
      abjadValueExcludingAl = "Ebced Değeri (ال hariç)",
      abjadBreakdownTitle = "Harf Dökümü (ال dahil)",
      customAbjadCalculator = "Ebced Hesaplayıcı (ال dahil)",
      enterArabicTextHint = "Arapça metin girin",
      planetaryDayRuler = "Günün Gezegen Hâkimi",
      planetaryHourRuler = "Saatin Gezegen Hâkimi",
      all24PlanetaryHours = "24 Gezegen Saati",
      sunriseLabel = "Güneş Doğuşu",
      sunsetLabel = "Güneş Batışı",
      dayHourLabel = "Gündüz Saati",
      nightHourLabel = "Gece Saati",
      siderealLunarMansion = "Sidereal Ay Menzili",
      siderealLongitudeLabel = "Sidereal Boylam",
      ayanamsaLabel = "Lahiri Ayanamsa",
      illuminationLabel = "Aydınlanma",
      waxingLabel = "Büyüyen",
      waningLabel = "Küçülen",
      spanLabel = "Aralık",
      all28LunarMansionsDropdown = "28 Sidereal Ay Menzili",
      all99NamesDropdown = "99 Esmaül Hüsna",
      fontSizeLabel = "Yazı Boyutu",
      loadingSurahText = "Sure metni yükleniyor...",
      retryLabel = "Tekrar Dene",
      searchHint = "Ara...",
      closeLabel = "Kapat",
      applyLabel = "Uygula",
      hourShort = "Sa",
      dayShort = "g",
      muharramLabel = "Muharrem",
      ahLabel = "H",
      toggleThemeLabel = "Temayı değiştir",
      selectedLabel = "Seçili",
      divineNameLabel = "İsim",
      moonriseLabel = "Ay Doğuşu",
      moonsetLabel = "Ay Batışı",
      nextMoonriseLabel = "Sonraki Ay Doğuşu",
      noMoonriseTodayLabel = "Bugün doğuş yok",
      mansionOrigin5TaurusLabel = "5° Boğa burcundan başlar (35°)",
      surahAspectTableTitle = "Sureler Açı Tablosu (114)",
      namesAspectTableTitle = "99 Esma Açı Tablosu (99)",
      waxingAspectLabel = "İleri (+)",
      waningAspectLabel = "Geri (-)",
      aspectLabel = "Açı",
      degreesLabel = "Derece",
      cycleStartAnchorLabel = "Döngü Başlangıcı",
      searchAspectHint = "Açı, derece, #, sure veya esma ara...",
      inspectAnyLabel = "Açıları görüntüle:",
      resetToActiveLabel = "Aktife dön",
      noMatchingAspectsLabel = "Eşleşen açı bulunamadı.",
      clearSearchLabel = "Temizle",
      searchingLocationsLabel = "Dünya genelinde şehir aranıyor...",
      worldwideResultsLabel = "Canlı dünya sonuçları",
      noLocationsFoundLabel = "Eşleşen şehir bulunamadı.",
      onlineSearchOfflineHint = "Çevrimiçi arama kullanılamıyor; yerel liste gösteriliyor.",
      allCountriesLabel = "Tümü",
      decreaseFontSizeLabel = "Arapça yazı boyutunu küçült",
      increaseFontSizeLabel = "Arapça yazı boyutunu büyüt",
      sacredHeaderDesc = "Göksel geometrik başlık",
      loadSurahErrorLabel = "Sure metni yüklenemedi. İnternet bağlantısını kontrol edin.",
      emptySurahResponseLabel = "Sure için boş yanıt alındı.",
      meaningLabel = "Anlamı",
      functionalityLabel = "İşlev ve Amaç",
      favorableForLabel = "Uygun olduğu işler",
      cautionLabel = "Dikkat",
      zoomInLabel = "Yakınlaştır",
      zoomOutLabel = "Uzaklaştır",
      resetZoomLabel = "Yakınlaştırmayı sıfırla",
    )
    "ms" -> LocalizedStrings(
      languageCode = "ms",
      tabToday = "Hari Ini",
      tabSurahs = "Surah",
      tabNames = "99 Nama",
      tabCosmos = "Falak & Manazil",
      liveNow = "Langsung",
      customTime = "Masa Dipilih",
      resetToLive = "Kembali ke Sekarang",
      selectLanguage = "Bahasa Universal",
      selectCountryCity = "Negara & Bandar",
      selectDateTime = "Tarikh & Masa",
      countryLabel = "Negara",
      cityLabel = "Bandar",
      dateLabel = "Tarikh",
      timeLabel = "Masa",
      dailySurahMovement = "Pergerakan Surah Harian",
      yearlySurahMovement = "Pergerakan Surah Tahunan",
      dailyNameMovement = "Pergerakan Nama Harian",
      yearlyNameMovement = "Pergerakan Nama Tahunan",
      startTimeLabel = "Mula",
      endTimeLabel = "Tamat",
      countdownLabel = "Kiraan Detik",
      tapToReadFullSurah = "Tekan untuk baca teks Arab penuh",
      selectAnySurahDropdown = "Senarai 114 Surah",
      ayahsLabel = "Ayat",
      surahValueLabel = "Nilai Surah",
      makkiLabel = "Makki",
      madaniLabel = "Madani",
      dailyLabel = "Harian",
      yearlyLabel = "Tahunan",
      abjadShortLabel = "Abjad",
      abjadValueExcludingAl = "Nilai Abjad (tanpa ال)",
      abjadBreakdownTitle = "Pecahan Huruf (termasuk ال)",
      customAbjadCalculator = "Kalkulator Abjad (termasuk ال)",
      enterArabicTextHint = "Masukkan teks Arab",
      planetaryDayRuler = "Penguasa Hari Planet",
      planetaryHourRuler = "Penguasa Jam Planet",
      all24PlanetaryHours = "24 Jam Planet",
      sunriseLabel = "Terbit",
      sunsetLabel = "Terbenam",
      dayHourLabel = "Jam Siang",
      nightHourLabel = "Jam Malam",
      siderealLunarMansion = "Manzil Bulan Sidereal",
      siderealLongitudeLabel = "Longitud Sidereal",
      ayanamsaLabel = "Lahiri Ayanamsa",
      illuminationLabel = "Pencahayaan",
      waxingLabel = "Membesar",
      waningLabel = "Mengecil",
      spanLabel = "Julat",
      all28LunarMansionsDropdown = "28 Manzil Bulan Sidereal",
      all99NamesDropdown = "99 Nama Allah",
      fontSizeLabel = "Saiz Tulisan",
      loadingSurahText = "Memuatkan teks penuh Surah...",
      retryLabel = "Cuba Lagi",
      searchHint = "Cari...",
      closeLabel = "Tutup",
      applyLabel = "Guna",
      hourShort = "Jam",
      dayShort = "h",
      muharramLabel = "Muharram",
      ahLabel = "H",
      toggleThemeLabel = "Tukar tema cerah/gelap",
      selectedLabel = "Dipilih",
      divineNameLabel = "Nama",
      moonriseLabel = "Terbit Bulan",
      moonsetLabel = "Terbenam Bulan",
      nextMoonriseLabel = "Terbit Bulan Seterusnya",
      noMoonriseTodayLabel = "Tiada terbit hari ini",
      mansionOrigin5TaurusLabel = "Bermula dari 5° Taurus (35°)",
      surahAspectTableTitle = "Jadual Aspek Surah (114)",
      namesAspectTableTitle = "Jadual Aspek 99 Nama (99)",
      waxingAspectLabel = "Ke Hadapan (+)",
      waningAspectLabel = "Ke Belakang (-)",
      aspectLabel = "Aspek",
      degreesLabel = "Darjah",
      cycleStartAnchorLabel = "Permulaan Kitaran",
      searchAspectHint = "Cari aspek, darjah, #, surah atau nama...",
      inspectAnyLabel = "Lihat aspek untuk:",
      resetToActiveLabel = "Kembali ke aktif",
      noMatchingAspectsLabel = "Tiada aspek yang sepadan.",
      clearSearchLabel = "Padam",
      searchingLocationsLabel = "Mencari bandar seluruh dunia...",
      worldwideResultsLabel = "Keputusan carian global",
      noLocationsFoundLabel = "Tiada bandar ditemui.",
      onlineSearchOfflineHint = "Carian dalam talian tiada; memaparkan senarai tempatan.",
      allCountriesLabel = "Semua",
      decreaseFontSizeLabel = "Kecilkan saiz teks Arab",
      increaseFontSizeLabel = "Besarkan saiz teks Arab",
      sacredHeaderDesc = "Sepanduk geometri samawi",
      loadSurahErrorLabel = "Gagal memuatkan surah. Semak sambungan internet.",
      emptySurahResponseLabel = "Respons surah kosong diterima.",
      meaningLabel = "Maksud",
      functionalityLabel = "Fungsi & Kegunaan",
      favorableForLabel = "Sesuai untuk",
      cautionLabel = "Peringatan",
      zoomInLabel = "Zum masuk",
      zoomOutLabel = "Zum keluar",
      resetZoomLabel = "Tetap semula zum",
    )
    "ur" -> LocalizedStrings(
      languageCode = "ur",
      tabToday = "آج",
      tabSurahs = "سورتیں",
      tabNames = "اسماء الحسنیٰ",
      tabCosmos = "فلکیات و منازل",
      liveNow = "براہِ راست",
      customTime = "منتخب وقت",
      resetToLive = "موجودہ وقت پر جائیں",
      selectLanguage = "عالمی زبان منتخب کریں",
      selectCountryCity = "ملک اور شہر",
      selectDateTime = "تاریخ اور وقت",
      countryLabel = "ملک",
      cityLabel = "شہر",
      dateLabel = "تاریخ",
      timeLabel = "وقت",
      dailySurahMovement = "یومیہ سورۃ گردش",
      yearlySurahMovement = "سالانہ سورۃ گردش",
      dailyNameMovement = "یومیہ اسمِ الٰہی گردش",
      yearlyNameMovement = "سالانہ اسمِ الٰہی گردش",
      startTimeLabel = "آغاز",
      endTimeLabel = "اختتام",
      countdownLabel = "الٹی گنتی",
      tapToReadFullSurah = "مکمل عربی متن پڑھنے کے لیے ٹیپ کریں",
      selectAnySurahDropdown = "۱۱۴ سورتوں کی فہرست",
      ayahsLabel = "آیات",
      surahValueLabel = "سورۃ کا عدد",
      makkiLabel = "مکی",
      madaniLabel = "مدنی",
      dailyLabel = "یومیہ",
      yearlyLabel = "سالانہ",
      abjadShortLabel = "ابجد",
      abjadValueExcludingAl = "ابجد عدد (بغیر ال)",
      abjadBreakdownTitle = "حروف کی تفصیل (ال سمیت)",
      customAbjadCalculator = "ابجد کیلکولیٹر (ال سمیت)",
      enterArabicTextHint = "عربی عبارت لکھیں",
      planetaryDayRuler = "سیاروی دن کا حاکم",
      planetaryHourRuler = "سیاروی گھنٹے کا حاکم",
      all24PlanetaryHours = "۲۴ سیاروی گھنٹے",
      sunriseLabel = "طلوعِ آفتاب",
      sunsetLabel = "غروبِ آفتاب",
      dayHourLabel = "دن کا گھنٹہ",
      nightHourLabel = "رات کا گھنٹہ",
      siderealLunarMansion = "قمری نجمی منزل (سیڈریل)",
      siderealLongitudeLabel = "سیڈریل طول",
      ayanamsaLabel = "لاہری ایانامشا",
      illuminationLabel = "روشنی",
      waxingLabel = "بڑھتا ہوا",
      waningLabel = "گھٹتا ہوا",
      spanLabel = "حدود",
      all28LunarMansionsDropdown = "۲۸ قمری نجمی منازل",
      all99NamesDropdown = "۹۹ اسماء الحسنیٰ",
      fontSizeLabel = "فونٹ سائز",
      loadingSurahText = "مکمل سورۃ لوڈ ہو رہی ہے...",
      retryLabel = "دوبارہ کوشش",
      searchHint = "تلاش کریں...",
      closeLabel = "بند کریں",
      applyLabel = "لاگو کریں",
      hourShort = "گھنٹہ",
      dayShort = "دن",
      muharramLabel = "محرم",
      ahLabel = "ھ",
      toggleThemeLabel = "تھیم تبدیل کریں",
      selectedLabel = "منتخب",
      divineNameLabel = "اسم",
      moonriseLabel = "طلوعِ قمر",
      moonsetLabel = "غروبِ قمر",
      nextMoonriseLabel = "اگلا طلوعِ قمر",
      noMoonriseTodayLabel = "آج طلوعِ قمر نہیں",
      mansionOrigin5TaurusLabel = "٥° ثور (٣٥°) سے آغاز",
      surahAspectTableTitle = "سورتوں کی فلکی نظرات کا جدول (۱۱۴)",
      namesAspectTableTitle = "اسماء الحسنیٰ کی نظرات کا جدول (۹۹)",
      waxingAspectLabel = "آگے (+)",
      waningAspectLabel = "پیچھے (-)",
      aspectLabel = "نظر",
      degreesLabel = "درجات",
      cycleStartAnchorLabel = "دورے کا آغاز",
      searchAspectHint = "نظر، درجہ، نمبر، سورۃ یا اسم تلاش کریں...",
      inspectAnyLabel = "نظرات دیکھیں:",
      resetToActiveLabel = "فعال پر واپس جائیں",
      noMatchingAspectsLabel = "کوئی مماثل نظر نہیں ملی۔",
      clearSearchLabel = "صاف کریں",
      searchingLocationsLabel = "دنیا بھر کے شہر تلاش کیے جا رہے ہیں...",
      worldwideResultsLabel = "عالمی براہِ راست نتائج",
      noLocationsFoundLabel = "کوئی شہر نہیں ملا۔",
      onlineSearchOfflineHint = "آن لائن تلاش دستیاب نہیں؛ مقامی فہرست دکھائی جا رہی ہے۔",
      allCountriesLabel = "تمام",
      decreaseFontSizeLabel = "عربی فونٹ چھوٹا کریں",
      increaseFontSizeLabel = "عربی فونٹ بڑا کریں",
      sacredHeaderDesc = "فلکی جیومیٹرک عنوان",
      loadSurahErrorLabel = "سورۃ لوڈ نہ ہو سکی۔ انٹرنیٹ کنکشن چیک کریں۔",
      emptySurahResponseLabel = "سورۃ کا خالی جواب موصول ہوا۔",
      meaningLabel = "معنی",
      functionalityLabel = "افادیت اور مقصد",
      favorableForLabel = "موزوں برائے",
      cautionLabel = "احتیاط",
      zoomInLabel = "زوم ان",
      zoomOutLabel = "زوم آؤٹ",
      resetZoomLabel = "زوم ری سیٹ کریں",
    )
    "ha" -> LocalizedStrings(
      languageCode = "ha",
      tabToday = "Yau",
      tabSurahs = "Surori",
      tabNames = "Sunaye 99",
      tabCosmos = "Taurari & Manazil",
      liveNow = "Kai Tsaye",
      customTime = "Lokacin da aka zaɓa",
      resetToLive = "Koma Lokacin Yanzu",
      selectLanguage = "Zaɓi Harshen Duniya",
      selectCountryCity = "Ƙasa da Birni",
      selectDateTime = "Kwanan Wata da Lokaci",
      countryLabel = "Ƙasa",
      cityLabel = "Birni",
      dateLabel = "Kwanan Wata",
      timeLabel = "Lokaci",
      dailySurahMovement = "Zagayen Sura na Yau",
      yearlySurahMovement = "Zagayen Sura na Shekara",
      dailyNameMovement = "Zagayen Sunan Allah na Yau",
      yearlyNameMovement = "Zagayen Sunan Allah na Shekara",
      startTimeLabel = "Lokacin Farawa",
      endTimeLabel = "Lokacin Ƙarewa",
      countdownLabel = "Ƙidayar Baya",
      tapToReadFullSurah = "Taɓa don karanta cikakken rubutun Larabci",
      selectAnySurahDropdown = "Jerin Surori (114)",
      ayahsLabel = "Ayoyi",
      surahValueLabel = "Ƙimar Sura",
      makkiLabel = "Makka",
      madaniLabel = "Madina",
      dailyLabel = "Na Yau",
      yearlyLabel = "Na Shekara",
      abjadShortLabel = "Abjad",
      abjadValueExcludingAl = "Ƙimar Abjad (banda ال)",
      abjadBreakdownTitle = "Rarraba Haruffa (tare da ال)",
      customAbjadCalculator = "Na'urar Lissafin Abjad (tare da ال)",
      enterArabicTextHint = "Shigar da rubutun Larabci",
      planetaryDayRuler = "Mai Mulkin Rana na Falaki",
      planetaryHourRuler = "Mai Mulkin Sa'a na Falaki",
      all24PlanetaryHours = "Sa'o'in Falaki 24",
      sunriseLabel = "Fitowar Rana",
      sunsetLabel = "Faɗuwar Rana",
      dayHourLabel = "Sa'ar Rana",
      nightHourLabel = "Sa'ar Dare",
      siderealLunarMansion = "Manzilin Wata (Sidereal)",
      siderealLongitudeLabel = "Matsayin Sidereal",
      ayanamsaLabel = "Lahiri Ayanamsa",
      illuminationLabel = "Hasken Wata",
      waxingLabel = "Ƙaruwa",
      waningLabel = "Raguwa",
      spanLabel = "Iyaka",
      all28LunarMansionsDropdown = "Manazil 28 na Wata (Sidereal)",
      all99NamesDropdown = "Sunayen Allah 99",
      fontSizeLabel = "Girman Rubutu",
      loadingSurahText = "Ana ɗauko cikakken rubutun Sura...",
      retryLabel = "Sake Gwadawa",
      searchHint = "Nema...",
      closeLabel = "Rufe",
      applyLabel = "Aiwatar",
      hourShort = "Sa'a",
      dayShort = "kw",
      muharramLabel = "Al-Muharram",
      ahLabel = "BH",
      toggleThemeLabel = "Canja haske/duhu",
      selectedLabel = "Zaɓaɓɓe",
      divineNameLabel = "Suna",
      moonriseLabel = "Fitowar Wata",
      moonsetLabel = "Faɗuwar Wata",
      nextMoonriseLabel = "Fitowar Wata na Gaba",
      noMoonriseTodayLabel = "Babu fitowa yau",
      mansionOrigin5TaurusLabel = "Yana farawa daga 5° Taurus (35°)",
      surahAspectTableTitle = "Teburin Kusurwoyin Surori (114)",
      namesAspectTableTitle = "Teburin Kusurwoyin Sunaye 99",
      waxingAspectLabel = "Gaba (+)",
      waningAspectLabel = "Baya (-)",
      aspectLabel = "Kusurwa",
      degreesLabel = "Digiri",
      cycleStartAnchorLabel = "Farkon Zagaye",
      searchAspectHint = "Nemi kusurwa, digiri, #, sura ko suna...",
      inspectAnyLabel = "Duba kusurwoyi na:",
      resetToActiveLabel = "Koma kan na yanzu",
      noMatchingAspectsLabel = "Ba a sami kusurwa da ta dace ba.",
      clearSearchLabel = "Share",
      searchingLocationsLabel = "Ana neman birane a duniya...",
      worldwideResultsLabel = "Sakamakon duniya kai tsaye",
      noLocationsFoundLabel = "Ba a sami birni ba.",
      onlineSearchOfflineHint = "Binciken intanet ba ya samuwa; ana nuna jerin cikin manhaja.",
      allCountriesLabel = "Duka",
      decreaseFontSizeLabel = "Rage girman rubutun Larabci",
      increaseFontSizeLabel = "Ƙara girman rubutun Larabci",
      sacredHeaderDesc = "Taken falaki mai tsari",
      loadSurahErrorLabel = "Ba a iya ɗauko sura ba. Duba haɗin intanet.",
      emptySurahResponseLabel = "An karɓi amsar sura fanko.",
      meaningLabel = "Ma'ana",
      functionalityLabel = "Amfani da Ayyuka",
      favorableForLabel = "Ya dace da",
      cautionLabel = "Gargaɗi",
      zoomInLabel = "Ƙara girma",
      zoomOutLabel = "Rage girma",
      resetZoomLabel = "Maida zuwa asali",
    )
    "yo" -> LocalizedStrings(
      languageCode = "yo",
      tabToday = "Lónìí",
      tabSurahs = "Àwọn Súra",
      tabNames = "Orúkọ 99",
      tabCosmos = "Ìràwọ̀ & Ibùdó",
      liveNow = "Lọ́wọ́lọ́wọ́",
      customTime = "Àkókò àṣàyàn",
      resetToLive = "Padà sí Àkókò Lọ́wọ́lọ́wọ́",
      selectLanguage = "Yan Èdè Àgbáyé",
      selectCountryCity = "Orílẹ̀-èdè àti Ìlú",
      selectDateTime = "Ọjọ́ àti Àkókò",
      countryLabel = "Orílẹ̀-èdè",
      cityLabel = "Ìlú",
      dateLabel = "Ọjọ́",
      timeLabel = "Àkókò",
      dailySurahMovement = "Ìṣípò Súra Ojoojúmọ́",
      yearlySurahMovement = "Ìṣípò Súra Ọdọọdún",
      dailyNameMovement = "Ìṣípò Orúkọ Ojoojúmọ́",
      yearlyNameMovement = "Ìṣípò Orúkọ Ọdọọdún",
      startTimeLabel = "Àkókò Ìbẹ̀rẹ̀",
      endTimeLabel = "Àkókò Ìparí",
      countdownLabel = "Ìka Sẹ́yìn",
      tapToReadFullSurah = "Tẹ̀ láti ka gbogbo ọ̀rọ̀ Lárúbáwá",
      selectAnySurahDropdown = "Àtòjọ Súra 114",
      ayahsLabel = "Àyà",
      surahValueLabel = "Iye Súra",
      makkiLabel = "Makkah",
      madaniLabel = "Madinah",
      dailyLabel = "Ojoojúmọ́",
      yearlyLabel = "Ọdọọdún",
      abjadShortLabel = "Abjad",
      abjadValueExcludingAl = "Iye Abjad (láìsí ال)",
      abjadBreakdownTitle = "Àlàkalẹ̀ Lẹ́tà (pẹ̀lú ال)",
      customAbjadCalculator = "Oníṣirò Abjad (pẹ̀lú ال)",
      enterArabicTextHint = "Tẹ ọ̀rọ̀ Lárúbáwá",
      planetaryDayRuler = "Olùṣàkóso Ọjọ́ Ìràwọ̀",
      planetaryHourRuler = "Olùṣàkóso Wákàtí Ìràwọ̀",
      all24PlanetaryHours = "Wákàtí Ìràwọ̀ 24",
      sunriseLabel = "Ìlà-Oòrùn",
      sunsetLabel = "Ìwọ̀-Oòrùn",
      dayHourLabel = "Wákàtí Ọ̀sán",
      nightHourLabel = "Wákàtí Òru",
      siderealLunarMansion = "Ibùdó Oṣùpá Sidereal",
      siderealLongitudeLabel = "Ìwọ̀n Sidereal",
      ayanamsaLabel = "Lahiri Ayanamsa",
      illuminationLabel = "Ìmọ́lẹ̀",
      waxingLabel = "Ń pọ̀ sí i",
      waningLabel = "Ń dín kù",
      spanLabel = "Àlàfo",
      all28LunarMansionsDropdown = "Ibùdó Oṣùpá 28 (Sidereal)",
      all99NamesDropdown = "Orúkọ Ọlọ́run 99",
      fontSizeLabel = "Ìwọ̀n Lẹ́tà",
      loadingSurahText = "Ń gba ọ̀rọ̀ Súra wọlé...",
      retryLabel = "Gbìyànjú Lẹ́ẹ̀kan Si",
      searchHint = "Ṣàwárí...",
      closeLabel = "Tì",
      applyLabel = "Lo",
      hourShort = "Wk",
      dayShort = "ọ",
      muharramLabel = "Al-Muharram",
      ahLabel = "AH",
      toggleThemeLabel = "Yí àwọ̀ padà",
      selectedLabel = "A yàn",
      divineNameLabel = "Orúkọ",
      moonriseLabel = "Ìyọ Oṣùpá",
      moonsetLabel = "Ìwọ Oṣùpá",
      nextMoonriseLabel = "Ìyọ Oṣùpá Tókàn",
      noMoonriseTodayLabel = "Kò sí ìyọ òní",
      mansionOrigin5TaurusLabel = "Bẹ̀rẹ̀ láti 5° Taurus (35°)",
      surahAspectTableTitle = "Tábìlì Ìbáṣepọ̀ Súra (114)",
      namesAspectTableTitle = "Tábìlì Ìbáṣepọ̀ Orúkọ 99",
      waxingAspectLabel = "Síwájú (+)",
      waningAspectLabel = "Sẹ́yìn (-)",
      aspectLabel = "Ìbáṣepọ̀",
      degreesLabel = "Ìwọ̀n",
      cycleStartAnchorLabel = "Ìbẹ̀rẹ̀ Àyíká",
      searchAspectHint = "Ṣàwárí ìbáṣepọ̀, ìwọ̀n, #, súra tàbí orúkọ...",
      inspectAnyLabel = "Wo ìbáṣepọ̀ fún:",
      resetToActiveLabel = "Padà sí èyí tó ń ṣiṣẹ́",
      noMatchingAspectsLabel = "Kò sí ìbáṣepọ̀ tó bá a mu.",
      clearSearchLabel = "Pa rẹ́",
      searchingLocationsLabel = "Ń ṣàwárí ìlú káàkiri àgbáyé...",
      worldwideResultsLabel = "Àbájáde àgbáyé lọ́wọ́lọ́wọ́",
      noLocationsFoundLabel = "Kò sí ìlú tó bá a mu.",
      onlineSearchOfflineHint = "Ìwárí orí ayélujára kò sí; àtòjọ àbẹ́lé ló wà.",
      allCountriesLabel = "Gbogbo",
      decreaseFontSizeLabel = "Dín ìwọ̀n lẹ́tà Lárúbáwá kù",
      increaseFontSizeLabel = "Mú ìwọ̀n lẹ́tà Lárúbáwá pọ̀ sí i",
      sacredHeaderDesc = "Àkọlé ojú ọ̀run aláwòrán",
      loadSurahErrorLabel = "Kò lè gba ọ̀rọ̀ súra wọlé. Ṣàyẹ̀wò ìsopọ̀ ayélujára.",
      emptySurahResponseLabel = "Ìdáhùn súra òfo ni a rí.",
      meaningLabel = "Ìtumọ̀",
      functionalityLabel = "Iṣẹ́ àti Ète",
      favorableForLabel = "Ó dára fún",
      cautionLabel = "Ìkìlọ̀",
      zoomInLabel = "Mú kó tóbi sí i",
      zoomOutLabel = "Dín ìwọ̀n rẹ̀ kù",
      resetZoomLabel = "Padà sí ìwọ̀n àtètèkọ́ṣe",
    )
    "zh" -> LocalizedStrings(
      languageCode = "zh",
      tabToday = "今日",
      tabSurahs = "古兰经章",
      tabNames = "九十九尊名",
      tabCosmos = "星辰与月宿",
      liveNow = "实时",
      customTime = "自选时间",
      resetToLive = "恢复实时",
      selectLanguage = "选择语言",
      selectCountryCity = "国家与城市",
      selectDateTime = "选择日期和时间",
      countryLabel = "国家",
      cityLabel = "城市",
      dateLabel = "日期",
      timeLabel = "时间",
      dailySurahMovement = "每日经章运行",
      yearlySurahMovement = "年度经章运行",
      dailyNameMovement = "每日尊名运行",
      yearlyNameMovement = "年度尊名运行",
      startTimeLabel = "开始时间",
      endTimeLabel = "结束时间",
      countdownLabel = "倒计时",
      tapToReadFullSurah = "点击展开完整清晰的阿拉伯语经文",
      selectAnySurahDropdown = "114章经文下拉列表",
      ayahsLabel = "节",
      surahValueLabel = "经章数值",
      makkiLabel = "麦加章",
      madaniLabel = "麦地那章",
      dailyLabel = "每日",
      yearlyLabel = "年度",
      abjadShortLabel = "阿布贾德",
      abjadValueExcludingAl = "阿布贾德数值 (不含 ال)",
      abjadBreakdownTitle = "字母拆分 (包含 ال)",
      customAbjadCalculator = "阿布贾德计算器 (包含 ال)",
      enterArabicTextHint = "输入阿拉伯语文字",
      planetaryDayRuler = "当日行星主星",
      planetaryHourRuler = "当前行星小时主星",
      all24PlanetaryHours = "24行星小时列表",
      sunriseLabel = "日出",
      sunsetLabel = "日落",
      dayHourLabel = "白昼小时",
      nightHourLabel = "黑夜小时",
      siderealLunarMansion = "恒星黄道月宿 (Sidereal)",
      siderealLongitudeLabel = "恒星黄经",
      ayanamsaLabel = "拉希里岁差",
      illuminationLabel = "月相照明",
      waxingLabel = "渐盈",
      waningLabel = "渐亏",
      spanLabel = "区间",
      all28LunarMansionsDropdown = "28恒星月宿下拉列表",
      all99NamesDropdown = "安拉99个尊名",
      fontSizeLabel = "字体大小",
      loadingSurahText = "正在加载完整阿拉伯语经文...",
      retryLabel = "重试",
      searchHint = "搜索...",
      closeLabel = "关闭",
      applyLabel = "应用",
      hourShort = "时",
      dayShort = "天",
      muharramLabel = "穆哈兰姆月",
      ahLabel = "伊历",
      toggleThemeLabel = "切换深浅主题",
      selectedLabel = "已选",
      divineNameLabel = "尊名",
      moonriseLabel = "月出",
      moonsetLabel = "月落",
      nextMoonriseLabel = "下次月出",
      noMoonriseTodayLabel = "今日无月出",
      mansionOrigin5TaurusLabel = "起自金牛座 5° (35°)",
      surahAspectTableTitle = "古兰经章相位表 (114)",
      namesAspectTableTitle = "九十九尊名相位表 (99)",
      waxingAspectLabel = "顺行 (+)",
      waningAspectLabel = "逆行 (-)",
      aspectLabel = "相位",
      degreesLabel = "度数",
      cycleStartAnchorLabel = "周期起点",
      searchAspectHint = "搜索相位、度数、编号、经章或尊名...",
      inspectAnyLabel = "查看相位中心：",
      resetToActiveLabel = "恢复当前活跃项",
      noMatchingAspectsLabel = "未找到匹配的相位。",
      clearSearchLabel = "清除",
      searchingLocationsLabel = "正在搜索全球城市...",
      worldwideResultsLabel = "全球实时结果",
      noLocationsFoundLabel = "未找到匹配城市。",
      onlineSearchOfflineHint = "在线搜索暂不可用，当前显示离线列表。",
      allCountriesLabel = "全部",
      decreaseFontSizeLabel = "减小阿拉伯语字号",
      increaseFontSizeLabel = "增大阿拉伯语字号",
      sacredHeaderDesc = "星象几何圣徽横幅",
      loadSurahErrorLabel = "无法加载经章文本，请检查网络连接。",
      emptySurahResponseLabel = "收到的经章内容为空。",
      meaningLabel = "含义",
      functionalityLabel = "功能与用途",
      favorableForLabel = "适宜事项",
      cautionLabel = "注意",
      zoomInLabel = "放大",
      zoomOutLabel = "缩小",
      resetZoomLabel = "重置缩放",
    )
    else -> LocalizedStrings(
      languageCode = "en",
      tabToday = "Today",
      tabSurahs = "Surahs",
      tabNames = "99 Names",
      tabCosmos = "Cosmos & Moon",
      liveNow = "Live Now",
      customTime = "Custom Time",
      resetToLive = "Reset to Live",
      selectLanguage = "Universal Language",
      selectCountryCity = "Universal Country & City",
      selectDateTime = "Select Date & Time",
      countryLabel = "Country",
      cityLabel = "City",
      dateLabel = "Date",
      timeLabel = "Time",
      dailySurahMovement = "Daily Qur'an Surah Movement",
      yearlySurahMovement = "Yearly Qur'an Surah Movement",
      dailyNameMovement = "Daily 99 Names Movement",
      yearlyNameMovement = "Yearly 99 Names Movement",
      startTimeLabel = "Start Time",
      endTimeLabel = "End Time",
      countdownLabel = "Countdown",
      tapToReadFullSurah = "Tap to expand & read full clear Arabic text",
      selectAnySurahDropdown = "All 114 Surahs Touchable Dropdown",
      ayahsLabel = "Ayahs",
      surahValueLabel = "Surah Value",
      makkiLabel = "Makki",
      madaniLabel = "Madani",
      dailyLabel = "Daily",
      yearlyLabel = "Yearly",
      abjadShortLabel = "Abjad",
      abjadValueExcludingAl = "Abjad Value (excluding ال)",
      abjadBreakdownTitle = "Letter Breakdown (including ال)",
      customAbjadCalculator = "Abjad Calculator (including ال)",
      enterArabicTextHint = "Enter Arabic name or phrase",
      planetaryDayRuler = "Planetary Day Ruler",
      planetaryHourRuler = "Planetary Hour Ruler",
      all24PlanetaryHours = "All 24 Planetary Hours",
      sunriseLabel = "Sunrise",
      sunsetLabel = "Sunset",
      dayHourLabel = "Day Hour",
      nightHourLabel = "Night Hour",
      siderealLunarMansion = "Sidereal Moon Lunar Mansion",
      siderealLongitudeLabel = "Sidereal Longitude",
      ayanamsaLabel = "Lahiri Ayanamsa",
      illuminationLabel = "Illumination",
      waxingLabel = "Waxing",
      waningLabel = "Waning",
      spanLabel = "Span",
      all28LunarMansionsDropdown = "28 Sidereal Lunar Mansions",
      all99NamesDropdown = "All 99 Names of Allah",
      fontSizeLabel = "Arabic Text Size",
      loadingSurahText = "Loading full Arabic Surah text...",
      retryLabel = "Retry",
      searchHint = "Search...",
      closeLabel = "Close",
      applyLabel = "Apply",
      hourShort = "Hr",
      dayShort = "d",
      muharramLabel = "Al-Muharram",
      ahLabel = "AH",
      toggleThemeLabel = "Toggle Light/Dark theme",
      selectedLabel = "Selected",
      divineNameLabel = "Name",
      moonriseLabel = "Moonrise",
      moonsetLabel = "Moonset",
      nextMoonriseLabel = "Next Moonrise",
      noMoonriseTodayLabel = "No Moonrise Today",
      mansionOrigin5TaurusLabel = "Starts from 5° Taurus (35°)",
      surahAspectTableTitle = "Qur'an Surah Aspect Table (114)",
      namesAspectTableTitle = "99 Names of Allah Aspect Table (99)",
      waxingAspectLabel = "Forward (+)",
      waningAspectLabel = "Backward (-)",
      aspectLabel = "Aspect",
      degreesLabel = "Degrees",
      cycleStartAnchorLabel = "Cycle Start",
      searchAspectHint = "Search aspect, angle, #, Surah or Name...",
      inspectAnyLabel = "Inspect aspects for:",
      resetToActiveLabel = "Reset to active",
      noMatchingAspectsLabel = "No matching aspects found.",
      clearSearchLabel = "Clear",
      searchingLocationsLabel = "Searching worldwide cities...",
      worldwideResultsLabel = "Live worldwide results",
      noLocationsFoundLabel = "No matching city found.",
      onlineSearchOfflineHint = "Online search unavailable; showing offline catalog.",
      allCountriesLabel = "All",
      decreaseFontSizeLabel = "Decrease Arabic font size",
      increaseFontSizeLabel = "Increase Arabic font size",
      sacredHeaderDesc = "Celestial geometric sacred header",
      loadSurahErrorLabel = "Unable to load Surah text. Check internet connection.",
      emptySurahResponseLabel = "Empty Surah response received.",
      meaningLabel = "Meaning",
      functionalityLabel = "Functionality & Purpose",
      favorableForLabel = "Favorable for",
      cautionLabel = "Caution",
      zoomInLabel = "Zoom in",
      zoomOutLabel = "Zoom out",
      resetZoomLabel = "Reset zoom",
    )
  }

  data class AutoLocationLabels(
    val autoDetectButton: String,
    val detectingLabel: String,
    val autoBadge: String,
    val permissionHint: String,
  )

  fun autoLocationLabelsFor(code: String): AutoLocationLabels = when (code) {
    "ar" -> AutoLocationLabels(
      autoDetectButton = "تحديد موقعي تلقائياً",
      detectingLabel = "جاري تحديد الموقع...",
      autoBadge = "تلقائي",
      permissionHint = "اسمح بالوصول إلى الموقع للكشف التلقائي أو اختر يدوياً.",
    )
    "fr" -> AutoLocationLabels(
      autoDetectButton = "Détecter ma position automatiquement",
      detectingLabel = "Détection en cours...",
      autoBadge = "Auto",
      permissionHint = "Autorisez la localisation ou choisissez une ville.",
    )
    "es" -> AutoLocationLabels(
      autoDetectButton = "Detectar mi ubicación automáticamente",
      detectingLabel = "Detectando ubicación...",
      autoBadge = "Auto",
      permissionHint = "Permite acceso a ubicación o elige una ciudad.",
    )
    "tr" -> AutoLocationLabels(
      autoDetectButton = "Konumumu Otomatik Algıla",
      detectingLabel = "Konum algılanıyor...",
      autoBadge = "Oto",
      permissionHint = "Otomatik algılama için konum izni verin veya şehir seçin.",
    )
    "ms" -> AutoLocationLabels(
      autoDetectButton = "Kesan Lokasi Saya Secara Automatik",
      detectingLabel = "Mengesan lokasi...",
      autoBadge = "Auto",
      permissionHint = "Benarkan akses lokasi atau pilih bandar secara manual.",
    )
    "ur" -> AutoLocationLabels(
      autoDetectButton = "میرا مقام خودکار معلوم کریں",
      detectingLabel = "مقام تلاش کیا جا رہا ہے...",
      autoBadge = "خودکار",
      permissionHint = "خودکار تعین کے لیے لوکیشن کی اجازت دیں یا شہر منتخب کریں۔",
    )
    "ha" -> AutoLocationLabels(
      autoDetectButton = "Gano Wurina Kai Tsaye",
      detectingLabel = "Ana gano wuri...",
      autoBadge = "Kai tsaye",
      permissionHint = "Ba da izinin wuri ko zaɓi birni da hannu.",
    )
    "yo" -> AutoLocationLabels(
      autoDetectButton = "Ṣàwárí Ibùdó Mi Láìfọwọ́ṣe",
      detectingLabel = "Ń ṣàwárí ibùdó...",
      autoBadge = "Àdánidá",
      permissionHint = "Fún ní ìyọ̀ǹda ibùdó tàbí yan ìlú fúnra rẹ.",
    )
    "zh" -> AutoLocationLabels(
      autoDetectButton = "自动检测我的位置",
      detectingLabel = "正在定位...",
      autoBadge = "自动",
      permissionHint = "请授予位置权限以自动定位，或手动选择城市。",
    )
    else -> AutoLocationLabels(
      autoDetectButton = "Auto-Detect My Location",
      detectingLabel = "Detecting location...",
      autoBadge = "Auto",
      permissionHint = "Grant location permission for GPS detection or pick a city below.",
    )
  }
}
