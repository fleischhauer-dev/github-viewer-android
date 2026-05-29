package de.fhe.wla_app

import android.app.Application
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import de.fhe.wla_app.utils.HelperFunctions
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import io.mockk.slot
import io.mockk.verify
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
class HelperFunctionsTest {
    @Test
    fun `openUrlInBrowser should launch a browser with the given URL`() {
        // Arrange
        val mockContext: Context = mockk(relaxed = true)
        val url = "https://www.example.com"
        val expectedIntent = slot<Intent>()

        every { mockContext.startActivity(capture(expectedIntent)) } just runs

        // Act
        HelperFunctions.openUrlInBrowser(mockContext, url)

        // Assert
        assertEquals(Intent.ACTION_VIEW, expectedIntent.captured.action)
        assertEquals(Uri.parse(url), expectedIntent.captured.data)
    }
}