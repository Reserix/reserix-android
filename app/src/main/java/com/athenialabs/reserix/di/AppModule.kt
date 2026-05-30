package com.athenialabs.reserix.di

import com.athenialabs.reserix.data.repository.MockMovieRepository
import com.athenialabs.reserix.data.repository.MockReservationRepository
import com.athenialabs.reserix.data.repository.MockSeatRepository
import com.athenialabs.reserix.domain.repository.MovieRepository
import com.athenialabs.reserix.domain.repository.ReservationRepository
import com.athenialabs.reserix.domain.repository.SeatRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AppModule {

    @Binds
    @Singleton
    abstract fun bindMovieRepository(
        repository: MockMovieRepository
    ): MovieRepository

    @Binds
    @Singleton
    abstract fun bindReservationRepository(
        repository: MockReservationRepository
    ): ReservationRepository

    @Binds
    @Singleton
    abstract fun bindSeatRepository(
        repository: MockSeatRepository
    ): SeatRepository
}