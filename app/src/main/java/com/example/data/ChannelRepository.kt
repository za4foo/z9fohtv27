package com.example.data

import android.content.Context
import com.example.R
import com.example.model.ChannelCategory
import com.example.model.StreamServerJsonCodec
import com.example.model.StreamServerOption
import com.example.model.TvChannel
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

class ChannelRepository(private val db: FirebaseFirestore) {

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

  fun observeChannels(isAdmin: Boolean): Flow<List<TvChannel>> = flow {
    val uid = auth.currentUser?.uid
    if (isAdmin && uid.isNullOrBlank()) {
      emit(emptyList())
      return@flow
    }
    val query =
      if (isAdmin) {
        db.collection("channels")
      } else {
        db.collection("channels").whereEqualTo("status", "published")
      }
    emitAll(
      query
        .snapshots()
        .map { snapshot ->
          val list =
            snapshot.documents.mapNotNull { doc ->
              doc.toObject(
                FirestoreChannel::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
              )?.toTvChannel()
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
            handleFirestoreError(exceptionToLog, OperationType.LIST, "channels")
          }
          throw error
        }
    )
  }

  fun observeFavoriteIds(userId: String): Flow<Set<String>> = flow {
    val uid = auth.currentUser?.uid
    if (uid.isNullOrBlank() || uid == "guest_user" || uid != userId) {
      emit(emptySet())
      return@flow
    }
    val path = "users/$uid/favorites"
    emitAll(
      db.collection("users")
        .document(uid)
        .collection("favorites")
        .snapshots()
        .map { snapshot ->
          snapshot.documents.mapNotNull { doc ->
            doc.toObject(
              FirestoreFavorite::class.java,
              DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
            )?.channelId?.takeIf { it.isNotBlank() } ?: doc.id
          }.toSet()
        }
        .catch { error ->
          val firestoreError =
            generateSequence(error) { it.cause }
              .filterIsInstance<FirebaseFirestoreException>()
              .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val exceptionToLog = firestoreError ?: (error as? Exception)
          if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, OperationType.LIST, path)
          }
          throw error
        }
    )
  }

  suspend fun toggleFavorite(
    channelId: String,
    currentlyFavorite: Boolean,
  ): Result<Unit> {
    val uid = auth.currentUser?.uid
    if (uid.isNullOrBlank() || uid == "guest_user") {
      return Result.failure(IllegalStateException("Please sign in with Google to save favorites"))
    }
    var docPath = "users/$uid/favorites/$channelId"
    return try {
      val authedUid = requireUserId()
      require(ChannelFirestorePayloads.isValidChannelId(channelId)) {
        "Invalid channel ID"
      }
      val docRef =
        db.collection("users")
          .document(authedUid)
          .collection("favorites")
          .document(channelId)
      docPath = docRef.path
      if (currentlyFavorite) {
        docRef.delete().await()
      } else {
        docRef
          .set(
            mapOf(
              "userId" to authedUid,
              "channelId" to channelId,
              "createdAt" to FieldValue.serverTimestamp(),
            )
          )
          .await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      val op = if (currentlyFavorite) OperationType.DELETE else OperationType.CREATE
      handleFirestoreError(e, op, docPath)
      Result.failure(e)
    }
  }

  suspend fun addChannel(
    name: String,
    nameKu: String,
    category: ChannelCategory,
    streamUrl: String,
    logoUrl: String?,
    qualityBadge: String,
    tagline: String,
    accentColorHex: Long,
    status: String,
    backupServers: List<StreamServerOption> = emptyList(),
    customPackageId: String? = null,
  ): Result<String> {
    var docPath = "channels"
    return try {
      val uid = requireUserId()
      val cleanName = name.trim()
      val cleanNameKu = nameKu.trim().ifEmpty { cleanName }
      val cleanUrl = normalizeHttpUrlInput(streamUrl)
      val cleanLogo = logoUrl?.let { normalizeHttpUrlInput(it) }?.takeIf { it.isNotEmpty() }
      val cleanQuality = qualityBadge.trim().ifEmpty { "FHD" }
      val cleanTagline = tagline.trim()
      val cleanCustomPkgId = customPackageId?.trim()?.takeIf { it.isNotEmpty() }

      require(cleanName.length in 1..80) { "Channel name must be 1..80 characters" }
      require(cleanNameKu.length in 1..80) { "Kurdish name must be 1..80 characters" }
      require(ChannelFirestorePayloads.isValidHttpUrl(cleanUrl)) {
        "Stream URL must start with http:// or https://"
      }
      if (cleanLogo != null) {
        require(ChannelFirestorePayloads.isValidHttpUrl(cleanLogo)) {
          "Logo URL must start with http:// or https://"
        }
      }
      if (cleanCustomPkgId != null) {
        require(CustomPackageFirestorePayloads.isValidId(cleanCustomPkgId)) {
          "Invalid custom package ID"
        }
      }
      val encodedServers = StreamServerJsonCodec.encode(backupServers)
      require(encodedServers.length <= 6000) { "Too many backup servers (max 6000 chars)" }
      require(cleanQuality.length in 1..16) { "Quality badge must be 1..16 characters" }
      require(cleanTagline.length <= 120) { "Tagline must be at most 120 characters" }

      val docRef = db.collection("channels").document()
      docPath = docRef.path
      val payload =
        ChannelFirestorePayloads.toCreateMap(
          name = cleanName,
          nameKu = cleanNameKu,
          category = category,
          streamUrl = cleanUrl,
          logoUrl = cleanLogo,
          qualityBadge = cleanQuality,
          tagline = cleanTagline,
          accentColorHex = accentColorHex,
          status = status,
          createdBy = uid,
          backupServers = backupServers,
          customPackageId = cleanCustomPkgId,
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

  suspend fun upsertChannel(
    channelId: String?,
    name: String,
    nameKu: String,
    category: ChannelCategory,
    streamUrl: String,
    logoUrl: String?,
    qualityBadge: String,
    tagline: String,
    accentColorHex: Long,
    status: String,
    backupServers: List<StreamServerOption> = emptyList(),
    customPackageId: String? = null,
    knownExists: Boolean? = null,
  ): Result<Unit> {
    if (channelId.isNullOrBlank()) {
      return addChannel(
        name = name,
        nameKu = nameKu,
        category = category,
        streamUrl = streamUrl,
        logoUrl = logoUrl,
        qualityBadge = qualityBadge,
        tagline = tagline,
        accentColorHex = accentColorHex,
        status = status,
        backupServers = backupServers,
        customPackageId = customPackageId,
      ).map { }
    }
    var docPath = "channels/$channelId"
    return try {
      val uid = requireUserId()
      require(ChannelFirestorePayloads.isValidChannelId(channelId)) {
        "Invalid channel ID"
      }
      val cleanName = name.trim()
      val cleanNameKu = nameKu.trim().ifEmpty { cleanName }
      val cleanUrl = normalizeHttpUrlInput(streamUrl)
      val cleanLogo = logoUrl?.let { normalizeHttpUrlInput(it) }?.takeIf { it.isNotEmpty() }
      val cleanQuality = qualityBadge.trim().ifEmpty { "FHD" }
      val cleanTagline = tagline.trim()
      val cleanCustomPkgId = customPackageId?.trim()?.takeIf { it.isNotEmpty() }

      require(cleanName.length in 1..80) { "Channel name must be 1..80 characters" }
      require(cleanNameKu.length in 1..80) { "Kurdish name must be 1..80 characters" }
      require(ChannelFirestorePayloads.isValidHttpUrl(cleanUrl)) {
        "Stream URL must start with http:// or https://"
      }
      if (cleanLogo != null) {
        require(ChannelFirestorePayloads.isValidHttpUrl(cleanLogo)) {
          "Logo URL must start with http:// or https://"
        }
      }
      if (cleanCustomPkgId != null) {
        require(CustomPackageFirestorePayloads.isValidId(cleanCustomPkgId)) {
          "Invalid custom package ID"
        }
      }
      val encodedServers = StreamServerJsonCodec.encode(backupServers)
      require(encodedServers.length <= 6000) { "Too many backup servers (max 6000 chars)" }
      require(cleanQuality.length in 1..16) { "Quality badge must be 1..16 characters" }
      require(cleanTagline.length <= 120) { "Tagline must be at most 120 characters" }

      val docRef = db.collection("channels").document(channelId)
      docPath = docRef.path
      val updates =
        ChannelFirestorePayloads.toUpdateMap(
          name = cleanName,
          nameKu = cleanNameKu,
          category = category,
          streamUrl = cleanUrl,
          logoUrl = cleanLogo,
          qualityBadge = cleanQuality,
          tagline = cleanTagline,
          accentColorHex = accentColorHex,
          status = status,
          backupServers = backupServers,
          customPackageId = cleanCustomPkgId,
        )
      val createPayload =
        ChannelFirestorePayloads.toCreateMap(
          name = cleanName,
          nameKu = cleanNameKu,
          category = category,
          streamUrl = cleanUrl,
          logoUrl = cleanLogo,
          qualityBadge = cleanQuality,
          tagline = cleanTagline,
          accentColorHex = accentColorHex,
          status = status,
          createdBy = uid,
          backupServers = backupServers,
          customPackageId = cleanCustomPkgId,
        )
      val exists = knownExists ?: docRef.get().await().exists()
      if (exists) {
        try {
          docRef.update(updates).await()
        } catch (e: FirebaseFirestoreException) {
          if (e.code == FirebaseFirestoreException.Code.NOT_FOUND) docRef.set(createPayload).await() else throw e
        }
      } else {
        try {
          docRef.set(createPayload).await()
        } catch (e: FirebaseFirestoreException) {
          if (
            e.code == FirebaseFirestoreException.Code.ALREADY_EXISTS ||
              e.code == FirebaseFirestoreException.Code.PERMISSION_DENIED
          ) {
            docRef.update(updates).await()
          } else {
            throw e
          }
        }
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun setChannelCustomPackage(
    channel: TvChannel,
    customPackageId: String?,
    knownExists: Boolean? = null,
  ): Result<Unit> {
    val channelId = channel.id
    val cleanPkgId = customPackageId?.trim()?.takeIf { it.isNotEmpty() }
    var docPath = "channels/$channelId"
    return try {
      val uid = requireUserId()
      require(ChannelFirestorePayloads.isValidChannelId(channelId)) { "Invalid channel ID" }
      if (cleanPkgId != null) {
        require(CustomPackageFirestorePayloads.isValidId(cleanPkgId)) { "Invalid custom package ID" }
      }
      val docRef = db.collection("channels").document(channelId)
      docPath = docRef.path
      val updates =
        mapOf(
          "customPackageId" to (cleanPkgId ?: FieldValue.delete()),
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      val createPayload =
        ChannelFirestorePayloads.toCreateMap(
          name = channel.name.take(80),
          nameKu = channel.nameKu.ifBlank { channel.name }.take(80),
          category = channel.category,
          streamUrl = normalizeHttpUrlInput(channel.streamUrl),
          logoUrl = channel.logoUrl?.let { normalizeHttpUrlInput(it) },
          qualityBadge = channel.qualityBadge.ifBlank { "FHD" }.take(16),
          tagline = channel.tagline.take(120),
          accentColorHex = channel.accentColorHex,
          status = channel.status,
          createdBy = uid,
          backupServers = channel.backupServers,
          customPackageId = cleanPkgId,
        )
      val exists = knownExists ?: docRef.get().await().exists()
      if (exists) {
        try {
          docRef.update(updates).await()
        } catch (e: FirebaseFirestoreException) {
          if (e.code == FirebaseFirestoreException.Code.NOT_FOUND) docRef.set(createPayload).await() else throw e
        }
      } else {
        try {
          docRef.set(createPayload).await()
        } catch (e: FirebaseFirestoreException) {
          if (
            e.code == FirebaseFirestoreException.Code.ALREADY_EXISTS ||
              e.code == FirebaseFirestoreException.Code.PERMISSION_DENIED
          ) {
            docRef.update(updates).await()
          } else {
            throw e
          }
        }
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun setChannelCategory(
    channel: TvChannel,
    category: ChannelCategory,
    clearCustomPackageId: Boolean = false,
    knownExists: Boolean? = null,
  ): Result<Unit> {
    val channelId = channel.id
    val normalizedCategory = ChannelFirestorePayloads.normalizeCategory(category)
    val nextCustomPkg = if (clearCustomPackageId) null else channel.customPackageId?.trim()?.takeIf { it.isNotEmpty() }
    var docPath = "channels/$channelId"
    return try {
      val uid = requireUserId()
      require(ChannelFirestorePayloads.isValidChannelId(channelId)) { "Invalid channel ID" }
      val docRef = db.collection("channels").document(channelId)
      docPath = docRef.path
      val updates =
        mutableMapOf<String, Any>(
          "category" to normalizedCategory.name,
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      if (clearCustomPackageId) {
        updates["customPackageId"] = FieldValue.delete()
      }
      val createPayload =
        ChannelFirestorePayloads.toCreateMap(
          name = channel.name.take(80),
          nameKu = channel.nameKu.ifBlank { channel.name }.take(80),
          category = normalizedCategory,
          streamUrl = normalizeHttpUrlInput(channel.streamUrl),
          logoUrl = channel.logoUrl?.let { normalizeHttpUrlInput(it) },
          qualityBadge = channel.qualityBadge.ifBlank { "FHD" }.take(16),
          tagline = channel.tagline.take(120),
          accentColorHex = channel.accentColorHex,
          status = channel.status,
          createdBy = uid,
          backupServers = channel.backupServers,
          customPackageId = nextCustomPkg,
        )
      val exists = knownExists ?: docRef.get().await().exists()
      if (exists) {
        try {
          docRef.update(updates).await()
        } catch (e: FirebaseFirestoreException) {
          if (e.code == FirebaseFirestoreException.Code.NOT_FOUND) docRef.set(createPayload).await() else throw e
        }
      } else {
        try {
          docRef.set(createPayload).await()
        } catch (e: FirebaseFirestoreException) {
          if (
            e.code == FirebaseFirestoreException.Code.ALREADY_EXISTS ||
              e.code == FirebaseFirestoreException.Code.PERMISSION_DENIED
          ) {
            docRef.update(updates).await()
          } else {
            throw e
          }
        }
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun toggleChannelStatus(
    channel: TvChannel,
    knownExists: Boolean? = null,
  ): Result<Unit> {
    val channelId = channel.id
    var docPath = "channels/$channelId"
    return try {
      val uid = requireUserId()
      require(ChannelFirestorePayloads.isValidChannelId(channelId)) { "Invalid channel ID" }
      val nextStatus = if (channel.status == "published") "hidden" else "published"
      val docRef = db.collection("channels").document(channelId)
      docPath = docRef.path
      val updates =
        mapOf(
          "status" to nextStatus,
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      val createPayload =
        ChannelFirestorePayloads.toCreateMap(
          name = channel.name.take(80),
          nameKu = channel.nameKu.ifBlank { channel.name }.take(80),
          category = channel.category,
          streamUrl = normalizeHttpUrlInput(channel.streamUrl),
          logoUrl = channel.logoUrl?.let { normalizeHttpUrlInput(it) },
          qualityBadge = channel.qualityBadge.ifBlank { "FHD" }.take(16),
          tagline = channel.tagline.take(120),
          accentColorHex = channel.accentColorHex,
          status = nextStatus,
          createdBy = uid,
          backupServers = channel.backupServers,
          customPackageId = channel.customPackageId,
        )
      val exists = knownExists ?: docRef.get().await().exists()
      if (exists) {
        try {
          docRef.update(updates).await()
        } catch (e: FirebaseFirestoreException) {
          if (e.code == FirebaseFirestoreException.Code.NOT_FOUND) docRef.set(createPayload).await() else throw e
        }
      } else {
        try {
          docRef.set(createPayload).await()
        } catch (e: FirebaseFirestoreException) {
          if (
            e.code == FirebaseFirestoreException.Code.ALREADY_EXISTS ||
              e.code == FirebaseFirestoreException.Code.PERMISSION_DENIED
          ) {
            docRef.update(updates).await()
          } else {
            throw e
          }
        }
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun deleteChannel(channelId: String): Result<Unit> {
    var docPath = "channels/$channelId"
    return try {
      requireUserId()
      require(ChannelFirestorePayloads.isValidChannelId(channelId)) { "Invalid channel ID" }
      val docRef = db.collection("channels").document(channelId)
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

  suspend fun batchAddChannels(
    entries: List<M3uParsedChannel>,
    category: ChannelCategory,
    customPackageId: String? = null,
    accentColorHex: Long = 0xFFE50914L,
  ): Result<Int> {
    val docPath = "channels"
    return try {
      val uid = requireUserId()
      val cleanPkgId = customPackageId?.trim()?.takeIf { it.isNotEmpty() }
      if (cleanPkgId != null) {
        require(CustomPackageFirestorePayloads.isValidId(cleanPkgId)) {
          "Invalid custom package ID"
        }
      }
      val validEntries =
        entries
          .filter { it.selected }
          .mapNotNull { entry ->
            val cleanName = entry.name.trim().take(80)
            val cleanUrl = normalizeHttpUrlInput(entry.streamUrl)
            if (cleanName.isEmpty() || !ChannelFirestorePayloads.isValidHttpUrl(cleanUrl)) {
              null
            } else {
              val cleanLogo =
                entry.logoUrl
                  ?.let { normalizeHttpUrlInput(it) }
                  ?.takeIf { ChannelFirestorePayloads.isValidHttpUrl(it) }
              val cleanQuality = entry.qualityBadge.trim().ifEmpty { "FHD" }.take(16)
              val cleanTagline = entry.groupTitle.trim().take(120)
              entry.copy(
                name = cleanName,
                streamUrl = cleanUrl,
                logoUrl = cleanLogo,
                qualityBadge = cleanQuality,
                groupTitle = cleanTagline,
              )
            }
          }
      require(validEntries.isNotEmpty()) { "No valid selected channels to import" }

      var importedCount = 0
      validEntries.chunked(350).forEach { chunk ->
        val batch = db.batch()
        chunk.forEach { item ->
          val docRef = db.collection("channels").document()
          val payload =
            ChannelFirestorePayloads.toCreateMap(
              name = item.name,
              nameKu = item.name,
              category = category,
              streamUrl = item.streamUrl,
              logoUrl = item.logoUrl,
              qualityBadge = item.qualityBadge,
              tagline = item.groupTitle,
              accentColorHex = accentColorHex,
              status = "published",
              createdBy = uid,
              backupServers = emptyList(),
              customPackageId = cleanPkgId,
            )
          batch.set(docRef, payload)
          importedCount++
        }
        batch.commit().await()
      }
      Result.success(importedCount)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, docPath)
      Result.failure(e)
    }
  }
}
