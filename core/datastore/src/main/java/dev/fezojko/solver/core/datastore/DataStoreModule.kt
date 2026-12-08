package dev.fezojko.solver.core.datastore

import dev.fezojko.solver.core.datastore.impl.SudokuPreferencesRepositoryImpl
import dev.fezojko.solver.core.datastore.impl.UiPreferencesRepositoryImpl
import dev.fezojko.solver.core.datastore.`interface`.SudokuPreferencesRepository
import dev.fezojko.solver.core.datastore.`interface`.UiPreferencesRepository
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val dataStoreModule = module {
    single<SudokuPreferencesRepository> {
        SudokuPreferencesRepositoryImpl(
            context = androidContext()
        )
    }

    single<UiPreferencesRepository> {
        UiPreferencesRepositoryImpl(
            context = androidContext()
        )
    }
}
