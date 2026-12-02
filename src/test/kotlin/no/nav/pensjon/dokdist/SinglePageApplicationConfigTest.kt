package no.nav.pensjon.dokdist

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.*
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.*
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient
import org.springframework.context.annotation.*
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.web.SecurityFilterChain
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.web.servlet.client.RestTestClient
import org.springframework.test.web.servlet.client.expectBody
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController

private const val INDEX_CONTENT = "Our test index"
private const val INDEX_JS_CONTENT = "var x = \"\""

@SpringBootTest(
    webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
    properties = ["spring.main.allow-bean-definition-overriding=true"],
)
@AutoConfigureRestTestClient
@Import(value = [
    SinglePageApplicationConfigTest.DisableSecurityConfig::class,
    SinglePageApplicationConfigTest.TestController::class,
])
@ActiveProfiles("test")
class SinglePageApplicationConfigTest(
    @Autowired private val client: RestTestClient,
) {

    @TestConfiguration
    @EnableWebSecurity
    class DisableSecurityConfig {
        @Bean
        fun filterChain(http: HttpSecurity): SecurityFilterChain = http.build()
    }

    @RestController
    class TestController {
        @GetMapping("/api/test")
        fun get(): ResponseEntity<String> = ResponseEntity.status(HttpStatus.NOT_FOUND).build()
    }

    @Test
    fun indexHtmlResponds() {
        client.get().uri("/index.html").exchange()
            .expectBody<String>().value { assertThat(it).contains(INDEX_CONTENT) }
    }

    @Test
    fun otherExistingStaticFilesResponds() {
        client.get().uri("/index.js").exchange()
            .expectBody<String>().value { assertThat(it).contains(INDEX_JS_CONTENT) }
    }

    @Test
    fun `non existing static file responds with 404`() {
        client.get().uri("/jadda.ts").exchange().expectStatus().isNotFound
    }

    @Test
    fun journalpostIsRedirectedToIndexHtml() {
        client.get().uri("/journalpost/123456").exchange()
            .expectBody<String>().value { assertThat(it).contains(INDEX_CONTENT) }
    }

    @Test
    fun handledRequestIsNotRedirected() {
        // Handled by TestController
        client.get().uri("/api/test").exchange().expectStatus().isNotFound
    }

    @Test
    fun `unhandled api requests responds with 404`() {
        client.get().uri("/api/unhandled").exchange().expectStatus().isNotFound
    }
}
