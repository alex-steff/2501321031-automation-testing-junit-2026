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

    // Тест morning()
    // Отговорът на В1 се пише при събитието в 08:45, например: // В1: ...

    // ==================== Ден 2. Банката пада ====================

    // Тест bankIsDown()
    // Отговорите на В2 (08:00), В3 (09:00), В4 (10:20) и В5 (10:30) се пишат при съответното събитие.

    // ==================== Ден 3. Следобедът ====================

    // Тест afternoon()
    // Отговорите на В6 (13:45) и В7 (17:00) се пишат при съответното събитие.
}
