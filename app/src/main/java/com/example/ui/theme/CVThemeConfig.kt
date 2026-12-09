package com.example.ui.theme

import androidx.compose.ui.graphics.Color

enum class CVLayoutStyle(
    val id: String,
    val label: String,
    val subtitle: String
) {
    CONGOLESE_CLASSIC(
        id = "congolese_classic",
        label = "Classique Congolais",
        subtitle = "Sobre, fond blanc, rubriques romaines I à VI sans photo"
    ),
    SIDEBAR_LEFT(
        id = "sidebar_left",
        label = "Latéral Gauche",
        subtitle = "Colonne latérale sobre + corps principal blanc"
    ),
    TOP_BANNER_TWO_COLUMN(
        id = "top_banner_2col",
        label = "Bannière 2 Col.",
        subtitle = "En-tête structuré + double colonne claire"
    ),
    ATS_SINGLE_COLUMN(
        id = "ats_single",
        label = "ATS Mono-Col.",
        subtitle = "Linéaire épuré optimisé pour filtres ATS"
    ),
    SIDEBAR_RIGHT_EDITORIAL(
        id = "sidebar_right",
        label = "Éditorial Droit",
        subtitle = "Corps principal à gauche + panneau droit discret"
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
            id = 15,
            name = "Classique Congolais (RDC)",
            isFree = true,
            description = "Format officiel RDC : sobre, sans photo, noir & bleu classique",
            primaryCompose = Color(0xFF0B5588),
            secondaryCompose = Color(0xFF1F2937),
            accentCompose = Color(0xFF0B5588),
            sidebarAccentCompose = Color(0xFF93C5FD),
            primaryAndroid = android.graphics.Color.rgb(11, 85, 136),
            secondaryAndroid = android.graphics.Color.rgb(31, 41, 55),
            accentAndroid = android.graphics.Color.rgb(11, 85, 136),
            sidebarAccentAndroid = android.graphics.Color.rgb(147, 197, 253),
            showPhoto = false,
            layoutStyle = CVLayoutStyle.CONGOLESE_CLASSIC
        ),
        CVModelTheme(
            id = 1,
            name = "Classique Kolwezi",
            isFree = true,
            description = "Standard recrutement mines & entreprises RDC (avec photo)",
            primaryCompose = Color(0xFF0F3554),
            secondaryCompose = Color(0xFF1D4E89),
            accentCompose = Color(0xFF3B6E8C),
            sidebarAccentCompose = Color(0xFFCBD5E1),
            primaryAndroid = android.graphics.Color.rgb(15, 53, 84),
            secondaryAndroid = android.graphics.Color.rgb(29, 78, 137),
            accentAndroid = android.graphics.Color.rgb(59, 110, 140),
            sidebarAccentAndroid = android.graphics.Color.rgb(203, 213, 225),
            showPhoto = true,
            layoutStyle = CVLayoutStyle.SIDEBAR_LEFT
        ),
        CVModelTheme(
            id = 2,
            name = "Moderne International",
            isFree = false,
            description = "Élégant, contemporain et sobre",
            primaryCompose = Color(0xFF1E3A5F),
            secondaryCompose = Color(0xFF2B5B84),
            accentCompose = Color(0xFF475569),
            sidebarAccentCompose = Color(0xFFCBD5E1),
            primaryAndroid = android.graphics.Color.rgb(30, 58, 95),
            secondaryAndroid = android.graphics.Color.rgb(43, 91, 132),
            accentAndroid = android.graphics.Color.rgb(71, 85, 105),
            sidebarAccentAndroid = android.graphics.Color.rgb(203, 213, 225),
            showPhoto = true,
            layoutStyle = CVLayoutStyle.TOP_BANNER_TWO_COLUMN
        ),
        CVModelTheme(
            id = 3,
            name = "Canadien / ATS",
            isFree = false,
            description = "Format nord-américain sans photo, noir & ardoise sobre",
            primaryCompose = Color(0xFF1E293B),
            secondaryCompose = Color(0xFF334155),
            accentCompose = Color(0xFF475569),
            sidebarAccentCompose = Color(0xFFCBD5E1),
            primaryAndroid = android.graphics.Color.rgb(30, 41, 59),
            secondaryAndroid = android.graphics.Color.rgb(51, 65, 85),
            accentAndroid = android.graphics.Color.rgb(71, 85, 105),
            sidebarAccentAndroid = android.graphics.Color.rgb(203, 213, 225),
            showPhoto = false,
            layoutStyle = CVLayoutStyle.ATS_SINGLE_COLUMN
        ),
        CVModelTheme(
            id = 4,
            name = "Minier & Technique",
            isFree = false,
            description = "Spécialisé industrie minière, génie & BTP — sobre & lisible",
            primaryCompose = Color(0xFF1F2937),
            secondaryCompose = Color(0xFF4B5563),
            accentCompose = Color(0xFF92400E),
            sidebarAccentCompose = Color(0xFFD6D3D1),
            primaryAndroid = android.graphics.Color.rgb(31, 41, 55),
            secondaryAndroid = android.graphics.Color.rgb(75, 85, 99),
            accentAndroid = android.graphics.Color.rgb(146, 64, 14),
            sidebarAccentAndroid = android.graphics.Color.rgb(214, 211, 209),
            showPhoto = true,
            layoutStyle = CVLayoutStyle.SIDEBAR_LEFT
        ),
        CVModelTheme(
            id = 5,
            name = "ONG & Humanitaire",
            isFree = false,
            description = "Recommandé pour ONU, MSF, Croix-Rouge & ONGs",
            primaryCompose = Color(0xFF134E4A),
            secondaryCompose = Color(0xFF0F766E),
            accentCompose = Color(0xFF334155),
            sidebarAccentCompose = Color(0xFFCCFBF1),
            primaryAndroid = android.graphics.Color.rgb(19, 78, 74),
            secondaryAndroid = android.graphics.Color.rgb(15, 118, 110),
            accentAndroid = android.graphics.Color.rgb(51, 65, 85),
            sidebarAccentAndroid = android.graphics.Color.rgb(204, 251, 241),
            showPhoto = true,
            layoutStyle = CVLayoutStyle.SIDEBAR_LEFT
        ),
        CVModelTheme(
            id = 6,
            name = "Photo Pro Executive",
            isFree = false,
            description = "Mise en valeur soignée du portrait avec palette graphite",
            primaryCompose = Color(0xFF1F2937),
            secondaryCompose = Color(0xFF334155),
            accentCompose = Color(0xFF785A3C),
            sidebarAccentCompose = Color(0xFFE2E8F0),
            primaryAndroid = android.graphics.Color.rgb(31, 41, 55),
            secondaryAndroid = android.graphics.Color.rgb(51, 65, 85),
            accentAndroid = android.graphics.Color.rgb(120, 90, 60),
            sidebarAccentAndroid = android.graphics.Color.rgb(226, 232, 240),
            showPhoto = true,
            layoutStyle = CVLayoutStyle.TOP_BANNER_TWO_COLUMN
        ),
        CVModelTheme(
            id = 7,
            name = "Minimaliste Suisse",
            isFree = false,
            description = "Sobriété, clarté typographique et précision sans photo",
            primaryCompose = Color(0xFF111827),
            secondaryCompose = Color(0xFF374151),
            accentCompose = Color(0xFF7F1D1D),
            sidebarAccentCompose = Color(0xFFD1D5DB),
            primaryAndroid = android.graphics.Color.rgb(17, 24, 39),
            secondaryAndroid = android.graphics.Color.rgb(55, 65, 81),
            accentAndroid = android.graphics.Color.rgb(127, 29, 29),
            sidebarAccentAndroid = android.graphics.Color.rgb(209, 213, 219),
            showPhoto = false,
            layoutStyle = CVLayoutStyle.SIDEBAR_RIGHT_EDITORIAL
        ),
        CVModelTheme(
            id = 8,
            name = "Europass Standard",
            isFree = false,
            description = "Conforme aux normes de recrutement de l'Union Européenne",
            primaryCompose = Color(0xFF003366),
            secondaryCompose = Color(0xFF1D4ED8),
            accentCompose = Color(0xFF64748B),
            sidebarAccentCompose = Color(0xFFDBEAFE),
            primaryAndroid = android.graphics.Color.rgb(0, 51, 102),
            secondaryAndroid = android.graphics.Color.rgb(29, 78, 216),
            accentAndroid = android.graphics.Color.rgb(100, 116, 139),
            sidebarAccentAndroid = android.graphics.Color.rgb(219, 234, 254),
            showPhoto = true,
            layoutStyle = CVLayoutStyle.EUROPASS_STRUCTURED
        ),
        CVModelTheme(
            id = 9,
            name = "Finance & Audit",
            isFree = false,
            description = "Banques, cabinets d'audit & finance (sans photo, ultra-sobre)",
            primaryCompose = Color(0xFF0F2922),
            secondaryCompose = Color(0xFF374151),
            accentCompose = Color(0xFF475569),
            sidebarAccentCompose = Color(0xFFCBD5E1),
            primaryAndroid = android.graphics.Color.rgb(15, 41, 34),
            secondaryAndroid = android.graphics.Color.rgb(55, 65, 81),
            accentAndroid = android.graphics.Color.rgb(71, 85, 105),
            sidebarAccentAndroid = android.graphics.Color.rgb(203, 213, 225),
            showPhoto = false,
            layoutStyle = CVLayoutStyle.ATS_SINGLE_COLUMN
        ),
        CVModelTheme(
            id = 10,
            name = "Tech & Développeur",
            isFree = false,
            description = "Ingénieurs logiciels, data & métiers de l'IT",
            primaryCompose = Color(0xFF0F172A),
            secondaryCompose = Color(0xFF0F766E),
            accentCompose = Color(0xFF334155),
            sidebarAccentCompose = Color(0xFFCBD5E1),
            primaryAndroid = android.graphics.Color.rgb(15, 23, 42),
            secondaryAndroid = android.graphics.Color.rgb(15, 118, 110),
            accentAndroid = android.graphics.Color.rgb(51, 65, 85),
            sidebarAccentAndroid = android.graphics.Color.rgb(203, 213, 225),
            showPhoto = true,
            layoutStyle = CVLayoutStyle.SIDEBAR_LEFT
        ),
        CVModelTheme(
            id = 11,
            name = "Communication & Médias",
            isFree = false,
            description = "Communication, marketing & gestion de projets",
            primaryCompose = Color(0xFF3B2846),
            secondaryCompose = Color(0xFF5B4269),
            accentCompose = Color(0xFF78716C),
            sidebarAccentCompose = Color(0xFFE7E5E4),
            primaryAndroid = android.graphics.Color.rgb(59, 40, 70),
            secondaryAndroid = android.graphics.Color.rgb(91, 66, 105),
            accentAndroid = android.graphics.Color.rgb(120, 113, 108),
            sidebarAccentAndroid = android.graphics.Color.rgb(231, 229, 228),
            showPhoto = true,
            layoutStyle = CVLayoutStyle.TOP_BANNER_TWO_COLUMN
        ),
        CVModelTheme(
            id = 12,
            name = "Santé & Académique",
            isFree = false,
            description = "Médecins, soignants, professeurs & chercheurs",
            primaryCompose = Color(0xFF164E63),
            secondaryCompose = Color(0xFF0369A1),
            accentCompose = Color(0xFF475569),
            sidebarAccentCompose = Color(0xFFE0F2FE),
            primaryAndroid = android.graphics.Color.rgb(22, 78, 99),
            secondaryAndroid = android.graphics.Color.rgb(3, 105, 161),
            accentAndroid = android.graphics.Color.rgb(71, 85, 105),
            sidebarAccentAndroid = android.graphics.Color.rgb(224, 242, 254),
            showPhoto = true,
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
            showPhoto = true,
            layoutStyle = CVLayoutStyle.SIDEBAR_RIGHT_EDITORIAL
        ),
        CVModelTheme(
            id = 14,
            name = "Nordique Épuré",
            isFree = false,
            description = "Design scandinave minimaliste, aéré et sans photo",
            primaryCompose = Color(0xFF1E293B),
            secondaryCompose = Color(0xFF065F46),
            accentCompose = Color(0xFF475569),
            sidebarAccentCompose = Color(0xFFD1FAE5),
            primaryAndroid = android.graphics.Color.rgb(30, 41, 59),
            secondaryAndroid = android.graphics.Color.rgb(6, 95, 70),
            accentAndroid = android.graphics.Color.rgb(71, 85, 105),
            sidebarAccentAndroid = android.graphics.Color.rgb(209, 250, 229),
            showPhoto = false,
            layoutStyle = CVLayoutStyle.SIDEBAR_RIGHT_EDITORIAL
        )
    )

    fun getTheme(id: Int): CVModelTheme {
        return models.find { it.id == id } ?: models.first()
    }
}
