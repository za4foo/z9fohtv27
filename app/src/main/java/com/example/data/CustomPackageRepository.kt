package com.example.data

import com.example.model.CustomChannelPackage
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

class CustomPackageRepository(private val db: FirebaseFirestore) {

  private val auth = Firebase.auth

  private fun requireUserId(): String {
    return auth.currentUser?.uid
      ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
  }

  fun observePackages(isAdmin: Boolean): Flow<List<CustomChannelPackage>> = flow {
    val uid = auth.currentUser?.uid
    if (isAdmin && uid.isNullOrBlank()) {
      emit(emptyList())
      return@flow
    }
    val query =
      if (isAdmin) {
        db.collection("packages")
      } else {
        db.collection("packages").whereEqualTo("status", "published")
      }
    emitAll(
      query
        .snapshots()
        .map { snapshot ->
          val list =
            snapshot.documents
              .mapNotNull { doc ->
                doc.toObject(
                  FirestoreCustomPackage::class.java,
                  DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                )?.toCustomChannelPackage()?.let { parsed ->
                  if (parsed.id.isBlank()) parsed.copy(id = doc.id) else parsed
                }
              }
              .sortedWith(compareBy<CustomChannelPackage>({ it.sortOrder }, { it.nameKu }))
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
            handleFirestoreError(exceptionToLog, OperationType.LIST, "packages")
          }
          throw error
        }
    )
  }

  suspend fun savePackage(
    editingPackageId: String?,
    nameKu: String,
    nameEn: String,
    logoUrl: String?,
    accentColorHex: Long,
    sortOrder: Int,
    status: String,
    knownExists: Boolean? = null,
  ): Result<Unit> {
    var docPath = "packages"
    return try {
      val uid = requireUserId()
      val cleanKu = nameKu.trim().ifEmpty { nameEn.trim() }
      val cleanEn = nameEn.trim().ifEmpty { cleanKu }
      val cleanLogo = logoUrl?.let { normalizeHttpUrlInput(it) }?.takeIf { it.isNotEmpty() }

      require(cleanKu.length in 1..60) { "ناڤێ پاکێجی دڤێت دناڤبەرا ١ هەتا ٦٠ پیتان دا بیت" }
      require(cleanEn.length in 1..60) { "ناڤێ ئینگلیزی دڤێت دناڤبەرا ١ هەتا ٦٠ پیتان دا بیت" }
      if (cleanLogo != null) {
        require(CustomPackageFirestorePayloads.isValidHttpUrl(cleanLogo)) {
          "لینکی لۆگۆیێ دڤێت ب http:// یان https:// دەستپێبکەت"
        }
      }

      if (editingPackageId.isNullOrBlank()) {
        val docRef = db.collection("packages").document()
        docPath = docRef.path
        val payload =
          CustomPackageFirestorePayloads.toCreateMap(
            nameKu = cleanKu,
            nameEn = cleanEn,
            logoUrl = cleanLogo,
            accentColorHex = accentColorHex,
            sortOrder = sortOrder,
            status = status,
            createdBy = uid,
          )
        docRef.set(payload).await()
      } else {
        require(CustomPackageFirestorePayloads.isValidId(editingPackageId)) { "Invalid package ID" }
        val docRef = db.collection("packages").document(editingPackageId)
        docPath = docRef.path
        val updates =
          CustomPackageFirestorePayloads.toUpdateMap(
            nameKu = cleanKu,
            nameEn = cleanEn,
            logoUrl = cleanLogo,
            accentColorHex = accentColorHex,
            sortOrder = sortOrder,
            status = status,
          )
        val createPayload =
          CustomPackageFirestorePayloads.toCreateMap(
            nameKu = cleanKu,
            nameEn = cleanEn,
            logoUrl = cleanLogo,
            accentColorHex = accentColorHex,
            sortOrder = sortOrder,
            status = status,
            createdBy = uid,
          )
        val exists = knownExists ?: docRef.get().await().exists()
        if (exists) {
          try {
            docRef.update(updates).await()
          } catch (e: FirebaseFirestoreException) {
            if (e.code == FirebaseFirestoreException.Code.NOT_FOUND) {
              docRef.set(createPayload).await()
            } else {
              throw e
            }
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
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(
        e,
        if (editingPackageId.isNullOrBlank()) OperationType.CREATE else OperationType.UPDATE,
        docPath,
      )
      Result.failure(e)
    }
  }

  suspend fun toggleStatus(
    pkg: CustomChannelPackage,
    knownExists: Boolean? = null,
  ): Result<Unit> {
    val docPath = "packages/${pkg.id}"
    return try {
      val uid = requireUserId()
      require(CustomPackageFirestorePayloads.isValidId(pkg.id)) { "Invalid package ID" }
      val nextStatus = if (pkg.status == "published") "hidden" else "published"
      val docRef = db.collection("packages").document(pkg.id)
      val cleanKu = pkg.nameKu.trim().ifEmpty { pkg.nameEn.trim() }.take(60)
      val cleanEn = pkg.nameEn.trim().ifEmpty { cleanKu }.take(60)
      val cleanLogo =
        pkg.logoUrl
          ?.let { normalizeHttpUrlInput(it) }
          ?.takeIf { it.isNotEmpty() && CustomPackageFirestorePayloads.isValidHttpUrl(it) }
      val updates =
        mapOf(
          "status" to nextStatus,
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      val createPayload =
        CustomPackageFirestorePayloads.toCreateMap(
          nameKu = cleanKu,
          nameEn = cleanEn,
          logoUrl = cleanLogo,
          accentColorHex = pkg.accentColorHex,
          sortOrder = pkg.sortOrder,
          status = nextStatus,
          createdBy = uid,
        )
      val exists = knownExists ?: docRef.get().await().exists()
      if (exists) {
        try {
          docRef.update(updates).await()
        } catch (e: FirebaseFirestoreException) {
          if (e.code == FirebaseFirestoreException.Code.NOT_FOUND) {
            docRef.set(createPayload).await()
          } else {
            throw e
          }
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

  suspend fun deletePackage(packageId: String): Result<Unit> {
    val docPath = "packages/$packageId"
    return try {
      requireUserId()
      require(CustomPackageFirestorePayloads.isValidId(packageId)) { "Invalid package ID" }
      db.collection("packages").document(packageId).delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, docPath)
      Result.failure(e)
    }
  }
}
