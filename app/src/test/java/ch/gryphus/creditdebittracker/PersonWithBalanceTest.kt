package ch.gryphus.creditdebittracker

import ch.gryphus.creditdebittracker.data.Person
import ch.gryphus.creditdebittracker.data.PersonWithBalance
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PersonWithBalanceTest {
    private val person = Person(id = 1, name = "Alex")

    @Test
    fun settledAccount_canBeDeleted() {
        assertTrue(PersonWithBalance(person, balanceCents = 0, openEntryCount = 0).canDelete)
    }

    @Test
    fun offsettingOpenEntries_cannotBeDeletedEvenWithZeroBalance() {
        assertFalse(PersonWithBalance(person, balanceCents = 0, openEntryCount = 2).canDelete)
    }

    @Test
    fun outstandingBalance_cannotBeDeleted() {
        assertFalse(PersonWithBalance(person, balanceCents = 500, openEntryCount = 1).canDelete)
    }
}
