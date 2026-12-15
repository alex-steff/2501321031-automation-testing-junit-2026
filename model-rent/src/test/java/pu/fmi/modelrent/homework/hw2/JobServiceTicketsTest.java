package pu.fmi.modelrent.homework.hw2;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pu.fmi.modelrent.exception.ModelRentException;
import pu.fmi.modelrent.external.BillingService;
import pu.fmi.modelrent.external.NotificationService;
import pu.fmi.modelrent.external.PaymentDeclinedException;
import pu.fmi.modelrent.model.Client;
import pu.fmi.modelrent.model.Job;
import pu.fmi.modelrent.model.enums.JobStatus;
import pu.fmi.modelrent.model.enums.Role;
import pu.fmi.modelrent.repository.ModelRepository;
import pu.fmi.modelrent.service.JobService;
import pu.fmi.modelrent.service.PriceCalculator;

/**
 * Домашна работа 2: Поддръжката на ModelRent.
 *
 * <p>Всички тестове от домашното се пишат в този клас. Полетата, анотациите, {@code @BeforeEach} и
 * помощните методи ги добавяте вие. Пример за тест към тикет: {@link TicketExampleTest}.
 */
@ExtendWith(MockitoExtension.class)
class JobServiceTicketsTest {

  @Mock private BillingService billingService;
  @Mock private NotificationService notificationService;

  private ModelRepository modelRepository;
  private PriceCalculator priceCalculator;
  private JobService jobService;

  @BeforeEach
  void setUp() {
    modelRepository = new ModelRepository();
    priceCalculator = new PriceCalculator();
    jobService =
        new JobService(modelRepository, priceCalculator, notificationService, billingService);
  }

  private Job startJob(Client client, String modelName, long tokens) {
    Job job = jobService.submitJob(client, modelName, tokens);
    jobService.startJob(job.getId());
    return job;
  }

  // ==================== Част 1. Тестът, на който никой не вярва ====================

  // 1а. Пуснете теста completeJobTest. Той се изпълнява 50 пъти, всички опити едновременно.
  //     Обяснете защо е бавен и защо понякога пада:
  //     напишете отговора като коментар над вашия тест от 1б.
  @Test
  void completeJobIsFastAndDeterministic() {
    Client ana = spy(new Client("Ана", Role.STUDENT));
    Job job = startJob(ana, "maritsa-small-1", 10_000);

    jobService.completeJob(job.getId());


    // 1б. Вашият тест: бърз и винаги с един и същ резултат.
    //     Когато е готов, изтрийте completeJobTest.

    //     Тестът е бавен, защото използва истинските BillingService и
    //     NotificationService, които спят по 1.5 s и 2 s при всяко извикване (около 3.5 s на опит),
    //     а 50 опита се пускат едновременно. Понякога пада, защото BillingService използва Random
    //     и отказва около 1 от 10 плащания с PaymentDeclinedException, която completeJob превръща
    //     в ModelRentException.
    assertThat(job.getStatus()).isEqualTo(JobStatus.COMPLETED);
    assertThat(job.getModel().isBusy()).isFalse();
    assertThat(ana.getUsedTokensThisMonth()).isEqualTo(10_000L);
    assertThat(job.getPrice()).isEqualByComparingTo("0.50");
    verify(billingService, times(1)).charge(ana, job.getPrice());
    verify(notificationService).send(ana, "Job #1 completed");
  }

  // ==================== Част 2. Пощенската кутия: основателно или не? ====================

  // Тикет #101: НЕОСНОВАТЕЛНО - при отказана карта задачата наистина остава RUNNING и моделът е
  // зает, но токените не са добавени (addUsedTokens не е извикан) и имейл не е изпратен.
  @Test
  void declinedPaymentLeavesJobRunningAndDoesNotAddTokensOrSendEmail() {
    Client ana = spy(new Client("Ана", Role.STUDENT));
    Job job = startJob(ana, "maritsa-small-1", 10_000);
    doThrow(new PaymentDeclinedException("Card declined"))
        .when(billingService)
        .charge(any(Client.class), any(BigDecimal.class));

    assertThatThrownBy(() -> jobService.completeJob(job.getId()))
        .isExactlyInstanceOf(ModelRentException.class)
        .hasMessage("Payment declined");

    assertThat(job.getStatus()).isEqualTo(JobStatus.RUNNING);
    assertThat(job.getModel().isBusy()).isTrue();
    assertThat(ana.getUsedTokensThisMonth()).isZero();
    verify(ana, never()).addUsedTokens(anyLong());
    verifyNoInteractions(notificationService);
  }

