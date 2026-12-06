package com.example.ui.theme

import androidx.compose.ui.graphics.Color

enum class CVLayoutStyle(
    val id: String,
    val label: String,
    val subtitle: String
) {
    SIDEBAR_LEFT(
        id = "sidebar_left",
        label = "Latéral Gauche",
        subtitle = "Colonne latérale colorée + corps structuré"
    ),
    TOP_BANNER_TWO_COLUMN(
        id = "top_banner_2col",
        label = "Bannière 2 Col.",
        subtitle = "En-tête complet + double colonne claire"
    ),
    ATS_SINGLE_COLUMN(
        id = "ats_single",
        label = "ATS Mono-Col.",
        subtitle = "Linéaire épuré optimisé pour filtres ATS"
    ),
    SIDEBAR_RIGHT_EDITORIAL(
        id = "sidebar_right",
        label = "Éditorial Droit",
        subtitle = "Corps principal à gauche + panneau droit"
    ),
    EUROPASS_STRUCTURED(
        id = "europass",
        label = "Grille Europass",
        subtitle = "Alignement institutionnel avec rail de labels"
    )
}

data class CVModelTheme(
    val id: Int,
    val name: String,
    val isFree: Boolean,
    val description: String,
    val primaryCompose: Color,
    val secondaryCompose: Color,
    val accentCompose: Color,
    val sidebarAccentCompose: Color,
    val primaryAndroid: Int,
    val secondaryAndroid: Int,
    val accentAndroid: Int,
    val sidebarAccentAndroid: Int,
    val showPhoto: Boolean = true,
    val layoutStyle: CVLayoutStyle = CVLayoutStyle.SIDEBAR_LEFT
)

