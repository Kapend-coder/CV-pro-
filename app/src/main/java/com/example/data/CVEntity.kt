package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import org.json.JSONArray
import org.json.JSONObject

@Entity(tableName = "cv_table")
data class CVEntity(
    @PrimaryKey val id: Int = 1,
    val nom: String = "Arsène KAPEND",
    val titre: String = "Ingénieur Logiciel & Développeur Mobile",
    val tel: String = "+243 977 811 446",
    val email: String = "arsenekapendakalend@gmail.com",
    val adresse: String = "Kolwezi, Lualaba, RDC",
    val dateNaissance: String = "15/05/1998",
    val photoPath: String = "",
    val profil: String = "Professionnel dynamique et rigoureux avec solide expérience en conception d'applications mobiles et systèmes de gestion. Capacité démontrée à concevoir des solutions robustes adaptées aux entreprises minières, télécoms et ONG en RDC.",
    val experiencesJson: String = "",
    val formationsJson: String = "",
    val competencesJson: String = "",
    val languesJson: String = "",
    val certificationsJson: String = "",
    val selectedModelId: Int = 1
)

data class ExperienceItem(
    val id: String = java.util.UUID.randomUUID().toString(),
    val poste: String = "",
    val entreprise: String = "",
    val ville: String = "Kolwezi",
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

object CVJsonHelper {
    fun parseExperiences(json: String): List<ExperienceItem> {
        if (json.isBlank()) {
            return listOf(
                ExperienceItem(
                    poste = "Développeur d'Applications",
                    entreprise = "SmartTech Kolwezi",
                    ville = "Kolwezi",
                    dateDebutFin = "2023 - Présent",
                    description = "Développement d'applications de gestion de stock et caisse 100% offline. Optimisation des performances et déploiement local."
                ),
                ExperienceItem(
                    poste = "Assistant Informatique & Réseaux",
                    entreprise = "Services Mines & Logistique",
                    ville = "Kolwezi",
                    dateDebutFin = "2021 - 2023",
                    description = "Maintenance du parc informatique, gestion des bases de données de production et support technique aux utilisateurs."
                )
            )
        }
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
        if (json.isBlank()) {
            return listOf(
                FormationItem(
                    diplome = "Licence en Sciences Informatiques",
                    ecole = "Université de Kolwezi",
                    annee = "2019 - 2022",
                    description = "Spécialisation Génie Logiciel et Systèmes d'Information."
                ),
                FormationItem(
                    diplome = "Diplôme d'État Scientifique",
                    ecole = "Institut Technique & Scientifique",
                    annee = "2018",
                    description = "Option Mathématiques-Physique."
                )
            )
        }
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

    fun parseStringList(json: String, defaults: List<String>): List<String> {
        if (json.isBlank()) return defaults
        val list = mutableListOf<String>()
        try {
            val arr = JSONArray(json)
            for (i in 0 until arr.length()) {
                list.add(arr.getString(i))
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
}
