import androidx.activity.ComponentActivity
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onChildren
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import de.fhe.wla_app.utils.PreviewData
import de.fhe.wla_app.utils.enums.PageState
import de.fhe.wla_app.view.search.SearchContent
import org.junit.Rule
import org.junit.Test
import de.fhe.wla_app.R

class FreeSearchPageTest {
    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    @OptIn(ExperimentalMaterial3Api::class)
    @Test
    fun searchListItem_notClickable() {
        rule.setContent { SearchContent(
            repositoriesPageState = PageState.Success(
                listOf(PreviewData.repositoryItem)
            ),
            searchQueryState = "",
            isLoadingPreviousPageState = false,
            isLoadingNextPageState = false,
            isPaginating = { false },
            isLastPage = { false },
            fetchPreviousRepositories = {  },
            fetchMoreRepositories = {  },
            scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(),
            expandHeader = {},
        ) }
        val searchListTestTag = rule.activity.getString(R.string.test_tag_search_list)

        rule.onNodeWithTag(searchListTestTag).assertExists()

        rule.onNodeWithTag(searchListTestTag)
            .onChildren()
            .assertCountEquals(1)

        rule.onNodeWithTag(searchListTestTag)
            .onChildren()
            .onFirst()
            .assertHasNoClickAction()
    }
}