package pu.fmi.modelrent.web;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import pu.fmi.modelrent.model.Job;
import pu.fmi.modelrent.model.enums.JobStatus;
import pu.fmi.modelrent.web.dto.SubmitJobRequest;
import tools.jackson.databind.json.JsonMapper;

import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.*;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
public class JobControllerIT {

    @Autowired
    private MockMvcTester mockMvcTester;

    @Autowired
    private JsonMapper jsonMapper;


    @Test
    void testThatCreationOfJobIsSuccess() throws UnsupportedEncodingException {

        SubmitJobRequest submitJobRequest = new SubmitJobRequest();
        submitJobRequest.setClientName("ana");
        submitJobRequest.setModelName("maritsa-small-1");
        submitJobRequest.setTokens(10_000);

        // {
        //  "clientName": "string",
        //  "modelName": "string",
        //  "tokens": 0
        // }

        String jsonRequestBody = jsonMapper.writeValueAsString(submitJobRequest);

        var response = mockMvcTester.post().uri("/api/jobs")
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonRequestBody)
                .exchange();

        // client.name: ana;
        // model.name: maritsa-small-1;
        // tokens 10000;
        // status QUEUED;
        // price 0.50;

        // 1ви начин с convertTo, extracting и containsExactly
        assertThat(response)
                .hasStatus(201)
                .hasStatus(HttpStatus.CREATED)
                .bodyJson()
                .convertTo(Job.class)
                .extracting(
                        job -> job.getClient().getName(),
                        job -> job.getModel().getName(),
                        job -> job.getTokens(),
                        job -> job.getStatus(),
                        job -> job.getPrice()
                )
                .containsExactly(
                        "ana",
                        "maritsa-small-1",
                        10000L,
                        JobStatus.QUEUED,
                        new BigDecimal("0.50")
                );

        // 2ри начин
        String responseBodyAsString = response.getResponse().getContentAsString();
        Job actualJob = jsonMapper.readValue(responseBodyAsString, Job.class);

        assertThat(actualJob.getStatus()).isEqualTo(JobStatus.QUEUED);
        // assertThat за всяко поле
    }

    @Test
    void testThatJobIsRunningSuccess() throws UnsupportedEncodingException {

        var request = new SubmitJobRequest();
        request.setClientName("boris");
        request.setModelName("trakia-medium-1");
        request.setTokens(50_000);

        byte[] requestAsJson = jsonMapper.writeValueAsBytes(request);

        //1. Искаме да създадем задача в опашката - статус: QUEUED
        var response = mockMvcTester.post().uri("/api/jobs")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestAsJson)
                .exchange();

        // Извличам response body-то в java обект
        Job createdJob = jsonMapper.readValue(
                response.getResponse().getContentAsString(),
                Job.class
        );

        // Извличам само id-то от response body-то
        Integer id = JsonPath.read(
                response.getResponse().getContentAsString(),
                "$.id"
        );

        // Първи assert-и
        assertThat(id).isNotNull();
        assertThat((long) id).isEqualTo(createdJob.getId());
        assertThat(createdJob.getId()).isNotNull();
        assertThat(createdJob.getStatus()).isEqualTo(JobStatus.QUEUED);

        //2. Извиквам endpoint-а за промяна на статуса от QUEUED към RUNNING
        response = mockMvcTester.post().uri(
                "/api/jobs/{id}/start", id)
                .contentType(MediaType.APPLICATION_JSON)
                .exchange();

        // Втори assert
        assertThat(response)
                .hasStatus(200)
                .bodyJson()
                .extractingPath("$.status")
                .isEqualTo("RUNNING");

        // 3. Проверка дали модела е зает, след като създадохме RUNNING job
        response = mockMvcTester.get()
                .uri("/api/models/{name}","trakia-medium-1")
                .exchange();

        // Трети assert
        assertThat(response)
                .bodyJson()
                .extractingPath("$.busy")
                .isEqualTo(true);
    }

    @Test
    void testThatJobCannotBeRunMoreThanOnce() throws UnsupportedEncodingException {

        var request = new SubmitJobRequest();
        request.setClientName("boris");
        request.setModelName("trakia-medium-1");
        request.setTokens(50_000);

        byte[] requestAsJson = jsonMapper.writeValueAsBytes(request);

        //1. Искаме да създадем задача в опашката - статус: QUEUED
        var response = mockMvcTester.post().uri("/api/jobs")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestAsJson)
                .exchange();

        // Извличам response body-то в java обект
        Job createdJob = jsonMapper.readValue(
                response.getResponse().getContentAsString(),
                Job.class
        );

        // Извличам само id-то от response body-то
        Integer id = JsonPath.read(
                response.getResponse().getContentAsString(),
                "$.id"
        );

        // Първи assert-и
        assertThat(id).isNotNull();
        assertThat((long) id).isEqualTo(createdJob.getId());
        assertThat(createdJob.getId()).isNotNull();
        assertThat(createdJob.getStatus()).isEqualTo(JobStatus.QUEUED);

        //2. Извиквам endpoint-а за промяна на статуса от QUEUED към RUNNING
        response = mockMvcTester.post().uri(
                        "/api/jobs/{id}/start", id)
                .contentType(MediaType.APPLICATION_JSON)
                .exchange();

        // Втори assert
        assertThat(response)
                .hasStatus(200)
                .bodyJson()
                .extractingPath("$.status")
                .isEqualTo("RUNNING");

        // 3. Извикване на endpoint-а още веднъж
        response = mockMvcTester.post().uri(
                        "/api/jobs/{id}/start", id)
                .contentType(MediaType.APPLICATION_JSON)
                .exchange();

        // 400
        // - параметрите на request са невалидни

        // 409
        // - бизнес логика не позволява извършването на логиката
        // не заради грешни параметри,
        // а заради неспазване на правилата в систамата

        assertThat(response)
                .hasStatus(409)
                .bodyJson()
                .extractingPath("$.error")
                .isEqualTo("Job is not queued");
    }
}
