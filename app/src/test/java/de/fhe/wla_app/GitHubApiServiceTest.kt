package de.fhe.wla_app

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import de.fhe.wla_app.storage.GitHubApiService
import de.fhe.wla_app.storage.models.search.RepositoriesResponse
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory

class GitHubApiServiceTest {
    private lateinit var server: MockWebServer
    private lateinit var api: GitHubApiService
    private val moshi: Moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()
    private val repositoriesResponseJsonAdapter = moshi.adapter(RepositoriesResponse::class.java)

    @Before
    fun setup() {
        server = MockWebServer()

        api = Retrofit.Builder()
            .baseUrl(server.url("/"))//Pass any base url like this
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build().create(GitHubApiService::class.java)
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    // for code coverage and conversion of different Response-Formats, one would test any endpoint
    @Test
    fun fetchRepositoriesByQuery_successful() = runTest {
        val repositoriesResponse = RepositoriesResponse(emptyList())
        val repositoriesResponseJsonString = repositoriesResponseJsonAdapter.toJson(repositoriesResponse)

        val res = MockResponse()
        res.setBody(repositoriesResponseJsonString)
        server.enqueue(res)

        val response = api.fetchRepositoriesByQuery("", null, perPage = null)
        server.takeRequest()

        assertNotNull(response.body())
        val body = response.body()!!

        assertEquals(repositoriesResponse, body)
    }

    @Test
    fun fetchRepositoriesByQuery_error() = runTest {
        val res = MockResponse()
        res.setResponseCode(404)
        server.enqueue(res)

        val response = api.fetchRepositoriesByQuery("", null, perPage = null)
        server.takeRequest()

        assertEquals(404, response.code())
        assertNull(response.body())
    }
}