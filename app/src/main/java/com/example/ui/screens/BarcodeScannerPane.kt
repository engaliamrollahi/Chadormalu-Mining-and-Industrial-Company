package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.FlashOff
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.model.EquipmentCatalog
import com.example.model.EquipmentItem
import com.example.ui.theme.ChadormaluAmber
import com.example.ui.theme.EmeraldEco
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import java.util.concurrent.Executors

@Composable
fun BarcodeScannerPane(
  onOpenInGenerator: (code: String, label: String) -> Unit,
  onAskAiAboutCode: (rawCode: String, matchedItem: EquipmentItem?) -> Unit,
  onApplyToSearch: ((String) -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  var hasCameraPermission by remember {
    mutableStateOf(
      ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
        PackageManager.PERMISSION_GRANTED,
    )
  }
  var permissionDeniedOnce by remember { mutableStateOf(false) }

  val permissionLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
      hasCameraPermission = granted
      if (!granted) {
        permissionDeniedOnce = true
      }
    }

  var scannedCode by rememberSaveable { mutableStateOf("") }
  var manualCodeInput by rememberSaveable { mutableStateOf("") }
  var torchEnabled by remember { mutableStateOf(false) }

  val matchedEquipment =
    remember(scannedCode) {
      if (scannedCode.isBlank()) null else EquipmentCatalog.findByCode(scannedCode)
    }

  Column(
    modifier = modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    if (hasCameraPermission) {
      CameraPreviewCard(
        torchEnabled = torchEnabled,
        onToggleTorch = { torchEnabled = !torchEnabled },
        onCodeDetected = { value ->
          if (value.isNotBlank() && value != scannedCode) {
            scannedCode = value
            manualCodeInput = value
          }
        },
      )
    } else {
      Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
        tonalElevation = 2.dp,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(20.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.QrCodeScanner,
            contentDescription = "اسکنر بارکد تجهیز",
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(44.dp),
          )
          Text(
            text = "اسکن زنده بارکد و رمزینه QR با دوربین",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text =
              if (permissionDeniedOnce) {
                "دسترسی دوربین تأیید نشد. می‌توانید کد تجهیز را در بخش پایین به صورت دستی بررسی کنید یا دوباره مجوز دوربین را بدهید."
              } else {
                "برای خواندن برچسب بارکد تجهیزات مجتمع صنعتی و معدنی چادرملو، دسترسی به دوربین را فعال کنید."
              },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Button(
            onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().testTag("request_camera_permission_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.CameraAlt,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("فعال‌سازی دوربین برای اسکن بارکد")
          }
        }
      }
    }

    // Manual barcode lookup fallback (also great on emulators without physical barcodes)
    Surface(
      shape = RoundedCornerShape(22.dp),
      color = MaterialTheme.colorScheme.surface,
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
      tonalElevation = 2.dp,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(
          text = "استعلام دستی کد بارکد تجهیز",
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          OutlinedTextField(
            value = manualCodeInput,
            onValueChange = { manualCodeInput = it },
            placeholder = { Text("مثال: CH-IND-CCPP-TRB-LUB-PMPDC یا 10MBV22AP001") },
            singleLine = true,
            modifier = Modifier.weight(1f).testTag("manual_barcode_input"),
          )
          Button(
            onClick = {
              if (manualCodeInput.isNotBlank()) {
                scannedCode = manualCodeInput.trim()
              }
            },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.testTag("manual_barcode_lookup_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Search,
              contentDescription = "جستجوی کد",
              modifier = Modifier.size(18.dp),
            )
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          listOf(
            "CH-IND-CCPP-TRB-LUB-PMPDC",
            "10MBV22AP001",
            "CH-IND-SOLAR-INV-KAC-60TL",
            "CH-IND-SUBST-ARF-230KV-TRF",
            "CH-MIN-SAGH-CRU-PRM-GYR",
          ).forEach { sample ->
            AssistChip(
              onClick = {
                manualCodeInput = sample
                scannedCode = sample
              },
              label = { Text(sample) },
              modifier = Modifier.testTag("sample_code_$sample"),
            )
          }
        }
      }
    }

    if (scannedCode.isNotBlank()) {
      Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border =
          BorderStroke(
            1.5.dp,
            if (matchedEquipment != null) EmeraldEco.copy(alpha = 0.55f) else ChadormaluAmber.copy(alpha = 0.55f),
          ),
        tonalElevation = 3.dp,
        modifier = Modifier.fillMaxWidth().testTag("scanned_result_card"),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text(
            text = "کد خوانده‌شده: $scannedCode",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = if (matchedEquipment != null) EmeraldEco else ChadormaluAmber,
          )
          if (matchedEquipment != null) {
            Text(
              text = matchedEquipment.name,
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = "کد چادرملو: ${matchedEquipment.code}",
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.primary,
            )
            Text(
              text = "کد زیمنس (KKS): ${matchedEquipment.siemensKksCode}",
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.SemiBold,
              color = EmeraldEco,
            )
            Text(
              text = "${matchedEquipment.category.label} • ${matchedEquipment.location}",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = "${matchedEquipment.capacityOrRating} — ${matchedEquipment.manufacturerOrType}",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
              text = matchedEquipment.description,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          } else {
            Text(
              text = "این کد در فهرست تجهیزات پیش‌فرض ثبت نشده است، اما می‌توانید آن را به بارکد جدید تبدیل کنید یا از دستیار هوشمند بپرسید.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            if (onApplyToSearch != null && matchedEquipment != null) {
              FilledTonalButton(
                onClick = { onApplyToSearch(matchedEquipment.code) },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Search,
                  contentDescription = null,
                  modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("نمایش تجهیز", style = MaterialTheme.typography.labelMedium)
              }
            }
            FilledTonalButton(
              onClick = {
                onOpenInGenerator(
                  matchedEquipment?.code ?: scannedCode,
                  matchedEquipment?.name ?: "تجهیز صنعتی چادرملو",
                )
              },
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier.weight(1f),
            ) {
              Icon(
                imageVector = Icons.Rounded.QrCode2,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text("بارکد ساز", style = MaterialTheme.typography.labelMedium)
            }
            Button(
              onClick = { onAskAiAboutCode(scannedCode, matchedEquipment) },
              shape = RoundedCornerShape(12.dp),
              colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
              modifier = Modifier.weight(1f),
            ) {
              Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text("سؤال AI", style = MaterialTheme.typography.labelMedium)
            }
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalGetImage::class)
@Composable
private fun CameraPreviewCard(
  torchEnabled: Boolean,
  onToggleTorch: () -> Unit,
  onCodeDetected: (String) -> Unit,
) {
  val context = LocalContext.current
  val lifecycleOwner = LocalLifecycleOwner.current
  val analysisExecutor = remember { Executors.newSingleThreadExecutor() }
  val scanner = remember {
    val options =
      BarcodeScannerOptions.Builder()
        .setBarcodeFormats(
          Barcode.FORMAT_QR_CODE,
          Barcode.FORMAT_CODE_128,
          Barcode.FORMAT_CODE_39,
          Barcode.FORMAT_EAN_13,
          Barcode.FORMAT_EAN_8,
          Barcode.FORMAT_DATA_MATRIX,
        )
        .build()
    BarcodeScanning.getClient(options)
  }

  var boundCamera by remember { mutableStateOf<Camera?>(null) }

  DisposableEffect(torchEnabled, boundCamera) {
    boundCamera?.cameraControl?.enableTorch(torchEnabled)
    onDispose {}
  }

  DisposableEffect(Unit) {
    onDispose {
      runCatching {
        ProcessCameraProvider.getInstance(context).get().unbindAll()
      }
      scanner.close()
      analysisExecutor.shutdown()
    }
  }

  Surface(
    shape = RoundedCornerShape(22.dp),
    color = Color.Black,
    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
    modifier = Modifier.fillMaxWidth().height(250.dp).clip(RoundedCornerShape(22.dp)),
  ) {
    Box(modifier = Modifier.fillMaxSize()) {
      AndroidView(
        factory = { ctx ->
          val previewView = PreviewView(ctx)
          val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
          cameraProviderFuture.addListener(
            {
              val cameraProvider = cameraProviderFuture.get()
              val preview =
                Preview.Builder().build().also {
                  it.surfaceProvider = previewView.surfaceProvider
                }
              val imageAnalysis =
                ImageAnalysis.Builder()
                  .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                  .build()
                  .also { analysis ->
                    analysis.setAnalyzer(analysisExecutor) { imageProxy ->
                      val mediaImage = imageProxy.image
                      if (mediaImage != null) {
                        val image =
                          InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
                        scanner
                          .process(image)
                          .addOnSuccessListener { barcodes ->
                            val rawValue = barcodes.firstOrNull()?.rawValue
                            if (!rawValue.isNullOrBlank()) {
                              onCodeDetected(rawValue)
                            }
                          }
                          .addOnCompleteListener {
                            imageProxy.close()
                          }
                      } else {
                        imageProxy.close()
                      }
                    }
                  }

              runCatching {
                cameraProvider.unbindAll()
                val camera =
                  cameraProvider.bindToLifecycle(
                    lifecycleOwner,
                    CameraSelector.DEFAULT_BACK_CAMERA,
                    preview,
                    imageAnalysis,
                  )
                boundCamera = camera
              }
            },
            ContextCompat.getMainExecutor(ctx),
          )
          previewView
        },
        modifier = Modifier.fillMaxSize(),
      )

      Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color.Black.copy(alpha = 0.58f),
        modifier = Modifier.align(Alignment.TopStart).padding(12.dp),
      ) {
        Text(
          text = "بارکد یا QR را در کادر قرار دهید",
          style = MaterialTheme.typography.labelSmall,
          color = Color.White,
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
        )
      }

      IconButton(
        onClick = onToggleTorch,
        colors =
          IconButtonDefaults.iconButtonColors(
            containerColor = Color.Black.copy(alpha = 0.6f),
            contentColor = Color.White,
          ),
        modifier = Modifier.align(Alignment.TopEnd).padding(10.dp).testTag("torch_toggle_button"),
      ) {
        Icon(
          imageVector = if (torchEnabled) Icons.Rounded.FlashOn else Icons.Rounded.FlashOff,
          contentDescription = if (torchEnabled) "خاموش کردن چراغ قوه" else "روشن کردن چراغ قوه",
        )
      }
    }
  }
}
