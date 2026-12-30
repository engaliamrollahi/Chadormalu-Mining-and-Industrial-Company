package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.SchematicType
import com.example.model.TreeEquipmentDetail
import com.example.ui.theme.ChadormaluAmber
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.IronTerracotta
import com.example.ui.theme.IndustrialCyan
import com.example.ui.theme.SolarSunGold

enum class SchematicDiscipline(
  val title: String,
  val badge: String,
  val icon: ImageVector,
  val lineColor: Color,
) {
  PID("نقشه P&ID (پایپینگ و فرآیند)", "P&ID / KKS", Icons.Rounded.AccountTree, IndustrialCyan),
  ELECTRICAL("نقشه الکتریک (تک‌خطی SLD)", "SLD / Power", Icons.Rounded.Bolt, ChadormaluAmber),
  INSTRUMENTATION("نقشه ابزار دقیق (لوپ و تریپ)", "ISA / Loop", Icons.Rounded.Sensors, EmeraldEco),
}

private data class DiagramBlock(
  val tag: String,
  val title: String,
  val subtitle: String,
)

private data class SchematicBlueprintSpec(
  val pidHeader: String,
  val pidBlocks: List<DiagramBlock>,
  val elecHeader: String,
  val elecBlocks: List<DiagramBlock>,
  val instHeader: String,
  val instBlocks: List<DiagramBlock>,
)

