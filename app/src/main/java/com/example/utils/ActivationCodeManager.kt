package com.example.utils

import java.security.MessageDigest

enum class CodePackType(val displayName: String, val price: String) {
    CV_2000("Offre CV", "2000 FC"),
    PACK_5000("Pack Complet", "5000 FC")
}

object ActivationCodeManager {

    private const val SALT_CV = "CVPRO_KOLWEZI_2000FC_SALT_2026"
    private const val SALT_PRO = "CVPRO_KOLWEZI_5000FC_PRO_SALT_2026"
    const val TOTAL_CODES_PER_PACK = 2500 // 2500 CV + 2500 PRO = 5000 codes total

    fun computeChecksum(salt: String, index: Int): String {
        val input = "$salt-$index"
        val md = MessageDigest.getInstance("MD5")
        val bytes = md.digest(input.toByteArray(Charsets.UTF_8))
        val hex = bytes.joinToString("") { "%02X".format(it) }
        return hex.substring(0, 3)
    }

    fun getCode(type: CodePackType, index: Int): String {
        val numStr = "%04d".format(index)
        return when (type) {
            CodePackType.CV_2000 -> {
                val sum = computeChecksum(SALT_CV, index)
                "CV2-$numStr-$sum"
            }
            CodePackType.PACK_5000 -> {
                val sum = computeChecksum(SALT_PRO, index)
                "PK5-$numStr-$sum"
            }
        }
    }

    fun verifyCode(input: String): CodePackType? {
        val clean = input.trim().uppercase()
        // Code secret d'activation
        if (clean == "CV2000") return CodePackType.CV_2000
        if (clean == "PACK5000") return CodePackType.PACK_5000

        val parts = clean.split("-")
        if (parts.size == 3) {
            val prefix = parts[0]
            val index = parts[1].toIntOrNull() ?: return null
            val providedChecksum = parts[2]
            if (index in 1..TOTAL_CODES_PER_PACK) {
                if (prefix == "CV2" && providedChecksum == computeChecksum(SALT_CV, index)) {
                    return CodePackType.CV_2000
                }
                if (prefix == "PK5" && providedChecksum == computeChecksum(SALT_PRO, index)) {
                    return CodePackType.PACK_5000
                }
            }
        }
        return null
    }
}
