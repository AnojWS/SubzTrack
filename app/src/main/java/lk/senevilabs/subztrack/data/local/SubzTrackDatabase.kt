package lk.senevilabs.subztrack.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import java.time.LocalDate

@Database(
    entities = [SubscriptionEntity::class, LoanEntity::class, LoanPaymentEntity::class],
    version = 1,
)
@TypeConverters(Converters::class)
abstract class SubzTrackDatabase : RoomDatabase() {
    abstract fun subscriptionDao(): SubscriptionDao
    abstract fun loanDao(): LoanDao

    companion object {
        /** [seedSampleData] is for debug builds: real users must not start with fake bills. */
        fun create(context: Context, seedSampleData: Boolean): SubzTrackDatabase =
            Room.databaseBuilder(context, SubzTrackDatabase::class.java, "subztrack.db")
                .apply { if (seedSampleData) addCallback(SampleData) }
                .build()
    }
}

/** Runs once, when the database file is first created. */
internal object SampleData : RoomDatabase.Callback() {
    override fun onCreate(db: SupportSQLiteDatabase) {
        fun subscription(
            name: String, plan: String, cents: Long, date: LocalDate, category: String, color: Long,
        ) = db.execSQL(
            "INSERT INTO subscriptions (name, plan, amountCents, currency, cycle, " +
                "firstBillingDate, category, colorArgb, isActive) " +
                "VALUES (?, ?, ?, 'USD', 'MONTHLY', ?, ?, ?, 1)",
            arrayOf<Any>(name, plan, cents, date.toEpochDay(), category, color.toInt()),
        )
        subscription("Netflix", "Premium 4K Plan", 1999, LocalDate.of(2023, 10, 12), "ENTERTAINMENT", 0xFF000000)
        subscription("Spotify", "Family Plan", 1599, LocalDate.of(2023, 10, 15), "ENTERTAINMENT", 0xFF1DB954)
        subscription("Adobe Creative Cloud", "All Apps Plan", 7999, LocalDate.of(2023, 10, 18), "SOFTWARE", 0xFF231F20)
        subscription("Disney+", "Monthly Standard", 1399, LocalDate.of(2023, 10, 25), "ENTERTAINMENT", 0xFF113CCF)

        db.execSQL(
            "INSERT INTO loans (name, lender, type, principalCents, currency, annualRateBps, " +
                "termMonths, paymentCents, firstPaymentDate) " +
                "VALUES ('Car Loan', 'City Bank', 'VEHICLE', 1200000, 'USD', 900, 36, 38160, ?)",
            arrayOf<Any>(LocalDate.now().plusDays(5).toEpochDay()),
        )
    }
}
