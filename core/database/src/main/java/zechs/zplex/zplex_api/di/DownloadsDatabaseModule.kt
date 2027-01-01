package zechs.zplex.zplex_api.di

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import zechs.zplex.zplex_api.data.local.downloads.DownloadDao
import zechs.zplex.zplex_api.data.local.downloads.DownloadsDatabase
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DownloadsDatabaseModule {

    @Provides
    @Singleton
    fun provideDownloadsDatabase(
        @ApplicationContext context: Context
    ): DownloadsDatabase = Room.databaseBuilder(
        context,
        DownloadsDatabase::class.java,
        DownloadsDatabase.NAME
    ).fallbackToDestructiveMigration(dropAllTables = true).build()

    @Provides
    @Singleton
    fun provideDownloadDao(database: DownloadsDatabase): DownloadDao = database.downloadDao()
}
