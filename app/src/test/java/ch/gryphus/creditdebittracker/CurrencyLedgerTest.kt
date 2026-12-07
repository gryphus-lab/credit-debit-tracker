package ch.gryphus.creditdebittracker

import ch.gryphus.creditdebittracker.data.Entry
import ch.gryphus.creditdebittracker.data.balanceForCurrency
import org.junit.Assert.assertEquals
import org.junit.Test

class CurrencyLedgerTest {
    @Test
    fun mixedCurrencies_doNotCancelEachOther() {
        val entries = listOf(
            Entry(personId = 1, note = "CHF loan", amountCents = 10_000, isCredit = true, currencyCode = "CHF"),
            Entry(personId = 1, note = "EUR loan", amountCents = 5_000, isCredit = false, currencyCode = "EUR"),
        )

        assertEquals(10_000L, balanceForCurrency(entries, "CHF"))
        assertEquals(-5_000L, balanceForCurrency(entries, "EUR"))
    }

    @Test
    fun settledEntries_doNotAffectSelectedCurrency() {
        val entries = listOf(
            Entry(personId = 1, note = "Open", amountCents = 700, isCredit = true, currencyCode = "EUR"),
            Entry(personId = 1, note = "Paid", amountCents = 500, isCredit = false, settled = true, currencyCode = "EUR"),
            Entry(personId = 1, note = "Other", amountCents = 2_000, isCredit = true, currencyCode = "CHF"),
        )

        assertEquals(700L, balanceForCurrency(entries, "EUR"))
        assertEquals(2_000L, balanceForCurrency(entries, "CHF"))
    }
}
