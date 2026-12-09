package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import org.json.JSONArray
import org.json.JSONObject

@Entity(tableName = "cv_table")
data class CVEntity(
    @PrimaryKey val id: Int = 1,
    val nom: String = "",
    val titre: String = "",
    val tel: String = "",
    val email: String = "",
    val adresse: String = "",
    val dateNaissance: String = "",
    val photoPath: String = "",
    val profil: String = "",
    val experiencesJson: String = "",
    val formationsJson: String = "",
    val competencesJson: String = "",
    val languesJson: String = "",
    val certificationsJson: String = "",
    val selectedModelId: Int = 15
)

data class ExperienceItem(
    val id: String = java.util.UUID.randomUUID().toString(),
    val poste: String = "",
    val entreprise: String = "",
    val ville: String = "",
    val dateDebutFin: String = "",
    val description: String = ""
)

data class FormationItem(
    val id: String = java.util.UUID.randomUUID().toString(),
    val diplome: String = "",
    val ecole: String = "",
    val annee: String = "",
    val description: String = ""
)

data class CVExtraData(
    val sexe: String = "",
    val etatCivil: String = "",
    val nationalite: String = "",
    val province: String = "",
    val references: List<String> = emptyList()
)

object CVJsonHelper {
    fun parseExperiences(json: String): List<ExperienceItem> {
        if (json.isBlank()) return emptyList()
        val list = mutableListOf<ExperienceItem>()
        try {
            val arr = JSONArray(json)
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                list.add(
                    ExperienceItem(
                        id = obj.optString("id", java.util.UUID.randomUUID().toString()),
                        poste = obj.optString("poste"),
                        entreprise = obj.optString("entreprise"),
                        ville = obj.optString("ville"),
                        dateDebutFin = obj.optString("dateDebutFin"),
                        description = obj.optString("description")
                    )
                )
            }
        } catch (_: Exception) {}
        return list
    }

    fun serializeExperiences(list: List<ExperienceItem>): String {
        val arr = JSONArray()
        for (item in list) {
            val obj = JSONObject()
            obj.put("id", item.id)
            obj.put("poste", item.poste)
            obj.put("entreprise", item.entreprise)
            obj.put("ville", item.ville)
            obj.put("dateDebutFin", item.dateDebutFin)
            obj.put("description", item.description)
            arr.put(obj)
        }
        return arr.toString()
    }

    fun parseFormations(json: String): List<FormationItem> {
        if (json.isBlank()) return emptyList()
        val list = mutableListOf<FormationItem>()
        try {
            val arr = JSONArray(json)
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                list.add(
                    FormationItem(
                        id = obj.optString("id", java.util.UUID.randomUUID().toString()),
                        diplome = obj.optString("diplome"),
                        ecole = obj.optString("ecole"),
                        annee = obj.optString("annee"),
                        description = obj.optString("description")
                    )
                )
            }
        } catch (_: Exception) {}
        return list
    }

    fun serializeFormations(list: List<FormationItem>): String {
        val arr = JSONArray()
        for (item in list) {
            val obj = JSONObject()
            obj.put("id", item.id)
            obj.put("diplome", item.diplome)
            obj.put("ecole", item.ecole)
            obj.put("annee", item.annee)
            obj.put("description", item.description)
            arr.put(obj)
        }
        return arr.toString()
    }

    fun parseStringList(json: String, defaults: List<String> = emptyList()): List<String> {
        if (json.isBlank()) return defaults
        val list = mutableListOf<String>()
        try {
            val arr = JSONArray(json)
            for (i in 0 until arr.length()) {
                val value = arr.getString(i).trim()
                if (value.isNotEmpty()) list.add(value)
            }
        } catch (_: Exception) {
            return defaults
        }
        return list
    }

    fun serializeStringList(list: List<String>): String {
        val arr = JSONArray()
        for (s in list) {
            arr.put(s)
        }
        return arr.toString()
    }

    fun parseExtras(json: String): CVExtraData {
        if (json.isBlank()) return CVExtraData()
        return try {
            val obj = JSONObject(json)
            val refsArr = obj.optJSONArray("references")
            val refs = buildList {
                if (refsArr != null) {
                    for (i in 0 until refsArr.length()) {
                        val value = refsArr.optString(i).trim()
                        if (value.isNotEmpty()) add(value)
                    }
                }
            }
            CVExtraData(
                sexe = obj.optString("sexe"),
                etatCivil = obj.optString("etatCivil"),
                nationalite = obj.optString("nationalite"),
                province = obj.optString("province"),
                references = refs
            )
        } catch (_: Exception) {
            CVExtraData()
        }
    }

    fun serializeExtras(extras: CVExtraData): String {
        val obj = JSONObject()
        obj.put("sexe", extras.sexe)
        obj.put("etatCivil", extras.etatCivil)
        obj.put("nationalite", extras.nationalite)
        obj.put("province", extras.province)
        val refsArr = JSONArray()
        extras.references.forEach { refsArr.put(it) }
        obj.put("references", refsArr)
        return obj.toString()
    }
}
