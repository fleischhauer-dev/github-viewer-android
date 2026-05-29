package de.fhe.wla_app

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onChildren
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.navigation.compose.ComposeNavigator
import androidx.navigation.testing.TestNavHostController
import androidx.test.ext.junit.runners.AndroidJUnit4
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
@HiltAndroidTest
class PaidSearchScreenTest {
    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)
    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<MainActivity>()
    private lateinit var navController: TestNavHostController

    @Before
    fun setupAppNavHost() {
        hiltRule.inject()
        /* as setContent is already called in MainActivity
        composeRule.setContent {
            navController = TestNavHostController(LocalContext.current)
            navController.navigatorProvider.addNavigator(ComposeNavigator())
            AppComposable(navController = navController)
        }
         */
        navController = TestNavHostController(composeRule.activity)
        navController.navigatorProvider.addNavigator(ComposeNavigator())
        composeRule.activity.setNavController(navController)
    }

    @Test
    fun searchListItem_click_navigateToDetailScreen() {
        val searchListTestTag = composeRule.activity.getString(R.string.test_tag_search_list)
        val queryTextFieldTestTag = composeRule.activity.getString(R.string.test_tag_query_text_field)
        val detailContent = composeRule.activity.getString(R.string.test_tag_detail_content)
        val longerTimeout = 3000L

        composeRule.apply {
            onNodeWithTag(queryTextFieldTestTag)
                .assertExists()
                .assertIsDisplayed()
                .performTextInput("Y")

            waitUntil(
                timeoutMillis = longerTimeout
            ) {
                onAllNodesWithTag(searchListTestTag)
                    .fetchSemanticsNodes().size == 1
            }

            onNodeWithTag(searchListTestTag)
                .assertExists()
                .assertIsDisplayed()

            onNodeWithTag(searchListTestTag)
                .onChildren()
                .assertCountEquals(1)

            onNodeWithTag(searchListTestTag)
                .onChildren()
                .onFirst()
                .assertHasClickAction()
                .performClick()

            waitUntil {
                onAllNodesWithTag(detailContent)
                    .fetchSemanticsNodes().size == 1
            }

            onNodeWithTag(detailContent)
                .assertExists()
                .assertIsDisplayed()
        }
    }
}