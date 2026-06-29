package com.example

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.example.data.model.Animal
import com.example.ui.screens.BirdDetailModal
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
  fun bird_detail_modal_screenshot() {
    val mockBird = Animal(
        id = "sparrow",
        emoji = "🐦",
        imageUrl = "",
        nameEn = "House Sparrow",
        nameHi = "घरेलू गौरैया",
        nameGu = "ચકલી",
        scientificName = "Passer domesticus",
        localNameEn = "Sparrow",
        localNameHi = "गौरैया",
        localNameGu = "ચકલી",
        category = "Birds",
        lifestyle = "Diurnal",
        diet = "Omnivore",
        eatEn = "Seeds, grains, and small insects",
        eatHi = "बीज, अनाज और छोटे कीड़े",
        eatGu = "બીજ, અનાજ અને નાના જીવડાં",
        liveEn = "Urban and suburban areas",
        liveHi = "शहरी और उपनगरीय क्षेत्र",
        liveGu = "શહેરી અને ગ્રામીણ વિસ્તારો",
        lifespan = "3-5 years",
        size = "16 cm",
        weight = "30 g",
        color = "Brown and Grey",
        speed = "40 km/h",
        babyNameEn = "Chick",
        babyNameHi = "चूजा",
        babyNameGu = "બચ્ચું",
        groupNameEn = "Host",
        groupNameHi = "झुंड",
        groupNameGu = "ટોળું",
        conservationStatus = "Least Concern",
        footprints = "Small hopping prints with three thin front toes and one back toe",
        canFly = true,
        canSwim = false,
        isDangerous = false,
        interestingFactsEn = "They live in close contact with humans|They are very social",
        interestingFactsHi = "वे मनुष्यों के निकट संपर्क में रहते हैं|वे बहुत सामाजिक होते हैं",
        interestingFactsGu = "તેઓ મનુષ્યોની નજીક રહે છે|તેઓ ખૂબ સામાજિક હોય છે",
        funFactsEn = "Sparrows can swim to escape predators|They dust bathe to stay clean",
        funFactsHi = "गौरैया शिकारियों से बचने के लिए तैर सकती हैं|वे साफ रहने के लिए धूल में स्नान करती हैं",
        funFactsGu = "ચકલી શિકારીઓથી બચવા માટે તરી શકે છે|તેઓ સાફ રહેવા માટે ધૂળમાં સ્નાન કરે છે",
        soundTranscriptionEn = "Chirp Chirp",
        soundTranscriptionHi = "चीं चीं",
        soundTranscriptionGu = "ચીં ચીં",
        soundMimicText = "chirp"
    )

    composeTestRule.setContent {
      MyApplicationTheme {
        BirdDetailModal(
          animal = mockBird,
          lang = "en",
          onDismissRequest = {},
          onSpeak = {},
          onViewFullDetail = {}
        )
      }
    }

    composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/bird_detail_modal.png")
  }
}
