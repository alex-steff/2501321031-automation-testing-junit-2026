package pu.fmi.modelrent.web;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpStatus;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import pu.fmi.modelrent.model.AiModel;
import pu.fmi.modelrent.model.enums.ModelSize;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.*;

@SpringBootTest
//1. тест клас, който има за цел да тесва Spring контролер
//2. зарежда цялото приложение, при стартиране на теста
//3. все едно сме пуснали приложението от main метода
@AutoConfigureMockMvc
// дава ни възможност да използваме MockMvc

// MVC:
    // * Model      - бизнес логиката на приложението
    // * View (UT)  - е начина по който искаме да визуализираме тази логика
    // * Controller - това е като proxy между Model и View, оказва как искаме да изпратим
        // данни към view-то (уеб страницата)

// MockMvc - това е начин да правим HTTP заявки и да тестваме response-а от тях

@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
// има за цел да стартира уеб приложението след всеки изпълнен @Test от класа
// Това означава:
// - всички данни, които се пазят in-memory (в List) ще бъдат затрити,
// защото всеки път ще пускаме приложението отначало
public class ModelControllerIT {

    // пропускаме инициализацията на обекта
    // new MockMvcTester() в рамките на Spring е забранено
    // Dependency Injection
    @Autowired
    private MockMvcTester mockMvcTester;

    // GET api/models
    @Test
    void testGetAllModels(){

        // mockMvcTester.get().uri("api/models").exchange()
        // - създава http request към нашият сървър
        // - като return value, получваме response-а от него
        var response = mockMvcTester.get().uri("/api/models").exchange();

        // OK - 200
        assertThat(response)
                .hasStatus(200) // assert the response status code
                .hasStatus(HttpStatus.OK) // assert the response status code
                .bodyJson() // взема response body-то на отговора
                .extractingPath("$[*].name")// от отговора map-ва елемента и вземаме само name
                .asArray() // превръщаме ме ги в List<String>
                .hasSize(4)
                .containsExactly(
                        "maritsa-small-1",
                        "maritsa-small-2",
                        "trakia-medium-1",
                        "rodopi-large-1"
                );
    }

    @Test
    void testGetModelByNameSuccess(){

        var response = mockMvcTester.get()
                .uri("/api/models/{name}", "trakia-medium-1")
                .exchange();

        // ако няма .exchange
        // assertThat ще направи такъв и ще изпълни заявката
        // но така при всеки един assertThat ще се изпълни пак
        assertThat(response)
                .hasStatus(200)
                .bodyJson()
                .extractingPath("$.size")
                .isEqualTo("MEDIUM");

        assertThat(response)
                .bodyJson()
                .convertTo(AiModel.class)
                .extracting(
                        aiModel -> aiModel.getSize(),
                        aiModel -> aiModel.getPricePer1000Tokens(),
                        aiModel -> aiModel.isBusy()
                ).containsExactly(
                        ModelSize.MEDIUM,
                        new BigDecimal("0.40"),
                        false
                );
    }

    @Test
    void testModelIsNotFoundWhenItNotExistsInTheSystem(){

        var response = mockMvcTester.get()
                .uri("/api/models/{name}", "pirin-huge-1")
                .exchange();

        assertThat(response)
                .hasStatus(404)
                .hasStatus(HttpStatus.NOT_FOUND)
                .bodyJson()
                .extractingPath("$.error")
                .isEqualTo("Model not found");
    }

    // /api/models/{name}/price?token=10&role=STUDENT
    // name     - path variable
    // token    - query params
    // role     - query params

    @Test
    void testPriceCalculationForModel(){

        var response = mockMvcTester.get().uri(
                "/api/models/{name}/price", "trakia-medium-1")
                .queryParam("tokens", "100000")
                .queryParam("role", "PHD")
                .exchange();

//        var response = mockMvcTester.get().uri(
//                        "/api/models/{name}/price", "trakia-medium-1")
//                .param("tokens", "100000")
//                .param("role", "PHD")
//                .exchange();

        assertThat(response)
                .hasStatus(200)
                .bodyText() // convert към текст (string)
                .isEqualTo("28.00");

        assertThat(response)
                .bodyJson()
                .convertTo(BIG_DECIMAL)
                .isEqualByComparingTo("28.0")
                .isEqualByComparingTo("28.00");
    }

  @ParameterizedTest(name = "При {0} токена имам грешка - Tokens must be positive")
  @ValueSource(strings = {"-10000", "-1", "0"})
  void testThatModelMustBePositive(String tokens) {

        var response = mockMvcTester.get()
                .uri("/api/models/{name}/price", "maritsa-small-1")
                .param("tokens", tokens)
                .param("role", "STUDENT")
                .exchange();

        assertThat(response)
                .hasStatus(400)
                .bodyJson()
                .extractingPath("$.error")
                .isEqualTo("Tokens must be positive");
    }



}