@Composable
fun TrainingSchematicsBoard(
  detail: TreeEquipmentDetail,
  modifier: Modifier = Modifier,
) {
  var activeDiscipline by rememberSaveable(detail.chadormaluCode) {
    mutableStateOf(SchematicDiscipline.PID)
  }
  val spec = schematicSpecFor(detail)

  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      SchematicDiscipline.entries.forEach { discipline ->
        FilterChip(
          selected = activeDiscipline == discipline,
          onClick = { activeDiscipline = discipline },
          leadingIcon = {
            Icon(
              imageVector = discipline.icon,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
            )
          },
          label = { Text(discipline.title, style = MaterialTheme.typography.labelMedium) },
          colors =
            FilterChipDefaults.filterChipColors(
              selectedContainerColor = discipline.lineColor,
              selectedLabelColor = Color(0xFF0A141E),
              selectedLeadingIconColor = Color(0xFF0A141E),
            ),
          modifier = Modifier.minimumInteractiveComponentSize().testTag("schematic_tab_${discipline.name}"),
        )
      }
    }

    val (diagramTitle, blocks) =
      when (activeDiscipline) {
        SchematicDiscipline.PID -> spec.pidHeader to spec.pidBlocks
        SchematicDiscipline.ELECTRICAL -> spec.elecHeader to spec.elecBlocks
        SchematicDiscipline.INSTRUMENTATION -> spec.instHeader to spec.instBlocks
      }

    BlueprintDiagramCard(
      discipline = activeDiscipline,
      diagramTitle = diagramTitle,
      chadormaluCode = detail.chadormaluCode,
      siemensKksCode = detail.siemensKksCode,
      blocks = blocks,
    )

    val notes =
      when (activeDiscipline) {
        SchematicDiscipline.PID -> detail.pidNotes
        SchematicDiscipline.ELECTRICAL -> detail.electricalNotes
        SchematicDiscipline.INSTRUMENTATION -> detail.instrumentationNotes
      }

    Surface(
      shape = RoundedCornerShape(18.dp),
      color = MaterialTheme.colorScheme.surface,
      border = BorderStroke(1.dp, activeDiscipline.lineColor.copy(alpha = 0.35f)),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Text(
          text = "توضیحات فنی ${activeDiscipline.title}",
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = activeDiscipline.lineColor,
        )
        notes.forEachIndexed { idx, note ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Top,
          ) {
            Surface(
              shape = RoundedCornerShape(6.dp),
              color = activeDiscipline.lineColor.copy(alpha = 0.16f),
            ) {
              Text(
                text = "${idx + 1}",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = activeDiscipline.lineColor,
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
              )
            }
            Text(
              text = note,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.weight(1f),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun BlueprintDiagramCard(
  discipline: SchematicDiscipline,
  diagramTitle: String,
  chadormaluCode: String,
  siemensKksCode: String,
  blocks: List<DiagramBlock>,
) {
  Surface(
    shape = RoundedCornerShape(20.dp),
    color = Color(0xFF0A1622),
    border = BorderStroke(1.5.dp, discipline.lineColor.copy(alpha = 0.55f)),
    tonalElevation = 3.dp,
    modifier = Modifier.fillMaxWidth().testTag("schematic_blueprint_${discipline.name}"),
  ) {
    Box(modifier = Modifier.fillMaxWidth()) {
      // Blueprint Grid & Orthogonal Schematic Flow Canvas
      Canvas(modifier = Modifier.matchParentSize()) {
        val stepPx = 22.dp.toPx()
        val gridColor = Color(0xFF17314A).copy(alpha = 0.5f)
        var x = 0f
        while (x <= size.width) {
          drawLine(gridColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
          x += stepPx
        }
        var y = 0f
        while (y <= size.height) {
          drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
          y += stepPx
        }

        // Draw spine bus & engineering vector symbols (Pump/NRV/Breaker/Transmitter)
        val lineY = size.height * 0.61f
        val dash =
          if (discipline == SchematicDiscipline.INSTRUMENTATION) {
            PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
          } else null

        drawLine(
          color = discipline.lineColor.copy(alpha = 0.72f),
          start = Offset(24.dp.toPx(), lineY),
          end = Offset(size.width - 24.dp.toPx(), lineY),
          strokeWidth = 2.5.dp.toPx(),
          pathEffect = dash,
        )

        // Draw directional arrows along the spine
        listOf(0.28f, 0.52f, 0.76f).forEach { frac ->
          val ax = size.width * frac
          val arrow =
            Path().apply {
              moveTo(ax + 7.dp.toPx(), lineY)
              lineTo(ax - 5.dp.toPx(), lineY - 5.dp.toPx())
              lineTo(ax - 5.dp.toPx(), lineY + 5.dp.toPx())
              close()
            }
          drawPath(arrow, color = discipline.lineColor)
        }

        // Engineering discipline corner symbol (Pump / Transformer / ISA Bubble)
        val cx = size.width - 34.dp.toPx()
        val cy = 30.dp.toPx()
        val r = 13.dp.toPx()
        drawCircle(
          color = discipline.lineColor.copy(alpha = 0.85f),
          radius = r,
          center = Offset(cx, cy),
          style = Stroke(width = 2.dp.toPx()),
        )
        when (discipline) {
          SchematicDiscipline.PID -> {
            val pumpTriangle =
              Path().apply {
                moveTo(cx + r * 0.65f, cy)
                lineTo(cx - r * 0.45f, cy - r * 0.55f)
                lineTo(cx - r * 0.45f, cy + r * 0.55f)
                close()
              }
            drawPath(pumpTriangle, color = discipline.lineColor, style = Stroke(width = 1.6.dp.toPx()))
          }
          SchematicDiscipline.ELECTRICAL -> {
            drawCircle(
              color = IronTerracotta.copy(alpha = 0.9f),
              radius = r * 0.55f,
              center = Offset(cx - r * 0.35f, cy),
              style = Stroke(width = 1.8.dp.toPx()),
            )
          }
          SchematicDiscipline.INSTRUMENTATION -> {
            drawLine(
              color = discipline.lineColor,
              start = Offset(cx - r, cy),
              end = Offset(cx + r, cy),
              strokeWidth = 1.6.dp.toPx(),
            )
          }
        }
      }

      Column(
        modifier = Modifier.fillMaxWidth().padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Surface(
              shape = RoundedCornerShape(6.dp),
              color = discipline.lineColor,
            ) {
              Text(
                text = discipline.badge,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0A141E),
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
              )
            }
            Text(
              text = siemensKksCode,
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              color = Color(0xFFBAE6FD),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
          Text(
            text = diagramTitle,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.padding(end = 38.dp),
          )
          Text(
            text = chadormaluCode,
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFF94A3B8),
          )
        }

        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          blocks.forEach { block ->
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = Color(0xFF10253A).copy(alpha = 0.94f),
              border = BorderStroke(1.2.dp, discipline.lineColor.copy(alpha = 0.72f)),
              modifier = Modifier.width(138.dp),
            ) {
              Column(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
              ) {
                Surface(
                  shape = RoundedCornerShape(5.dp),
                  color = discipline.lineColor.copy(alpha = 0.2f),
                ) {
                  Text(
                    text = block.tag,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = discipline.lineColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                  )
                }
                Text(
                  text = block.title,
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.Bold,
                  color = Color.White,
                  textAlign = TextAlign.Center,
                  maxLines = 2,
                  overflow = TextOverflow.Ellipsis,
                )
                Text(
                  text = block.subtitle,
                  style = MaterialTheme.typography.labelSmall,
                  color = Color(0xFFCBD5E1),
                  textAlign = TextAlign.Center,
                  maxLines = 2,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
          }
        }

        Text(
          text = "نمودار تعاملی جریان سیال، تک‌خطی قدرت و لوپ ابزار دقیق — جهت مطالعه جزئیات افقی بکشید",
          style = MaterialTheme.typography.labelSmall,
          color = Color(0xFF94A3B8),
        )
      }
    }
  }
}

private fun schematicSpecFor(detail: TreeEquipmentDetail): SchematicBlueprintSpec =
  when (detail.schematicType) {
    SchematicType.LUBE_OIL_PUMP_DC ->
      SchematicBlueprintSpec(
        pidHeader = "نقشه P&ID مدار اضطراری پمپ DC روغن روانکاری",
        pidBlocks =
          listOf(
            DiagramBlock("MBV10BB001", "تانک روغن ۱۳٬۵۰۰L", "مکش کف با صافی سبدی"),
            DiagramBlock("LOTO OPEN", "شیر ایزوله مکش", "قفل‌شده در وضعیت باز"),
            DiagramBlock("MBV22AP001", "پمپ سانتریفیوژ DC", "دبی اضطراری ۱.۵ bar"),
            DiagramBlock("MBV22AA011", "شیر یک‌طرفه NRV", "ممانعت از برگشت AC"),
            DiagramBlock("HEADER 1.5b", "کلکتور یاتاقان‌ها", "حفاظت روتور در توقف"),
          ),
        elecHeader = "نقشه تک‌خطی تغذیه ۲۲۰V DC پمپ اضطراری (11BUB)",
        elecBlocks =
          listOf(
            DiagramBlock("11BUB01", "بانک باتری ۲۲۰V DC", "مستقل از شبکه AC"),
            DiagramBlock("MCB / FUSE", "بریکر اصلی DC", "پایش خطا در CCR"),
            DiagramBlock("STEP-STR", "استارتر مقاومتی DC", "فرمان خودکار SGC"),
            DiagramBlock("K22-AUX", "کنتاکت تایید جریان", "فیدبک سلامت موتور"),
            DiagramBlock("M-DC 220V", "موتور پمپ MBV22", "کارکرد در بلک‌اوت"),
          ),
        instHeader = "لوپ ابزار دقیق و منطق استارت اضطراری پمپ DC",
        instBlocks =
          listOf(
            DiagramBlock("CP101/102/103", "۳ فشارسنج کلکتور", "منطق ۲ از ۳ (2oo3)"),
            DiagramBlock("< 1.8 bar", "تریگر افت فشار", "یا قطع AC باس BME"),
            DiagramBlock("SGC-LUB", "کارت کنترل SGC", "استارت بدون تاخیر"),
            DiagramBlock("LT-101", "سطح تانک ۱۳٬۵۰۰L", "آلارم < ۲۹۰mm"),
            DiagramBlock("DCS-CCR", "پنل اتاق فرمان", "نمایش Active & Amps"),
          ),
      )

    SchematicType.JACKING_OIL_PUMP ->
      SchematicBlueprintSpec(
        pidHeader = "نقشه P&ID سیستم جکینگ اویل فشار بالا (۲۶۰/۱۵۰ bar)",
        pidBlocks =
          listOf(
            DiagramBlock("MBV10AT001", "روغن تمیز فیلترشده", "فشار ورودی ~۲ bar"),
            DiagramBlock("MBV31 / MKV11", "پمپ پیستونی فشارقوی", "فشار استارت ۲۶۰ bar"),
            DiagramBlock("PRV-280", "شیر اطمینان برگشتی", "حفاظت اضافه فشار"),
            DiagramBlock("ORIFICE", "تنظیم‌کننده یاتاقان", "توزیع متوازن چپ/راست"),
            DiagramBlock("BEARING PAD", "جیب کف یاتاقان", "بالشتک زیر ۸۰۰ rpm"),
          ),
        elecHeader = "نقشه تک‌خطی تغذیه موتورهای جکینگ (باس ایمن BME)",
        elecBlocks =
          listOf(
            DiagramBlock("11BME", "باس ۴۰۰V AC ایمن", "پشتیبان دیزل‌ژنراتور"),
            DiagramBlock("MCC-CB", "کلید قدرت و بیمتال", "حفاظت اضافه‌جریان"),
            DiagramBlock("SGC-800RPM", "اینترلاک سرعت روتور", "قطع بالای ~۸۰۰ rpm"),
            DiagramBlock("400V 3Ph", "موتور جکینگ توربین", "یا پمپ جکینگ ژنراتور"),
          ),
        instHeader = "لوپ ابزار دقیق فشار جکینگ و اینترلاک ترنینگ‌گیر",
        instBlocks =
          listOf(
            DiagramBlock("PI 0-400b", "گیج محلی یاتاقان", "بازرسی راند اپراتور"),
            DiagramBlock("CP101", "ترنسمیتر فشار جکینگ", "مجوز ۱۵۰–۲۶۰ bar"),
            DiagramBlock("SGC-TG", "اینترلاک ترنینگ‌گیر", "مسدودسازی بدون فشار"),
            DiagramBlock("TE-BRG", "RTD فلز بابیت", "پایش دمای یاتاقان"),
          ),
      )

    SchematicType.LUBE_OIL_SYSTEM_MAIN ->
      SchematicBlueprintSpec(
        pidHeader = "نقشه P&ID مدار اصلی روغن روانکاری (تانک ۱۳٬۵۰۰L و پمپ‌های AC)",
        pidBlocks =
          listOf(
            DiagramBlock("13,500 L", "تانک + فن Oil Mist", "خلأ خفیف و هیتر >۱۰°C"),
            DiagramBlock("2×100% AC", "پمپ‌های MBV21AP001/2", "اصلی Duty + رزرو Standby"),
            DiagramBlock("AH001/002", "کولر جریان مخالف CCW", "شیر سه‌راهه دمایی TCV"),
            DiagramBlock("AT001/002", "فیلتر دوتایی میکرونی", "تعویض زیر بار با ΔP"),
            DiagramBlock("45–55°C", "کلکتور تغذیه یاتاقان", "و انشعاب جکینگ/TG"),
          ),
        elecHeader = "نقشه تک‌خطی افزونه دو پمپ AC و فن‌های بخارگیر",
        elecBlocks =
          listOf(
            DiagramBlock("BUS A", "باس ۴۰۰V (BME-1)", "تغذیه پمپ MBV21AP001"),
            DiagramBlock("BUS B", "باس ۴۰۰V (BME-2)", "تغذیه رزرو AP002"),
            DiagramBlock("HEATER", "هیترهای برقی تانک", "حفظ دما بالای ۱۰°C"),
            DiagramBlock("MIST-FAN", "فن‌های اگزاست بخار", "تخلیه مستمر Oil Mist"),
          ),
        instHeader = "لوپ ابزار دقیق حفاظت سطح تانک، ΔP فیلتر و دمای کلکتور",
        instBlocks =
          listOf(
            DiagramBlock("LT-BB001", "سطح تانک ۱۳٬۵۰۰L", "تریپ >۵۴۰ یا <۲۹۰ mm"),
            DiagramBlock("PDT-AT", "اختلاف فشار فیلتر", "آلارم گرفتگی فیلتر"),
            DiagramBlock("TT-45/55", "ترموکوپل ۴۵–۵۵°C", "کنترل شیر TCV خنک‌کن"),
            DiagramBlock("PS-2oo3", "سوئیچ فشار کلکتور", "استارت خودکار Standby/DC"),
          ),
      )

    SchematicType.TURNING_GEAR_HYD ->
      SchematicBlueprintSpec(
        pidHeader = "نقشه P&ID سیستم چرخش آرام هیدرولیکی (Turning Gear)",
        pidBlocks =
          listOf(
            DiagramBlock("MBV-LINE", "انشعاب کلکتور روغن", "تغذیه روغن جکینگ/اصلی"),
            DiagramBlock("MBV40AA001", "شیر برقی ترنینگ‌گیر", "فرمان باز/بسته SGC"),
            DiagramBlock("NOZZLE", "نازل پاشش هیدرولیک", "روی چرخ توربین کوپلینگ"),
            DiagramBlock("~120 RPM", "چرخش آرام روتور", "قانون ۲۴h و ۱h:۲h"),
          ),
        elecHeader = "نقشه مدار فرمان و مد چرخش مقطعی (Interval Turning)",
        elecBlocks =
          listOf(
            DiagramBlock("24V DC", "تغذیه کنترل SGC", "بوبین شیر MBV40"),
            DiagramBlock("TIMER-INT", "منطق مد Interval", "چرخش دوره‌ای در توقف"),
            DiagramBlock("JACKING OK", "شرط پیش‌نیاز برقی", "تایید فشار ۱۵۰–۲۶۰b"),
          ),
        instHeader = "لوپ تشخیص سرعت صفر، تایمر ۲۴ ساعت و جلوگیری از خمش شفت",
        instBlocks =
          listOf(
            DiagramBlock("S1 / SPEED", "پراب‌های سرعت پایین", "تشخیص توقف Standstill"),
            DiagramBlock("EXH-TEMP", "دمای کیسینگ و اگزوز", "الزام ۲۴h چرخش خنک"),
            DiagramBlock("1h : 2h", "تایمر خمش حرارتی", "پیش‌نیاز استارت مجدد"),
          ),
      )

    SchematicType.HYDRAULIC_160_BAR ->
      SchematicBlueprintSpec(
        pidHeader = "نقشه P&ID سیستم روغن هیدرولیک ۱۶۰ bar (مدار Trip Oil و IGV)",
        pidBlocks =
          listOf(
            DiagramBlock("HLP 32", "مخزن هیدرولیک MBX", "پمپ‌های پیستونی ۱۶۰b"),
            DiagramBlock("FILT 2x", "فیلتر فشارقوی ۳ میکرون", "حفاظت سرووولو IGV"),
            DiagramBlock("BB001 N2", "آکومولاتورهای نیتروژن", "جبران ضربه و پایداری"),
            DiagramBlock("TRIP OIL", "کلکتور حفاظت ESV", "قطع فنری <۰.۳ ثانیه"),
            DiagramBlock("IGV ACT", "جک هیدرولیک پره IGV", "زاویه ۱۰۲° تا ۱۴۲°"),
          ),
        elecHeader = "نقشه تک‌خطی تغذیه پمپ ۱۶۰ bar و شیرهای تریپ افزونه",
        elecBlocks =
          listOf(
            DiagramBlock("400V BME", "باس ایمن موتور پمپ", "۲×۱۰۰٪ Duty/Standby"),
            DiagramBlock("SOL-1 / SOL-2", "بوبین ۲۴V Trip Oil", "مدار Fail-Safe در قطع برق"),
            DiagramBlock("SERVO-IGV", "درایور فرمان آنالوگ", "۴–۲۰ mA از رگولاتور"),
          ),
        instHeader = "لوپ حفاظت فشار ۱۶۰ بار و موقعیت‌سنج دوگانه LVDT",
        instBlocks =
          listOf(
            DiagramBlock("PT-160B", "فشارسنج 2oo3 کلکتور", "تریپ در افت فشار هیدرولیک"),
            DiagramBlock("PDT-HYD", "گرفتگی فیلتر هیدرولیک", "آلارم تعویض آنلاین"),
            DiagramBlock("LVDT-IGV", "فیدبک زاویه IGV", "تشخیص خطای موقعیت پره"),
          ),
      )

    SchematicType.FUEL_GAS_SKID ->
      SchematicBlueprintSpec(
        pidHeader = "نقشه P&ID اسکید سوخت گاز (۱۴–۲۵ bar، اسکرابر، ESV و برنرها)",
        pidBlocks =
          listOf(
            DiagramBlock("14-25 bar", "ورودی گاز CGS", "اسکرابر + فیلتر دوگانه"),
            DiagramBlock("EKE11", "هیتر گرم‌کن گاز", "پرهیز از نقطه شبنم"),
            DiagramBlock("ESV 1 & 2", "شیر قطع سریع + Vent", "تست نشتی قبل استارت"),
            DiagramBlock("DIFF / PRE", "شیرهای کنترل احتراق", "انتقال مد در ~۲۰ MW"),
          ),
        elecHeader = "نقشه تغذیه گرم‌کن اسکید و مدارات ضدانفجار Ex-Proof",
        elecBlocks =
          listOf(
            DiagramBlock("EX-ZONE1", "تجهیزات ضدانفجار", "محوطه اسکید گاز MBP"),
            DiagramBlock("24V ESV", "بوبین تغذیه تریپ", "وابسته به فشار Trip Oil"),
            DiagramBlock("EKE-HTR", "تغذیه ۴۰۰V هیتر", "پیش‌گرم در بار پایین"),
          ),
        instHeader = "لوپ Run Back افت فشار <۱۶.۵ bar و تست نشتی خودکار",
        instBlocks =
          listOf(
            DiagramBlock("<16.5 bar", "فرمان Run Back", "کاهش بار خودکار بدون تریپ"),
            DiagramBlock("LEAK-TST", "منطق تست فشار ESV", "اجباری در استارت SGC"),
            DiagramBlock("FT / LEL", "دبی‌سنج + گازمتر", "پایش نشتی انکلوژر"),
          ),
      )

    SchematicType.FUEL_OIL_200KW ->
      SchematicBlueprintSpec(
        pidHeader = "نقشه P&ID پکیج پمپ ۲۰۰kW سوخت گازوئیل (MBN) و برگشت",
        pidBlocks =
          listOf(
            DiagramBlock("FWD-TANK", "خط ورودی Forwarding", "فیلتر دوگانه MBN"),
            DiagramBlock("MBN12AP001", "پمپ اسکرو ۲۰۰ kW", "افزایش فشار رینگ نازل"),
            DiagramBlock("ESV-FO", "شیر قطع سریع مایع", "پرج آبی/هوایی پس از قطع"),
            DiagramBlock("8 BURNER", "نازل چرخشی + برگشت", "تنظیم دبی با AA032"),
          ),
        elecHeader = "نقشه تک‌خطی موتور پمپ فشارقوی ۲۰۰kW و حفاظت حرارتی",
        elecBlocks =
          listOf(
            DiagramBlock("6.6kV / LV", "تغذیه قدرت ۲۰۰ kW", "حفاظت اضافه‌بار و اتصال کوتاه"),
            DiagramBlock("FCO-LOGIC", "کنتاکت Change-Over", "سوئیچ آنلاین گاز <-> گازوئیل"),
            DiagramBlock("ESV-SOL", "شیرهای ایزوله برقی", "بستن فوری در > ۵۵°C"),
          ),
        instHeader = "لوپ ابزار دقیق تریپ دما (>۵۵°C) و افت فشار (<۱.۵ bar)",
        instBlocks =
          listOf(
            DiagramBlock("TT > 55°C", "ترنسمیتر دمای سوخت", "تریپ خط مایع در گرمای زیاد"),
            DiagramBlock("PT < 1.5b", "افت فشار خط رفت", "هشدار و قطع ایمن FCO"),
            DiagramBlock("AA032-POS", "ولو کنترل برگشت", "تنظیم دقیق بار در MW"),
          ),
      )

    SchematicType.AIR_INTAKE_BLOWOFF ->
      SchematicBlueprintSpec(
        pidHeader = "نقشه P&ID خانه فیلتر (۱۲۰۰ کارتریج)، پالس‌جت و شیرهای Blow-Off",
        pidBlocks =
          listOf(
            DiagramBlock("1200 FLT", "فیلتر + ۳۲ سایلنسر", "پالس ۰.۰۲s در ΔP=80"),
            DiagramBlock("1800 Pa", "درب انفجاری مکش", "نجات کمپرسور در خلأ"),
            DiagramBlock("IGV 102-142", "پره ورودی کمپرسور", "موقعیت استارت ۱۲۸°"),
            DiagramBlock("STG 5 & 10", "شیرهای Blow-Off", "تخلیه هوای ضدسرج تا ۲۹۴۰rpm"),
          ),
        elecHeader = "نقشه تغذیه PLC پالس‌جت و کنترل ضدسرج کمپرسور",
        elecBlocks =
          listOf(
            DiagramBlock("PLC-PLS", "تابلوی شوتینگ پالس", "تغذیه ۲۴V DC سلنوئیدها"),
            DiagramBlock("SOL-BLW", "شیرهای هوای ابزاردقیق", "بازشدن فوری Fail-Open"),
            DiagramBlock("ANTI-ICE", "شیر ضدیخ زمستانی", "گرفتن هوای گرم کمپرسور"),
          ),
        instHeader = "لوپ اختلاف فشار فیلتر (۸۰ mmH₂O) و سوئیچ‌های ۲۲۸۰/۲۹۴۰ rpm",
        instBlocks =
          listOf(
            DiagramBlock("PDT-80", "ترنسمیتر ΔP خانه فیلتر", "تحریک خودکار پالس‌جت"),
            DiagramBlock("ZS-1800Pa", "میکروسوییچ درب انفجار", "آلارم فوری اتاق کنترل"),
            DiagramBlock("SPEED-SW", "کنتاکت ۲۲۸۰ و ۲۹۴۰rpm", "بستن پله‌ای Blow-Off 10 و 5"),
          ),
      )

    SchematicType.CCW_CLOSED_LOOP ->
      SchematicBlueprintSpec(
        pidHeader = "نقشه P&ID مدار آب خنک‌کن بسته CCW و رادیاتور فن‌دار",
        pidBlocks =
          listOf(
            DiagramBlock("BB001", "سرج تانک جبران فشار", "آب دمین + ضدیخ کویری"),
            DiagramBlock("AP001/002", "۲ پمپ ۳۰–۴۰bar (۳–۴b)", "۱۰۰٪ اصلی + رزرو"),
            DiagramBlock("MBV/MKF", "مبدل روغن و ژنراتور", "انتقال حرارت غیرمستقیم"),
            DiagramBlock("FIN-FAN", "رادیاتور خشک فن‌دار", "خنک‌کاری بدون اتلاف آب"),
          ),
        elecHeader = "نقشه تک‌خطی پمپ‌های MPR و استارت پله‌ای بانک فن‌ها",
        elecBlocks =
          listOf(
            DiagramBlock("400V BFA", "تابلوی مرکز موتور", "پمپ اصلی + Standby"),
            DiagramBlock("STAGE-1..N", "تایمر استارت پله‌ای فن", "پیشگیری از افت ولتاژ باس"),
            DiagramBlock("VFD-FAN", "کنترل دور گروهی فن", "بهینه‌سازی مصرف داخلی"),
          ),
        instHeader = "لوپ تنظیم دما، فشار ۳–۴ بار و سطح سرج تانک CCW",
        instBlocks =
          listOf(
            DiagramBlock("PT 3-4b", "فشار خط رفت CCW", "استارت Standby در افت"),
            DiagramBlock("TE-COLD", "دمای آب کلکتور سرد", "فرمان افزایش/کاهش فن‌ها"),
            DiagramBlock("LT-SURGE", "سطح و فشار سرج تانک", "آلارم نشت یا تبخیر غیرمجاز"),
          ),
      )

    SchematicType.IGNITION_PROPANE ->
      SchematicBlueprintSpec(
        pidHeader = "نقشه P&ID سیستم گاز جرقه‌زن پروپان و تبخیرکننده ۷۰°C",
        pidBlocks =
          listOf(
            DiagramBlock("PROPANE", "مخزن گاز پروپان مایع", "شیر قطع اضطراری مخزن"),
            DiagramBlock("AH001 70°C", "هیتر تبخیرکننده برقی", "تبدیل به گاز خشک ۷۰°C"),
            DiagramBlock("MBQ-DBB", "دو شیر برقی + Vent", "ایزوله ایمن در استندبای"),
            DiagramBlock("CH-L & R", "پایلوت ۲ محفظه احتراق", "آتش زدن با ترانس جرقه"),
          ),
        elecHeader = "نقشه تغذیه ترانس‌های جرقه ولتاژ بالا و هیتر ۷۰°C",
        elecBlocks =
          listOf(
            DiagramBlock("400V HTR", "تغذیه هیتر تبخیرکننده", "آماده‌سازی قبل استارت SGC"),
            DiagramBlock("HV-IGN", "ترانس جرقه ۵–۱۰ kV", "تولید قوس در نوک الکترود"),
            DiagramBlock("24V SHUT", "قطع خودکار پروپان", "پس از تایید شعله اصلی"),
          ),
        instHeader = "لوپ تایید پرج، دمای تبخیر و حسگرهای شعله UV/IR",
        instBlocks =
          listOf(
            DiagramBlock("UV/IR 2x", "فلیم‌سنسورهای شاتردار", "تشخیص فوری شعله < ۱۰s"),
            DiagramBlock("TS-70C", "ترموستات تبخیرکننده", "اینترلاک ورود پروپان"),
            DiagramBlock("SGC-IGN", "تایمر ایمن احتراق", "تریپ در شکست جرقه"),
          ),
      )

    SchematicType.TSI_VM600_PROTECTION ->
      SchematicBlueprintSpec(
        pidHeader = "نقشه استقرار حسگرهای مکانیکی TSI روی محور و محفظه احتراق",
        pidBlocks =
          listOf(
            DiagramBlock("CA202", "شتاب‌سنج بدنه یاتاقان", "مطلق تا حد ۱۴.۷ mm/s"),
            DiagramBlock("TQ402 X/Y", "پراب گردابی شفت و Axial", "نسبی تا حد ۹۰ µm/pp"),
            DiagramBlock("KeyPhasor", "سنسور مرجع فاز دور", "محاسبه سرعت و ۳٬۲۴۰ تریپ"),
            DiagramBlock("CP104/UV", "پالس احتراق + شعله", "هامینگ < ۱.۴٪ + OTC اگزوز"),
          ),
        elecHeader = "معماری تغذیه افزونه رک VM600 و ماتریس رله‌های CJP03/04",
        elecBlocks =
          listOf(
            DiagramBlock("RPS6U A/B", "دو پاورساپلای افزونه", "۲۴V / ۲۲۰V DC + UPS"),
            DiagramBlock("MPC4/IOC4", "کارت‌های پردازش رک", "تحلیل FFT در کسری از ms"),
            DiagramBlock("1ST-TRIP", "کابینت حفاظت CJP03", "رله Hardwired به ESV و GCB"),
          ),
        instHeader = "لوپ قفل خطای اول (First-Up) و ارسال ترند به DCS",
        instBlocks =
          listOf(
            DiagramBlock("OTC 6-ZN", "۶ زون دمای اگزوز", "تریپ اختلاف دمای محفظه"),
            DiagramBlock("BNC / 4-20", "خروجی آنالوگ و اسیلوسکوپ", "عیب‌یابی تیم ارتعاشات"),
            DiagramBlock("MODBUS/PN", "شبکه DCS اتاق فرمان", "نمایش برخط آلارم و First Trip"),
          ),
      )

    SchematicType.HRSG_BOILER_DRUM ->
      SchematicBlueprintSpec(
        pidHeader = "نقشه P&ID بویلر بازیاب حرارت دوفشاره HP / LP (HRSG)",
        pidBlocks =
          listOf(
            DiagramBlock("541°C EXH", "گاز اگزوز ۵۲۵ kg/s", "از توربین گاز + مشعل کمکی"),
            DiagramBlock("ECO-HP/LP", "بخش پیش‌گرمکن اکونومایزر", "تغذیه آب از پمپ BFP"),
            DiagramBlock("11HAD10BB001", "درام فشار بالا HP و LP", "جداسازی بخار از آب"),
            DiagramBlock("SUP-HTR", "سوپرهیتر و دی‌سوپرهیتر", "تحویل بخار داغ به ۱۶۰MW"),
          ),
        elecHeader = "نقشه تغذیه پمپ تغذیه بویلر BFP و دوزینگ شیمیایی",
        elecBlocks =
          listOf(
            DiagramBlock("6.6kV BFP", "موتور پمپ تغذیه فشار بالا", "تامین هد آب درام HP"),
            DiagramBlock("400V MOV", "اکچویتورهای موتوری بخار", "ایزولاسیون و بای‌پس درام"),
            DiagramBlock("DOSING", "تابلوی تزریق شیمیایی", "تنظیم pH و اکسیژن‌زدا"),
          ),
        instHeader = "لوپ کنترل سه‌عنصری سطح درام و حفاظت 2oo3",
        instBlocks =
          listOf(
            DiagramBlock("LT 2oo3", "۳ ترنسمیتر سطح درام", "تریپ در Low-Low / High-High"),
            DiagramBlock("3-ELEM", "حلقه کنترل سه‌عنصری", "سطح + دبی آب + دبی بخار"),
            DiagramBlock("PT / SAFETY", "سوپاپ اطمینان مکانیکی", "حفاظت فشار بیش‌ازحد"),
          ),
      )

    SchematicType.STEAM_ACC_CYCLE ->
      SchematicBlueprintSpec(
        pidHeader = "نقشه P&ID توربین بخار ۱۶۰ MW، کندانسور هوایی ACC و CEP/CPP",
        pidBlocks =
          listOf(
            DiagramBlock("MAC10", "توربین بخار ۱۶۰ MW", "سرعت ۳۰۰۰ rpm متراکم‌شونده"),
            DiagramBlock("ACC A-FRM", "کندانسور خشک هوایی", "مصرف آب < ۵٪ برج تر"),
            DiagramBlock("EJECTOR", "سیستم خلأ و هوازدایی", "تخلیه گازهای غیرقابل تقطیر"),
            DiagramBlock("CEP / CPP", "پمپ کندانس + پولیشینگ", "بازگشت آب دمین به دی‌ائراتور"),
          ),
        elecHeader = "نقشه تک‌خطی درایوهای VFD فن‌های ACC و پمپ‌های CEP",
        elecBlocks =
          listOf(
            DiagramBlock("690/400V", "کلیدخانه فن‌های محوری", "کنترل گروهی VFD در سلول‌ها"),
            DiagramBlock("GCB-STM", "بریکر ژنراتور ۱۶۰ MW", "سنکرون با ترانس GSU"),
            DiagramBlock("6.6kV CEP", "باس پمپ‌های کندانس و خنک‌کن", "آماده‌به‌کار اتوماتیک"),
          ),
        instHeader = "لوپ کنترل خلأ کندانسور و حفاظت ضدیخ زمستانی ACC",
        instBlocks =
          listOf(
            DiagramBlock("VAC 0.1b", "ترنسمیتر خلأ اگزوز", "کنترل دور فن‌ها و تریپ خلأ"),
            DiagramBlock("TE-FIN", "دمای لوله‌های کناری", "ممانعت از یخ‌زدگی زمستان"),
            DiagramBlock("COND-ANAL", "هدایت‌سنج و سیلیس کندانس", "حفاظت نشت کیفیت به بویلر"),
          ),
      )

    SchematicType.SUBSTATION_SWY ->
      SchematicBlueprintSpec(
        pidHeader = "مشخصات خنک‌کاری و ایمنی تانک ترانسفورماتور قدرت / پست کمپکت",
        pidBlocks =
          listOf(
            DiagramBlock("ONAN/OFAF", "تانک اصلی و رادیاتور", "گردش روغن عایقی ترانس"),
            DiagramBlock("CONSERV", "تانک کنزرواتور + ژل", "تنظیم انبساط روغن و رطوبت"),
            DiagramBlock("BUCHHOLZ", "رله گازی بوخهلتز", "تشخیص قوس یا جوشش داخلی"),
            DiagramBlock("EARTH-LVR", "اهرم ارت بالا و پایین", "اینترلاک کلید دژنکتور"),
          ),
        elecHeader = "نقشه تک‌خطی (SLD) انتقال از شینه تا شبکه فشار قوی",
        elecBlocks =
          listOf(
            DiagramBlock("LV / 20kV", "باس فشار ضعیف/ژنراتور", "ورودی جریان به ترانسفورماتور"),
            DiagramBlock("CB / SF6", "بریکر قدرت با اینترلاک", "شرط آزادشدن کلید برای ارت"),
            DiagramBlock("TX Dyn11", "ترانس افزاینده/کاهنده", "دارای تپ‌چنجر OLTC / رله ۸۷T"),
            DiagramBlock("230/400kV", "شینه و خط انتقال شبکه", "تغذیه مجتمع صنعتی یا شبکه"),
          ),
        instHeader = "لوپ رله‌های حفاظتی، بوخهلتز، دما و اسکادا RTU",
        instBlocks =
          listOf(
            DiagramBlock("87T / 21", "رله دیفرانسیل و دیستانس", "تریپ آنی در خطای شینه/سیم‌پیچ"),
            DiagramBlock("WTI / OTI", "ترمومتر سیم‌پیچ و روغن", "استارت فن و آلارم/تریپ دمایی"),
            DiagramBlock("UPS / RTU", "تغذیه DC و RTU دیسپاچینگ", "چک فنرها و فرمان Close LV"),
          ),
      )

    SchematicType.SOLAR_PV_INVERTER ->
      SchematicBlueprintSpec(
        pidHeader = "چیدمان جریان DC/AC از ۲۸٬۶۸۴ پنل Half-Cell تا اینورتر KACO و ACCB",
        pidBlocks =
          listOf(
            DiagramBlock("72 PNL/LN", "آرایه ۲ میزی در ۲۰۲ لاین", "کابل HIS 6mm² + دیود بای‌پس"),
            DiagramBlock("2x8 MC4", "ورودی موازی + و -", "فیوز فشنگی فقط روی قطب +"),
            DiagramBlock("670V->60kW", "اینورتر KACO 60.0TL3", "کلید روتاری روی درب + ۲ قفل T"),
            DiagramBlock("4 INV/BOX", "خروجی ۴۰۰V به ACCB", "ارسال به پست ۲۵۰۰kVA"),
          ),
        elecHeader = "نقشه تک‌خطی بخش DC (تا ۱۱۰۰V) و تابلوی ACCB",
        elecBlocks =
          listOf(
            DiagramBlock("STR 1..N", "استرینگ سری و موازی", "ایزوله‌کاری ایمن در آرک DC"),
            DiagramBlock("DC-FUSE+", "فیوز حفاظتی قطب مثبت", "خطر قطب منفی بدون فیوز"),
            DiagramBlock("KACO-IGBT", "پل مبدل MPPT ۶۰kVA", "حفاظت Riso و Surge DC/AC"),
            DiagramBlock("ACCB-MCCB", "۴ کلید فعال + ۱ زاپاس", "به‌جز ۱۳۷ و ۲۰۲ بدون زاپاس"),
          ),
        instHeader = "لوپ MPPT، پایش RJ45، فیبر نوری پست و تابلو RTU",
        instBlocks =
          listOf(
            DiagramBlock("MPPT-670", "ردیابی نقطه توان بیشینه", "آغاز تزریق در ۶۷۰V DC"),
            DiagramBlock("RJ45-DOOR", "سوکت شبکه پشت درب", "چک اول در قطعی مانیتورینگ"),
            DiagramBlock("FIBER-LV", "سوییچ فیبر در کمد LV", "انتقال دیتا به تابلو RTU"),
          ),
      )

    SchematicType.SOLAR_TRACKER_EKS1 ->
      SchematicBlueprintSpec(
        pidHeader = "ساختار مکانیکی ۴۰۳ ردیاب DEGER (EKS1) و کلمپ محور",
        pidBlocks =
          listOf(
            DiagramBlock("MLD-EYE", "۲۰۴ سنسور ردیاب نور", "جهت‌یابی خودکار شرق-غرب"),
            DiagramBlock("EK-S1", "۲۰۴ برد کنترلر ردیاب", "LED سبز/قرمز + پین ۷ و ۸"),
            DiagramBlock("EKS1-MTR", "۴۰۳ موتور و گیربکس DC", "حرکت پیوسته از ۰° تا ۱۰۵°"),
            DiagramBlock("4 CLAMPS", "کلمپ ستون تعادل گرانشی", "تنظیم تنها در ۰° یا ۱۰۵°"),
          ),
        elecHeader = "نقشه تغذیه ۱۰A از ACCB و اتصالات موتور EK-S1",
        elecBlocks =
          listOf(
            DiagramBlock("ACCB-10A", "فیوز مینیاتوری ۱۰ آمپر", "قطع ۱–۵ دقیقه برای ریست"),
            DiagramBlock("RT2 / RT3", "اینترلاک روت ۲ و ۳", "مرجع سنسور باد BL3-R21"),
            DiagramBlock("24V MTR", "رله چپ‌گرد و راست‌گرد", "ریست شبانه به ۰° (~۲۱–۲۲)"),
          ),
        instHeader = "منطق سنسور باد D100، زاویه‌سنج و زاویه امن طوفان ۵۵°",
        instBlocks =
          listOf(
            DiagramBlock("D100 >12m", "۳ سنسور باد و برف سایت", "قفل ۵۵° تا باد زیر ۸ m/s"),
            DiagramBlock("INCL-403", "۴۰۳ زاویه‌سنج خط", "تشخیص اختلاف زاویه >۲۰°"),
            DiagramBlock("PIN 7 & 8", "ریست سخت‌افزاری فالت", "اتصال کوتاه موقت پایه‌های سوکت"),
          ),
      )

    SchematicType.SOLAR_WASH_HYDRAULIC ->
      SchematicBlueprintSpec(
        pidHeader = "نقشه هیدرولیک ۶ جک و مدار پاشش آب پرمیت سولارواش",
        pidBlocks =
          listOf(
            DiagramBlock("PTO-PUMP", "پمپ هیدرولیک تراکتور", "تامین روغن با گرمایش ۱۵–۳۰m"),
            DiagramBlock("5-WAY VLV", "شیر ۵ راهه روی دکل", "دارای اهرم قفل دستی میانی"),
            DiagramBlock("6 JACKS", "جک‌های ۱ تا ۶ هیدرولیک", "زاویه ۳۵° شب / ۷۵° زمستان"),
            DiagramBlock("BRUSH+H2O", "هیدروموتور و آب پرمیت", "اختلاف دما با پنل ≤ ۱۰°C"),
          ),
        elecHeader = "نقشه تغذیه PLC زیمنس، ریموت ۹ ردیفه و تراکتور ۴۷۵",
        elecBlocks =
          listOf(
            DiagramBlock("ITM 475", "باتری و دینام دیزل ۷۵HP", "پرهیز از گل در جاده خاکی"),
            DiagramBlock("SIMATIC", "تابلوی PLC زیمنس + HMI", "کنترل توالی ۱۱ گام ایمنی"),
            DiagramBlock("REMOTE", "فرستنده بی‌سیم (۲×AA)", "دکمه Emergency و ۶ جک"),
          ),
        instHeader = "لوپ ایمنی ۲ سنسور آلتراسونیک، میکروسوییچ‌ها و حد باد",
        instBlocks =
          listOf(
            DiagramBlock("ULTRA-2x", "۲ حسگر فاصله آلتراسونیک", "تنظیم فاصله ایمن برس تا شیشه"),
            DiagramBlock("LIMIT-SW", "میکروسوییچ‌های کورس", "توقف انتهای بازشدن جک‌ها"),
            DiagramBlock("HSE <10m", "پایش سرعت باد و جک", "توقف در >۱۰ m/s + پرمیت پارسه"),
          ),
      )

    SchematicType.METEO_IPC_NETWORK ->
      SchematicBlueprintSpec(
        pidHeader = "استقرار ایستگاه هواشناسی Lufft و ۱۰ دیتالاگر Meteo Control",
        pidBlocks =
          listOf(
            DiagramBlock("LUFFT WS", "سنسور راداری و بادی سایت", "باد اولتراسونیک و بارش ۲۴GHz"),
            DiagramBlock("PYRANO", "تابش‌سنج پییرانومتر", "اندازه‌گیری W/m² افق و شیب"),
            DiagramBlock("10x LOG", "۱۰ دیتالاگر blue'Log", "تجمع اطلاعات ۲۰۲ اینورتر"),
            DiagramBlock("POST 4&5", "کمد ابزاردقیق LV پست‌ها", "محل نصب ۲ ماژول IPC ترکر"),
          ),
        elecHeader = "تغذیه پایدار UPS ۲۴V و شبکه فیبر نوری RTU",
        elecBlocks =
          listOf(
            DiagramBlock("UPS 220V", "برق بدون وقفه پست کمپکت", "پایداری دیتا در قطع شبکه"),
            DiagramBlock("24V PSU", "تغذیه تجهیزات ابزاردقیق", "محافظ موج‌گیر (SPD) شبکه"),
            DiagramBlock("FIBER-SW", "سوییچ نوری لینک سبز", "انتقال امن تا اتاق فرمان"),
          ),
        instHeader = "عیب‌یابی ارتباط RS485، USB آبی IPC و اسکادای اتاق فرمان",
        instBlocks =
          listOf(
            DiagramBlock("RS485-2W", "پروتکل Modbus-RTU 19200", "لینک Lufft تا دیتالاگرها"),
            DiagramBlock("BLUE-USB", "کابل USB آبی ماژول IPC", "قطع ۱–۵ دقیقه پیش از ریست"),
            DiagramBlock("RTU-CCR", "مانیتورینگ اتاق فرمان", "نمایش تولید، خطا و وضعیت باد"),
          ),
      )

    SchematicType.MINING_ORE_PLANT ->
      SchematicBlueprintSpec(
        pidHeader = "نقشه فرآیند معدن چادرملو: ژیراتوری، آسیاب SAG و سپراتور مغناطیسی",
        pidBlocks =
          listOf(
            DiagramBlock("GYRATORY", "سنگ‌شکن ژیراتوری اولیه", "۱٬۶۰۰ t/h با جک هیدروست"),
            DiagramBlock("SAG / BALL", "آسیاب‌های ۱ تا ۶ تغلیظ", "آب فرآیندی + گلوله آلیاژی"),
            DiagramBlock("CYCLONE", "کلاسیفایر هیدروسیکلون", "برگشت بار درشت به مدار"),
            DiagramBlock("LIMS/WHIMS", "جداسازی مغناطیسی ۱٬۰۰۰–۵٬۰۰۰G", "تولید کنسانتره + آپاتیت"),
          ),
        elecHeader = "نقشه تک‌خطی تغذیه موتورهای ۶.۶kV و درایو آسیاب‌ها",
        elecBlocks =
          listOf(
            DiagramBlock("6.6kV MCC", "باس فشار متوسط خردایش", "موتور ۶۰۰–۷۵۰ kW ژیراتوری"),
            DiagramBlock("5-20 MW", "درایو Gearless / VFD", "استارت نرم و جبران توان راکتیو"),
            DiagramBlock("400V MAG", "تغذیه درام‌ها و پمپ اسلاری", "اینترلاک توالی خط نوارها"),
          ),
        instHeader = "لوپ ابزار دقیق فشار هیدروست، یاتاقان ترانیون و عیارسنج XRF",
        instBlocks =
          listOf(
            DiagramBlock("HYDROSET", "فشار روغن شفت و جک", "تشخیص بار و آهن‌پاره معدن"),
            DiagramBlock("TRUNNION", "فشار جکینگ یاتاقان SAG", "شرط اجباری دوران درام"),
            DiagramBlock("DENS / XRF", "دانسیتومتر + آنالایزر عیار", "کنترل پیوسته دوغاب و عیار Fe"),
          ),
      )

    SchematicType.PELLET_DRI_STEEL ->
      SchematicBlueprintSpec(
        pidHeader = "نقشه زنجیره فرآیند: گندله‌سازی <- احیا مستقیم MIDREX <- کوره قوس و CCM",
        pidBlocks =
          listOf(
            DiagramBlock("DISC 45°", "دیسک گندله‌سازی و کوره پخت", "تولید ۳.۴M تن گندله Fe≥۶۷٪"),
            DiagramBlock("REFORMER", "ریفرمر کاتالیستی ۹۵۰°C", "تبدیل CH4 به H2/CO (~۱.۵–۲)"),
            DiagramBlock("DRI SHAFT", "مگامدول ۱.۵۵M تن DRI", "متالیزاسیون ۹۲–۹۶٪ زیر نیتروژن"),
            DiagramBlock("UHP-EAF/CCM", "کوره قوس + ریخته‌گری بیلت", "مذاب ۱۶۰۰°C و بگ‌هاوس PTFE"),
          ),
        elecHeader = "نقشه تک‌خطی ترانس ۹۰–۱۵۰ MVA کوره قوس (OLTC) و درایوهای فرآیند",
        elecBlocks =
          listOf(
            DiagramBlock("33/66kV", "باس تغذیه سنگین فولادسازی", "جبران‌ساز SVC حذف فلیکر"),
            DiagramBlock("OLTC 33-ST", "ترانس EAF با ۳۳ پله تپ", "جریان >۱۰۰ kA الکترود گرافیتی"),
            DiagramBlock("6.6kV CMP", "کمپرسور گاز احیا API 617", "و درایو VFD دیسک گندله"),
          ),
        instHeader = "لوپ آنالایزر H2/CO، نشت آب پانل EAF و پالس‌جت بگ‌هاوس",
        instBlocks =
          listOf(
            DiagramBlock("H2/CO/LEL", "آنالایزر ریفرمر و شفت", "پایش نسبت گاز و نشت LEL"),
            DiagramBlock("DELTA-T", "نشت‌یابی آب پانل کوره EAF", "تریپ آنی در ریزش آب به مذاب"),
            DiagramBlock("BAG-PDT", "پالس‌جت ۹۰–۱۰۰ psi غبارگیر", "تکاندن کیسه‌های PTFE"),
          ),
      )
  }
