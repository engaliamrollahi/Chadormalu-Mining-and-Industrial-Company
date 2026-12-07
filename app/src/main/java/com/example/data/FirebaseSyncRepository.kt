package com.example.data

import android.app.Activity
import android.content.Context
import android.util.Base64
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.NoCredentialException
import com.example.R
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import org.json.JSONObject

private const val TAG = "FirebaseSyncRepository"

data class GoogleJwtProfile(
  val uid: String,
  val displayName: String,
  val email: String,
  val photoUrl: String,
)

/**
 * Auth-gated Cloud Sync & Jetpack Credential Manager Google Sign-In repository.
 * Strictly obeys zero-trust rules:
 * - Named Firestore database via R.string.firestore_database_id
 * - Google Credential Manager authentication only
 * - Zero unauthenticated Firestore queries/writes
 */
object FirebaseSyncRepository {

  fun firestore(context: Context): FirebaseFirestore =
    FirebaseFirestore.getInstance(context.getString(R.string.firestore_database_id))

  fun currentUser(): FirebaseUser? = Firebase.auth.currentUser

  fun extractProfileFromCurrentUser(): GoogleJwtProfile? {
    val u = currentUser() ?: return null
    return GoogleJwtProfile(
      uid = u.uid,
      displayName = u.displayName ?: "",
      email = u.email ?: "",
      photoUrl = u.photoUrl?.toString().orEmpty(),
    )
  }

