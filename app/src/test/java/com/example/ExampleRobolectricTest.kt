package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `app name and athena credit match requirements`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("Privacy Display", context.getString(R.string.app_name))
        assertEquals(
            "Production of Athena by Evanson Marechu",
            context.getString(R.string.athena_credit)
        )
    }
}
