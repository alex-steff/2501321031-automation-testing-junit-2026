package pu.fmi.modelrent.homework.hw3;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.InstanceOfAssertFactories.BIG_DECIMAL;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;

import com.jayway.jsonpath.JsonPath;
import java.math.BigDecimal;
import java.util.List;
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
import pu.fmi.modelrent.external.PaymentDeclinedException;
import pu.fmi.modelrent.model.Client;
import pu.fmi.modelrent.web.dto.SubmitJobRequest;
import tools.jackson.databind.json.JsonMapper;

/**
 * Домашна работа 3: Дневникът на дежурния.
 *
 * <p>Всички тестове от домашното се пишат в този клас. Пример за един ден: {@link ExampleDayIT}.
 *
 * <p>Готовата част (анотациите, полетата и четирите метода за банката и имейла) не се променя.
 * Тестовете и помощните методи за контролните точки ги пишете вие.
 */
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class DaysInModelRentIT {

    @Autowired
    private MockMvcTester mvc;

    @Autowired
    private JsonMapper jsonMapper;

    // ==================== Готовата част: банката и имейлът ====================

    // Истинската банка бави 1,5 s и понякога отказва плащането, а истинският имейл бави 2 s.
    // Затова в теста те са заменени с mock-ове (Mockito, като в лекция 3). @MockitoBean казва на
    // Spring да сложи mock-а навсякъде в приложението вместо истинския клас.
    // По подразбиране mock-ът не прави нищо: всяко плащане минава и всеки имейл „тръгва“ веднага.

    @MockitoBean
    private BillingService billingService;

    @MockitoBean
    private NotificationService notificationService;

    /** Банката спира да работи: от този момент всяко плащане е отказано. */
    private void bankGoesDown() {
        doThrow(new PaymentDeclinedException("Bank is down"))
                .when(billingService).charge(any(Client.class), any(BigDecimal.class));
    }

    /** Банката отново работи: от този момент всяко плащане минава. */
    private void bankComesBack() {
        doNothing().when(billingService).charge(any(Client.class), any(BigDecimal.class));
    }

    /** Имейл сървърът спира да работи: от този момент всяко изпращане хвърля изключение. */
    private void emailGoesDown() {
        doThrow(new RuntimeException("SMTP is down"))
                .when(notificationService).send(any(Client.class), any(String.class));
    }

    /** Имейлът отново работи. */
    private void emailComesBack() {
        doNothing().when(notificationService).send(any(Client.class), any(String.class));
    }

    // ==================== Ден 1. Сутринта ====================

    @Test
    void morning() throws Exception {
        // 08:00 Ана подава и стартира задача на maritsa-small-1.
        int ana = submitJob("ana", "maritsa-small-1", 120_000, "6.00");
        start(ana);

        // 08:30 Борис подава и стартира задача на trakia-medium-1.
        int boris = submitJob("boris", "trakia-medium-1", 200_000, "56.00");
        start(boris);

        // 08:45 Вера подава задача на същия модел и опитва да я стартира.
        // В1: Подаването е успешно (201). Заетият модел пречи само на старта и задачата остава QUEUED.
        int vera = submitJob("vera", "trakia-medium-1", 50_000, "16.00");
        assertConflict(mvc.post().uri("/api/jobs/{id}/start", vera).exchange(), "Model is busy");

        // 09:00 Контролна точка
        assertBusyModels("maritsa-small-1", "trakia-medium-1");
        assertJobStatuses("RUNNING", "RUNNING", "QUEUED");
        assertUsedTokens(0, 0, 0, 0);
    }

    // ==================== Ден 2. Банката пада ====================

    @Test
    void bankIsDown() throws Exception {
        // 08:00 Ана сравнява цените за двете роли, подава, стартира и приключва първата задача.
        // В2: PHD плаща 8.40 с 30% отстъпка. Ана е STUDENT и плаща 6.00 с 50% отстъпка.
        assertQuote("STUDENT", "6.00");
        assertQuote("PHD", "8.40");
        int first = submitJob("ana", "maritsa-small-1", 120_000, "6.00");
        start(first);
        complete(first);

        // 09:00 Ана опитва със 100 000 токена, после с 80 000 и стартира втората задача.
        assertConflict(submit("ana", "maritsa-small-1", 100_000), "Monthly quota exceeded");
        int second = submitJob("ana", "maritsa-small-1", 80_000, "4.00");
        // В3: ID е 2, защото отказът за превишена квота не създава задача и не заема номер.
        assertThat(second).isEqualTo(2);
        start(second);

        // 10:00 Банката спира да работи.
        bankGoesDown();

        // 10:15 Ана опитва да приключи втората си задача.
        assertConflict(mvc.post().uri("/api/jobs/{id}/complete", second).exchange(), "Payment declined");

        // 10:20 Вера подава, стартира и приключва задача за един токен.
        // В4: 0.00008 се закръгля до 0.00 и няма плащане. За 4.00 на Ана е нужно одобрение от банката.
        int vera = submitJob("vera", "maritsa-small-2", 1, "0.00");
        start(vera);
        complete(vera);

        // 10:30 Контролна точка
        assertBusyModels("maritsa-small-1");
        assertJobStatuses("COMPLETED", "RUNNING", "COMPLETED");
        // В5: Ана има 120 000 токена. Отказаното плащане оставя задачата в RUNNING и не добавя
        // още 80 000 токена. При работеща банка общият брой щеше да е 200 000.
        assertUsedTokens(120_000, 0, 1, 0);
    }

    // ==================== Ден 3. Следобедът ====================

    @Test
    void afternoon() throws Exception {
        // 13:00 Acme подава и стартира задача на rodopi-large-1.
        int first = submitJob("acme", "rodopi-large-1", 1_500_000, "1620.00");
        start(first);

        // 13:10 Борис подава задача на същия модел, опитва да я стартира и я отказва.
        int boris = submitJob("boris", "rodopi-large-1", 100_000, "84.00");
        assertConflict(mvc.post().uri("/api/jobs/{id}/start", boris).exchange(), "Model is busy");
        assertThat(mvc.post().uri("/api/jobs/{id}/cancel", boris))
                .hasStatus(200).bodyJson().extractingPath("$.status").isEqualTo("CANCELED");

        // 13:30 Имейл сървърът спира да работи.
        emailGoesDown();

        // 13:45 Acme приключва задачата си.
        // В6: Задачата е COMPLETED. По EXT-01 неуспешното известяване не отменя приключването.
        complete(first);

        // 14:00 Имейлът отново работи. Контролна точка 1
        emailComesBack();
        assertBusyModels();
        assertJobStatuses("COMPLETED", "CANCELED");
        assertUsedTokens(0, 0, 0, 1_500_000);

        // 14:30 Ана подава задача на rodopi-large-1.
        assertConflict(submit("ana", "rodopi-large-1", 10_000), "Role does not allow this model");

        // 15:30 Борис опитва да стартира отказаната задача от 13:10.
        assertConflict(mvc.post().uri("/api/jobs/{id}/start", boris).exchange(), "Job is not queued");

        // 17:00 Acme подава и стартира задача на trakia-medium-1.
        // В7: Отстъпката от 10% важи за задача с над 1 000 000 токена.
        // В 13:00 токените са 1 500 000, а в 17:00 са точно на прага.
        int second = submitJob("acme", "trakia-medium-1", 1_000_000, "400.00");
        start(second);

        // 18:00 Контролна точка 2
        assertBusyModels("trakia-medium-1");
        assertJobStatuses("COMPLETED", "CANCELED", "RUNNING");
        assertUsedTokens(0, 0, 0, 1_500_000);
    }

    private void assertQuote(String role, String expectedPrice) {
        assertThat(mvc.get().uri("/api/models/{name}/price", "maritsa-small-1")
                .queryParam("tokens", "120000")
                .queryParam("role", role))
                .hasStatus(200).bodyJson().extractingPath("$")
                .convertTo(BIG_DECIMAL).isEqualByComparingTo(expectedPrice);
    }

    private MvcTestResult submit(String client, String model, long tokens) {
        SubmitJobRequest request = new SubmitJobRequest(client, model, tokens);
        return mvc.post().uri("/api/jobs")
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(request))
                .exchange();
    }

    private int submitJob(String client, String model, long tokens, String expectedPrice) throws Exception {
        MvcTestResult response = submit(client, model, tokens);
        assertThat(response).hasStatus(201).bodyJson().extractingPath("$.price")
                .convertTo(BIG_DECIMAL).isEqualByComparingTo(expectedPrice);
        return JsonPath.read(response.getResponse().getContentAsString(), "$.id");
    }

    private void start(int id) {
        assertThat(mvc.post().uri("/api/jobs/{id}/start", id))
                .hasStatus(200).bodyJson().extractingPath("$.status").isEqualTo("RUNNING");
    }

    private void complete(int id) {
        assertThat(mvc.post().uri("/api/jobs/{id}/complete", id))
                .hasStatus(200).bodyJson().extractingPath("$.status").isEqualTo("COMPLETED");
    }

    private void assertConflict(MvcTestResult response, String message) {
        assertThat(response).hasStatus(409).bodyJson().extractingPath("$.error").isEqualTo(message);
    }

    private String getDashboard(String path) throws Exception {
        MvcTestResult response = mvc.get().uri(path).exchange();
        assertThat(response).hasStatus(200);
        return response.getResponse().getContentAsString();
    }

    private void assertBusyModels(String... expected) throws Exception {
        List<String> busy = JsonPath.read(getDashboard("/api/models"), "$[?(@.busy == true)].name");
        assertThat(busy).containsExactlyInAnyOrder(expected);
    }

    private void assertJobStatuses(String... expected) throws Exception {
        List<String> statuses = JsonPath.read(getDashboard("/api/jobs"), "$[*].status");
        assertThat(statuses).containsExactly(expected);
    }

    private void assertUsedTokens(int ana, int boris, int vera, int acme) throws Exception {
        String clients = getDashboard("/api/clients");
        List<String> names = JsonPath.read(clients, "$[*].name");
        assertThat(names).containsExactlyInAnyOrder("ana", "boris", "vera", "acme");
        assertClientTokens(clients, "ana", ana);
        assertClientTokens(clients, "boris", boris);
        assertClientTokens(clients, "vera", vera);
        assertClientTokens(clients, "acme", acme);
    }

    private void assertClientTokens(String clients, String name, int expected) {
        List<Integer> tokens = JsonPath.read(clients, "$[?(@.name == '" + name + "')].usedTokensThisMonth");
        assertThat(tokens).as("Токени на %s", name).containsExactly(expected);
    }
}
