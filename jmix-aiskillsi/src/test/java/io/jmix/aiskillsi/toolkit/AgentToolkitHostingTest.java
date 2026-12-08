package io.jmix.aiskillsi.toolkit;

import io.jmix.aiskillsi.AiskillsiTestConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * The toolkit is fetched over real HTTP without a session, as {@code curl ... | bash} does, while the rest of
 * the application still asks for a login.
 */
@SpringBootTest(classes = AiskillsiTestConfiguration.class, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class AgentToolkitHostingTest {

    @LocalServerPort
    int port;
    @Autowired
    AgentToolkit toolkit;

    private final HttpClient http = HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NEVER).build();

    private HttpResponse<byte[]> get(String path) throws Exception {
        return http.send(HttpRequest.newBuilder(URI.create("http://localhost:" + port + path)).GET().build(),
                HttpResponse.BodyHandlers.ofByteArray());
    }

    @Test
    void servesTheInstallersWithoutALoginPointingAtItself() throws Exception {
        HttpResponse<byte[]> sh = get("/aiskillsi/toolkit/v3/install.sh");

        assertThat(sh.statusCode()).isEqualTo(200);
        assertThat(sh.headers().firstValue("Content-Type")).hasValueSatisfying(t -> assertThat(t).startsWith("text/plain"));
        String text = new String(sh.body(), StandardCharsets.UTF_8);
        assertThat(text).contains("\"http://localhost:" + port + "/aiskillsi/toolkit/${CONTENT_REF}/${REPO_NAME}-${CONTENT_REF}.tar.gz\"")
                .doesNotContain("codeload.github.com");
        assertThat(sh.headers().firstValue("Set-Cookie")).isEmpty();

        HttpResponse<byte[]> ps1 = get("/aiskillsi/toolkit/v2/install.ps1");
        assertThat(ps1.statusCode()).isEqualTo(200);
        assertThat(new String(ps1.body(), StandardCharsets.UTF_8))
                .contains("\"http://localhost:" + port + "/aiskillsi/toolkit/$ContentRef/$($script:RepoName)-$ContentRef.zip\"");
    }

    @Test
    void servesTheArchives() throws Exception {
        HttpResponse<byte[]> tarGz = get("/aiskillsi/toolkit/v3/jmix-agent-toolkit-v3.tar.gz");

        assertThat(tarGz.statusCode()).isEqualTo(200);
        assertThat(tarGz.headers().firstValue("Content-Type")).contains("application/gzip");
        assertThat(tarGz.body()).isEqualTo(toolkit.archive("v3", "jmix-agent-toolkit-v3.tar.gz").orElseThrow());

        HttpResponse<byte[]> zip = get("/aiskillsi/toolkit/v2/jmix-agent-toolkit-v2.zip");
        assertThat(zip.statusCode()).isEqualTo(200);
        assertThat(zip.headers().firstValue("Content-Type")).contains("application/zip");
    }

    @Test
    void listsTheVersionsAtTheRoot() throws Exception {
        HttpResponse<byte[]> root = get("/aiskillsi/toolkit/");

        assertThat(root.statusCode()).isEqualTo(200);
        assertThat(new String(root.body(), StandardCharsets.UTF_8)).contains("v3 ").contains("v2 ");
    }

    @Test
    void anythingElseIsNotFound() throws Exception {
        assertThat(get("/aiskillsi/toolkit/v9/install.sh").statusCode()).isEqualTo(404);
        assertThat(get("/aiskillsi/toolkit/v3/README.md").statusCode()).isEqualTo(404);
        assertThat(get("/aiskillsi/toolkit/v3/skills/x/SKILL.md").statusCode()).isEqualTo(404);
        assertThat(get("/aiskillsi/toolkit/v3/jmix-agent-toolkit-v2.zip").statusCode()).isEqualTo(404);
    }

    @Test
    void theRestOfTheApplicationStillAsksForALogin() throws Exception {
        HttpResponse<byte[]> view = get("/aiskillsi/agent-skills");

        assertThat(view.statusCode()).isNotEqualTo(200);
    }
}
