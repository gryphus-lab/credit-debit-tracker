package ch.gryphus.creditdebittracker.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/** A person you track money with. */
@Entity(tableName = "person")
data class Person(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
)

/**
 * A single ledger entry against a [Person].
 *
 * - [amountCents] is always a positive magnitude in cents.
 * - [isCredit] = true means "they owe you" (credit, positive to your balance);
 *   false means "you owe them" (debit, negative to your balance).
 * - [settled] marks the entry as paid/cleared; settled entries don't count
 *   toward outstanding balances.
 * - [currencyCode] identifies the entry's currency; amounts of different
 *   currencies must never be added together.
 */
@Entity(
    tableName = "entry",
    foreignKeys = [
        ForeignKey(
            entity = Person::class,
            parentColumns = ["id"],
            childColumns = ["personId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("personId")],
)
data class Entry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val personId: Long,
    val note: String,
    val amountCents: Long,
    val isCredit: Boolean,
    val settled: Boolean = false,
    // When the transaction happened, as chosen by the user via the date picker
    // (UTC-midnight epoch millis). Distinct from [createdAt], which is the audit
    // timestamp of when the row was logged. Rows migrated from schema v1 default
    // entryDate to their createdAt.
    val entryDate: Long = System.currentTimeMillis(),
    val createdAt: Long = System.currentTimeMillis(),
    @ColumnInfo(defaultValue = "'CHF'") val currencyCode: String = "CHF",
) {
    /** Signed contribution to the balance; settled entries contribute nothing. */
    val signedOutstanding: Long
        get() = if (settled) 0L else if (isCredit) amountCents else -amountCents
}

/** Outstanding amount in one currency only; never net CHF against EUR. */
fun balanceForCurrency(entries: List<Entry>, currencyCode: String): Long =
    entries.filter { it.currencyCode == currencyCode }.sumOf { it.signedOutstanding }

/** A person, outstanding balance in the selected currency, and open entry count across all currencies. */
data class PersonWithBalance(
    val person: Person,
    val balanceCents: Long,
    val openEntryCount: Long,
) {
    // A zero net balance can also mean two open entries cancel each other out.
    val canDelete: Boolean get() = openEntryCount == 0L
}
