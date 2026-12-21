package com.example.data

/**
 * Accurate Hausa meanings for all 99 Names of Allah (1. الرحمن through 99. الصبور).
 */
object HausaDivineNameMeanings {
  private val meaningsByNumber: List<String> = listOf(
    "Mai Rahama Gabaɗaya (ga dukkan halittu)",                  // 1. Ar-Rahman
    "Mai Jinƙai (ga muminai)",                                  // 2. Ar-Rahim
    "Sarki Mai Mulki Duka",                                     // 3. Al-Malik
    "Mai Tsarki Daga Dukkan Nakasu",                            // 4. Al-Quddus
    "Mai Aminci da Zaman Lafiya",                               // 5. As-Salam
    "Mai Ba da Imani da Tsaro",                                 // 6. Al-Mu'min
    "Mai Kulawa da Shaida a Kan Komai",                         // 7. Al-Muhaymin
    "Mabuwayi Mai Ƙarfi",                                       // 8. Al-Aziz
    "Mai Ƙarfi da Gyara Karyayye",                              // 9. Al-Jabbar
    "Mai Girma da Ɗaukaka",                                     // 10. Al-Mutakabbir
    "Mahalicci",                                                // 11. Al-Khaliq
    "Mai Ƙirƙira Daga Babu",                                    // 12. Al-Bari'
    "Mai Siffanta Halittu",                                     // 13. Al-Musawwir
    "Mai Yawan Gafara da Rufe Laifi",                           // 14. Al-Ghaffar
    "Marinjayi Mai Rinjayen Komai",                             // 15. Al-Qahhar
    "Mai Yawan Kyauta Ba Tare da Biya Ba",                      // 16. Al-Wahhab
    "Mai Arzutawa da Ba da Abinci",                             // 17. Ar-Razzaq
    "Mai Buɗe Ƙofofin Alheri da Hukunci",                       // 18. Al-Fattah
    "Masani Mai Sanin Komai",                                   // 19. Al-'Alim
    "Mai Ƙuntatawa / Mai Ɗauke Ruhu",                           // 20. Al-Qabid
    "Mai Yalwata Arziki da Rahama",                             // 21. Al-Basit
    "Mai Ƙasƙantar da Azzalumai",                               // 22. Al-Khafid
    "Mai Ɗaukaka Darajar Bayi",                                 // 23. Ar-Rafi'
    "Mai Ba da Daraja da Nasara",                               // 24. Al-Mu'izz
    "Mai Ƙasƙantar da Masu Girman Kai",                         // 25. Al-Mudhill
    "Mai Ji na Dukkan Sauti",                                   // 26. As-Sami'
    "Mai Gani na Komai",                                        // 27. Al-Basir
    "Mai Hukunci da Adalci",                                    // 28. Al-Hakam
    "Mai Cikakken Adalci",                                      // 29. Al-'Adl
    "Mai Taushin Hali da Jinƙai",                               // 30. Al-Latif
    "Mai Lura da Cikakken Sani",                                // 31. Al-Khabir
    "Mai Haƙuri (ba ya gaggawar hukunci)",                      // 32. Al-Halim
    "Mai Girman Daraja da Iko",                                 // 33. Al-'Azim
    "Mai Yawan Gafara",                                         // 34. Al-Ghafur
    "Mai Godiya da Ba da Lada Mai Yawa",                        // 35. Ash-Shakur
    "Maɗaukaki",                                                // 36. Al-'Aliyy
    "Mai Girma Daga Komai",                                     // 37. Al-Kabir
    "Mai Tsarewa da Kiyayewa",                                  // 38. Al-Hafiz
    "Mai Ciyarwa da Ba da Ƙarfi",                               // 39. Al-Muqit
    "Mai Isarwa da Yin Hisabi",                                 // 40. Al-Hasib
    "Mai Girma da Kwarjini",                                    // 41. Al-Jalil
    "Mai Karamci da Kyauta",                                    // 42. Al-Karim
    "Mai Kula da Sa Ido a Kan Komai",                           // 43. Ar-Raqib
    "Mai Amsa Addu'a",                                          // 44. Al-Mujib
    "Mai Yalwa a Cikin Rahama da Sani",                         // 45. Al-Wasi'
    "Mai Hikima",                                               // 46. Al-Hakim
    "Mai Yawan Ƙauna",                                          // 47. Al-Wadud
    "Mai Ɗaukaka da Girma",                                     // 48. Al-Majid
    "Mai Tada Matattu da Aiko Manzanni",                        // 49. Al-Ba'ith
    "Mai Shaidawa a Kan Komai",                                 // 50. Ash-Shahid
    "Gaskiya Tabbatacciya",                                     // 51. Al-Haqq
    "Mai Tsare Al'amura da Aminta",                             // 52. Al-Wakil
    "Mai Cikakken Ƙarfi",                                       // 53. Al-Qawiyy
    "Mai Tsanani da Tabbacin Ƙarfi",                            // 54. Al-Matin
    "Mai Taimako da Kare Muminai",                              // 55. Al-Waliyy
    "Abin Yabo da Godiya",                                      // 56. Al-Hamid
    "Mai Ƙidayawa da Sanin Adadin Komai",                       // 57. Al-Muhsi
    "Mai Fara Halitta Daga Babu",                               // 58. Al-Mubdi'
    "Mai Mayar da Halitta Bayan Mutuwa",                        // 59. Al-Mu'id
    "Mai Ba da Rai",                                            // 60. Al-Muhyi
    "Mai Sanya Mutuwa",                                         // 61. Al-Mumit
    "Rayayye Mai Dorewa Har Abada",                             // 62. Al-Hayy
    "Mai Tsayuwa da Kansa da Tsayar da Komai",                  // 63. Al-Qayyum
    "Mai Samu da Wadatarwa",                                    // 64. Al-Wajid
    "Mai Kima da Ɗaukaka",                                      // 65. Al-Majid
    "Makaɗaici (ba shi da abokin tarayya)",                     // 66. Al-Wahid
    "Ɗaya Tilas Mara Kishiya",                                  // 67. Al-Ahad
    "Abin Nufi a Cikin Dukkan Buƙatu",                          // 68. As-Samad
    "Mai Iko a Kan Komai",                                      // 69. Al-Qadir
    "Mai Cikakken Iko da Ƙarfi",                                // 70. Al-Muqtadir
    "Mai Gabatarwa",                                            // 71. Al-Muqaddim
    "Mai Jinkirtawa da Hikima",                                 // 72. Al-Mu'akhkhir
    "Na Farko (babu wani kafin Shi)",                           // 73. Al-Awwal
    "Na Ƙarshe (babu wani bayan Shi)",                          // 74. Al-Akhir
    "Bayyananne (sama da komai da ayoyinSa)",                   // 75. Az-Zahir
    "Ɓoyayye (Masani ga dukkan asiri)",                         // 76. Al-Batin
    "Mai Mulki da Gudanar da Al'amura",                         // 77. Al-Wali
    "Maɗaukaki Sama da Siffofin Halittu",                       // 78. Al-Muta'ali
    "Mai Alheri da Kyautatawa",                                 // 79. Al-Barr
    "Mai Yawan Karɓar Tuba",                                    // 80. At-Tawwab
    "Mai Ɗaukar Fansa ga Azzalumai",                            // 81. Al-Muntaqim
    "Mai Yafewa da Shafe Laifuka",                              // 82. Al-'Afuww
    "Mai Yawan Tausayi da Jinƙai",                              // 83. Ar-Ra'uf
    "Mamallakin Mulki Gabaɗaya",                                // 84. Malik-ul-Mulk
    "Ma'abocin Girma da Karamci",                               // 85. Dhul-Jalali wal-Ikram
    "Mai Yin Adalci Tsakanin Mutane",                           // 86. Al-Muqsit
    "Mai Tara Halittu (Ranar Alƙiyama)",                        // 87. Al-Jami'
    "Mawadaci (mara buƙatar kowa)",                             // 88. Al-Ghaniyy
    "Mai Wadatar da Bayi",                                      // 89. Al-Mughni
    "Mai Hanawa da Kare Cutarwa",                               // 90. Al-Mani'
    "Mai Ƙaddara Jarabawa da Hikima",                           // 91. Ad-Darr
    "Mai Kawo Amfani da Alheri",                                // 92. An-Nafi'
    "Haske (Mai Haskaka Sammai da Ƙasa da Zukata)",             // 93. An-Nur
    "Mai Shiriya zuwa Tafarki Madaidaici",                      // 94. Al-Hadi
    "Mai Ƙirƙira Ba Tare da Misali Ba",                         // 95. Al-Badi'
    "Mai Wanzuwa Har Abada",                                    // 96. Al-Baqi
    "Magaji (Mai Wanzuwa Bayan Ƙarewar Komai)",                 // 97. Al-Warith
    "Mai Nuna Hanyar Gaskiya da Shiriya",                       // 98. Ar-Rashid
    "Mai Haƙuri (ba ya gaggawar azaba)",                        // 99. As-Sabur
  )

  fun meaningFor(number: Int): String =
    meaningsByNumber.getOrElse((number - 1).coerceIn(0, meaningsByNumber.lastIndex)) {
      meaningsByNumber.first()
    }
}
