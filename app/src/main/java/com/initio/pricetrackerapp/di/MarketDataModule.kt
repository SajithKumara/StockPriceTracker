package com.initio.pricetrackerapp.di

import com.initio.core.network.OkHttpWebSocketClient
import com.initio.core.network.WebSocketClient
import com.initio.pricetrackerapp.feature.market.data.repository.MarketRepositoryImpl
import com.initio.pricetrackerapp.feature.market.domain.repository.MarketRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class MarketDataModule {
    @Binds
    @Singleton
    abstract fun bindMarketRepository(
        repository: MarketRepositoryImpl,
    ): MarketRepository

    companion object {
        @Provides
        @Singleton
        fun provideOkHttpClient(): OkHttpClient = OkHttpClient()

        @Provides
        @Singleton
        fun provideWebSocketClient(
            okHttpClient: OkHttpClient,
        ): WebSocketClient = OkHttpWebSocketClient(okHttpClient)
    }
}
