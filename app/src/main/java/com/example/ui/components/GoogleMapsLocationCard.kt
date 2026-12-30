package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.GoogleMapPin
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.IndustrialCyan

fun openGoogleMapPin(context: Context, pin: GoogleMapPin) {
  val primaryIntent = Intent(Intent.ACTION_VIEW, Uri.parse(pin.mapsUrl))
  try {
    context.startActivity(primaryIntent)
  } catch (_: Throwable) {
    try {
      context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(pin.fallbackSearchUrl)))
    } catch (_: Throwable) {
      Toast.makeText(context, "مرورگر یا نقشه برای باز کردن مسیر در دسترس نیست", Toast.LENGTH_SHORT).show()
    }
  }
}

fun copyGoogleMapLink(context: Context, pin: GoogleMapPin) {
  val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
  clipboard?.setPrimaryClip(ClipData.newPlainText(pin.placeTitleFa, "${pin.placeTitleFa}\n${pin.mapsUrl}"))
  Toast.makeText(context, "لینک گوگل مپ کپی شد", Toast.LENGTH_SHORT).show()
}

@Composable
fun GoogleMapsLocationCard(
  pin: GoogleMapPin,
  accentColor: Color = IndustrialCyan,
  compact: Boolean = false,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current

  Elevated3DBevelCard(
    accentColor = accentColor,
    contentPadding = PaddingValues(if (compact) 12.dp else 14.dp),
    modifier = modifier.fillMaxWidth().testTag("google_maps_location_card"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Surface(
        shape = RoundedCornerShape(12.dp),
        color = EmeraldEco.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, EmeraldEco.copy(alpha = 0.45f)),
        modifier = Modifier.size(42.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = Icons.Rounded.Map,
            contentDescription = "موقعیت گوگل مپ",
            tint = EmeraldEco,
            modifier = Modifier.size(22.dp),
          )
        }
      }

      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = pin.placeTitleFa,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = pin.addressFa,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
          text = "مختصات نقشه: ${pin.coordinatesLabel}",
          style = MaterialTheme.typography.labelSmall,
          fontWeight = FontWeight.SemiBold,
          color = accentColor,
        )
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Button(
        onClick = { openGoogleMapPin(context, pin) },
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = EmeraldEco, contentColor = Color.White),
        modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("open_google_maps_btn"),
      ) {
        Icon(imageVector = Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(6.dp))
        Text("باز کردن در گوگل مپ", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
      }

      Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
      ) {
        IconButton(
          onClick = { copyGoogleMapLink(context, pin) },
          modifier = Modifier.minimumInteractiveComponentSize().testTag("copy_google_maps_btn"),
        ) {
          Icon(
            imageVector = Icons.Rounded.ContentCopy,
            contentDescription = "کپی لینک گوگل مپ",
            tint = MaterialTheme.colorScheme.onSurface,
          )
        }
      }
    }
  }
}
