package com.example.model

import com.example.R
import com.example.ui.theme.ChadormaluAmber
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.IronTerracotta
import com.example.ui.theme.IndustrialCyan

internal fun hrsgExpandedBranchChildren(): List<TrainingTreeNode> =
  listOf(
    TrainingTreeNode(
      id = "IND_CCPP_BLR_HRSG_STR",
      codeSegment = "CH-IND-CCPP-BLR-HRSG-STR",
      title = "پرج، استارت‌آپ سرد/گرم/داغ، شات‌دان و ۱۹ تریپ HRSG",
      subtitle = "کد زیمنس: 11HAY00EU001 / 11LBA • Cold vs Hot Purge • SGC 01–20 & 51–58",
      summary = "دستورالعمل کامل آماده‌سازی ۲۰گانه، منحنی گرادیان ۱.۵/۳ bar/min، موازی‌سازی Lead/Lag و ۱۹ شرط تریپ.",
      badgeText = "11HAY00EU001",
      imageRes = R.drawable.img_combined_cycle_plant,
      accentColor = EmeraldEco,
      detail =
        TreeEquipmentDetail(
          chadormaluCode = "CH-IND-CCPP-BLR-HRSG-STR",
          siemensKksCode = "11HAY00EU001 / 11LBA30AA053",
          codeBreakdown = "CH ← IND ← CCPP ← BLR ← HRSG ← STR(راه‌اندازی، پرج و حفاظت بویلر)",
          kksBreakdown = "11(HRSG 11؛ HRSG 12=12 و بلوک۲=21/22) ← HAY00EU001(سیستم حفاظت بویلر) ← LBA30AA053(شیر ایزوله HP) ← QFB10FP902",
          overview = "فرایند آماده‌سازی بویلر HRSG شامل ۲۰ چک پیش‌نیاز و درنظرگرفتن حدود ۱۱cm انبساط حرارتی است؛ سطوح ایمن پیش از استارت روی LP=-400mm، HP=-700mm و D/A=+650mm تنظیم می‌شوند.",
          roleInSystem = "انتقال ایمن انرژی دود اگزوز به چرخه بخار، پرج محفظه پیش از احتراق و حفاظت لوله‌ها در برابر شوک حرارتی و خشکی.",
          workingPrinciple = "کنترل درام در زیر ۳۰٪ دبی تک‌عنصری و بالای ۳۰٪ سه‌عنصری است. پرج سرد (<۱۰ bar یا ≤۲۵۰°C یا گازوئیل) در دود <۱۵۰°C و دور ۷۰۰/۹۰۰ rpm طی ۸–۱۰ دقیقه و پرج گرم (≥۱۰ bar و >۲۵۰°C و گاز) با IGV در دود <۴۴۰°C طی ۵ دقیقه انجام می‌شود.",
          operationNotes =
            listOf(
              "دمای معادل بویلر با فرمول Temp = (HAD30CT102/103 + HAH32CT103~108) × 0.62 محاسبه می‌شود: استارت سرد ۳۰دقیقه، گرم ۲۵دقیقه و داغ (>۵۰bar و >۴۲۰°C) ۲۰دقیقه.",
              "گرادیان مجاز ۱.۵ تا ۳ bar/min و حداکثر اختلاف دمای بالا/پایین درام ΔT = 30°C است.",
              "شرط Warmup OK: دبی سوپرهیتر >۲۰٪ (۶۷.۰۷ kg/s) و (T_SH+40 > T_exh). برای Lead/Lag: HP ΔP<3bar, ΔT<50°C و LP ΔP<1.5bar, ΔT<20–30°C.",
            ),
          sgcAndTrips =
            listOf(
              "۱۹ شرط تریپ بویلر: دستور 11HAY00EU001 (و 12/21/22) یا EmPB 11HAY01GS002، ۶ تریپ سطح HP/LP/DA، فشار QFB10FP902 <4.5bar و گرادیان اگزوز >60°C/min.",
              "دمای اگزوز ۵۸۲/۵۸۲/۶۲۰°C (2oo3 در ۹۰/۱۸۰/۳۶۰s)، سوپرهیتر >528°C (120s)، قطع هر دو FWP (10/120s) یا CEP (300s)، تریپ ST+نبود B/P (3s)، گیوتین، فن مشعل (120s)، هیدرولیک <100bar و رد بار (3s).",
            ),
          pidNotes = listOf("SGC Steps 01–20: کنترل سطوح، ونت‌ها، BFWP، پرج، بستن ونت، مد سه‌عنصری (>30%)، Warmup OK و تحویل به هدر؛ Steps 51–58: بستن 11/12LBA30AA053 و 11/12LBA20AA054 (بلوک۲: 21/22)."),
          electricalNotes = listOf("موتوروالوهای 11/12LBA30AA053 و دمپر گیوتین از باس اضطراری ۴۰۰V 11/12BJA-B."),
          instrumentationNotes = listOf("ترنسمیترهای سه‌عنصری درام، HAD30/HAH32 دماهای معادل، ترموکوپل اگزوز و سوپرهیتر و سوئیچ‌های گیوتین."),
          schematicType = SchematicType.HRSG_BOILER_DRUM,
        ),
    ),
    TrainingTreeNode(
      id = "IND_CCPP_BLR_FWP_HYO",
      codeSegment = "CH-IND-CCPP-BLR-FWP-HYO",
      title = "پمپ آب تغذیه بویلر دوفشاره — BFWP (Hyosung)",
      subtitle = "کد زیمنس: 10LAC10AP001 • خروجی HP >115 bar و LP >13 bar • ۱۲ تریپ و SGC 01–09",
      summary = "پمپ فشارقوی چندطبقه دوفشاره با انشعاب میانی LP، خط حداقل جریان، منطق دوپمپی و ۱۰ تگ پیش‌نیاز.",
      badgeText = "10LAC10AP001",
      imageRes = R.drawable.img_combined_cycle_plant,
      accentColor = ChadormaluAmber,
      detail =
        TreeEquipmentDetail(
          chadormaluCode = "CH-IND-CCPP-BLR-FWP-HYO",
          siemensKksCode = "10LAC10AP001 / LAB / LAC",
          codeBreakdown = "CH ← IND ← CCPP ← BLR ← FWP(پمپ تغذیه) ← HYO(پمپ دوفشاره هیوسانگ)",
          kksBreakdown = "10(بخار S1؛ بلوک۲ S2=20) ← LAC(مدار پمپاژ آب تغذیه) ← LAB10/20(خطوط مکش) ← AP001(پمپ اصلی ۶.۶kV)",
          overview = "پمپ تغذیه بویلر ساخت Hyosung با ساختار اسپلیت روی یک شفت هم‌زمان آب فشار پایین (LP >13 bar) از انشعاب میانی و آب فشار بالا (HP >115 bar) از خروجی نهایی به درام‌های HRSG پمپاژ می‌کند.",
          roleInSystem = "تامین هد و دبی پایدار آب دمین از دی‌ائراتور به اکونومایزرها و درام‌های HP و LP بویلرهای بازیاب.",
          workingPrinciple = "توالی SGC (گام‌های ۰۱–۰۹) ابتدا فشار روغن >0.3 bar (2oo3) و فشار آب‌بند >0.7 bar (LAC15CP001) را چک، شیرهای حداقل جریان (LAC30/50 HP و LAC40/60 LP) را باز و پمپ ۶.۶kV را استارت می‌کند. افت فشار زیر ۱۰۳ bar یا دبی >۳۸۰ m³/h پمپ دوم را خودکار روشن می‌کند (توقف در ۱/۲/۱۰ دقیقه).",
          operationNotes =
            listOf(
              "۱۰ تگ پیش‌استارت اجباری: مکش LAB10/20AA251، حداقل جریان‌ها LAC30/50AA051 و LAC40/60AA051، دهش LAC31/51AA505 و بالانسینگ LAC33/53AA251/252.",
              "سلامت آب خنک‌کن/آب‌بند >0.7 bar (LAC15CP001)، صافی LAC10/20FG901 و سیستم روغن LAC35/55EE001 الزامی است.",
            ),
          sgcAndTrips =
            listOf(
              "۱۲ شرط تریپ BFWP: اختلاف فشار صافی >0.8 bar (20s)، فشار HP <90 bar (3s)، روغن <0.3 bar (3s)، جریان موتور <65A (>15s)، سطح FWST <-1195mm.",
              "سیم‌پیچ ≥140°C، چرخش معکوس یا EmPB، دبی >400 m³/h (>10s)، یاتاقان 100/105°C، سطح درام LP >220 یا HP >310mm و لرزش 150/800/220 µm (بلاک ۱۰ ثانیه).",
            ),
          pidNotes = listOf("دی‌ائراتور -> شیر مکش LAB -> صافی مکش -> طبقات LP + خط مین‌فلو LAC40 -> طبقات HP + خط مین‌فلو LAC30 و خط بالانسینگ LAC33 -> هدر HP و LP بویلرها."),
          electricalNotes = listOf("تغذیه الکتروموتور سنگین ۶.۶kV از باس 10BBE01/02 و پمپ روغن کمکی ۴۰۰V از باس اضطراری BMA."),
          instrumentationNotes = listOf("ترنسمیتر ΔP صافی مکش، پراب‌های لرزش ۱۵۰/۸۰۰/۲۲۰µm، دمای یاتاقان و سیم‌پیچ، فلومترهای Min-Flow و فشار ۲oo۳ روغن."),
          schematicType = SchematicType.HRSG_BOILER_DRUM,
        ),
    ),
  )

