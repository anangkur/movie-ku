package com.anangkur.movieku.feature.main

import android.app.Application
import android.content.Context
import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.anangkur.movieku.data.DataSource
import com.anangkur.movieku.data.Repository
import org.junit.Before
import org.junit.Test
import org.junit.Rule
import com.anangkur.movieku.BuildConfig.*
import org.mockito.kotlin.argumentCaptor
import org.mockito.kotlin.capture
import org.mockito.kotlin.eq
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify

class MainViewModelTest {

    @get:Rule var instantExecutorRule = InstantTaskExecutorRule()
    private lateinit var repository: Repository
    private lateinit var application: Application
    private lateinit var context: Context
    private lateinit var viewModel: MainViewModel

    @Before
    fun setupViewModel(){
        application = mock()
        context = mock()
        // The repository is the collaborator under verification, so it must be a mock.
        repository = mock()
        viewModel = MainViewModel(application, repository)
    }

    @Test
    fun getTvPopular() {
        with(viewModel){
            getTvPopular(1)
            argumentCaptor<DataSource.GetDataCallback>().apply {
                verify(repository).getData(eq(1), eq(tvUrl), eq(popularUrl), capture())
            }
        }
    }

    @Test
    fun getTvNew() {
    }

    @Test
    fun getTvRating() {
    }

    @Test
    fun getHorizontalData() {
    }

    @Test
    fun getVerticalData() {
    }

    @Test
    fun getSliderData() {
    }

    @Test
    fun saveFirebaseMessagingToken() {
    }

    @Test
    fun loadFirebaseMessagingToken() {
    }
}