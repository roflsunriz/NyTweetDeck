package dev.nytweetdeck.android

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import dev.nytweetdeck.android.data.AccountStore
import dev.nytweetdeck.android.data.TimelineRepository
import dev.nytweetdeck.android.xapi.XApiEnvironment
import dev.nytweetdeck.android.xapi.XSessionCredentials
import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Reads a real home timeline directly through the saved Web session.
 *
 * This deliberately avoids the deck's navigation UI so it can verify the Web session headers
 * regardless of the user's column-swipe preference.
 */
@RunWith(AndroidJUnit4::class)
class LiveSavedSessionSmokeTest {
    @Test
    fun savedSessionAuthenticatesTheHomeTimeline() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val account = AccountStore(File(context.noBackupFilesDir, "accounts/accounts.json"))
            .selectedAccount()
        assumeTrue("保存済み検証アカウントがない環境では実Xテストを省略します。", account != null)
        val selectedAccount = requireNotNull(account)
        val environment = XApiEnvironment(context) { XSessionCredentials.from(selectedAccount) }

        val page = TimelineRepository(environment.graphQlClient()).load(
            selectedAccount,
            "homeForYou",
            language = "ja",
        )

        assertTrue("保存済みXセッションでホーム投稿を取得できませんでした。", page.posts.isNotEmpty())
    }
}
