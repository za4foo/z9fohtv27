package com.example.data

import android.content.Context
import com.example.R
import com.example.model.StreamServerJsonCodec
import com.example.model.StreamServerOption
import com.example.model.VodItem
import com.example.model.VodType
import com.example.model.normalizeHttpUrlInput
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class VodRepository(private val db: FirebaseFirestore) {

  constructor(context: Context) : this(
    FirebaseFirestore.getInstance(
      context.applicationContext.getString(R.string.firestore_database_id)
    )
  )

  private val auth = Firebase.auth

  private fun requireUserId(): String {
    return auth.currentUser?.uid
      ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
  }

  fun observeVodItems(isAdmin: Boolean): Flow<List<VodItem>> = flow {
    val uid = auth.currentUser?.uid
    if (isAdmin && uid.isNullOrBlank()) {
      emit(emptyList())
      return@flow
    }
    val query =
      if (isAdmin) {
        db.collection("vod")
      } else {
        db.collection("vod").whereEqualTo("status", "published")
      }
    emitAll(
      query
        .snapshots()
        .map { snapshot ->
          val list =
            snapshot.documents.mapNotNull { doc ->
              doc.toObject(
                FirestoreVodItem::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
              )?.toVodItem()
            }
          if (isAdmin) list else list.filter { it.status == "published" }
        }
        .catch { error ->
          val firestoreError =
            generateSequence(error) { it.cause }
              .filterIsInstance<FirebaseFirestoreException>()
              .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val exceptionToLog = firestoreError ?: (error as? Exception)
          if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, OperationType.LIST, "vod")
          }
          throw error
        }
    )
  }

  suspend fun addVodItem(
    title: String,
    titleKu: String,
    mediaType: VodType,
    genre: String,
    streamUrl: String,
    posterUrl: String?,
    year: String,
    durationOrSeasons: String,
    description: String,
    qualityBadge: String,
    accentColorHex: Long,
    status: String,
    backupServers: List<StreamServerOption> = emptyList(),
  ): Result<String> {
    var docPath = "vod"
    return try {
      val uid = requireUserId()
      val cleanTitle = title.trim()
      val cleanTitleKu = titleKu.trim().ifEmpty { cleanTitle }
      val cleanGenre = genre.trim().ifEmpty { mediaType.labelBadini }
      val cleanUrl = normalizeHttpUrlInput(streamUrl)
      val cleanPoster = posterUrl?.let { normalizeHttpUrlInput(it) }?.takeIf { it.isNotEmpty() }
      val cleanYear = year.trim().ifEmpty { "2025" }
      val cleanDuration = durationOrSeasons.trim()
      val cleanDesc = description.trim()
      val cleanQuality = qualityBadge.trim().ifEmpty { "FHD" }

      require(cleanTitle.length in 1..100) { "Title must be 1..100 characters" }
      require(cleanTitleKu.length in 1..100) { "Kurdish title must be 1..100 characters" }
      require(cleanGenre.length in 1..60) { "Genre must be 1..60 characters" }
      require(VodFirestorePayloads.isValidHttpUrl(cleanUrl)) {
        "Stream URL must start with http:// or https://"
      }
      if (cleanPoster != null) {
        require(VodFirestorePayloads.isValidHttpUrl(cleanPoster)) {
          "Poster URL must start with http:// or https://"
        }
      }
      val encodedServers = StreamServerJsonCodec.encode(backupServers)
      require(encodedServers.length <= 6000) { "Too many backup servers (max 6000 chars)" }
      require(cleanYear.length in 1..16) { "Year must be 1..16 characters" }
      require(cleanDuration.length <= 50) { "Duration/seasons must be at most 50 characters" }
      require(cleanDesc.length <= 300) { "Description must be at most 300 characters" }
      require(cleanQuality.length in 1..16) { "Quality badge must be 1..16 characters" }

      val docRef = db.collection("vod").document()
      docPath = docRef.path
      val payload =
        VodFirestorePayloads.toCreateMap(
          title = cleanTitle,
          titleKu = cleanTitleKu,
          mediaType = mediaType,
          genre = cleanGenre,
          streamUrl = cleanUrl,
          posterUrl = cleanPoster,
          year = cleanYear,
          durationOrSeasons = cleanDuration,
          description = cleanDesc,
          qualityBadge = cleanQuality,
          accentColorHex = accentColorHex,
          status = status,
          createdBy = uid,
          backupServers = backupServers,
        )
      docRef.set(payload).await()
      Result.success(docRef.id)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun updateVodItem(
    vodId: String,
    title: String,
    titleKu: String,
    mediaType: VodType,
    genre: String,
    streamUrl: String,
    posterUrl: String?,
    year: String,
    durationOrSeasons: String,
    description: String,
    qualityBadge: String,
    accentColorHex: Long,
    status: String,
    backupServers: List<StreamServerOption> = emptyList(),
  ): Result<Unit> {
    var docPath = "vod/$vodId"
    return try {
      requireUserId()
      require(VodFirestorePayloads.isValidVodId(vodId)) { "Invalid VOD ID" }

      val cleanTitle = title.trim()
      val cleanTitleKu = titleKu.trim().ifEmpty { cleanTitle }
      val cleanGenre = genre.trim().ifEmpty { mediaType.labelBadini }
      val cleanUrl = normalizeHttpUrlInput(streamUrl)
      val cleanPoster = posterUrl?.let { normalizeHttpUrlInput(it) }?.takeIf { it.isNotEmpty() }
      val cleanYear = year.trim().ifEmpty { "2025" }
      val cleanDuration = durationOrSeasons.trim()
      val cleanDesc = description.trim()
      val cleanQuality = qualityBadge.trim().ifEmpty { "FHD" }

      require(cleanTitle.length in 1..100) { "Title must be 1..100 characters" }
      require(cleanTitleKu.length in 1..100) { "Kurdish title must be 1..100 characters" }
      require(cleanGenre.length in 1..60) { "Genre must be 1..60 characters" }
      require(VodFirestorePayloads.isValidHttpUrl(cleanUrl)) {
        "Stream URL must start with http:// or https://"
      }
      if (cleanPoster != null) {
        require(VodFirestorePayloads.isValidHttpUrl(cleanPoster)) {
          "Poster URL must start with http:// or https://"
        }
      }
      val encodedServers = StreamServerJsonCodec.encode(backupServers)
      require(encodedServers.length <= 6000) { "Too many backup servers (max 6000 chars)" }
      require(cleanYear.length in 1..16) { "Year must be 1..16 characters" }
      require(cleanDuration.length <= 50) { "Duration/seasons must be at most 50 characters" }
      require(cleanDesc.length <= 300) { "Description must be at most 300 characters" }
      require(cleanQuality.length in 1..16) { "Quality badge must be 1..16 characters" }

      val docRef = db.collection("vod").document(vodId)
      docPath = docRef.path
      val updates =
        VodFirestorePayloads.toUpdateMap(
          title = cleanTitle,
          titleKu = cleanTitleKu,
          mediaType = mediaType,
          genre = cleanGenre,
          streamUrl = cleanUrl,
          posterUrl = cleanPoster,
          year = cleanYear,
          durationOrSeasons = cleanDuration,
          description = cleanDesc,
          qualityBadge = cleanQuality,
          accentColorHex = accentColorHex,
          status = status,
          backupServers = backupServers,
        )
      docRef.update(updates).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun toggleVodStatus(vodId: String, currentStatus: String): Result<Unit> {
    var docPath = "vod/$vodId"
    return try {
      requireUserId()
      require(VodFirestorePayloads.isValidVodId(vodId)) { "Invalid VOD ID" }
      val nextStatus = if (currentStatus == "published") "hidden" else "published"
      val docRef = db.collection("vod").document(vodId)
      docPath = docRef.path
      docRef
        .update(
          mapOf(
            "status" to nextStatus,
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        )
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun deleteVodItem(vodId: String): Result<Unit> {
    var docPath = "vod/$vodId"
    return try {
      requireUserId()
      require(VodFirestorePayloads.isValidVodId(vodId)) { "Invalid VOD ID" }
      val docRef = db.collection("vod").document(vodId)
      docPath = docRef.path
      docRef.delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, docPath)
      Result.failure(e)
    }
  }
}
