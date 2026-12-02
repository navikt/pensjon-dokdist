package no.nav.pensjon.dokdist

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.boot.http.client.ClientHttpRequestFactoryBuilder
import org.springframework.boot.http.client.HttpClientSettings
import org.springframework.boot.http.client.HttpRedirects
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.server.LocalServerPort
import org.springframework.http.HttpHeaders
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.web.servlet.client.RestTestClient
import org.springframework.test.web.servlet.client.expectBody

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class WebSecurityConfigTest(
    @param:LocalServerPort private val port: Int,
) {
    private val baseUrl = "http://localhost:$port"
    private val authRedirectUrl = "/oauth2/authorization/azure"

    private val client = RestTestClient
        .bindToServer(
            ClientHttpRequestFactoryBuilder.detect()
                .build(HttpClientSettings.defaults().withRedirects(HttpRedirects.DONT_FOLLOW))
        )
        .baseUrl(baseUrl)
        .build()

    @Test
    fun nonProtectedResponds() {
        client.get().uri("/api/internal/isAlive").exchange()
            .expectBody<String>().value { assertThat(it).contains("alive") }
        client.get().uri("/api/internal/isReady").exchange()
            .expectBody<String>().value { assertThat(it).contains("ready") }
    }

    @Test
    fun indexIsSecured() {
        client.get().uri("/index.html").exchange().isSecured()
    }

    @Test
    fun journalpostIsSecured() {
        client.get().uri("/journalpost/12345").exchange().isSecured()
    }

    @Test
    fun journalpostInfoIsSecured() {
        client.get().uri("/api/journalpost/12345").exchange().isSecured()
    }

    @Test
    fun distribuerJournalpostIsSecured() {
        client.post().uri("/api/journalpost/12314/send")
            .body(DistribuerRequest("FS", null))
            .exchange()
            .isSecured()
    }

    private fun RestTestClient.ResponseSpec.isSecured() {
        expectStatus().isFound
        expectHeader().valueEquals(HttpHeaders.LOCATION, authRedirectUrl)
    }
}
