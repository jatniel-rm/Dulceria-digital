package com.example

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.example.data.CandyItem
import com.example.ui.CandyProductCard
import com.example.ui.theme.MyApplicationTheme
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [36])
class GreetingScreenshotTest {

  @get:Rule val composeTestRule = createComposeRule()

  @Test
  fun greeting_screenshot() {
    val sampleCandy = CandyItem(
      id = 1,
      name = "Chocolates Turín Carajillo",
      sku = "750105531001",
      barcode = "750105531001",
      price = 185.00,
      isBulk = false,
      bulkUnit = "Pieza",
      location = "Estante Gourmet",
      notes = "Turín finos rellenos de Carajillo"
    )

    composeTestRule.setContent {
      MyApplicationTheme {
        CandyProductCard(
          candy = sampleCandy,
          onEdit = {},
          onDelete = {}
        )
      }
    }

    composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/greeting.png")
  }
}