internal fun steamTurbineSubSystemsChildren(): List<TrainingTreeNode> =
  listOf(
    TrainingTreeNode(
      id = "IND_CCPP_STM_TRB_SGC",
      codeSegment = "CH-IND-CCPP-STM-TRB-SGC",
      title = "برنامه استارت SGC توربین بخار (Steps 01–35)، ۴ حفاظت و Hood Spray",
      subtitle = "کد زیمنس: 10MYA / XS01–XS35 • ۱۳ شرط Release • MAC01AA001/002 (۹ نازل)",
      summary = "توالی کامل راه‌اندازی از چک آماده بودن و ۱۷۱۷rpm تا ۵۰.۲۰Hz سنکرون و خنک‌کاری Windage اگزوز LP.",
      badgeText = "10MYA / SGC",
      imageRes = R.drawable.img_eq_steam_acc_1796577654268,
      accentColor = IndustrialCyan,
      detail =
        TreeEquipmentDetail(
          chadormaluCode = "CH-IND-CCPP-STM-TRB-SGC",
          siemensKksCode = "10MYA01 / LBA20EZ110 / MAC01",
          codeBreakdown = "CH ← IND ← CCPP ← STM ← TRB(توربین بخار) ← SGC(توالی، حفاظت و Hood Spray)",
          kksBreakdown = "10 ← MYA(کنترل کلی ST) ← LBA20EZ110(حفاظت MST) ← MAA50EZ130 / MAG10EZ110 ← MAC01AA",
          overview = "سیستم SGC Start-Up توربین بخار در ۳۵ گام پیوسته (پس از تایید ۱۳ شرط SGC Turbine Release) شیرهای درین و ESV را باز، روتور را تا ۱۷۱۷rpm گرم و پس از سنکرون (Step 31) مد را از Limit به Initial منتقل می‌کند.",
          roleInSystem = "راه‌اندازی خودکار بدون خطای انسانی و حفاظت سخت‌افزاری توربین ۱۶۰ MW در تمام مدهای سرد، گرم و داغ.",
          workingPrinciple = "گام ۱ تا ۱۵: چک شرایط (10LCM90AA051، روغن 10MAV20EC001، خشک‌کن ژنراتور، X1/Z1، Warmup OK) و راندن Start-Up Device به >۶۲٪. گام ۱۸ تا ۳۰: آزادسازی خلوص بخار، گرم‌کردن ۱۷۱۷rpm، X7 و گذر تا ۳۰۱۲rpm و AVR/EXC ON. گام ۳۱ تا ۳۵: سنکرون، ۱۰۰٪ Start-Up، بسته شدن بای‌پس و مد Initial. سامانه LP Hood Spray (۳+۶=۹ نازل MAC01AA001/002) در دما >۱۴۰/۱۸۰°C یا هود >۹۰°C اسپری را از خروجی CEP فعال می‌کند (قطع بین ۲۴۰–۲۸۵۰ rpm یا بار >۳۲ MW).",
          operationNotes =
            listOf(
              "نکته طلایی: اگر Seal Steam به‌صورت دستی روشن شده، حین کار با بای‌پس حتماً SGC آن را در حالت ON بگذارید تا LP Hood Spray کار کند.",
              "گام ۸ با شرط ۱۲۰–۷۱۰rpm امکان استارت مستقیم گرم را بدون تکرار مراحل اولیه فراهم می‌سازد.",
            ),
          sgcAndTrips =
            listOf(
              "۱۳ شرط Release: Admission=0%، عدم تریپ، TSE NOT OFF، نبود خطای STC، ATT غیرفعال، Excitation/Sync و کلیدهای Q01/Q03 انتخاب نشده باشند.",
              "۴ حفاظت اصلی: 1) MST High LBA20EZ110 (منحنی تا ۵۴۰°C، آلارم ۵۲۸°C)، 2) بخار مرطوب اگزوز HP MAA50EZ130 (<10°C فوق Tsat)، 3) دمای بالای اگزوز LP ≥110°C (1s)، 4) فشار معکوس کندانسور MAG10EZ110 (فوری 0.5 bar یا ۵دقیقه بالای منحنی 0.25–0.50 bar).",
            ),
          pidNotes = listOf("خط اصلی بخار HP/LP -> شیرهای ESV & CV (10MAA11/12/21/22 و MAC45/46) -> توربین -> اسپری کاور اگزوز MAC01AA001 (۳ نازل) و AA002 (۶ نازل) از CEP."),
          electricalNotes = listOf("مدار Excitation 10MKC01DE001، کنترل ولتاژ DE002، سنکرونایزر خودکار 10MKY01DE010 و بریکرهای Q01/Q03."),
          instrumentationNotes = listOf("ترموکوپل‌های ۳تایی MST (LBA30CT107-109)، پوسته (MAA50CT111-113)، LP اگزوز (MAC10CT171-173)، پره T_Le-0 و سنسورهای فشار داکت (MAG10CP102-104)."),
          schematicType = SchematicType.STEAM_ACC_CYCLE,
        ),
    ),
    TrainingTreeNode(
      id = "IND_CCPP_STM_TRB_TSE",
      codeSegment = "CH-IND-CCPP-STM-TRB-TSE",
      title = "سامانه کنترل تنش حرارتی توربین بخار — TSE / WIN_TS",
      subtitle = "کد زیمنس: 10MAY01EP001 / EP151-154 • معیارهای X1–X10 و Z1/Z3/Z5",
      summary = "محاسبه برخط تنش حرارتی ESV، CV و شفت HP، تاثیر WTF روی گرادیان دور/بار و دمای بهینه بخار.",
      badgeText = "MAY01EP001",
      imageRes = R.drawable.img_eq_steam_acc_1796577654268,
      accentColor = EmeraldEco,
      detail =
        TreeEquipmentDetail(
          chadormaluCode = "CH-IND-CCPP-STM-TRB-TSE",
          siemensKksCode = "10MAY01EP001 / EP181 / 10CJA00DT110",
          codeBreakdown = "CH ← IND ← CCPP ← STM ← TRB ← TSE(کنترل تنش حرارتی WIN_TS)",
          kksBreakdown = "10 ← MAY01EP001(واحد WIN_TS) ← EP151(ESV1) ← EP152(CV1) ← EP154(شفت HP) ← EP181(دمای بهینه)",
          overview = "ترموکوپل‌های دوعمقی (۵۰٪ و ۱۰۰٪) در ESV1 و CV1 همراه با مدل شبیه‌ساز سه‌مرحله‌ای RC شفت HP (ضرایب ۰.۶۹، ۰.۱۳، ۰.۱۷)، اختلاف دما و تنش را برخط حساب می‌کنند.",
          roleInSystem = "افزایش سرعت ایمن استارت‌آپ در عین پیشگیری از ترک حرارتی روتور و پوسته جدارضخیم فشار قوی.",
          workingPrinciple = "حاشیه دمایی ddT = dT_perm - dT_act (حداقل شفت ۲۰°C) از کمترین مقدار بین ۳ قطعه استخراج و در پنجره ±30K توسط بلوک WTF شیب دور را تا ±600 rpm/min و بار را تا ±10%/min کنترل می‌کند. دمای بهینه بخار HP (EP181 -> LAE10DT001) بین 385/420 تا 560°C تنظیم می‌شود.",
          operationNotes =
            listOf(
              "معیارهای X دمایی: X1/X2 (پایش پیش از ESV در Step 11)، X4/X5 (پیش از بازشدن CV)، X7 (در ۱۷۲۰rpm پیش از ۳۰۰۰rpm) و X8/X10 (پیش از سنکرون و حین بارگیری).",
              "معیارهای Z سوپرهیت: Z1 (پیش از ایزوله بویلر HP > Tsat+30°C)، Z3 (پس از ایزولاتور HP > Tsat+30°C) و Z5 (پس از ایزولاتور LP > Tsat+15°C).",
            ),
          sgcAndTrips =
            listOf(
              "در صورت منفی شدن حاشیه ddT طی کنترل سرعت، TSE می‌تواند ست‌پوینت سرعت را حتی عقب بکشد یا در خطای کل TSE گام SGC متوقف شود.",
            ),
          pidNotes = listOf("فیدبک 10CJA00DT110 از MAY01EP181 مستقیم به کنترلر اسپری دی‌سوپرهیتر بویلر LAE10DT001 متصل است."),
          electricalNotes = listOf("محاسبه نرم‌افزاری درون کارت‌های کنترلر دیجیتال FM458 با نمایش تمام منحنی‌های DDTu/DDTl روی HMI."),
          instrumentationNotes = listOf("ترموکوپل‌های دوعمقی ۵۰٪/۱۰۰٪ روی HP ESV1 (EP151) و CV1 (EP152)، سنسور ۱۰۰٪ پوسته داخلی EP154 و دمای TM GROOVE HPS."),
          schematicType = SchematicType.TSI_VM600_PROTECTION,
        ),
    ),
    TrainingTreeNode(
      id = "IND_CCPP_STM_TRB_STC",
      codeSegment = "CH-IND-CCPP-STM-TRB-STC",
      title = "کنترلر دیجیتال توربین بخار STC (FM458) و Start-Up Device",
      subtitle = "کد زیمنس: 10MYA01DG020 / FM458 • باندهای بحرانی GSP1/GSP2 و مد Initial",
      summary = "معماری دوکاناله افزونه RED1/RED2، پله‌های Start-Up Device، کنترل Admission و فشار HP.",
      badgeText = "FM458 / MYA01",
      imageRes = R.drawable.img_combined_cycle_plant,
      accentColor = IronTerracotta,
      detail =
        TreeEquipmentDetail(
          chadormaluCode = "CH-IND-CCPP-STM-TRB-STC",
          siemensKksCode = "10MYA01DG020 / FM458 RED1-RED2",
          codeBreakdown = "CH ← IND ← CCPP ← STM ← TRB ← STC(کنترلر توربین بخار و Start-Up Device)",
          kksBreakdown = "10 ← MYA01DG020(Start-Up Device) ← DP010/011(رگولاتور فشار HP) ← MAA12/22DG010(محدودکننده EHA)",
          overview = "سخت‌افزار افزونه FM458 شامل دو کانال RED 1 (مستر) و RED 2 (رزرو گرم با بازگشت خودکار ۱ ساعته) است که از طریق اکچویتورهای EHA شیرهای HP CV1/2 و LP CV1 را فرمان می‌دهد.",
          roleInSystem = "کنترل دقیق شتاب‌گیری، عبور از سرعت‌های بحرانی، جلوگیری از توان معکوس و هماهنگی با ایستگاه بای‌پس.",
          workingPrinciple = "آستانه‌های صعودی Start-Up Device: ۱۲.۵٪ ریست تریپ توربین، ۲۲.۵٪ ESV، ۳۲.۵٪ CV، ۴۲.۵٪ باز شدن ESV، ۶۲–۱۰۰٪ ناحیه خطی کنترل (۹۹٪ پایان محدودیت)؛ آستانه‌های نزولی: ۳۷.۵٪، ۳۵٪، ۲۷.۵٪، ۱۷.۵٪ و ۷.۵٪ تریپ. مد Limit با بایاس ۳- بار زیر خط کار می‌کند و پس از بسته شدن بای‌پس در Step 34 به Initial (+7 bar حاشیه روی B/P) و سپس Sliding Pressure می‌رود.",
          operationNotes =
            listOf(
              "نواحی سرعت بحرانی ممنوعه: GSP1 (۱۱.۸۳–۲۸.۳۰ Hz = ۷۱۰–۱٬۶۹۸ rpm) و GSP2 (۲۹.۲۸–۴۷.۵۰ Hz = ۱٬۷۵۷–۲٬۸۵۰ rpm)؛ سکوی گرم‌کاری روی ۲۸.۶۳ Hz (۱٬۷۲۰ rpm).",
              "بلافاصله پس از سنکرون Step 31 مد Admission با شیب ۱۰٪/min وارد شده و از Reverse Power جلوگیری می‌کند.",
            ),
          sgcAndTrips =
            listOf(
              "شتاب < 100 rpm/min (بدون فالت TSE) موجب SPEED ACCL < MIN و افت Start-Up Device؛ انحراف |NSV - NT| > 30 rpm ست‌پوینت را فریز و خطای HW/SW کنترلر فرمان SGC ST STOP صادر می‌کند.",
            ),
          pidNotes = listOf("MIN-Gate خروجی سرعت/Admission/فشار -> محدودیت ۱۰۵٪ EHA -> سرووولوهای هیدرولیک روی HP CV1/2 و LP CV1 + پایلوت ESV."),
          electricalNotes = listOf("تغذیه افزونه دوکاناله رک‌های کنترلر FM458 با لینک هم‌زمان‌سازی نوری و رله‌های تریپ سلنوئیدهای AA011/013/014."),
          instrumentationNotes = listOf("۳ پراب سرعت روتور، سنسورهای موقعیت LVDT اکچویتورهای EHA، سوئیچ‌های حدی ۰٪/۶۲٪/۹۹٪ Start-Up Device و فشار خطوط HP/LP."),
          schematicType = SchematicType.HYDRAULIC_160_BAR,
        ),
    ),
    TrainingTreeNode(
      id = "IND_CCPP_STM_BPP",
      codeSegment = "CH-IND-CCPP-STM-BPP-HPLP",
      title = "ایستگاه بای‌پس فشارقوی (HP) و فشارپایین (LP) — MAN42 / MAN62",
      subtitle = "کد زیمنس: 10MAN42AA161 / MAN43AA151 / MAN62 • ASA (۵→۷۲bar) & USP (۷۷bar)",
      summary = "کنترل فشار بویلر در استارت/تریپ، اسپری آب با فرمول ۲.۲۵×P، عملکرد رد بار و ۷ شرط تریپ.",
      badgeText = "MAN42 / MAN62",
      imageRes = R.drawable.img_combined_cycle_plant,
      accentColor = ChadormaluAmber,
      detail =
        TreeEquipmentDetail(
          chadormaluCode = "CH-IND-CCPP-STM-BPP-HPLP",
          siemensKksCode = "10MAN42AA161 / MAN43AA151 / MAN62",
          codeBreakdown = "CH ← IND ← CCPP ← STM ← BPP(بای‌پس بخار) ← HPLP(مدار HP و LP)",
          kksBreakdown = "10 ← MAN42AA161(شیر HP Bypass DN250/400) ← MAN43AA151(اسپری HP) ← MAN62(بای‌پس LP)",
          overview = "ایستگاه بای‌پس HP (شیر ۲۵۶۰ کیلوگرمی MAN42AA161 با اریفیس دومرحله‌ای و اسپری MAN43AA151) بخار مازاد HP را به هدر کلد ری‌هیت/LP و بای‌پس LP (MAN62) بخار را مستقیم به کندانسور تخلیه و خنک می‌کند.",
          roleInSystem = "امکان راه‌اندازی مستقل بویلرها، کنترل دقیق فشار حین گرمایش و حفظ واحد در زمان Load Rejection بدون بازشدن سوپاپ اطمینان.",
          workingPrinciple = "مد ASA فشار را از ۵ تا ۷۲ bar پله‌ای با شرط |Δ|<0.5 bar بالا می‌برد؛ در مد USP روی ۷۲ bar قفل و در بار >10MW/Adm>0% +5 bar (۷۷ bar) بالا می‌رود تا بسته بماند (LP: 7.5+1=8.5 bar >16MW). فرمول اسپری: F = 2.25 × P_abs و Prot = 0.32×F (حداقل ۲.۹ kg/s) و Ctrl = Prot+2.6 (حداقل ۵.۵ kg/s).",
          operationNotes =
            listOf(
              "در رد بار سریع (LBA55DP001) پالس ۲ ثانیه‌ای شیر را تا ۶۰٪ باز می‌کند (سقف YMAX=105% در کار عادی و ۷۰٪ در ASA).",
              "شیر درین خط MAL94 همواره برای خشک نگه‌داشتن مسیر قبل بای‌پس HP فعال است.",
            ),
          sgcAndTrips =
            listOf(
              "۷ شرط تریپ بای‌پس: روغن هیدرولیک <105 bar (x2 5s) یا <150 bar هدر، Em/Fire PB، سطح HH هات‌ول، سطح 2oo3 مخزن هیدرولیک، خلأ >800 mbar، تریپ اسپری HP و سوئیچ تریپ اسپری LP.",
            ),
          pidNotes = listOf("هدر اصلی HP -> شیر MAN42AA161 (DN250/400) -> اریفیس ۲ مرحله‌ای -> نازل اسپری MAN43AA151 -> هدر LP؛ همچنین MAN62 + CP021/22/23 به کندانسور MAG."),
          electricalNotes = listOf("تغذیه سلنوئیدهای اسپری ۲۴V DC، اکچویتور هیدرولیکی سریع و بلوک ایمنی قطع فشارقوی."),
          instrumentationNotes = listOf("فلومترهای MAN43DF001 و LBA96DP001، پرشرسوئیچ‌های ایمنی MAN42CP111-114 و ترنسمیترهای دما و فشار پس از شیر."),
          schematicType = SchematicType.HYDRAULIC_160_BAR,
        ),
    ),
    TrainingTreeNode(
      id = "IND_CCPP_STM_AUX_MAW",
      codeSegment = "CH-IND-CCPP-STM-AUX-MAW",
      title = "سیستم بخار آب‌بند و گلند استیم — MAW (+35 / -5 mbar)",
      subtitle = "کد زیمنس: 10MAW20CP001 / MAW20DT002 • ۱۴ تجهیز 10MAW/LBG30 • SGC 1–4 & 51–54",
      summary = "آب‌بندی هزارتوهای شفت توربین بخار، فن‌های اگزاست، دی‌سوپرهیتر ۲۶۰/۱۸۰°C و چک مخزن روغن MAV.",
      badgeText = "10MAW20CP001",
      imageRes = R.drawable.img_eq_steam_acc_1796577654268,
      accentColor = EmeraldEco,
      detail =
        TreeEquipmentDetail(
          chadormaluCode = "CH-IND-CCPP-STM-AUX-MAW",
          siemensKksCode = "10MAW20CP001 / 10MAW10-80 / LBG30",
          codeBreakdown = "CH ← IND ← CCPP ← STM ← AUX(کمکی بخار) ← MAW(بخار آب‌بند گلند استیم)",
          kksBreakdown = "10(S1؛ S2=20) ← MAW20CP001(هدر +۳۵mbar) ← DT002(دما ۱۸۰/۲۶۰°C) ← MAW10/50/80 ← LBG30(بویلر کمکی)",
          overview = "سیستم MAW با نگه‌داشتن فشار مثبت +35 mbar در کلکتور آب‌بندها از نفوذ هوا به داخل خلأ کندانسور جلوگیری کرده و با ایجاد خلأ -5 تا -10 mbar توسط فن‌های اگزاست، مانع فرار بخار به داخل روغن یاتاقان‌های MAV می‌شود.",
          roleInSystem = "پیش‌نیاز مطلق خلأگیری کندانسور (قبل از وکیوم بریکر بسته) و حفاظت شفت و روغن در برابر آلودگی آب.",
          workingPrinciple = "کنترلر PI هدر فشار +35 mbar را حفظ می‌کند (در دمای <۱۱۵°C بازشدن شیر تا ۳۰٪ محدود می‌شود). کنترلر دمای MAW20DT002 دما را در استارت سرد ۱۸۰°C و گرم ۲۶۰°C تنظیم و در انحراف ΔT>7K (یا آلارم >270/<170°C) به دستی می‌رود. توقف SGC Steps 51–54 تنها در فشار کندانسور >800 mbar و <11.83 rpm رخ می‌دهد.",
          operationNotes =
            listOf(
              "۱۷ آیتم پیش‌چک و ۵ بازرسی میدانی پیش از استارت؛ مهم‌ترین راند کنترل شفافیت شیشه دید روغن مخزن MAV از نظر ورود آب بخار آب‌بند است.",
              "در نبود SGC (روشن شدن دستی)، حتماً حین کار بای‌پس SGC MAW را فعال کنید تا مجوز LP Hood Spray برقرار شود.",
            ),
          sgcAndTrips =
            listOf(
              "توالی توقف ۵۱ تا ۵۴ قبل از <۱۱.۸۳ rpm قفل است تا از تاب برداشتن شفت داغ در اثر تماس هوای سرد جلوگیری شود.",
            ),
          pidNotes = listOf("تامین از LBG30/خودتامین شفت -> شیرهای 10MAW10AA151/152 و دامپ 10MAW50AA151/152 -> دی‌سوپرهیتر -> کلکتور +35 mbar -> لابیرینت‌ها و فن مکش -10 mbar (10MAW80)."),
          electricalNotes = listOf("تغذیه فن‌های دوقلوی گلند کندانسور (Exhauster Fans) از باس اضطراری ۴۰۰V BMA با سوئیچ خودکار Standby."),
          instrumentationNotes = listOf("ترنسمیتر فشار دقیق هدر MAW20CP001 (±mbar)، دما MAW20DT002 و فلومتر/پراپشرسوئیچ‌های مکش گلند کندانسور."),
          schematicType = SchematicType.STEAM_ACC_CYCLE,
        ),
    ),
    TrainingTreeNode(
      id = "IND_CCPP_STM_AUX_MAL",
      codeSegment = "CH-IND-CCPP-STM-AUX-MAL",
      title = "سیستم درین و تخلیه کندانس توربین بخار — MAL (۱۱ خط E-Type)",
      subtitle = "کد زیمنس: 10MAL10EE001 • شیرهای پنوماتیک، Steam Trapها و مخزن فلاش کندانسور",
      summary = "تخلیه خودکار کندانس خطوط HP/LP و بای‌پس با منطق دمایی Tsat-20K تا Tsat+50K و حفاظت واترهمر.",
      badgeText = "10MAL10EE001",
      imageRes = R.drawable.img_eq_steam_acc_1796577654268,
      accentColor = IronTerracotta,
      detail =
        TreeEquipmentDetail(
          chadormaluCode = "CH-IND-CCPP-STM-AUX-MAL",
          siemensKksCode = "10MAL09/10/11/12/15/50/70/81/93-94",
          codeBreakdown = "CH ← IND ← CCPP ← STM ← AUX ← MAL(سیستم درین و مخزن فلاش)",
          kksBreakdown = "10 ← MAL10EE001(SLC درین) ← MAL09/10(قبل ESV) ← MAL11/12(بین ESV-CV) ← MAL15(بعد CV) ← MAL50(LP)",
          overview = "کندانس جمع‌شده در بخش‌های پایین پوسته و لوله‌ها هنگام استارت/توقف با ۴ خطر تاب‌برداشتن روتور، ضربه قوچ، مقاومت مکانیکی و افت آب‌بندهای MAW مقابله می‌شود؛ تمام ۱۱ خط درین E-Type به هدر مشترک و Flash Box خنک‌شونده با اسپری متصل هستند.",
          roleInSystem = "گرم‌کاری یکنواخت شیرها و پوسته‌ها، تخلیه فوری رطوبت و تحویل کندانس تمیز به کندانسور.",
          workingPrinciple = "۱) قبل HP ESV (MAL09/10): باز در Step 14 یا (T<Tsat-20K / بار <13%)؛ بسته در Step 26 یا (T>Tsat+50K و >47.5Hz / بار >15%). ۲) بین ESV و CV (MAL11/12): باز در Step 5/60 یا بسته ماندن CV برای ~۵ ساعت؛ بسته در Step 26 یا CV>1.5%. ۳) بعد CV (MAL15): مشابه با معیار MAA50CT011. ۴) LP پوسته (MAL50): باز <460°C یا <30% بار. سایر خطوط با Steam Trap و Orifice کار می‌کنند.",
          operationNotes =
            listOf(
              "تله‌های بخار (Steam Traps): قبل LP CV (MAL70)، پوسته LP (MAL50AA052)، هدر آب‌بند (MAL81) و بای‌پس‌ها (MAL93/94).",
              "همیشه عملکرد شیر اسپری آب خنک‌کن Flash Box و گیرنکردن ولوهای پنوماتیک حین Step 26 کنترل شود.",
            ),
          sgcAndTrips =
            listOf(
              "ماندن درین‌های قبل و بین ESV در وضعیت بسته هنگام استارت سرد یا خطای ۵ ساعته در بسته ماندن CV از طریق SLC Turbine Drains 10MAL10EE001 هشدار داده می‌شود.",
            ),
          pidNotes = listOf("۱۱ خط HP/LP/MAW/Bypass + Steam Traps & Orifices (MAL51/81/91-92) -> هدر مشترک درین -> Flash Box با آب اسپری -> کندانسور."),
          electricalNotes = listOf("سلنوئیدهای هوای ابزاردقیق ۲۴V DC شیرهای پنوماتیک و لیمیت‌سوئیچ‌های باز/بسته در تابلوهای SGC."),
          instrumentationNotes = listOf("ترموکوپل‌های ۵۰٪ و ۱۰۰٪ بدنه (MAA11CT122، MAA50CT011)، دمای شفت HP (MAY01EP154 460°C)، فرکانس ۴۷.۵Hz و بار ۱۳٪/۱۵٪/۳۰٪."),
          schematicType = SchematicType.STEAM_ACC_CYCLE,
        ),
    ),
    TrainingTreeNode(
      id = "IND_CCPP_STM_ACC_VCM",
      codeSegment = "CH-IND-CCPP-STM-ACC-VCM",
      title = "داکت MAG، تانک Hotwell/VDT، پمپ CEP، مخزن CRT و اجکتورهای خلأ",
      subtitle = "کد زیمنس: 10MAG / 10MAL30 / 10LCB11-21 (CEP 611kW) / 10MAG60 / 10MAJ50",
      summary = "تجهیزات کامل ایجاد خلأ (Hogging ~120 mbar & Holding)، تخلیه VDT (300–2340mm) و پمپ ۵ طبقه CEP (860 m³/h).",
      badgeText = "CEP / CRT / 10MAJ",
      imageRes = R.drawable.img_eq_steam_acc_1796577654268,
      accentColor = IndustrialCyan,
      detail =
        TreeEquipmentDetail(
          chadormaluCode = "CH-IND-CCPP-STM-ACC-VCM",
          siemensKksCode = "10LCB11/21AP001 / 10MAG60EJ101 / 10MAJ50EJ213",
          codeBreakdown = "CH ← IND ← CCPP ← STM ← ACC ← VCM(خلأ، CEP، CRT، VDT و اجکتورها)",
          kksBreakdown = "10(S1؛ S2=20) • MAL30EJ110(VDT) • LCB11/21(CEP 611.2kW) • MAG60(مخزن CRT) • MAJ50(اجکتور Hogging/Holding)",
          overview = "بخار خروجی توربین از داکت MAG (مجهز به دیسک انفجاری ۱.۱ bar) وارد ACC شده و تقطیر به Hotwell/VDT (ارتفاع ۰ تا ۲٬۳۴۰mm) می‌ریزد؛ پمپ‌های ۵ طبقه CEP آب را با هد ۲۰۸m و ۸۶۰ m³/h (حداقل ۲۰۰ m³/h، ۶۱۱.۲ kW) ارسال می‌کنند و مخزن CRT تراز ذخیره را (نرمال ۴۶٪ / ۲۵۶۵–۲۶۴۰mm) نگه می‌دارد.",
          roleInSystem = "تضمین خلأ اقتصادی توربین بخار، تخلیه هوای غیرقابل تقطیر و حفظ NPSH پمپ‌های تغذیه بویلر.",
          workingPrinciple = "اجکتور Hogging تا ~120 mbar خلأ می‌گیرد و سپس اجکتورهای Holding 1/2 (نیازمند بخار کمکی >12.5 bar و دبی CEP >30 kg/s) وارد می‌شوند؛ در >300 mbar بکاپ روشن و <230 mbar خاموش می‌شود. کنترل سطح VDT در ۱٬۹۰۰mm پمپ ۱ و پس از ۱m پمپ ۲ را استارت و در <600/300mm متوقف می‌کند.",
          operationNotes =
            listOf(
              "تست نشتی خلأ کندانسور طی ۳۰ دقیقه نباید بیش از ۱.۳ mbar/min افت نشان دهد.",
              "۷ سطح CRT: >3000 تریپ، >2800 باز شدن دامپ LCB62AA151، >2700 بستن کل جبرانی، >2200 بستن 151، >1800 بستن 152، <1800 جبرانی عادی، <1500 هر دو جبرانی، <400mm تریپ CEP.",
            ),
          sgcAndTrips =
            listOf(
              "تریپ در داکت MAG در 0.5 bar ST و 0.8 bar B/P (پارگی دیسک در 1.1 bar)؛ سطح HH تانک VDT > 2,340 mm هر دو را تریپ و وکیوم بریکر را باز می‌کند.",
              "وکیوم بریکر با بسته‌شدن Seal Steam در Step 1 و بازشدن در Step 52، یا اتوماتیک هنگام تریپ لوب‌اویل/حریق/یاتاقان/لرزش عمل می‌کند.",
            ),
          pidNotes = listOf("داکت MAG + دیسک 1.1 bar + وکیوم بریکر -> Hotwell/VDT -> پمپ‌های CEP 10LCB11/21 -> کندانسور اجکتور Hogging/Holding (10MAJ50) + CRT 10MAG60 -> دی‌ائراتور."),
          electricalNotes = listOf("موتورهای ۶۱۱.۲ کیلوواتی ۱۴۸۹ دور CEP از باس ۶.۶kV 10BBE01/02 و پمپ‌های VDT از ۴۰۰V 10BJA."),
          instrumentationNotes = listOf("سطح‌سنج‌های راداری و dP مخازن VDT/CRT، فشار مطلق اجکتور و جریان حداقل ۲۰۰ m³/h پمپ‌های CEP."),
          schematicType = SchematicType.STEAM_ACC_CYCLE,
        ),
    ),
    TrainingTreeNode(
      id = "IND_CCPP_STM_ACC_STR",
      codeSegment = "CH-IND-CCPP-STM-ACC-STR",
      title = "۴ استریت کندانسور هوایی ACC (MAG10–40)، فن‌های CF/PF و ۳ مد ضدیخ",
      subtitle = "کد زیمنس: 10MAG30EJ201 • SP ۱۵→۱۰ kPa • Normal >2°C / Winter ≤2°C • PM گیربکس",
      summary = "تشریح ۴ استریت کویل همسو CF و ناهمسو PF، تنظیم فشار، ۳ مد خودکار Anti-Frost و برنامه PM فن‌ها.",
      badgeText = "10MAG10-40",
      imageRes = R.drawable.img_eq_steam_acc_1796577654268,
      accentColor = EmeraldEco,
      detail =
        TreeEquipmentDetail(
          chadormaluCode = "CH-IND-CCPP-STM-ACC-STR",
          siemensKksCode = "10MAG30EJ201 / MAG10-40",
          codeBreakdown = "CH ← IND ← CCPP ← STM ← ACC ← STR(۴ استریت فن‌های CF/PF و ضدیخ)",
          kksBreakdown = "10 ← MAG10..40(۴ استریت کندانسور) ← CF(X2/X6 همسو) ← PF(X1/3/4/5/7 ناهمسو) ← CT123/142",
          overview = "کندانسور خشک ACC چادرملو شامل ۴ استریت (MAG10–40) با آرایش لوله‌های همسو (Condenser CF: X2, X6) و ناهمسو/دپفلگماتور (Dephlegmator PF: X1,3,4,5,7) است که گرمای نهان بخار ۱۶۰ مگاوات را بدون برج تر دفع می‌کنند.",
          roleInSystem = "کنترل پایدار فشار کندانسور در گرمای کویر و پیشگیری کامل از یخ‌زدگی لوله‌ها در سرمای شبانه زمستان.",
          workingPrinciple = "فشار هدف ۱۵ kPa پس از ۱۵ دقیقه بار بالای ۲۵٪ به ۱۰ kPa پایین می‌آید؛ استریت‌های MAG30/40 در بار >80% روشن می‌شوند. تغییر به مد زمستانی در دما ≤2°C انجام می‌گیرد و ۳ مد ضدیخ شامل ۱) پیش‌گرمایش ۷+۵ دقیقه، ۲) ساب‌کولینگ اکسترکشن >8K یا CT142/147 <25°C و ۳) درین CT123/128 <25°C بیش از ۱۰ دقیقه استریت مقابل را خاموش می‌کند.",
          operationNotes =
            listOf(
              "برنامه PM گیربکس فن‌ها: بازرسی اول ۴۰۰ ساعت، چک سطح و لرزش در ۸۰۰ ساعت و ۳ ماهه، تعویض کامل روغن در ۳٬۰۰۰ ساعت یا ۱۸ ماه.",
            ),
          sgcAndTrips =
            listOf(
              "عملکرد فن معکوس در بخش دپفلگماتور (PF) برای شستشوی گازهای غیرقابل تقطیر به سمت سیستم خلأ اجکتورها الزامی است.",
            ),
          pidNotes = listOf("کلکتور بخار بالا -> ۴ استریت MAG10–40 (بخش همسو CF X2/X6 به تانک کندانس؛ بخش ناهمسو PF X1/3/4/5/7 با مکش هوا به اجکتورها)."),
          electricalNotes = listOf("تغذیه VFD تمام فن‌های ۴ استریت از ۴ تابلوی 10BFC/10BFD و 10BFE/10BFF و باتری DC 10BUD."),
          instrumentationNotes = listOf("سنسور دمای هوای محیط (±۲°C)، دماهای CT142/147 (اکسترکشن) و CT123/128 (درین ضدیخ) و فشار مطلق کلکتور."),
          schematicType = SchematicType.STEAM_ACC_CYCLE,
        ),
    ),
  )

