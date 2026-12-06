package com.gondroid.evaluation.presentation.di

import android.content.Context
import com.gondroid.evaluation.presentation.summary.ReviewPrompter
import com.gondroid.evaluation.presentation.summary.SharedPreferencesReviewPromptStore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object ReviewPromptModule {

    @Provides
    @Singleton
    fun provideReviewPrompter(@ApplicationContext context: Context): ReviewPrompter =
        ReviewPrompter(
            SharedPreferencesReviewPromptStore(
                context.getSharedPreferences(
                    SharedPreferencesReviewPromptStore.PREFS_NAME,
                    Context.MODE_PRIVATE
                )
            )
        )
}
