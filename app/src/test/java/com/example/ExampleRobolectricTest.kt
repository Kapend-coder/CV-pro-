package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.ui.theme.CVLayoutStyle
import com.example.ui.theme.CVModelRegistry
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("CV Pro", appName)
  }

  @Test
  fun `all CV layout styles are represented in model registry`() {
    val usedLayouts = CVModelRegistry.models.map { it.layoutStyle }.toSet()
    assertEquals(CVLayoutStyle.entries.toSet(), usedLayouts)
  }
}
