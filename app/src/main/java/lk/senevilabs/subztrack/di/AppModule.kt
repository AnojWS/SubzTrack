package lk.senevilabs.subztrack.di

import android.content.Context
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import lk.senevilabs.subztrack.BuildConfig
import lk.senevilabs.subztrack.data.local.LoanDao
import lk.senevilabs.subztrack.data.local.SubscriptionDao
import lk.senevilabs.subztrack.data.local.SubzTrackDatabase
import javax.inject.Singleton

/** Repositories are not listed here: their @Inject constructors are enough. */
@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides
    @Singleton
    fun database(@ApplicationContext context: Context): SubzTrackDatabase =
        SubzTrackDatabase.create(context, seedSampleData = BuildConfig.DEBUG)

    @Provides
    fun subscriptionDao(database: SubzTrackDatabase): SubscriptionDao = database.subscriptionDao()

    @Provides
    fun loanDao(database: SubzTrackDatabase): LoanDao = database.loanDao()
}
