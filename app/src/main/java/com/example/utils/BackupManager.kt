package com.example.utils

import android.content.Context
import android.net.Uri
import com.example.BuildConfig
import com.example.data.CVEntity
import org.json.JSONObject
import java.security.MessageDigest
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

data class BackupPayload(
    val cv: CVEntity,
    val entrepriseCible: String,
    val posteVise: String,
    val villeLettre: String,
    val lettreTexte: String,
    val isPremium: Boolean,
    val isPro: Boolean,
    val expirationTimestamp: Long
)

data class BackupRestoreResult(
    val cvRestored: Boolean,
    val subscriptionRestored: Boolean,
    val remainingDays: Int
)

object BackupManager {

    private const val BACKUP_FORMAT_VERSION = 1

    private fun integrityKeyBytes(): ByteArray {
        val seed = "${BuildConfig.APPLICATION_ID}:CVProBackupIntegrity:v1"
        return MessageDigest.getInstance("SHA-256").digest(seed.toByteArray(Charsets.UTF_8))
    }

    internal fun computeSignature(
        nom: String,
        email: String,
        isPremium: Boolean,
        isPro: Boolean,
        expirationTimestamp: Long
    ): String {
        val message = "$nom|$email|$isPremium|$isPro|$expirationTimestamp"
        val mac = Mac.getInstance("HmacSHA256")
        mac.init(SecretKeySpec(integrityKeyBytes(), "HmacSHA256"))
        return mac.doFinal(message.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
    }

    fun serializeBackup(payload: BackupPayload): String {
        val cv = payload.cv
        val cvObj = JSONObject().apply {
            put("nom", cv.nom)
            put("titre", cv.titre)
            put("tel", cv.tel)
            put("email", cv.email)
            put("adresse", cv.adresse)
            put("dateNaissance", cv.dateNaissance)
            put("profil", cv.profil)
            put("experiencesJson", cv.experiencesJson)
            put("formationsJson", cv.formationsJson)
            put("competencesJson", cv.competencesJson)
            put("languesJson", cv.languesJson)
            put("certificationsJson", cv.certificationsJson)
            put("selectedModelId", cv.selectedModelId)
        }

        val letterObj = JSONObject().apply {
            put("entrepriseCible", payload.entrepriseCible)
            put("posteVise", payload.posteVise)
            put("villeLettre", payload.villeLettre)
            put("lettreTexte", payload.lettreTexte)
        }

        val signature = computeSignature(
            nom = cv.nom,
            email = cv.email,
            isPremium = payload.isPremium,
            isPro = payload.isPro,
            expirationTimestamp = payload.expirationTimestamp
        )

        val subObj = JSONObject().apply {
            put("isPremium", payload.isPremium)
            put("isPro", payload.isPro)
            put("expirationTimestamp", payload.expirationTimestamp)
            put("signature", signature)
        }

        return JSONObject().apply {
            put("version", BACKUP_FORMAT_VERSION)
            put("exportedAt", System.currentTimeMillis())
            put("cv", cvObj)
            put("letter", letterObj)
            put("subscription", subObj)
        }.toString(2)
    }

    fun parseBackup(rawJson: String, existingCv: CVEntity): Pair<BackupPayload, Boolean> {
        val root = JSONObject(rawJson.trim())
        val cvObj = root.optJSONObject("cv")
            ?: throw IllegalArgumentException("Fichier de sauvegarde invalide : données CV introuvables.")

        val restoredCv = existingCv.copy(
            nom = cvObj.optString("nom", existingCv.nom),
            titre = cvObj.optString("titre", existingCv.titre),
            tel = cvObj.optString("tel", existingCv.tel),
            email = cvObj.optString("email", existingCv.email),
            adresse = cvObj.optString("adresse", existingCv.adresse),
            dateNaissance = cvObj.optString("dateNaissance", existingCv.dateNaissance),
            profil = cvObj.optString("profil", existingCv.profil),
            experiencesJson = cvObj.optString("experiencesJson", existingCv.experiencesJson),
            formationsJson = cvObj.optString("formationsJson", existingCv.formationsJson),
            competencesJson = cvObj.optString("competencesJson", existingCv.competencesJson),
            languesJson = cvObj.optString("languesJson", existingCv.languesJson),
            certificationsJson = cvObj.optString("certificationsJson", existingCv.certificationsJson),
            selectedModelId = cvObj.optInt("selectedModelId", existingCv.selectedModelId)
        )

        val letterObj = root.optJSONObject("letter")
        val entreprise = letterObj?.optString("entrepriseCible", "") ?: ""
        val poste = letterObj?.optString("posteVise", "") ?: ""
        val ville = letterObj?.optString("villeLettre", "") ?: ""
        val lettre = letterObj?.optString("lettreTexte", "") ?: ""

        val subObj = root.optJSONObject("subscription")
        var subValidAndActive = false
        var isPrem = false
        var isPro = false
        var expiry = 0L

        if (subObj != null) {
            val rawPrem = subObj.optBoolean("isPremium", false)
            val rawPro = subObj.optBoolean("isPro", false)
            val rawExpiry = subObj.optLong("expirationTimestamp", 0L)
            val rawSig = subObj.optString("signature", "")

            val expectedSig = computeSignature(
                nom = restoredCv.nom,
                email = restoredCv.email,
                isPremium = rawPrem,
                isPro = rawPro,
                expirationTimestamp = rawExpiry
            )

            val sigMatches = rawSig.isNotBlank() &&
                MessageDigest.isEqual(
                    rawSig.toByteArray(Charsets.UTF_8),
                    expectedSig.toByteArray(Charsets.UTF_8)
                )

            if (sigMatches && rawPrem && (rawExpiry == 0L || rawExpiry > System.currentTimeMillis())) {
                subValidAndActive = true
                isPrem = rawPrem
                isPro = rawPro
                expiry = rawExpiry
            }
        }

        val payload = BackupPayload(
            cv = restoredCv,
            entrepriseCible = entreprise,
            posteVise = poste,
            villeLettre = ville,
            lettreTexte = lettre,
            isPremium = isPrem,
            isPro = isPro,
            expirationTimestamp = expiry
        )
        return payload to subValidAndActive
    }

    fun writeBackupToUri(context: Context, uri: Uri, json: String) {
        context.contentResolver.openOutputStream(uri)?.use { out ->
            out.write(json.toByteArray(Charsets.UTF_8))
            out.flush()
        } ?: throw IllegalStateException("Impossible d'enregistrer le fichier de sauvegarde.")
    }

    fun readBackupFromUri(context: Context, uri: Uri): String {
        return context.contentResolver.openInputStream(uri)?.use { input ->
            input.readBytes().toString(Charsets.UTF_8)
        } ?: throw IllegalStateException("Impossible d'ouvrir le fichier de sauvegarde.")
    }
}
