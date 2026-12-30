package pu.fmi.modelrent.homework.hw3;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.InstanceOfAssertFactories.BIG_DECIMAL;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;
import pu.fmi.modelrent.external.BillingService;
import pu.fmi.modelrent.external.NotificationService;
import pu.fmi.modelrent.web.dto.SubmitJobRequest;
import tools.jackson.databind.json.JsonMapper;

/**
 * Пример за домашна работа 3: как се превръща един ден в тест. Този ден не е част от домашното.
 *
 * <p>Неделя, тих ден:
 * <pre>
 * 10:00  Вера подава задача за 30 000 токена на maritsa-small-2 и я стартира.
 * 10:05  Борис подава задача за 40 000 токена на maritsa-small-1.
 * 10:10  Борис размисля и отказва задачата си.
 * 10:15  Борис натиска „приключи“ на отказаната задача.
 * 10:30  Контролна точка: зает ли е моделът на Вера?
 * 11:00  Вера приключва задачата си.
 * 11:05  Контролна точка: записани ли са токените на Вера?
 * </pre>
 *
 * <p>Тук всяка контролна точка е само една проверка. В домашното контролната точка проверява цялото
 * табло: виж таблицата „Какво се проверява във всеки ден“.
 */
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class ExampleDayIT {

    @Autowired
    private MockMvcTester mvc;

    @Autowired
    private JsonMapper jsonMapper;

    // Външните системи са mock-ове: плащането и имейлът минават мигновено и винаги.
    @MockitoBean
    private BillingService billingService;

    @MockitoBean
    private NotificationService notificationService;

    @Test
    void quietSunday() throws Exception {
        // 10:00 Вера подава задача за 30 000 токена на maritsa-small-2 и я стартира
        MvcTestResult response = submit("vera", "maritsa-small-2", 30_000);
        assertThat(response)
                .hasStatus(201)
                .bodyJson()
                .extractingPath("$.price")
                .convertTo(BIG_DECIMAL)
                .isEqualByComparingTo("2.40");   // 30 000 / 1000 * 0.10 * (1 - 0.20)
        Integer veraJob = id(response);          // id-то се чете от отговора

        assertThat(mvc.post().uri("/api/jobs/{id}/start", veraJob)).hasStatus(200);

        // 10:05 Борис подава задача за 40 000 токена на maritsa-small-1
        response = submit("boris", "maritsa-small-1", 40_000);
        assertThat(response)
                .hasStatus(201)
                .bodyJson()
                .extractingPath("$.price")
                .convertTo(BIG_DECIMAL)
                .isEqualByComparingTo("2.80");   // 40 000 / 1000 * 0.10 * (1 - 0.30)
        Integer borisJob = id(response);

        // 10:10 Борис размисля и отказва задачата си
        assertThat(mvc.post().uri("/api/jobs/{id}/cancel", borisJob))
                .hasStatus(200)
                .bodyJson()
                .extractingPath("$.status")
                .isEqualTo("CANCELED");

        // 10:15 Борис натиска „приключи“ на отказаната задача
        // При грешка: и статусът, и съобщението.
        assertThat(mvc.post().uri("/api/jobs/{id}/complete", borisJob))
                .hasStatus(409)
                .bodyJson()
                .extractingPath("$.error")
                .isEqualTo("Job is not running");

        // 10:30 контролна точка: моделът на Вера е зает
        assertThat(mvc.get().uri("/api/models/{name}", "maritsa-small-2"))
                .hasStatus(200)
                .bodyJson()
                .extractingPath("$.busy")
                .isEqualTo(true);

        // 11:00 Вера приключва задачата си
        assertThat(mvc.post().uri("/api/jobs/{id}/complete", veraJob))
                .hasStatus(200)
                .bodyJson()
                .extractingPath("$.status")
                .isEqualTo("COMPLETED");

        // 11:05 контролна точка: токените на Вера са записани
        assertThat(mvc.get().uri("/api/clients/{name}", "vera"))
                .hasStatus(200)
                .bodyJson()
                .extractingPath("$.usedTokensThisMonth")
                .isEqualTo(30_000);
    }

    // ---------- помощни методи ----------

    private MvcTestResult submit(String client, String model, long tokens) {
        SubmitJobRequest request = new SubmitJobRequest(client, model, tokens);
        return mvc.post().uri("/api/jobs")
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(request))
                .exchange();
    }

    private Integer id(MvcTestResult response) throws Exception {
        return JsonPath.read(response.getResponse().getContentAsString(), "$.id");
    }
}