  /**
   * Decodes Google ID Token JWT payload reliably for name, email, and avatar picture.
   */
  fun parseGoogleJwtPayload(idToken: String): Triple<String, String, String> =
    runCatching {
      val parts = idToken.split(".")
      if (parts.size < 2) return@runCatching Triple("", "", "")
      val decoded = Base64.decode(parts[1], Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
      val json = JSONObject(String(decoded, Charsets.UTF_8))
      Triple(
        json.optString("name", ""),
        json.optString("email", ""),
        json.optString("picture", ""),
      )
    }.getOrDefault(Triple("", "", ""))

  /**
   * Silent auto-sign-in attempt for returning authorized accounts only.
   * Fails silently if no authorized Google credential is present.
   */
  suspend fun attemptAutoSignIn(activity: Activity): Result<GoogleJwtProfile?> =
    runCatching {
      if (currentUser() != null) return@runCatching extractProfileFromCurrentUser()
      val clientId = activity.getString(R.string.default_web_client_id)
      val credentialManager = CredentialManager.create(activity)
      val googleIdOption =
        GetGoogleIdOption.Builder()
          .setFilterByAuthorizedAccounts(true)
          .setServerClientId(clientId)
          .setAutoSelectEnabled(true)
          .build()
      val request = GetCredentialRequest.Builder().addCredentialOption(googleIdOption).build()
      val response = credentialManager.getCredential(activity, request)
      handleGoogleCredentialResponse(response.credential)
    }.recoverCatching { e ->
      if (e is NoCredentialException || e is GetCredentialCancellationException) {
        null
      } else {
        Log.d(TAG, "Auto sign-in skipped: ${e.localizedMessage}")
        null
      }
    }

  /**
   * Interactive Google Sign-In sheet triggered explicitly from Profile UI button.
   */
  suspend fun signInWithGoogle(activity: Activity): Result<GoogleJwtProfile> =
    runCatching {
      val clientId = activity.getString(R.string.default_web_client_id)
      val credentialManager = CredentialManager.create(activity)
      val signInOption = GetSignInWithGoogleOption.Builder(clientId).build()
      val request = GetCredentialRequest.Builder().addCredentialOption(signInOption).build()
      val response = credentialManager.getCredential(activity, request)
      handleGoogleCredentialResponse(response.credential)
    }

  private suspend fun handleGoogleCredentialResponse(credential: androidx.credentials.Credential): GoogleJwtProfile {
    if (credential is CustomCredential &&
      credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
    ) {
      val googleCred = GoogleIdTokenCredential.createFrom(credential.data)
      val (jwtName, jwtEmail, jwtPic) = parseGoogleJwtPayload(googleCred.idToken)
      val firebaseCred = GoogleAuthProvider.getCredential(googleCred.idToken, null)
      val authResult = FirebaseAuth.getInstance().signInWithCredential(firebaseCred).await()
      val fbUser = authResult.user ?: error("ورود به Firebase انجام نشد")
      return GoogleJwtProfile(
        uid = fbUser.uid,
        displayName = jwtName.ifBlank { fbUser.displayName.orEmpty() },
        email = jwtEmail.ifBlank { fbUser.email.orEmpty() },
        photoUrl = jwtPic.ifBlank { fbUser.photoUrl?.toString().orEmpty() },
      )
    }
    error("نوع اعتبار دریافتی گوگل نامعتبر است.")
  }

  suspend fun signOut(context: Context) {
    withContext(NonCancellable) {
      Firebase.auth.signOut()
      runCatching {
        CredentialManager.create(context).clearCredentialState(ClearCredentialStateRequest())
      }
    }
  }

  suspend fun syncUserProfileToCloud(
    context: Context,
    prefs: UserPreferencesState,
  ): Result<Unit> {
    val user = currentUser() ?: return Result.failure(IllegalStateException("کاربر وارد حساب گوگل نشده است."))
    return try {
      val docRef = firestore(context).collection("users").document(user.uid)
      val existingSnap = docRef.get().await()

      val safeDisplayName = prefs.userName.trim().ifEmpty { "کاربر مهمان" }.take(60)
      val mutableFields =
        mutableMapOf<String, Any?>(
          "displayName" to safeDisplayName,
          "department" to prefs.userDepartment.take(80),
          "role" to prefs.userRole.take(80),
          "gender" to prefs.userGender.name,
          "jalaliBirthDate" to prefs.jalaliBirthDate.take(20),
          "computedAge" to prefs.computedAge.coerceIn(0, 120),
          "avatarType" to prefs.avatarCategory.name,
          "avatarId" to prefs.avatarId.ifBlank { "hero_act_01" }.take(64),
          "coins" to prefs.coins.coerceIn(0, 1_000_000),
          "energy" to prefs.energy.coerceIn(0, 15),
          "visitedCount" to prefs.visitedUnits.size.coerceIn(0, 50),
          "bookmarkedCount" to prefs.bookmarkedUnits.size.coerceIn(0, 50),
          "unlockedAchievements" to prefs.unlockedAchievements.take(100),
          "updatedAt" to FieldValue.serverTimestamp(),
        )

      if (existingSnap.exists()) {
        docRef.update(mutableFields.filterValues { it != null }).await()
      } else {
        mutableFields["userId"] = user.uid
        mutableFields["createdAt"] = FieldValue.serverTimestamp()
        docRef.set(mutableFields.filterValues { it != null }).await()
      }
      Result.success(Unit)
    } catch (e: Exception) {
      val msg = handleFirestoreError(e, "syncUserProfileToCloud", "users/${user.uid}")
      Result.failure(IllegalStateException(msg, e))
    }
  }

  suspend fun syncVisitedUnit(
    context: Context,
    unitId: String,
    isBookmarked: Boolean,
  ): Result<Unit> {
    val user = currentUser() ?: return Result.success(Unit)
    return try {
      val docRef =
        firestore(context)
          .collection("users")
          .document(user.uid)
          .collection("unitProgress")
          .document(unitId)
      val existingSnap = docRef.get().await()

      if (existingSnap.exists()) {
        val updates =
          mapOf(
            "visited" to true,
            "bookmarked" to isBookmarked,
            "masteryScore" to 100,
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        docRef.update(updates).await()
      } else {
        val createData =
          mapOf(
            "userId" to user.uid,
            "unitId" to unitId,
            "visited" to true,
            "bookmarked" to isBookmarked,
            "masteryScore" to 100,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        docRef.set(createData).await()
      }
      Result.success(Unit)
    } catch (e: Exception) {
      val msg = handleFirestoreError(e, "syncVisitedUnit", "users/${user.uid}/unitProgress/$unitId")
      Result.failure(IllegalStateException(msg, e))
    }
  }

  fun handleFirestoreError(error: Exception, operation: String, path: String): String {
    val code = (error as? FirebaseFirestoreException)?.code
    val authState = currentUser()?.uid ?: "unauthenticated"
    Log.e(TAG, "Firestore error during $operation at $path [code=$code, uid=$authState]", error)
    return when (code) {
      FirebaseFirestoreException.Code.PERMISSION_DENIED ->
        "دسترسی ابری مجاز نیست؛ لطفاً دوباره با حساب گوگل وارد شوید."
      FirebaseFirestoreException.Code.UNAVAILABLE,
      FirebaseFirestoreException.Code.DEADLINE_EXCEEDED ->
        "ارتباط با سرور ابری موقتاً در دسترس نیست. لطفاً اتصال اینترنت را بررسی کنید."
      else -> error.localizedMessage ?: "خطای ناشناخته در همگام‌سازی ابری."
    }
  }
}