  // Тикет #102: НЕОСНОВАТЕЛНО - задачата наистина струва 0.00, но банката изобщо не е извикана,
  // а задачата е приключена и Мария получава имейл.
  @Test
  void freeJobIsNotChargedAndCompletes() {
    Client maria = spy(new Client("Мария", Role.PHD));
    Job job = startJob(maria, "maritsa-small-1", 1);

    assertThat(job.getPrice()).isEqualByComparingTo("0.00");

    jobService.completeJob(job.getId());

    verifyNoInteractions(billingService);
    assertThat(job.getStatus()).isEqualTo(JobStatus.COMPLETED);
    assertThat(maria.getUsedTokensThisMonth()).isEqualTo(1L);
    verify(notificationService).send(maria, "Job #1 completed");
  }

  // Тикет #103: НЕОСНОВАТЕЛНО - при паднал имейл сървър задачата пак е COMPLETED, моделът е
  // свободен, токените са добавени и Георги е таксуван с 1.00, въпреки че имейлът не тръгва.
  @Test
  void failedEmailStillCompletesJobAndChargesClient() {
    Client georgi = spy(new Client("Георги", Role.PARTNER));
    Job job = startJob(georgi, "maritsa-small-1", 10_000);
    doThrow(new RuntimeException("SMTP down"))
        .when(notificationService)
        .send(any(Client.class), anyString());

    assertThatCode(() -> jobService.completeJob(job.getId())).doesNotThrowAnyException();

    assertThat(job.getPrice()).isEqualByComparingTo("1.00");
    assertThat(job.getStatus()).isEqualTo(JobStatus.COMPLETED);
    assertThat(job.getModel().isBusy()).isFalse();
    assertThat(georgi.getUsedTokensThisMonth()).isEqualTo(10_000L);
    verify(billingService).charge(georgi, job.getPrice());
    verify(notificationService).send(georgi, "Job #1 completed");
  }

  // Тикет #104: НЕОСНОВАТЕЛНО - първият опит само среща отказ от банката, а вторият успява,
  // затова charge е извикан два пъти (само веднъж успешно), а токените и имейлът са само веднъж.
  @Test
  void retryAfterDeclinedPaymentChargesAndAddsTokensOnlyOnce() {
    Client ana = spy(new Client("Ана", Role.STUDENT));
    Job job = startJob(ana, "maritsa-small-1", 10_000);
    doThrow(new PaymentDeclinedException("Card declined"))
        .doNothing()
        .when(billingService)
        .charge(any(Client.class), any(BigDecimal.class));

    assertThatThrownBy(() -> jobService.completeJob(job.getId()))
        .isExactlyInstanceOf(ModelRentException.class)
        .hasMessage("Payment declined");

    assertThat(job.getStatus()).isEqualTo(JobStatus.RUNNING);
    assertThat(job.getModel().isBusy()).isTrue();
    assertThat(ana.getUsedTokensThisMonth()).isZero();
    verify(ana, never()).addUsedTokens(anyLong());
    verifyNoInteractions(notificationService);

    jobService.completeJob(job.getId());

    assertThat(job.getStatus()).isEqualTo(JobStatus.COMPLETED);
    assertThat(job.getModel().isBusy()).isFalse();
    assertThat(ana.getUsedTokensThisMonth()).isEqualTo(10_000L);
    verify(billingService, times(2)).charge(ana, job.getPrice());
    verify(ana, times(1)).addUsedTokens(10_000L);
    verify(notificationService, times(1)).send(ana, "Job #1 completed");
  }

  // Тикет #105: ОСНОВАТЕЛНО - задачата струва 0.00 и не се таксува, но системата наистина
  // добавя 1 токен към изразходваните токени на Мария.
  @Test
  void freeJobStillConsumesTokens() {
    Client maria = spy(new Client("Мария", Role.PHD));
    Job job = startJob(maria, "maritsa-small-1", 1);

    assertThat(job.getPrice()).isEqualByComparingTo("0.00");

    jobService.completeJob(job.getId());

    assertThat(maria.getUsedTokensThisMonth()).isEqualTo(1L);
    verify(maria, times(1)).addUsedTokens(1L);
    verifyNoInteractions(billingService);
  }
}
