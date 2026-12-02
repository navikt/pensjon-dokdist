package no.nav.pensjon.dokdist

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.web.servlet.client.RestTestClient
import org.springframework.test.web.servlet.client.expectBody

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
@ActiveProfiles("test")
class HealthControllerTest(
    @Autowired private val client: RestTestClient,
) {
    @Test
    fun isAliveResponds() {
        client.get().uri("/api/internal/isAlive").exchange()
            .expectBody<String>().value { assertThat(it).contains("alive") }
    }

    @Test
    fun isReadyResponds() {
        client.get().uri("/api/internal/isReady").exchange()
            .expectBody<String>().value { assertThat(it).contains("ready") }
    }

}
