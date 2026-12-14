package com.example.data

import android.content.Context
import android.util.Log
import com.example.util.ConnectedDeviceRecord
import com.example.util.DeviceTelemetryHelper
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.Query
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private const val TAG = "ConnectedDevicesRepo"

object ConnectedDevicesRepository {

  private val jsonCodec =
    Json {
      ignoreUnknownKeys = true
      encodeDefaults = true
    }

  fun decodeList(rawJson: String): List<ConnectedDeviceRecord> {
    if (rawJson.isBlank()) return emptyList()
    return runCatching { jsonCodec.decodeFromString<List<ConnectedDeviceRecord>>(rawJson) }
      .getOrDefault(emptyList())
  }

  fun encodeList(devices: List<ConnectedDeviceRecord>): String =
    runCatching { jsonCodec.encodeToString(devices) }.getOrDefault("[]")

  fun mergeDevices(
    localCached: List<ConnectedDeviceRecord>,
    cloudDevices: List<ConnectedDeviceRecord>,
    currentDevice: ConnectedDeviceRecord,
    activeAccountKey: String,
  ): List<ConnectedDeviceRecord> {
    val byId = linkedMapOf<String, ConnectedDeviceRecord>()

    val normalizedKey = activeAccountKey.ifBlank { "guest" }
    localCached
      .filter { it.accountKey == normalizedKey || it.deviceId == currentDevice.deviceId }
      .forEach { byId[it.deviceId] = it }

    cloudDevices.forEach { cloud ->
      val prev = byId[cloud.deviceId]
      if (prev == null || cloud.lastSeenMillis >= prev.lastSeenMillis) {
        byId[cloud.deviceId] = cloud
      }
    }

    byId[currentDevice.deviceId] = currentDevice

    return byId.values.sortedWith(
      compareByDescending<ConnectedDeviceRecord> { it.deviceId == currentDevice.deviceId }
        .thenByDescending { it.lastSeenMillis },
    )
  }

  suspend fun syncCurrentDeviceWithCloud(
    context: Context,
    device: ConnectedDeviceRecord,
  ): Result<List<ConnectedDeviceRecord>> {
    val user = FirebaseSyncRepository.currentUser()
      ?: return Result.success(listOf(device))
    return try {
      val colRef =
        FirebaseSyncRepository.firestore(context)
          .collection("users")
          .document(user.uid)
          .collection("connectedDevices")
      val docRef = colRef.document(device.deviceId)
      val existingSnap = docRef.get().await()

      val payload =
        mutableMapOf<String, Any?>(
          "deviceId" to device.deviceId.take(64),
          "accountKey" to device.accountKey.take(32),
          "accountLabel" to device.accountLabel.take(80),
          "deviceFullName" to device.deviceFullName.take(80),
          "brandName" to device.brandName.take(40),
          "deviceImageUrl" to device.deviceImageUrl.take(400),
          "appVersion" to device.appVersion.take(40),
          "serialNumber" to device.serialNumber.take(64),
          "modelName" to device.modelName.take(64),
          "androidVersion" to device.androidVersion.take(64),
          "deviceLocation" to device.deviceLocation.take(120),
          "deviceIp" to device.deviceIp.take(80),
          "simNetwork" to device.simNetwork.take(80),
          "lastSeenMillis" to device.lastSeenMillis,
          "updatedAt" to FieldValue.serverTimestamp(),
        )

      if (existingSnap.exists()) {
        docRef.update(payload.filterValues { it != null }).await()
      } else {
        payload["userId"] = user.uid
        payload["createdAt"] = FieldValue.serverTimestamp()
        docRef.set(payload.filterValues { it != null }).await()
      }

      val snap =
        colRef.orderBy("lastSeenMillis", Query.Direction.DESCENDING).limit(20).get().await()
      val cloudList =
        snap.documents.mapNotNull { doc ->
          val id = doc.getString("deviceId") ?: doc.id
          val fullName = doc.getString("deviceFullName") ?: return@mapNotNull null
          ConnectedDeviceRecord(
            deviceId = id,
            accountKey = doc.getString("accountKey").orEmpty().ifBlank { device.accountKey },
            accountLabel = doc.getString("accountLabel").orEmpty().ifBlank { device.accountLabel },
            deviceFullName = fullName,
            brandName = doc.getString("brandName").orEmpty(),
            deviceImageUrl =
              doc.getString("deviceImageUrl").orEmpty().ifBlank {
                DeviceTelemetryHelper.resolveFallbackPhoneImageUrl(
                  fullName,
                  doc.getString("modelName").orEmpty(),
                )
              },
            appVersion = doc.getString("appVersion").orEmpty(),
            serialNumber = doc.getString("serialNumber").orEmpty(),
            modelName = doc.getString("modelName").orEmpty(),
            androidVersion = doc.getString("androidVersion").orEmpty(),
            deviceLocation = doc.getString("deviceLocation").orEmpty(),
            deviceIp = doc.getString("deviceIp").orEmpty(),
            simNetwork = doc.getString("simNetwork").orEmpty(),
            lastSeenMillis = doc.getLong("lastSeenMillis") ?: 0L,
          )
        }
      Result.success(cloudList)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Log.w(TAG, "Cloud connected devices sync skipped: ${e.localizedMessage}")
      val msg = FirebaseSyncRepository.handleFirestoreError(e, "syncConnectedDevices", "users/${user.uid}/connectedDevices")
      Result.failure(IllegalStateException(msg, e))
    }
  }

  suspend fun deleteCloudDevice(
    context: Context,
    deviceId: String,
  ): Result<Unit> {
    val user = FirebaseSyncRepository.currentUser() ?: return Result.success(Unit)
    return try {
      FirebaseSyncRepository.firestore(context)
        .collection("users")
        .document(user.uid)
        .collection("connectedDevices")
        .document(deviceId)
        .delete()
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      val msg = FirebaseSyncRepository.handleFirestoreError(e, "deleteCloudDevice", "users/${user.uid}/connectedDevices/$deviceId")
      Result.failure(IllegalStateException(msg, e))
    }
  }
}
