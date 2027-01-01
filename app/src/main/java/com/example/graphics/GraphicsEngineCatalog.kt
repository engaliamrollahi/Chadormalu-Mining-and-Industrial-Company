package com.example.graphics

import java.util.Locale

enum class GraphicsEngineType(
  val id: String,
  val titleFa: String,
  val titleEn: String,
  val badgeFa: String,
  val subtitleFa: String,
  val isBundledDefault: Boolean,
) {
  OPENGL(
    id = "opengl",
    titleFa = "OpenGL",
    titleEn = "OpenGL ES",
    badgeFa = "پیش‌فرض (داخلی)",
    subtitleFa = "موتور گرافیکی سبک و بومی اندروید — بدون نیاز به دانلود اضافه",
    isBundledDefault = true,
  ),
  UNITY(
    id = "unity",
    titleFa = "Unity",
    titleEn = "Unity Engine",
    badgeFa = "دانلود از DLC",
    subtitleFa = "پروفایل‌ها و تنظیمات صحنه سازگار با Unity 2022 تا 2026 (فقط داده، قابل دانلود جداگانه)",
    isBundledDefault = false,
  ),
  UNREAL(
    id = "unreal",
    titleFa = "Unreal Engine",
    titleEn = "Unreal Engine",
    badgeFa = "دانلود از DLC",
    subtitleFa = "پروفایل‌ها و تنظیمات رندر الهام‌گرفته از Unity برای Unreal Engine 4 و 5 و 6 (فقط داده، قابل دانلود جداگانه)",
    isBundledDefault = false,
  );

  companion object {
    fun fromStorageName(raw: String?, fallback: GraphicsEngineType = OPENGL): GraphicsEngineType =
      entries.firstOrNull { it.name.equals(raw, ignoreCase = true) || it.id.equals(raw, ignoreCase = true) } ?: fallback
  }
}

data class GraphicsEngineVariant(
  val variantId: String,
  val engineType: GraphicsEngineType,
  val versionLabel: String,
  val titleFa: String,
  val titleEn: String,
  val subtitleFa: String,
  val dlcFolderRelative: String,
  val isBuiltIn: Boolean = false,
  val pipelineLabel: String = "",
)

object GraphicsEngineCatalog {
  const val MODULE_ID = "graphic_engine"
  const val DEFAULT_VARIANT_ID = "opengl_es"

