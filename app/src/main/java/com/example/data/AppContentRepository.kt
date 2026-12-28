package com.example.data

import com.example.model.AppHomeConfig
import com.example.model.AppIconsConfig
import com.example.model.AppNotificationConfig
import com.example.model.AppUpdateConfig
import com.example.model.PromoSlide
import com.example.model.SocialAccountsConfig
import com.example.model.TvProgram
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

class AppContentRepository(private val db: FirebaseFirestore) {

  private val auth = Firebase.auth

  private fun requireUserId(): String {
    return auth.currentUser?.uid
      ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
  }

  fun observeSlides(isAdmin: Boolean): Flow<List<PromoSlide>> = flow {
    val uid = auth.currentUser?.uid
    if (isAdmin && uid.isNullOrBlank()) {
      emit(emptyList())
      return@flow
    }
    val query =
      if (isAdmin) {
        db.collection("slides")
      } else {
        db.collection("slides").whereEqualTo("status", "published")
      }
    emitAll(
      query
        .snapshots()
        .map { snapshot ->
          val list =
            snapshot.documents
              .mapNotNull { doc ->
                doc.toObject(
                  FirestorePromoSlide::class.java,
                  DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                )?.toPromoSlide()
              }
              .sortedBy { it.sortOrder }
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
            handleFirestoreError(exceptionToLog, OperationType.LIST, "slides")
          }
          throw error
        }
    )
  }

  suspend fun saveSlide(
    editingSlideId: String?,
    titleKu: String,
    subtitleKu: String,
    imageUrl: String,
    categoryTag: String,
    targetChannelId: String,
    sortOrder: Int,
    status: String,
  ): Result<Unit> {
    var docPath = "slides"
    return try {
      val uid = requireUserId()
      val cleanTitle = titleKu.trim()
      val cleanSubtitle = subtitleKu.trim()
      val cleanImage = normalizeHttpUrlInput(imageUrl)
      val cleanTag = categoryTag.trim().ifEmpty { "تایبەت • Featured" }
      val cleanTarget = targetChannelId.trim()
      val cleanOrder = sortOrder.coerceIn(0, 1000)

      require(cleanTitle.length in 1..120) { "Slide title must be 1..120 characters" }
      require(cleanSubtitle.length <= 200) { "Slide subtitle must be at most 200 characters" }
      require(PromoSlidePayloads.isValidHttpUrl(cleanImage)) {
        "Image URL must start with http:// or https://"
      }
      require(cleanTag.length in 1..60) { "Badge tag must be 1..60 characters" }
      require(PromoSlidePayloads.isValidId(cleanTarget)) { "Select a valid target channel" }

      val docRef =
        if (editingSlideId.isNullOrBlank()) {
          db.collection("slides").document()
        } else {
          require(PromoSlidePayloads.isValidId(editingSlideId)) { "Invalid slide ID" }
          db.collection("slides").document(editingSlideId)
        }
      docPath = docRef.path

      val exists = !editingSlideId.isNullOrBlank() && docRef.get().await().exists()
      if (exists) {
        docRef
          .update(
            PromoSlidePayloads.toUpdateMap(
              titleKu = cleanTitle,
              subtitleKu = cleanSubtitle,
              imageUrl = cleanImage,
              categoryTag = cleanTag,
              targetChannelId = cleanTarget,
              sortOrder = cleanOrder,
              status = status,
            )
          )
          .await()
      } else {
        docRef
          .set(
            PromoSlidePayloads.toCreateMap(
              titleKu = cleanTitle,
              subtitleKu = cleanSubtitle,
              imageUrl = cleanImage,
              categoryTag = cleanTag,
              targetChannelId = cleanTarget,
              sortOrder = cleanOrder,
              status = status,
              createdBy = uid,
            )
          )
          .await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, docPath)
      Result.failure(e)
    }
  }

  suspend fun toggleSlideStatus(slide: PromoSlide): Result<Unit> {
    var docPath = "slides/${slide.id}"
    return try {
      val uid = requireUserId()
      require(PromoSlidePayloads.isValidId(slide.id)) { "Invalid slide ID" }
      val nextStatus = if (slide.status == "published") "hidden" else "published"
      val docRef = db.collection("slides").document(slide.id)
      docPath = docRef.path
      if (docRef.get().await().exists()) {
        docRef
          .update(
            mapOf(
              "status" to nextStatus,
              "updatedAt" to FieldValue.serverTimestamp(),
            )
          )
          .await()
      } else {
        docRef
          .set(
            PromoSlidePayloads.toCreateMap(
              titleKu = slide.titleKu.take(120),
              subtitleKu = slide.subtitleKu.take(200),
              imageUrl = normalizeHttpUrlInput(slide.imageUrl),
              categoryTag = slide.categoryTag.ifBlank { "Featured" }.take(60),
              targetChannelId = slide.targetChannelId,
              sortOrder = slide.sortOrder,
              status = nextStatus,
              createdBy = uid,
            )
          )
          .await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun deleteSlide(slideId: String): Result<Unit> {
    var docPath = "slides/$slideId"
    return try {
      requireUserId()
      require(PromoSlidePayloads.isValidId(slideId)) { "Invalid slide ID" }
      val docRef = db.collection("slides").document(slideId)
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

  fun observeEpgPrograms(isAdmin: Boolean): Flow<List<TvProgram>> = flow {
    val uid = auth.currentUser?.uid
    if (isAdmin && uid.isNullOrBlank()) {
      emit(emptyList())
      return@flow
    }
    val query =
      if (isAdmin) {
        db.collection("epg_programs")
      } else {
        db.collection("epg_programs").whereEqualTo("status", "published")
      }
    emitAll(
      query
        .snapshots()
        .map { snapshot ->
          val list =
            snapshot.documents
              .mapNotNull { doc ->
                doc.toObject(
                  FirestoreEpgProgram::class.java,
                  DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                )?.toTvProgram()
              }
              .sortedBy { it.startTime }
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
            handleFirestoreError(exceptionToLog, OperationType.LIST, "epg_programs")
          }
          throw error
        }
    )
  }

  suspend fun saveEpgProgram(
    editingProgramId: String?,
    channelId: String,
    titleKu: String,
    titleEn: String,
    startTime: String,
    endTime: String,
    category: String,
    liveNow: Boolean,
    descriptionKu: String,
    descriptionEn: String,
    status: String,
  ): Result<Unit> {
    var docPath = "epg_programs"
    return try {
      val uid = requireUserId()
      val cleanChannelId = channelId.trim()
      val cleanTitleKu = titleKu.trim()
      val cleanTitleEn = titleEn.trim().ifEmpty { cleanTitleKu }
      val cleanStart = startTime.trim()
      val cleanEnd = endTime.trim()
      val cleanCategory = category.trim().ifEmpty { "گشتی • General" }
      val cleanDescKu = descriptionKu.trim()
      val cleanDescEn = descriptionEn.trim().ifEmpty { cleanDescKu }

      require(EpgProgramPayloads.isValidId(cleanChannelId)) { "Invalid channel ID" }
      require(cleanTitleKu.length in 1..120) { "Program title must be 1..120 characters" }
      require(cleanTitleEn.length <= 120) { "English title must be at most 120 characters" }
      require(cleanStart.length in 1..16 && cleanEnd.length in 1..16) {
        "Start and end times are required"
      }
      require(cleanCategory.length in 1..60) { "Category must be 1..60 characters" }
      require(cleanDescKu.length <= 300 && cleanDescEn.length <= 300) {
        "Description must be at most 300 characters"
      }

      val docRef =
        if (editingProgramId.isNullOrBlank()) {
          db.collection("epg_programs").document()
        } else {
          require(EpgProgramPayloads.isValidId(editingProgramId)) { "Invalid program ID" }
          db.collection("epg_programs").document(editingProgramId)
        }
      docPath = docRef.path

      val exists = !editingProgramId.isNullOrBlank() && docRef.get().await().exists()
      if (exists) {
        docRef
          .update(
            EpgProgramPayloads.toUpdateMap(
              channelId = cleanChannelId,
              titleKu = cleanTitleKu,
              titleEn = cleanTitleEn,
              startTime = cleanStart,
              endTime = cleanEnd,
              category = cleanCategory,
              liveNow = liveNow,
              descriptionKu = cleanDescKu,
              descriptionEn = cleanDescEn,
              status = status,
            )
          )
          .await()
      } else {
        docRef
          .set(
            EpgProgramPayloads.toCreateMap(
              channelId = cleanChannelId,
              titleKu = cleanTitleKu,
              titleEn = cleanTitleEn,
              startTime = cleanStart,
              endTime = cleanEnd,
              category = cleanCategory,
              liveNow = liveNow,
              descriptionKu = cleanDescKu,
              descriptionEn = cleanDescEn,
              status = status,
              createdBy = uid,
            )
          )
          .await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, docPath)
      Result.failure(e)
    }
  }

  suspend fun toggleEpgStatus(program: TvProgram): Result<Unit> {
    var docPath = "epg_programs/${program.id}"
    return try {
      requireUserId()
      require(EpgProgramPayloads.isValidId(program.id)) { "Invalid program ID" }
      val nextStatus = if (program.status == "published") "hidden" else "published"
      val docRef = db.collection("epg_programs").document(program.id)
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

  suspend fun deleteEpgProgram(programId: String): Result<Unit> {
    var docPath = "epg_programs/$programId"
    return try {
      requireUserId()
      require(EpgProgramPayloads.isValidId(programId)) { "Invalid program ID" }
      val docRef = db.collection("epg_programs").document(programId)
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

  fun observeAppHomeConfig(): Flow<AppHomeConfig> =
    db.collection("app_config")
      .document("global")
      .snapshots()
      .map { snapshot ->
        if (!snapshot.exists()) {
          AppHomeConfig()
        } else {
          snapshot
            .toObject(
              FirestoreAppHomeConfig::class.java,
              DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
            )
            ?.toAppHomeConfig() ?: AppHomeConfig()
        }
      }
      .catch { error ->
        val firestoreError =
          generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null) {
          handleFirestoreError(exceptionToLog, OperationType.GET, "app_config/global")
        }
        emit(AppHomeConfig())
      }

  suspend fun saveAppHomeConfig(config: AppHomeConfig): Result<Unit> {
    val docPath = "app_config/global"
    return try {
      val uid = requireUserId()
      val docRef = db.collection("app_config").document("global")
      val payload = AppHomeConfigPayloads.toMap(config = config, updatedBy = uid)
      if (docRef.get().await().exists()) {
        docRef.update(payload).await()
      } else {
        docRef.set(payload).await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, docPath)
      Result.failure(e)
    }
  }

  fun observeAppUpdateConfig(): Flow<AppUpdateConfig> =
    db.collection("app_config")
      .document("update")
      .snapshots()
      .map { snapshot ->
        if (!snapshot.exists()) {
          AppUpdateConfig()
        } else {
          snapshot
            .toObject(
              FirestoreAppUpdateConfig::class.java,
              DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
            )
            ?.toAppUpdateConfig() ?: AppUpdateConfig()
        }
      }
      .catch { error ->
        val firestoreError =
          generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null) {
          handleFirestoreError(exceptionToLog, OperationType.GET, "app_config/update")
        }
        emit(AppUpdateConfig())
      }

  suspend fun saveAppUpdateConfig(config: AppUpdateConfig): Result<Unit> {
    val docPath = "app_config/update"
    return try {
      val uid = requireUserId()
      val cleanUrl = normalizeHttpUrlInput(config.downloadUrl)
      if (config.enabled || cleanUrl.isNotEmpty()) {
        require(AppUpdateConfigPayloads.isValidDownloadUrl(cleanUrl)) {
          "Download URL must start with https:// or http://"
        }
      }
      require(config.latestVersionCode in 1..1_000_000) {
        "Version code must be between 1 and 1,000,000"
      }
      val docRef = db.collection("app_config").document("update")
      val payload = AppUpdateConfigPayloads.toMap(config = config, updatedBy = uid)
      if (docRef.get().await().exists()) {
        docRef.update(payload).await()
      } else {
        docRef.set(payload).await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, docPath)
      Result.failure(e)
    }
  }

  fun observeAppNotificationConfig(): Flow<AppNotificationConfig> =
    db.collection("app_config")
      .document("notification")
      .snapshots()
      .map { snapshot ->
        if (!snapshot.exists()) {
          AppNotificationConfig()
        } else {
          snapshot
            .toObject(
              FirestoreAppNotificationConfig::class.java,
              DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
            )
            ?.toAppNotificationConfig() ?: AppNotificationConfig()
        }
      }
      .catch { error ->
        val firestoreError =
          generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null) {
          handleFirestoreError(exceptionToLog, OperationType.GET, "app_config/notification")
        }
        emit(AppNotificationConfig())
      }

  suspend fun saveAppNotificationConfig(config: AppNotificationConfig): Result<Unit> {
    val docPath = "app_config/notification"
    return try {
      val uid = requireUserId()
      val cleanId = config.notificationId.trim()
      val cleanTitle = config.titleKu.trim()
      val cleanMessage = config.messageKu.trim()
      if (config.enabled) {
        require(AppNotificationConfigPayloads.isValidNotificationId(cleanId)) {
          "Invalid notification ID"
        }
        require(cleanTitle.length in 1..120) {
          "Notification title must be 1..120 characters"
        }
        require(cleanMessage.length in 1..600) {
          "Notification message must be 1..600 characters"
        }
      }
      val normalized =
        config.copy(
          notificationId = cleanId.take(64),
          titleKu = cleanTitle.take(120),
          messageKu = cleanMessage.take(600),
        )
      val docRef = db.collection("app_config").document("notification")
      val payload = AppNotificationConfigPayloads.toMap(config = normalized, updatedBy = uid)
      if (docRef.get().await().exists()) {
        docRef.update(payload).await()
      } else {
        docRef.set(payload).await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, docPath)
      Result.failure(e)
    }
  }

  fun observeSocialAccountsConfig(): Flow<SocialAccountsConfig> =
    db.collection("app_config")
      .document("social")
      .snapshots()
      .map { snapshot ->
        if (!snapshot.exists()) {
          SocialAccountsConfig()
        } else {
          snapshot
            .toObject(
              FirestoreSocialAccountsConfig::class.java,
              DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
            )
            ?.toSocialAccountsConfig() ?: SocialAccountsConfig()
        }
      }
      .catch { error ->
        val firestoreError =
          generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null) {
          handleFirestoreError(exceptionToLog, OperationType.GET, "app_config/social")
        }
        emit(SocialAccountsConfig())
      }

  suspend fun saveSocialAccountsConfig(config: SocialAccountsConfig): Result<Unit> {
    val docPath = "app_config/social"
    return try {
      val uid = requireUserId()
      val values =
        listOf(
          config.instagram,
          config.telegram,
          config.tiktok,
          config.youtube,
          config.facebook,
          config.snapchat,
          config.xTwitter,
          config.whatsappOrWebsite,
        )
      require(values.all { SocialAccountsConfigPayloads.isSafeValue(it) }) {
        "Invalid link or handle format"
      }
      val docRef = db.collection("app_config").document("social")
      val payload = SocialAccountsConfigPayloads.toMap(config = config, updatedBy = uid)
      if (docRef.get().await().exists()) {
        docRef.update(payload).await()
      } else {
        docRef.set(payload).await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, docPath)
      Result.failure(e)
    }
  }

  fun observeAppIconsConfig(): Flow<AppIconsConfig> =
    db.collection("app_config")
      .document("icons")
      .snapshots()
      .map { snapshot ->
        if (!snapshot.exists()) {
          AppIconsConfig()
        } else {
          snapshot
            .toObject(
              FirestoreAppIconsConfig::class.java,
              DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
            )
            ?.toAppIconsConfig() ?: AppIconsConfig()
        }
      }
      .catch { error ->
        val firestoreError =
          generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null) {
          handleFirestoreError(exceptionToLog, OperationType.GET, "app_config/icons")
        }
        emit(AppIconsConfig())
      }

  suspend fun saveAppIconsConfig(config: AppIconsConfig): Result<Unit> {
    val docPath = "app_config/icons"
    return try {
      val uid = requireUserId()
      require(AppIconsConfigPayloads.isSafeLogoUrl(config.appLogoUrl)) {
        "App logo URL must start with https:// or http://"
      }
      val iconValues =
        listOf(
          config.topMenu,
          config.topSearch,
          config.topSettings,
          config.topDownload,
          config.navHome,
          config.navLiveTv,
          config.navMovies,
          config.navEvents,
          config.navLibrary,
          config.navFavorites,
          config.navAbout,
          config.navAdmin,
          config.catAll,
          config.catFavorites,
          config.catKurdish,
          config.catLocal,
          config.catSports,
          config.catBeinSports,
          config.catAlwanSport,
          config.catSoloSport,
          config.catKurdSport,
          config.catKurdMovies,
          config.catBeinEnt,
          config.catMbc,
          config.catMovie,
          config.catQuran,
          config.catKids,
          config.catTurkish,
          config.cat4kUhd,
          config.catOsn,
          config.catInternational,
        )
      require(iconValues.all { AppIconsConfigPayloads.isSafeIconValue(it) }) {
        "Each icon must be a valid preset or https:// image URL"
      }
      val docRef = db.collection("app_config").document("icons")
      val payload = AppIconsConfigPayloads.toMap(config = config, updatedBy = uid)
      docRef.set(payload).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, docPath)
      Result.failure(e)
    }
  }
}
