package ch.gryphus.creditdebittracker

import ch.gryphus.creditdebittracker.data.backup.BackupData
import ch.gryphus.creditdebittracker.data.backup.BackupEntry
import ch.gryphus.creditdebittracker.data.backup.BackupPerson
import ch.gryphus.creditdebittracker.data.backup.BackupSerializer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupSerializerTest {

    private fun sample() = BackupData(
        version = 1,
        exportedAt = 1_700_000_000_000L,
        themeMode = "DARK",
        currencyCode = "CHF",
        people = listOf(
            BackupPerson(
                name = "Ada",
                entries = listOf(
                    BackupEntry(
                        "Lunch", 1234, isCredit = true, settled = false,
                        entryDate = 1_690_000_000_000L, createdAt = 1L,
                    ),
                    BackupEntry(
                        "Taxi", 500, isCredit = false, settled = true,
                        entryDate = 1_695_000_000_000L, createdAt = 2L,
                    ),
                ),
            ),
            BackupPerson(name = "Grace", entries = emptyList()),
        ),
    )

    @Test
    fun encode_then_decode_roundTrips() {
        val data = sample()
        val json = BackupSerializer.encode(data)
        val back = BackupSerializer.decode(json)
        assertEquals(data, back)
    }

    @Test
    fun encode_producesReadableJson() {
        val json = BackupSerializer.encode(sample())
        assertTrue(json.contains("\"currencyCode\": \"CHF\""))
        assertTrue(json.contains("\"name\": \"Ada\""))
        assertTrue(json.contains("\"amountCents\": 1234"))
        assertTrue(json.contains("\"entryDate\": 1690000000000"))
    }

    @Test
    fun entryDate_roundTrips() {
        val back = BackupSerializer.decode(BackupSerializer.encode(sample()))
        val first = back?.people?.first()?.entries?.first()
        assertEquals(1_690_000_000_000L, first?.entryDate)
    }

    @Test
    fun decode_v1Backup_defaultsEntryDateToZero() {
        // A v1 backup predates entryDate; it must still decode, with entryDate
        // defaulting to 0 (import then falls back to createdAt / now).
        val json = """
            {
              "version": 1,
              "currencyCode": "CHF",
              "people": [
                { "name": "Bob", "entries": [
                  { "note": "x", "amountCents": 10, "isCredit": true, "createdAt": 42 }
                ] }
              ]
            }
        """.trimIndent()
        val entry = BackupSerializer.decode(json)?.people?.first()?.entries?.first()
        assertEquals(0L, entry?.entryDate)
        assertEquals(42L, entry?.createdAt)
    }

    @Test
    fun decode_rejectsGarbage() {
        assertNull(BackupSerializer.decode("not json"))
        assertNull(BackupSerializer.decode(""))
        assertNull(BackupSerializer.decode("{ \"unterminated\": "))
    }

    @Test
    fun decode_toleratesUnknownKeysAndMissingOptionals() {
        // Extra key + omitted optionals (settled/createdAt default).
        val json = """
            {
              "version": 1,
              "currencyCode": "EUR",
              "futureField": "ignored",
              "people": [
                { "name": "Bob", "entries": [ { "note": "x", "amountCents": 10, "isCredit": true } ] }
              ]
            }
        """.trimIndent()
        val data = BackupSerializer.decode(json)
        assertEquals("EUR", data?.currencyCode)
        assertEquals("Bob", data?.people?.first()?.name)
        val entry = data?.people?.first()?.entries?.first()
        assertEquals(10L, entry?.amountCents)
        assertEquals(false, entry?.settled) // default applied
    }

    @Test
    fun v3Backup_preservesMixedCurrencyEntries() {
        val data = BackupData(
            people = listOf(
                BackupPerson(
                    name = "Ada",
                    entries = listOf(
                        BackupEntry("CHF loan", 1_000, isCredit = true, currencyCode = "CHF"),
                        BackupEntry("EUR loan", 2_000, isCredit = false, currencyCode = "EUR"),
                    ),
                ),
            ),
        )
        val restored = BackupSerializer.decode(BackupSerializer.encode(data))!!
        assertEquals(3, restored.version)
        assertEquals(listOf("CHF", "EUR"), restored.people.first().entries.map { restored.currencyFor(it) })
    }

    @Test
    fun oldBackup_usesItsGlobalCurrencyForEntries() {
        val json = """
            {
              "version": 2,
              "currencyCode": "EUR",
              "people": [
                { "name": "Ada", "entries": [ { "note": "Old", "amountCents": 10, "isCredit": true } ] }
              ]
            }
        """.trimIndent()
        val restored = BackupSerializer.decode(json)!!
        assertNull(restored.people.first().entries.first().currencyCode)
        assertEquals("EUR", restored.currencyFor(restored.people.first().entries.first()))
    }

    @Test
    fun fileName_isTimestamped() {
        assertEquals("credit-debit-backup-2026-10-26.json", BackupSerializer.fileName("2026-10-26"))
    }
}