object CVModelRegistry {
    val models: List<CVModelTheme> = listOf(
        CVModelTheme(
            id = 1,
            name = "Classique Kolwezi",
            isFree = true,
            description = "Standard recrutement mines & entreprises RDC",
            primaryCompose = Color(0xFF0A3D62),
            secondaryCompose = Color(0xFF0052CC),
            accentCompose = Color(0xFFEA580C),
            sidebarAccentCompose = Color(0xFFFDBA74),
            primaryAndroid = android.graphics.Color.rgb(10, 61, 98),
            secondaryAndroid = android.graphics.Color.rgb(0, 82, 204),
            accentAndroid = android.graphics.Color.rgb(234, 88, 12),
            sidebarAccentAndroid = android.graphics.Color.rgb(253, 186, 116),
            layoutStyle = CVLayoutStyle.SIDEBAR_LEFT
        ),
        CVModelTheme(
            id = 2,
            name = "Moderne International",
            isFree = false,
            description = "Élégant, contemporain et prisé mondialement",
            primaryCompose = Color(0xFF1E3A8A),
            secondaryCompose = Color(0xFF1D4ED8),
            accentCompose = Color(0xFF06B6D4),
            sidebarAccentCompose = Color(0xFF67E8F9),
            primaryAndroid = android.graphics.Color.rgb(30, 58, 138),
            secondaryAndroid = android.graphics.Color.rgb(29, 78, 216),
            accentAndroid = android.graphics.Color.rgb(6, 182, 212),
            sidebarAccentAndroid = android.graphics.Color.rgb(103, 232, 249),
            layoutStyle = CVLayoutStyle.TOP_BANNER_TWO_COLUMN
        ),
        CVModelTheme(
            id = 3,
            name = "Canadien / ATS",
            isFree = false,
            description = "Format nord-américain sans photo pour filtres ATS",
            primaryCompose = Color(0xFF831843),
            secondaryCompose = Color(0xFF9D174D),
            accentCompose = Color(0xFFE11D48),
            sidebarAccentCompose = Color(0xFFFDA4AF),
            primaryAndroid = android.graphics.Color.rgb(131, 24, 67),
            secondaryAndroid = android.graphics.Color.rgb(157, 23, 77),
            accentAndroid = android.graphics.Color.rgb(225, 29, 72),
            sidebarAccentAndroid = android.graphics.Color.rgb(253, 164, 175),
            showPhoto = false,
            layoutStyle = CVLayoutStyle.ATS_SINGLE_COLUMN
        ),
        CVModelTheme(
            id = 4,
            name = "Minier & Technique",
            isFree = false,
            description = "Spécialisé pour l'industrie minière, génie & BTP",
            primaryCompose = Color(0xFF1F2937),
            secondaryCompose = Color(0xFFB45309),
            accentCompose = Color(0xFFEA580C),
            sidebarAccentCompose = Color(0xFFFDBA74),
            primaryAndroid = android.graphics.Color.rgb(31, 41, 55),
            secondaryAndroid = android.graphics.Color.rgb(180, 83, 9),
            accentAndroid = android.graphics.Color.rgb(234, 88, 12),
            sidebarAccentAndroid = android.graphics.Color.rgb(253, 186, 116),
            layoutStyle = CVLayoutStyle.SIDEBAR_LEFT
        ),
        CVModelTheme(
            id = 5,
            name = "ONG & Humanitaire",
            isFree = false,
            description = "Recommandé pour ONU, MSF, Croix-Rouge & ONGs",
            primaryCompose = Color(0xFF064E3B),
            secondaryCompose = Color(0xFF047857),
            accentCompose = Color(0xFF0D9488),
            sidebarAccentCompose = Color(0xFF6EE7B7),
            primaryAndroid = android.graphics.Color.rgb(6, 78, 59),
            secondaryAndroid = android.graphics.Color.rgb(4, 120, 87),
            accentAndroid = android.graphics.Color.rgb(13, 148, 136),
            sidebarAccentAndroid = android.graphics.Color.rgb(110, 231, 183),
            layoutStyle = CVLayoutStyle.SIDEBAR_LEFT
        ),
        CVModelTheme(
            id = 6,
            name = "Photo Pro Executive",
            isFree = false,
            description = "Mise en valeur maximale du portrait professionnel",
            primaryCompose = Color(0xFF4C1D95),
            secondaryCompose = Color(0xFF6D28D9),
            accentCompose = Color(0xFFD97706),
            sidebarAccentCompose = Color(0xFFFCD34D),
            primaryAndroid = android.graphics.Color.rgb(76, 29, 149),
            secondaryAndroid = android.graphics.Color.rgb(109, 40, 217),
            accentAndroid = android.graphics.Color.rgb(217, 119, 6),
            sidebarAccentAndroid = android.graphics.Color.rgb(252, 211, 77),
            layoutStyle = CVLayoutStyle.TOP_BANNER_TWO_COLUMN
        ),
        CVModelTheme(
            id = 7,
            name = "Minimaliste Suisse",
            isFree = false,
            description = "Sobriété, clarté typographique et précision helvétique",
            primaryCompose = Color(0xFF111827),
            secondaryCompose = Color(0xFF374151),
            accentCompose = Color(0xFFDC2626),
            sidebarAccentCompose = Color(0xFFFCA5A5),
            primaryAndroid = android.graphics.Color.rgb(17, 24, 39),
            secondaryAndroid = android.graphics.Color.rgb(55, 65, 81),
            accentAndroid = android.graphics.Color.rgb(220, 38, 38),
            sidebarAccentAndroid = android.graphics.Color.rgb(252, 165, 165),
            layoutStyle = CVLayoutStyle.SIDEBAR_RIGHT_EDITORIAL
        ),
        CVModelTheme(
            id = 8,
            name = "Europass Standard",
            isFree = false,
            description = "Conforme aux normes de recrutement de l'Union Européenne",
            primaryCompose = Color(0xFF003399),
            secondaryCompose = Color(0xFF1D4ED8),
            accentCompose = Color(0xFFEAB308),
            sidebarAccentCompose = Color(0xFFFDE047),
            primaryAndroid = android.graphics.Color.rgb(0, 51, 153),
            secondaryAndroid = android.graphics.Color.rgb(29, 78, 216),
            accentAndroid = android.graphics.Color.rgb(234, 179, 8),
            sidebarAccentAndroid = android.graphics.Color.rgb(253, 224, 71),
            layoutStyle = CVLayoutStyle.EUROPASS_STRUCTURED
        ),
        CVModelTheme(
            id = 9,
            name = "Finance & Wall Street",
            isFree = false,
            description = "Banques, cabinets d'audit & institutions financières",
            primaryCompose = Color(0xFF064E3B),
            secondaryCompose = Color(0xFF92400E),
            accentCompose = Color(0xFFD97706),
            sidebarAccentCompose = Color(0xFFFCD34D),
            primaryAndroid = android.graphics.Color.rgb(6, 78, 59),
            secondaryAndroid = android.graphics.Color.rgb(146, 64, 14),
            accentAndroid = android.graphics.Color.rgb(217, 119, 6),
            sidebarAccentAndroid = android.graphics.Color.rgb(252, 211, 77),
            layoutStyle = CVLayoutStyle.ATS_SINGLE_COLUMN
        ),
        CVModelTheme(
            id = 10,
            name = "Tech & Développeur",
            isFree = false,
            description = "Ingénieurs logiciels, data scientists & métiers de l'IT",
            primaryCompose = Color(0xFF1E1B4B),
            secondaryCompose = Color(0xFF0E7490),
            accentCompose = Color(0xFF06B6D4),
            sidebarAccentCompose = Color(0xFF67E8F9),
            primaryAndroid = android.graphics.Color.rgb(30, 27, 75),
            secondaryAndroid = android.graphics.Color.rgb(14, 116, 144),
            accentAndroid = android.graphics.Color.rgb(6, 182, 212),
            sidebarAccentAndroid = android.graphics.Color.rgb(103, 232, 249),
            layoutStyle = CVLayoutStyle.SIDEBAR_LEFT
        ),
        CVModelTheme(
            id = 11,
            name = "Créatif & Portfolio",
            isFree = false,
            description = "Graphisme, communication, digital marketing & médias",
            primaryCompose = Color(0xFF701A75),
            secondaryCompose = Color(0xFFA21CAF),
            accentCompose = Color(0xFFD97706),
            sidebarAccentCompose = Color(0xFFFCD34D),
            primaryAndroid = android.graphics.Color.rgb(112, 26, 117),
            secondaryAndroid = android.graphics.Color.rgb(162, 28, 175),
            accentAndroid = android.graphics.Color.rgb(217, 119, 6),
            sidebarAccentAndroid = android.graphics.Color.rgb(252, 211, 77),
            layoutStyle = CVLayoutStyle.TOP_BANNER_TWO_COLUMN
        ),
        CVModelTheme(
            id = 12,
            name = "Santé & Académique",
            isFree = false,
            description = "Médecins, soignants, professeurs & chercheurs",
            primaryCompose = Color(0xFF164E63),
            secondaryCompose = Color(0xFF0369A1),
            accentCompose = Color(0xFF10B981),
            sidebarAccentCompose = Color(0xFF6EE7B7),
            primaryAndroid = android.graphics.Color.rgb(22, 78, 99),
            secondaryAndroid = android.graphics.Color.rgb(3, 105, 161),
            accentAndroid = android.graphics.Color.rgb(16, 185, 129),
            sidebarAccentAndroid = android.graphics.Color.rgb(110, 231, 183),
            layoutStyle = CVLayoutStyle.SIDEBAR_LEFT
        ),
        CVModelTheme(
            id = 13,
            name = "Directeur & Exécutif",
            isFree = false,
            description = "Cadres dirigeants, DG, directeurs & chefs d'entreprise",
            primaryCompose = Color(0xFF18181B),
            secondaryCompose = Color(0xFF475569),
            accentCompose = Color(0xFF64748B),
            sidebarAccentCompose = Color(0xFFCBD5E1),
            primaryAndroid = android.graphics.Color.rgb(24, 24, 27),
            secondaryAndroid = android.graphics.Color.rgb(71, 85, 105),
            accentAndroid = android.graphics.Color.rgb(100, 116, 139),
            sidebarAccentAndroid = android.graphics.Color.rgb(203, 213, 225),
            layoutStyle = CVLayoutStyle.SIDEBAR_RIGHT_EDITORIAL
        ),
        CVModelTheme(
            id = 14,
            name = "Nordique Épuré",
            isFree = false,
            description = "Design scandinave minimaliste, aéré et moderne",
            primaryCompose = Color(0xFF1E293B),
            secondaryCompose = Color(0xFF047857),
            accentCompose = Color(0xFF10B981),
            sidebarAccentCompose = Color(0xFF6EE7B7),
            primaryAndroid = android.graphics.Color.rgb(30, 41, 59),
            secondaryAndroid = android.graphics.Color.rgb(4, 120, 87),
            accentAndroid = android.graphics.Color.rgb(16, 185, 129),
            sidebarAccentAndroid = android.graphics.Color.rgb(110, 231, 183),
            layoutStyle = CVLayoutStyle.SIDEBAR_RIGHT_EDITORIAL
        )
    )

    fun getTheme(id: Int): CVModelTheme {
        return models.find { it.id == id } ?: models.first()
    }
}
