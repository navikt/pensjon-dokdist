package no.nav.pensjon.dokdist

import com.ninjasquad.springmockk.MockkBean
import io.mockk.every
import no.nav.pensjon.dokdist.brevmetadata.BrevmetadataService
import no.nav.pensjon.dokdist.dokarkiv.DokarkivService
import no.nav.pensjon.dokdist.dokdistfordeling.DistribuerJournalpostService
import no.nav.pensjon.dokdist.saf.SafService
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Import
import org.springframework.core.annotation.Order
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.web.SecurityFilterChain
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.web.servlet.client.RestTestClient

@SpringBootTest(
    webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
    properties = ["spring.main.allow-bean-definition-overriding=true"],
)
@AutoConfigureRestTestClient
@ActiveProfiles("test")
@Import(FeilmeldingIResponsTest.PermitAllSecurityConfig::class)
class FeilmeldingIResponsTest(
    @param:Autowired private val client: RestTestClient,
) {
    @MockkBean
    private lateinit var saf: SafService

    @MockkBean
    private lateinit var brevmetadata: BrevmetadataService

    @MockkBean
    private lateinit var dokarkiv: DokarkivService

    @MockkBean
    private lateinit var distribuerJournalpost: DistribuerJournalpostService

    @TestConfiguration
    class PermitAllSecurityConfig {
        @Bean
        @Order(0)
        fun permitAllFilterChain(http: HttpSecurity): SecurityFilterChain =
            http
                .securityMatcher("/api/**", "/error")
                .csrf { it.disable() }
                .authorizeHttpRequests { it.anyRequest().permitAll() }
                .build()
    }

    @Test
    fun `feilrespons inneholder message fra exception`() {
        every { saf.fetchJournal("999") } returns null

        client.get().uri("/api/journalpost/999").exchange()
            .expectStatus().isNotFound
            .expectBody().jsonPath("$.message").isEqualTo("Journalpost finnes ikke: 999")
    }
}
