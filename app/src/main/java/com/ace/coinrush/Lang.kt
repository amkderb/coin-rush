package com.ace.coinrush

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

// 2.3: English by default, Arabic on a switch in Settings. Every screen routes its
// literal labels through tr(); untranslated strings fall back to English so a missing
// entry never blanks a label. Arabic also flips the whole layout to RTL.
object Lang {
    var arabic by mutableStateOf(false)

    fun setFrom(save: SaveData) {
        arabic = save.lang == "ar"
    }
}

fun tr(s: String): String {
    if (!Lang.arabic) return s
    return AR[s] ?: s
}

private val AR: Map<String, String> = mapOf(
    // Menu
    "PLAY" to "العب",
    "START" to "ابدأ",
    "QUEST HUB" to "مركز المهام",
    "SHOP" to "المتجر",
    "INVENTORY" to "الحقيبة",
    "HERO" to "البطل",
    "DAILY" to "التحدي اليومي",
    "DAILY DONE" to "تم اليومي",
    "SETTINGS" to "الإعدادات",
    "LORE" to "القصة",
    "BESTIARY" to "الوحوش",
    "AWARDS" to "الجوائز",
    "RECORDS" to "الأرقام القياسية",
    "BACK" to "رجوع",
    "CLOSE" to "إغلاق",
    "CANCEL" to "إلغاء",
    "CONFIRM" to "تأكيد",
    "COIN RUSH" to "COIN RUSH",
    "RISE FROM THE GATE" to "انهض من البوابة",
    "CHOOSE YOUR HERO" to "اختر بطلك",
    "PREV" to "السابق",
    "NEXT" to "التالي",
    "CONFIRM HERO" to "تأكيد البطل",
    "BEGIN" to "ابدأ",
    "SELECTED" to "مختار",
    "Story cleared - Endless Trial open" to "انتهت القصة - التجربة اللانهائية مفتوحة",
    // Settings
    "SOUND EFFECTS" to "المؤثرات الصوتية",
    "MUSIC" to "الموسيقى",
    "LEFT-HANDED CONTROLS" to "أزرار لليد اليسرى",
    "VIBRATION ON HIT" to "الاهتزاز عند الإصابة",
    "REDUCED FLASH" to "تقليل الوميض",
    "COLOUR-BLIND PALETTE" to "ألوان لعمى الألوان",
    "LANGUAGE" to "اللغة",
    "ENGLISH" to "English",
    "ARABIC" to "العربية",
    "BUTTON SIZE" to "حجم الأزرار",
    "SCREEN SHAKE" to "اهتزاز الشاشة",
    "SFX VOLUME" to "مستوى المؤثرات",
    "MUSIC VOLUME" to "مستوى الموسيقى",
    "TUTORIAL" to "الشرح",
    "Tutorial complete." to "اكتمل الشرح.",
    "Tutorial runs in World I - Level 1." to "الشرح يبدأ في العالم الأول - المرحلة 1.",
    "NEW GAME+ DIFFICULTY" to "صعوبة اللعب الجديد+",
    "CONTROLS" to "التحكم",
    "REMAP" to "تغيير الأزرار",
    "PRESS A KEY..." to "اضغط أي زر...",
    "SAVE SLOTS" to "خانات الحفظ",
    "EXPORT" to "تصدير",
    "IMPORT" to "استيراد",
    "RESET SAVE" to "مسح الحفظ",
    "RESET EVERYTHING?" to "مسح كل شيء؟",
    "RESET SAVE" to "امسح الحفظ",
    "Scales the on-screen move, jump and attack buttons." to "يغيّر حجم أزرار الحركة والقفز والهجوم.",
    "Scales how hard the screen shakes on hits and boss slams." to "يغيّر قوة اهتزاز الشاشة عند الضربات.",
    "Difficulty of the second run after the final gate." to "صعوبة الجولة الثانية بعد البوابة الأخيرة.",
    // Pause / dead / clear
    "PAUSED" to "توقف مؤقت",
    "RESUME" to "استمرار",
    "RESTART" to "إعادة",
    "QUIT" to "خروج",
    "SWITCH SWORD" to "تغيير السيف",
    "RESTART LEVEL?" to "إعادة المرحلة؟",
    "QUIT TO WORLD MAP?" to "الخروج لخريطة العالم؟",
    "YOU DIED" to "لقد مت",
    "RETRY FROM CHECKPOINT" to "أعد من نقطة الحفظ",
    "RESTART LEVEL" to "أعد المرحلة",
    "QUIT TO WORLD MAP" to "اخرج لخريطة العالم",
    "STAGE CLEAR" to "المرحلة مكتملة",
    "THE STORY ENDS" to "تنتهي القصة",
    "ENDLESS TRIAL CLEARED" to "اجتزت التجربة اللانهائية",
    "DAILY CHALLENGE CLEARED" to "اجتزت التحدي اليومي",
    "NEXT LEVEL" to "المرحلة التالية",
    "GO DEEPER" to "انزل أعمق",
    "HUB" to "المركز",
    "WORLD MAP" to "خريطة العالم",
    "WATCH THE ENDING" to "شاهد النهاية",
    "VESPER TURNS" to "فيسبير ينقلب",
    "CURRENT TRIAL" to "المهمة الحالية",
    "Quest complete" to "المهمة مكتملة",
    // Records
    "BEST TIME" to "أفضل وقت",
    "BEST SCORE" to "أفضل نتيجة",
    "BEST COMBO" to "أفضل سلسلة",
    "ATTEMPTS" to "المحاولات",
    "DAILY RUNS" to "جولات التحدي اليومي",
    "No runs yet." to "لا توجد جولات بعد.",
    "No records yet." to "لا توجد أرقام قياسية بعد.",
    "DATE" to "التاريخ",
    "TIME" to "الوقت",
    "SCORE" to "النتيجة",
    "COMBO" to "السلسلة",
    // Tutorial
    "MOVE" to "الحركة",
    "JUMP" to "القفز",
    "ATTACK" to "الهجوم",
    "ELEMENTS & THE FORGE" to "العناصر والمتجر",
    "GOT IT" to "فهمت",
    "Hold LEFT / RIGHT to run through the Ashen Gate." to "اضغط يسار / يمين للجري عبر البوابة الرمادية.",
    "Tap JUMP to leap gaps. Hold toward a ledge to land on it." to "اضغط قفز لتتجاوز الفجوات.",
    "Hold ATTACK to swing your blade. Every sword has its own element." to "اضغط هجوم لتحريك السيف. لكل سيف عنصره.",
    // World map
    "WORLD MAP" to "خريطة العالم",
    "FINAL GATE" to "البوابة الأخيرة",
    "ENDLESS" to "اللانهائي",
    "LOCKED" to "مقفلة",
    "UNLOCKED" to "مفتوحة",
    "PLAY" to "العب",
    "SECRET" to "سرية",
    // Shop / inventory / hub
    "THE FORGE" to "المتجر",
    "MERGE THE FIVE" to "ادمج الخمسة",
    "INVENTORY" to "الحقيبة",
    "EQUIP" to "تجهيز",
    "EQUIPPED" to "مجهّز",
    "THROW AWAY" to "ارمِ",
    "MAXED" to "الأقصى",
    "BUY" to "اشترِ",
    "VESPER" to "فيسبير",
    "CLAIM" to "استلم",
    "ACCEPT" to "اقبل",
    "TRIALS" to "المهام",
    "MYTHIC" to "أسطوري",
    "LEGENDARY" to "أسطوري",
    "EPIC" to "ملحمي",
    "RARE" to "نادر",
    "UNCOMMON" to "غير شائع",
    "COMMON" to "عادي",
    "Easy" to "سهل",
    "Normal" to "عادي",
    "Hard" to "صعب",
    "Expert" to "خبير",
    "Impossible" to "مستحيل",
    "BACK TO MENU" to "رجوع للقائمة",
    "HEROES" to "الأبطال",
    "KEYS" to "المفاتيح",
    "COINS" to "العملات",
    "LOCKED ENTRY" to "مدخل مقفل"
)
