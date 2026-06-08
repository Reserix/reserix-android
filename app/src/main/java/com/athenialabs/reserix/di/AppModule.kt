package com.athenialabs.reserix.di

import com.athenialabs.reserix.core.config.ApiMode
import com.athenialabs.reserix.core.config.AppEnvironment
import com.athenialabs.reserix.data.repository.RealAuthRepository
import com.athenialabs.reserix.data.repository.RealMovieRepository
import com.athenialabs.reserix.data.repository.RealReservationRepository
import com.athenialabs.reserix.data.repository.RealSeatRepository
import com.athenialabs.reserix.domain.repository.AuthRepository
import com.athenialabs.reserix.domain.repository.MovieRepository
import com.athenialabs.reserix.domain.repository.ReservationRepository
import com.athenialabs.reserix.domain.repository.SeatRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideAppEnvironment(): AppEnvironment {
        return AppEnvironment(
            apiMode = ApiMode.REAL,
            baseUrl = AppEnvironment.DEFAULT_BASE_URL,
            enableNetworkLogging = true
        )
    }

    @Provides
    @Singleton
    fun provideAuthRepository(
        realRepository: RealAuthRepository
    ): AuthRepository = realRepository

    @Provides
    @Singleton
    fun provideMovieRepository(
        realRepository: RealMovieRepository
    ): MovieRepository = realRepository

    @Provides
    @Singleton
    fun provideReservationRepository(
        realRepository: RealReservationRepository
    ): ReservationRepository = realRepository

    @Provides
    @Singleton
    fun provideSeatRepository(
        realRepository: RealSeatRepository
    ): SeatRepository = realRepository
}
