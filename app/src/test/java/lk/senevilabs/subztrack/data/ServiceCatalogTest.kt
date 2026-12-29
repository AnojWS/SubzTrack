package lk.senevilabs.subztrack.data

import androidx.compose.ui.graphics.vector.addPathNodes
import lk.senevilabs.subztrack.data.model.Category
import lk.senevilabs.subztrack.data.model.KnownServices
import lk.senevilabs.subztrack.data.model.ServiceCatalog
import lk.senevilabs.subztrack.data.model.initialOf
import lk.senevilabs.subztrack.data.model.takeBadge
import lk.senevilabs.subztrack.features.add_subscription.SubscriptionFormUiState
import lk.senevilabs.subztrack.features.add_subscription.toForm
import lk.senevilabs.subztrack.ui.components.relativeLabel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class ServiceCatalogTest {
    @Test
    fun `names are found whatever the spacing and case`() {
        listOf("netflix", " Netflix ", "NETFLIX").forEach { assertEquals("Netflix", ServiceCatalog.find(it)?.name) }
        assertEquals("Disney+", ServiceCatalog.find("disney plus")?.name)
        assertEquals("ChatGPT", ServiceCatalog.find("OpenAI")?.name)
        listOf("", " ", "Net", "Corner shop").forEach { assertNull(it, ServiceCatalog.find(it)) }
    }

    @Test
    fun `suggestions put the closest name first`() {
        assertEquals("Netflix", ServiceCatalog.suggest("ne").first().name)
        assertEquals("Spotify", ServiceCatalog.suggest("sp").first().name)
        assertTrue(ServiceCatalog.suggest("music").any { it.name == "Apple Music" })
        assertTrue(ServiceCatalog.suggest("e").size <= 4)
        assertTrue(ServiceCatalog.suggest("  ").isEmpty())
        assertTrue(ServiceCatalog.suggest("zzzz").isEmpty())
    }

    @Test
    fun `every service is reachable and every logo can be drawn`() {
        KnownServices.forEach { service ->
            assertEquals(service.name, ServiceCatalog.find(service.name)?.name)
            service.logoPath?.let { assertTrue(service.name, addPathNodes(it).isNotEmpty()) }
        }
        assertEquals(12, ServiceCatalog.popular.size)
    }

    @Test
    fun `badges hold two characters and keep emoji whole`() {
        assertEquals("AB", "ABC".takeBadge())
        assertEquals("🎬🎵", "🎬🎵x".takeBadge())
        assertEquals("🎬", initialOf(" 🎬 films"))
        assertEquals("", initialOf(" "))
    }

    @Test
    fun `choosing a service fills the form and own letters survive saving`() {
        val form = SubscriptionFormUiState(amount = "5", colorArgb = 7, badge = "X")
            .withService(ServiceCatalog.find("GitHub")!!)
        assertEquals(Category.SOFTWARE, form.category)
        assertNull(form.toSubscription()!!.badge)
        assertNull(form.toSubscription()!!.colorArgb)
        assertTrue(form.suggestions.isEmpty())

        val own = form.copy(badge = "GH").toSubscription()!!
        assertEquals("GH", own.toForm().badge)
        // Letters were chosen over the logo and then erased.
        assertEquals("G", form.copy(badge = "").toSubscription()!!.badge)
        assertNull(form.copy(name = "Corner shop", badge = " ").toSubscription()!!.badge)
        assertNotNull(SubscriptionFormUiState().withName("Vodafone").takeIf { it.category == Category.UTILITIES })
    }

    @Test
    fun `dates close by are named`() {
        val today = LocalDate.of(2026, 12, 29)
        assertEquals("Today", today.relativeLabel(today))
        assertEquals("Tomorrow", today.plusDays(1).relativeLabel(today))
        assertEquals("In 6 days", today.plusDays(6).relativeLabel(today))
        assertEquals("In 7 days", today.plusDays(7).relativeLabel(today))
        assertTrue("2027" !in today.plusDays(8).relativeLabel(today))
        assertTrue("2027" in today.plusDays(330).relativeLabel(today))
    }
}