internal fun electricalSldBranchChildren(): List<TrainingTreeNode> =
  listOf(
    TrainingTreeNode(
      id = "IND_CCPP_ELC_SLD_COM",
      codeSegment = "CH-IND-CCPP-ELC-SLD-COM",
      title = "تابلوهای عمومی سایت (Common Key SLD): 00BCC/D تا 00BMA و 00BRA/BUB",
      subtitle = "کد زیمنس: 00BCC/00BCD (۶.۶kV UCA) • 00BHA–E (LV) • 00BRA UPS • 00BUB–E DC",
      summary = "توزیع برق عمومی سایت شامل UCA، پست تصفیه‌آب، سوخت‌رسانی، بویلرهای کمکی، UPS و باتری‌خانه‌ها.",
      badgeText = "00BCC / 00BUB",
      imageRes = R.drawable.img_eq_substation_tx_1796577611826,
      accentColor = IronTerracotta,
      detail =
        TreeEquipmentDetail(
          chadormaluCode = "CH-IND-CCPP-ELC-SLD-COM",
          siemensKksCode = "00BCC/00BCD / 00BHA-E / 00BMA-D / 00BRA / 00BUB-E",
          codeBreakdown = "CH ← IND ← CCPP ← ELC ← SLD(نقشه تک‌خطی) ← COM(بخش عمومی Common 00)",
          kksBreakdown = "00BCC/D(MV 6.6kV UCA) • 00BHA-E(LV 1-3) • 00BMA-D(اضطراری) • 00BRA(UPS) • 00BUB-E(DC)",
          overview = "برق عمومی کل بلوک از شینه‌های فشارمتوسط 6.6kV (00BCC و 00BCD مستقر در UCA) گرفته شده و مصرف‌کننده‌های عادی LV (00BHA–E) و اضطراری (00BMA–D) سایت را تغذیه می‌کند.",
          roleInSystem = "تغذیه سیستم‌های مشترک حیاتی نظیر آب‌رسانی WTP، سوخت، هوای فشرده، اطفای حریق و UPS مرکزی.",
          workingPrinciple = "دو شینه 6.6kV با کلید کوپلینگ (Bus-Tie) از ترانس‌های استپ‌دان و شبکه تامین می‌شوند؛ سیستم 220V DC با دو شارژر ۱۰۰٪ (00BUB/C) و 24V DC (00BUD/E) همراه با کلید استاتیک 00BRA تغذیه بدون وقفه DCS/ابزاردقیق را تامین می‌کنند.",
          operationNotes =
            listOf(
              "مصرف‌کننده‌های محوطه‌ای Common: 00BHG (ساختمان GTG T-H)، 00BJJ (هوای فشرده)، 00EGA/C/D (پمپاژ سوخت)، 00GBB (WTP MCC)، 00LBJ01/02 (بویلر کمکی) و 00UGV00GP101 (STP).",
            ),
          sgcAndTrips =
            listOf(
              "در قطع یک ترانس تغذیه 6.6kV، منطق ATS با تاخیر ایمن کلید کوپلر شینه‌های 00BCC/00BCD را برای حفظ تداوم تغذیه می‌بندد.",
            ),
          pidNotes = listOf("تغذیه مشترک خنک‌کاری رکتیفایرها و بویلرهای کمکی 00LBJ01/02 جهت تامین بخار اولیه گلند استیم و اجکتور."),
          electricalNotes = listOf("6.6kV (00BCC/D at UCA) -> 400V LV No.1–3 (00BHA–E) + Emergency (00BMA–D) + Static Switch UPS (00BRA) + 220V/24V DC (00BUB–E)."),
          instrumentationNotes = listOf("رله‌های سنکروچک ATS بین دو باس، پایش عایقی زمین DC (Earth Fault Monitor) و تست دوره‌ای دمای باس‌بار و UPS."),
          schematicType = SchematicType.SUBSTATION_SWY,
        ),
    ),
    TrainingTreeNode(
      id = "IND_CCPP_ELC_SLD_BLK",
      codeSegment = "CH-IND-CCPP-ELC-SLD-BLK",
      title = "نقشه تک‌خطی بلوک ۱ (G11/12, S1) و بلوک ۲ (G21/22, S2)",
      subtitle = "ساختار Key SLD • 10BBE01/02 (S1) • 11/12BBE (G11/12) • بلوک ۲: 20/21/22",
      summary = "توزیع کامل مصرف داخلی واحدهای گازی (11/12 و 21/22)، بویلرهای HRSG و واحدهای بخار S1/S2 و ACC.",
      badgeText = "10BBE / 11-12BBE",
      imageRes = R.drawable.img_eq_substation_tx_1796577611826,
      accentColor = IndustrialCyan,
      detail =
        TreeEquipmentDetail(
          chadormaluCode = "CH-IND-CCPP-ELC-SLD-BLK",
          siemensKksCode = "10BBE01-02 / 10BFA-F / 11BBE / 12BBE",
          codeBreakdown = "CH ← IND ← CCPP ← ELC ← SLD ← BLK(بلوک ۱ و بلوک ۲ نیروگاه)",
          kksBreakdown = "10BBE01/02(MV بخار S1) • 10BFC–F(ACC) • 11/12BBE(E-Cont G11/12) • 11/12BJA-B(HRSG) • بلوک۲: 20BBE و 21/22BBE",
          overview = "نقشه کلان 2GTG/1STG (معماری عمومی بلوک بخار) معماری کامل برق داخلی واحدهای گازی بلوک ۱ (G11=11، G12=12) و واحد بخار S1 (کد 10) و به همین ترتیب بلوک ۲ (G21=21، G22=22 و S2=20) را نمایش می‌دهد.",
          roleInSystem = "ایجاد افزونگی (Redundancy) صددرصدی در باس‌های A و B برای تداوم تولید بلوک‌های ۱ و ۲ در بروز خطای تک‌فیدر.",
          workingPrinciple = "در هر واحد گازی (11/12 در بلوک ۱ و 21/22 در بلوک ۲): باس 6.6kV 11BBE/12BBE و 11/12BAC01/BBT11 برق کمکی و 11/12BJA-B بویلر HRSG را تامین می‌کنند (DC: 11/12BUB–E). در واحد بخار S1 (کد 10 و S2 کد 20): باس 6.6kV 10BBE01/02 به تابلوهای 10BFA/B، 10BFC–F (۴ گروه ACC)، 10BJA–E، 10BMA/B، 10BRA (UPS) و 10BUB–G (DC) منشعب می‌شود.",
          operationNotes =
            listOf(
              "پیش از Rack In/Out بریکرهای باس‌های 10BBE01/02 و 11/12BBE، هماهنگی با CCR و چک وضعیت ارت‌سوئیچ‌ها (Earthing Switch) الزامی است.",
              "تابلوهای 10BUD (باتری ACC) و 10BUE (باتری سیستم خنک‌کاری کمکی) برای قطع کنترل‌شده فن‌ها و حفاظت اضطراری مستقل پایش می‌شوند.",
            ),
          sgcAndTrips =
            listOf(
              "تریپ باس 10BBE یا هر دو شارژر 10BUB/C در مانیتورینگ CCR و E-Container بلافاصله فرمان محافظت واحد را صادر می‌کند.",
            ),
          pidNotes = listOf("انطباق فیدرهای تابلوهای 10BFA–F و 11/12BJA-B با پمپ‌ها، فن‌های ACC و موتوروالوهای بویلر روی نقشه‌های P&ID."),
          electricalNotes = listOf("2×100% Station/Unit Transformers -> 6.6kV (10BBE01-02, 11BBE, 12BBE) -> 400V Motor Centers + UPS 10BRA + Chargers A/B."),
          instrumentationNotes = listOf("رله‌های حفاظتی باس‌بار، سوئیچ‌های وضعیت بریکر (Service/Test/Disconnect) و سیگنال‌های DC Fail در DCS."),
          schematicType = SchematicType.SUBSTATION_SWY,
        ),
    ),
  )
