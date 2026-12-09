package com.example.viewmodel

import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.data.AppDatabase
import com.example.data.CVEntity
import com.example.data.CVExtraData
import com.example.data.CVJsonHelper
import com.example.data.ExperienceItem
import com.example.data.FormationItem
import com.example.data.PreferencesManager
import com.example.ui.theme.CVLayoutStyle
import com.example.utils.AppUpdateInfo
import com.example.utils.BackupManager
import com.example.utils.BackupPayload
import com.example.utils.BackupRestoreResult
import com.example.utils.CVDocumentImporter
import com.example.utils.GitHubUpdateChecker
import com.example.utils.ImportedCVResult
import com.example.utils.UpdateCheckResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

sealed class CodeValidationResult {
    data class SuccessCV(val message: String) : CodeValidationResult()
    data class SuccessPro(val message: String) : CodeValidationResult()
    data class Error(val message: String) : CodeValidationResult()
}

class CVViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val cvDao = db.cvDao()
    private val prefs = PreferencesManager(application)

    val isPremium: StateFlow<Boolean> = prefs.isPremiumFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = false
    )

    val isPro: StateFlow<Boolean> = prefs.isProFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = false
    )

    val remainingDays: StateFlow<Int> = prefs.remainingDaysFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0
    )

    val expirationDate: StateFlow<String> = prefs.expirationDateStringFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ""
    )

    private val _cvState = MutableStateFlow(CVEntity())
    val cvState: StateFlow<CVEntity> = _cvState.asStateFlow()

    // Letter of motivation states (blank by default on first launch)
    private val _entrepriseCible = MutableStateFlow("")
    val entrepriseCible: StateFlow<String> = _entrepriseCible.asStateFlow()

    private val _posteVisé = MutableStateFlow("")
    val posteVisé: StateFlow<String> = _posteVisé.asStateFlow()

    private val _villeLettre = MutableStateFlow("")
    val villeLettre: StateFlow<String> = _villeLettre.asStateFlow()

    private val _lettreTexte = MutableStateFlow("")
    val lettreTexte: StateFlow<String> = _lettreTexte.asStateFlow()

    private val _updateInfo = MutableStateFlow<AppUpdateInfo?>(null)
    val updateInfo: StateFlow<AppUpdateInfo?> = _updateInfo.asStateFlow()

    private val _showUpdateNotificationDialog = MutableStateFlow(false)
    val showUpdateNotificationDialog: StateFlow<Boolean> = _showUpdateNotificationDialog.asStateFlow()

    private val _isCheckingUpdates = MutableStateFlow(false)
    val isCheckingUpdates: StateFlow<Boolean> = _isCheckingUpdates.asStateFlow()

    private val _isImportingCV = MutableStateFlow(false)
    val isImportingCV: StateFlow<Boolean> = _isImportingCV.asStateFlow()

    private val _selectedLayoutOverride = MutableStateFlow<CVLayoutStyle?>(null)
    val selectedLayoutOverride: StateFlow<CVLayoutStyle?> = _selectedLayoutOverride.asStateFlow()

    val configuredGithubRepo: StateFlow<String> = prefs.githubRepoFlow
        .map { saved ->
            GitHubUpdateChecker.normalizeRepoInput(BuildConfig.GITHUB_REPO)
                .ifBlank { GitHubUpdateChecker.normalizeRepoInput(saved) }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = GitHubUpdateChecker.normalizeRepoInput(BuildConfig.GITHUB_REPO)
        )

    private var lastAutoCheckMs = 0L
    private var lastNotifiedVersion = ""

    init {
        viewModelScope.launch {
            val existing = cvDao.getCV()
            if (existing != null) {
                _cvState.value = existing
            } else {
                val initial = CVEntity()
                cvDao.insertOrUpdate(initial)
                _cvState.value = initial
            }
            regenerateLettre()
        }
        viewModelScope.launch {
            prefs.githubRepoFlow
                .map { saved ->
                    GitHubUpdateChecker.normalizeRepoInput(BuildConfig.GITHUB_REPO)
                        .ifBlank { GitHubUpdateChecker.normalizeRepoInput(saved) }
                }
                .distinctUntilChanged()
                .collect { effectiveRepo ->
                    if (effectiveRepo.isNotBlank()) {
                        lastAutoCheckMs = System.currentTimeMillis()
                        val result = GitHubUpdateChecker.checkForUpdate(repo = effectiveRepo)
                        if (result is UpdateCheckResult.UpdateAvailable) {
                            _updateInfo.value = result.info
                            if (result.info.latestVersion != lastNotifiedVersion) {
                                lastNotifiedVersion = result.info.latestVersion
                                _showUpdateNotificationDialog.value = true
                            }
                        }
                    }
                }
        }
    }

    fun checkUpdatesIfNeeded() {
        val now = System.currentTimeMillis()
        if (_isCheckingUpdates.value || now - lastAutoCheckMs < 5 * 60 * 1000L) return
        viewModelScope.launch {
            val savedRepo = prefs.githubRepoFlow.first()
            val effectiveRepo = GitHubUpdateChecker.normalizeRepoInput(BuildConfig.GITHUB_REPO)
                .ifBlank { GitHubUpdateChecker.normalizeRepoInput(savedRepo) }
            if (effectiveRepo.isBlank()) return@launch
            lastAutoCheckMs = now
            val result = GitHubUpdateChecker.checkForUpdate(repo = effectiveRepo)
            if (result is UpdateCheckResult.UpdateAvailable) {
                _updateInfo.value = result.info
                if (result.info.latestVersion != lastNotifiedVersion) {
                    lastNotifiedVersion = result.info.latestVersion
                    _showUpdateNotificationDialog.value = true
                }
            }
        }
    }

    fun openUpdateNotificationDialog() {
        if (_updateInfo.value != null) {
            _showUpdateNotificationDialog.value = true
        }
    }

    fun dismissUpdateNotificationDialog() {
        _showUpdateNotificationDialog.value = false
    }

    fun dismissUpdateBanner() {
        _updateInfo.value = null
        _showUpdateNotificationDialog.value = false
    }

    fun importCVFromUri(
        context: Context,
        uri: Uri,
        onResult: (Result<ImportedCVResult>) -> Unit
    ) {
        if (_isImportingCV.value) return
        viewModelScope.launch {
            _isImportingCV.value = true
            try {
                val existing = _cvState.value
                val imported = withContext(Dispatchers.IO) {
                    val res = CVDocumentImporter.importFromUri(context, uri, existing)
                    cvDao.insertOrUpdate(res.cv)
                    res
                }
                _cvState.value = imported.cv
                if (imported.cv.titre.isNotBlank()) {
                    _posteVisé.value = imported.cv.titre
                }
                regenerateLettre()
                onResult(Result.success(imported))
            } catch (e: Exception) {
                onResult(Result.failure(e))
            } finally {
                _isImportingCV.value = false
            }
        }
    }

    fun checkUpdatesManually(onResult: (UpdateCheckResult) -> Unit) {
        viewModelScope.launch {
            _isCheckingUpdates.value = true
            try {
                val savedRepo = prefs.githubRepoFlow.first()
                val effectiveRepo = GitHubUpdateChecker.normalizeRepoInput(BuildConfig.GITHUB_REPO)
                    .ifBlank { GitHubUpdateChecker.normalizeRepoInput(savedRepo) }
                val result = GitHubUpdateChecker.checkForUpdate(repo = effectiveRepo)
                if (result is UpdateCheckResult.UpdateAvailable) {
                    _updateInfo.value = result.info
                }
                onResult(result)
            } finally {
                _isCheckingUpdates.value = false
            }
        }
    }

    fun saveGithubRepoAndCheck(rawInput: String, onResult: (UpdateCheckResult) -> Unit) {
        val normalized = GitHubUpdateChecker.normalizeRepoInput(rawInput)
        if (normalized.isBlank()) {
            onResult(UpdateCheckResult.NoRepoConfigured)
            return
        }
        viewModelScope.launch {
            _isCheckingUpdates.value = true
            try {
                prefs.setGithubRepo(normalized)
                val result = GitHubUpdateChecker.checkForUpdate(repo = normalized)
                if (result is UpdateCheckResult.UpdateAvailable) {
                    _updateInfo.value = result.info
                }
                onResult(result)
            } finally {
                _isCheckingUpdates.value = false
            }
        }
    }

    private var saveJob: kotlinx.coroutines.Job? = null

    fun updateCV(updated: CVEntity) {
        _cvState.value = updated
        saveJob?.cancel()
        saveJob = viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            kotlinx.coroutines.delay(300)
            cvDao.insertOrUpdate(updated)
        }
    }

    fun saveNow() {
        saveJob?.cancel()
        val current = _cvState.value
        viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            cvDao.insertOrUpdate(current)
        }
    }

    fun updatePersonalInfo(
        nom: String,
        titre: String,
        tel: String,
        email: String,
        adresse: String,
        dateNaissance: String
    ) {
        val updated = _cvState.value.copy(
            nom = nom,
            titre = titre,
            tel = tel,
            email = email,
            adresse = adresse,
            dateNaissance = dateNaissance
        )
        updateCV(updated)
        if (_posteVisé.value.isBlank() && titre.isNotBlank()) {
            _posteVisé.value = titre
        }
    }

    fun updatePhotoPath(path: String) {
        val updated = _cvState.value.copy(photoPath = path)
        updateCV(updated)
    }

    fun updateProfil(profil: String) {
        val updated = _cvState.value.copy(profil = profil)
        updateCV(updated)
    }

    fun updateExperiences(list: List<ExperienceItem>) {
        val json = CVJsonHelper.serializeExperiences(list)
        val updated = _cvState.value.copy(experiencesJson = json)
        updateCV(updated)
    }

    fun updateFormations(list: List<FormationItem>) {
        val json = CVJsonHelper.serializeFormations(list)
        val updated = _cvState.value.copy(formationsJson = json)
        updateCV(updated)
    }

    fun updateCompetences(list: List<String>) {
        val json = CVJsonHelper.serializeStringList(list)
        val updated = _cvState.value.copy(competencesJson = json)
        updateCV(updated)
    }

    fun updateLangues(list: List<String>) {
        val json = CVJsonHelper.serializeStringList(list)
        val updated = _cvState.value.copy(languesJson = json)
        updateCV(updated)
    }

    fun updateExtras(extras: CVExtraData) {
        val json = CVJsonHelper.serializeExtras(extras)
        val updated = _cvState.value.copy(certificationsJson = json)
        updateCV(updated)
    }

    fun selectModel(modelId: Int) {
        _selectedLayoutOverride.value = null
        val updated = _cvState.value.copy(selectedModelId = modelId)
        updateCV(updated)
    }

    fun selectLayoutStyle(style: CVLayoutStyle) {
        _selectedLayoutOverride.value = style
    }

    fun setEntrepriseCible(value: String) {
        _entrepriseCible.value = value
    }

    fun setPosteVisé(value: String) {
        _posteVisé.value = value
    }

    fun setVilleLettre(value: String) {
        _villeLettre.value = value
    }

    fun setLettreTexte(value: String) {
        _lettreTexte.value = value
    }

    fun regenerateLettre() {
        val dateFormatted = SimpleDateFormat("dd MMMM yyyy", Locale.FRENCH).format(Date())
        val cv = _cvState.value
        val ent = _entrepriseCible.value.ifBlank { "[Nom de l'entreprise]" }
        val pst = _posteVisé.value.ifBlank { cv.titre.ifBlank { "[Poste souhaité]" } }
        val vil = _villeLettre.value.ifBlank { cv.adresse.ifBlank { "[Ville]" } }

        val userSkills = CVJsonHelper.parseStringList(cv.competencesJson, emptyList()).take(3)
        val skillsClause = if (userSkills.isNotEmpty()) {
            "Fort(e) de compétences confirmées en ${userSkills.joinToString(", ")}, ainsi que d'une solide rigueur professionnelle"
        } else {
            "Doté(e) d'une solide formation et d'une réelle rigueur professionnelle"
        }

        val text = """$vil, le $dateFormatted

À l'attention de la Direction des Ressources Humaines
$ent
$vil

Objet : Candidature au poste de $pst

Madame, Monsieur,

Me permettant de vous adresser la présente, je souhaite vous soumettre ma candidature pour le poste de $pst au sein de votre structure $ent.

$skillsClause, j'ai développé une grande capacité d'adaptation et un sens aigu des responsabilités. Mon parcours m'a permis de collaborer efficacement au sein d'équipes pluridisciplinaires et de mener mes missions avec sérieux et efficacité.

Intégrer $ent représente pour moi une véritable opportunité de mettre mon énergie, mes connaissances et ma détermination au service du développement de vos activités. Je suis prêt(e) à m'investir pleinement pour contribuer activement à vos objectifs.

Restant à votre entière disposition pour un entretien au cours duquel je pourrai vous exposer plus en détail mes motivations, je vous prie d'agréer, Madame, Monsieur, l'expression de mes salutations les plus distinguées.


${cv.nom.ifBlank { "[Votre Nom Complet]" }}"""

        _lettreTexte.value = text
    }

    fun validateCode(code: String, onResult: (CodeValidationResult) -> Unit) {
        val verified = com.example.utils.ActivationCodeManager.verifyCode(code)
        if (verified != null) {
            when (verified) {
                com.example.utils.CodePackType.CV_2000 -> {
                    viewModelScope.launch {
                        prefs.setSubscription(isPro = false, durationDays = 30)
                        onResult(CodeValidationResult.SuccessCV("Félicitations ! Abonnement CV activé pour 1 mois (30 jours) ! Filigrane enlevé."))
                    }
                }
                com.example.utils.CodePackType.PACK_5000 -> {
                    viewModelScope.launch {
                        prefs.setSubscription(isPro = true, durationDays = 30)
                        onResult(CodeValidationResult.SuccessPro("Félicitations ! Abonnement Pack Complet activé pour 1 mois (30 jours) ! CV + Lettre débloqués."))
                    }
                }
            }
        } else {
            onResult(CodeValidationResult.Error("Code invalide. Vérifiez votre saisie ou contactez Arsène Kapend sur WhatsApp au +243 977 811 446."))
        }
    }

    fun exportBackupToUri(
        context: Context,
        uri: Uri,
        onResult: (Result<Unit>) -> Unit
    ) {
        viewModelScope.launch {
            try {
                val (isPrem, isProVal, expiry) = prefs.getSubscriptionSnapshot()
                val payload = BackupPayload(
                    cv = _cvState.value,
                    entrepriseCible = _entrepriseCible.value,
                    posteVise = _posteVisé.value,
                    villeLettre = _villeLettre.value,
                    lettreTexte = _lettreTexte.value,
                    isPremium = isPrem,
                    isPro = isProVal,
                    expirationTimestamp = expiry
                )
                withContext(Dispatchers.IO) {
                    val json = BackupManager.serializeBackup(payload)
                    BackupManager.writeBackupToUri(context, uri, json)
                }
                onResult(Result.success(Unit))
            } catch (e: Exception) {
                onResult(Result.failure(e))
            }
        }
    }

    fun importBackupFromUri(
        context: Context,
        uri: Uri,
        onResult: (Result<BackupRestoreResult>) -> Unit
    ) {
        viewModelScope.launch {
            try {
                val existing = _cvState.value
                val (payload, subRestored) = withContext(Dispatchers.IO) {
                    val raw = BackupManager.readBackupFromUri(context, uri)
                    BackupManager.parseBackup(raw, existing)
                }
                withContext(Dispatchers.IO) {
                    cvDao.insertOrUpdate(payload.cv)
                }
                _cvState.value = payload.cv
                if (payload.entrepriseCible.isNotBlank()) _entrepriseCible.value = payload.entrepriseCible
                if (payload.posteVise.isNotBlank()) _posteVisé.value = payload.posteVise
                if (payload.villeLettre.isNotBlank()) _villeLettre.value = payload.villeLettre
                if (payload.lettreTexte.isNotBlank()) _lettreTexte.value = payload.lettreTexte

                var remDays = 0
                if (subRestored) {
                    prefs.restoreSubscription(
                        isPremium = payload.isPremium,
                        isPro = payload.isPro,
                        expirationTimestamp = payload.expirationTimestamp
                    )
                    if (payload.expirationTimestamp > System.currentTimeMillis()) {
                        val diff = payload.expirationTimestamp - System.currentTimeMillis()
                        remDays = ((diff / (1000L * 60 * 60 * 24)).toInt() + 1).coerceAtLeast(1)
                    }
                }

                onResult(
                    Result.success(
                        BackupRestoreResult(
                            cvRestored = true,
                            subscriptionRestored = subRestored,
                            remainingDays = remDays
                        )
                    )
                )
            } catch (e: Exception) {
                onResult(Result.failure(e))
            }
        }
    }
}
