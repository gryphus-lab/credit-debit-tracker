package ch.gryphus.creditdebittracker.data.backup

import kotlinx.serialization.Serializable

/**
 * Versioned, framework-free snapshot of the whole app state. This is the single
 * on-disk/cloud backup format - the same JSON is written to a local file and
 * uploaded to Google Drive. Keeping it independent of the Room entities means
 * the storage schema can evolve without breaking old backups, and it can be
 * (de)serialized and unit-tested without Android.
 */
@Serializable
data class BackupData(
    val version: Int = CURRENT_VERSION,
    val exportedAt: Long = 0L,
    val themeMode: String = "SYSTEM",
    // Selected summary currency; each v3 entry also carries its own code.
    val currencyCode: String = "CHF",
    val people: List<BackupPerson> = emptyList(),
) {
    /** v1/v2 backups stored one global currency rather than a code per entry. */
    fun currencyFor(entry: BackupEntry): String = entry.currencyCode ?: currencyCode

    companion object {
        /**
         * Bump when the backup schema changes. v2 adds [BackupEntry.entryDate];
         * v3 adds per-entry [BackupEntry.currencyCode]. Older backups still
         * restore using their global [currencyCode] for each entry.
         */
        const val CURRENT_VERSION = 3
    }
}

@Serializable
data class BackupPerson(
    val name: String,
    val entries: List<BackupEntry> = emptyList(),
)

@Serializable
data class BackupEntry(
    val note: String,
    val amountCents: Long,
    val isCredit: Boolean,
    val settled: Boolean = false,
    // User-chosen transaction date (epoch millis). Added in backup v2; defaults
    // to 0 for older backups, which import falls back from.
    val entryDate: Long = 0L,
    val createdAt: Long = 0L,
    // Null in v1/v2 backups; import then uses BackupData.currencyCode.
    val currencyCode: String? = null,
)
