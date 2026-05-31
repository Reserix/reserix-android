package com.athenialabs.reserix.di

import com.athenialabs.reserix.core.config.ApiMode
import com.athenialabs.reserix.core.config.AppEnvironment
import com.athenialabs.reserix.data.repository.MockAuthRepository
import com.athenialabs.reserix.data.repository.MockMovieRepository
import com.athenialabs.reserix.data.repository.MockReservationRepository
import com.athenialabs.reserix.data.repository.MockSeatRepository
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
            allowMockFallback = true,
            enableNetworkLogging = true
        )
    }

    @Provides
    @Singleton
    fun provideAuthRepository(
        environment: AppEnvironment,
        mockRepository: MockAuthRepository,
        realRepository: RealAuthRepository
    ): AuthRepository {
        return if (environment.apiMode == ApiMode.REAL) realRepository else mockRepository
    }

    @Provides
    @Singleton
    fun provideMovieRepository(
        environment: AppEnvironment,
        mockRepository: MockMovieRepository,
        realRepository: RealMovieRepository
    ): MovieRepository {
        return if (environment.apiMode == ApiMode.REAL) realRepository else mockRepository
    }

    @Provides
    @Singleton
    fun provideReservationRepository(
        environment: AppEnvironment,
        mockRepository: MockReservationRepository,
        realRepository: RealReservationRepository
    ): ReservationRepository {
        return if (environment.apiMode == ApiMode.REAL) realRepository else mockRepository
    }

    @Provides
    @Singleton
    fun provideSeatRepository(
        environment: AppEnvironment,
        mockRepository: MockSeatRepository,
        realRepository: RealSeatRepository
    ): SeatRepository {
        return if (environment.apiMode == ApiMode.REAL) realRepository else mockRepository
    }
}