  val allVariants: List<GraphicsEngineVariant> =
    listOf(
      GraphicsEngineVariant(
        variantId = "opengl_es",
        engineType = GraphicsEngineType.OPENGL,
        versionLabel = "ES 2.0 / 3.0",
        titleFa = "OpenGL ES (پیش‌فرض)",
        titleEn = "OpenGL ES (Built-in Default)",
        subtitleFa = "موتور پیش‌فرض داخل برنامه؛ پروفایل تکمیلی در graphic_engine/opengl",
        dlcFolderRelative = "graphic_engine/opengl",
        isBuiltIn = true,
        pipelineLabel = "Native GLES + PBR",
      ),
      GraphicsEngineVariant(
        variantId = "unity_2022",
        engineType = GraphicsEngineType.UNITY,
        versionLabel = "2022",
        titleFa = "Unity 2022 (LTS)",
        titleEn = "Unity 2022.3 LTS",
        subtitleFa = "پروفایل URP 14 با سایه‌های سبک موبایل و سازگار با 2022.1.24f1 و 2022.3 LTS",
        dlcFolderRelative = "graphic_engine/unity/2022",
        pipelineLabel = "URP 14 • Forward",
      ),
      GraphicsEngineVariant(
        variantId = "unity_2023",
        engineType = GraphicsEngineType.UNITY,
        versionLabel = "2023",
        titleFa = "Unity 2023",
        titleEn = "Unity 2023.2",
        subtitleFa = "پروفایل URP 16 / Forward+ با تنظیمات بهبودیافته نور خورشید و بازتاب",
        dlcFolderRelative = "graphic_engine/unity/2023",
        pipelineLabel = "URP 16 • Forward+",
      ),
      GraphicsEngineVariant(
        variantId = "unity_2024",
        engineType = GraphicsEngineType.UNITY,
        versionLabel = "2024",
        titleFa = "Unity 2024 (Unity 6.0)",
        titleEn = "Unity 2024 / 6.0 LTS",
        subtitleFa = "پروفایل URP 17 با Render Graph، GPU Resident Drawer و بهینه‌سازی موبایل",
        dlcFolderRelative = "graphic_engine/unity/2024",
        pipelineLabel = "URP 17 • RenderGraph",
      ),
      GraphicsEngineVariant(
        variantId = "unity_2025",
        engineType = GraphicsEngineType.UNITY,
        versionLabel = "2025",
        titleFa = "Unity 2025 (Unity 6.1–6.2)",
        titleEn = "Unity 2025 / 6.1–6.2",
        subtitleFa = "پروفایل URP ارتقایافته با Adaptive Probe Volumes و فشرده‌سازی بافت ASTC",
        dlcFolderRelative = "graphic_engine/unity/2025",
        pipelineLabel = "URP 17+ • APV",
      ),
      GraphicsEngineVariant(
        variantId = "unity_2026",
        engineType = GraphicsEngineType.UNITY,
        versionLabel = "2026",
        titleFa = "Unity 2026 (Unity 6.3+)",
        titleEn = "Unity 2026 / 6.3+ Next-Gen",
        subtitleFa = "پروفایل نسل جدید با مقیاس‌دهی دینامیک، سایه‌های نرم و مدیریت حرارتی پیشرفته",
        dlcFolderRelative = "graphic_engine/unity/2026",
        pipelineLabel = "URP Next • Dynamic",
      ),
      GraphicsEngineVariant(
        variantId = "ue4",
        engineType = GraphicsEngineType.UNREAL,
        versionLabel = "UE 4",
        titleFa = "Unreal Engine 4 (4.27)",
        titleEn = "Unreal Engine 4.27",
        subtitleFa = "پروفایل Mobile Forward / ES3.1 بر اساس گرافیک Unity 2022–2023",
        dlcFolderRelative = "graphic_engine/unreal/ue4",
        pipelineLabel = "Mobile Forward • ES3.1",
      ),
      GraphicsEngineVariant(
        variantId = "ue5",
        engineType = GraphicsEngineType.UNREAL,
        versionLabel = "UE 5",
        titleFa = "Unreal Engine 5 (5.4–5.5)",
        titleEn = "Unreal Engine 5.4 / 5.5",
        subtitleFa = "پروفایل Lumen/Nanite/TSR بر اساس گرافیک Unity 2024–2025",
        dlcFolderRelative = "graphic_engine/unreal/ue5",
        pipelineLabel = "Lumen • Nanite • TSR",
      ),
      GraphicsEngineVariant(
        variantId = "ue6",
        engineType = GraphicsEngineType.UNREAL,
        versionLabel = "UE 6",
        titleFa = "Unreal Engine 6 (Next-Gen)",
        titleEn = "Unreal Engine 6 Preview",
        subtitleFa = "پروفایل پیش‌نمایش نسل جدید بر اساس گرافیک Unity 2026 با بودجه هوشمند موبایل",
        dlcFolderRelative = "graphic_engine/unreal/ue6",
        pipelineLabel = "Next-Gen Preview",
      ),
    )

  fun findVariant(variantId: String?): GraphicsEngineVariant =
    allVariants.firstOrNull { it.variantId.equals(variantId?.trim(), ignoreCase = true) }
      ?: allVariants.first()

  fun variantsFor(type: GraphicsEngineType): List<GraphicsEngineVariant> =
    allVariants.filter { it.engineType == type }

  fun defaultVariantFor(type: GraphicsEngineType): GraphicsEngineVariant =
    when (type) {
      GraphicsEngineType.OPENGL -> findVariant("opengl_es")
      GraphicsEngineType.UNITY -> findVariant("unity_2022")
      GraphicsEngineType.UNREAL -> findVariant("ue5")
    }

  fun variantForDlcPath(relativePath: String): GraphicsEngineVariant? {
    val norm = relativePath.trim().replace('\\', '/').lowercase(Locale.US)
    return allVariants.firstOrNull { variant ->
      val prefix = variant.dlcFolderRelative.lowercase(Locale.US) + "/"
      norm.startsWith(prefix)
    }
  }
}
