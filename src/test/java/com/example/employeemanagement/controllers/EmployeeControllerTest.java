package com.example.employeemanagement.controllers;

import com.example.employeemanagement.reponses.DepartmentResponse;
import com.example.employeemanagement.reponses.EmployeeResponse;
import com.example.employeemanagement.requests.DepartmentRequest;
import com.example.employeemanagement.requests.EmployeeRequest;
import com.example.employeemanagement.services.EmailService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.client.RestTestClient;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
public class EmployeeControllerTest {

    @Autowired
    private RestTestClient restTestClient;

    @MockitoBean
    private EmailService emailService;

    String viewerPassword = System.getenv("VIEWER_PASSWORD");

    String adminPassword = System.getenv("APP_USER_PASSWORD");

    @Test
    void getEmployeeByIDReturnsEmployee() {
        DepartmentRequest departmentRequest = new DepartmentRequest("Engineering" + System.nanoTime());
        restTestClient.post()
                .uri("/api/departments")
                .headers(headers -> headers.setBasicAuth("admin", adminPassword))
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .body(departmentRequest)
                .exchange()
                .expectStatus().isCreated()
                .expectBody(DepartmentResponse.class)
                .value(departmentResponse -> {
                    assertNotNull(departmentResponse);
                    assertNotNull(departmentResponse.id());
                    EmployeeRequest request = new EmployeeRequest(
                            "Asta",
                            "FiveLeaves",
                            "asta.5leaves-" + System.nanoTime() + "@gmail.com",
                            departmentResponse.id()
                    );
                    restTestClient.post()
                            .uri("/api/employees")
                            .headers(headers -> headers.setBasicAuth("admin", adminPassword))
                            .contentType(MediaType.APPLICATION_JSON)
                            .accept(MediaType.APPLICATION_JSON)
                            .body(request)
                            .exchange()
                            .expectStatus().isCreated()
                            .expectBody(EmployeeResponse.class)
                            .value(created -> {
                                assertNotNull(created);
                                assertNotNull(created.id());

                                restTestClient.get()
                                        .uri("/api/employees/" + created.id())
                                        .headers(headers -> headers.setBasicAuth("viewer", viewerPassword))
                                        .exchange()
                                        .expectStatus().isOk()
                                        .expectBody(EmployeeResponse.class)
                                        .value(response -> {
                                            assertEquals(request.lastName(), response.lastName());
                                            assertEquals(request.firstName(), response.firstName());
                                            assertEquals(request.email(), response.email());
                                            assertEquals(departmentResponse.id(), response.departmentId());
                                            assertEquals(departmentResponse.name(), response.departmentName());

                                            restTestClient.delete()
                                                    .uri("/api/employees/" + created.id())
                                                    .headers(headers -> headers.setBasicAuth("admin", adminPassword))
                                                    .exchange()
                                                    .expectStatus().isNoContent();

                                            restTestClient.delete()
                                                    .uri("/api/departments/" + departmentResponse.id())
                                                    .headers(headers -> headers.setBasicAuth("admin", adminPassword))
                                                    .exchange()
                                                    .expectStatus().isNoContent();
                                        });
                            });
                });
    }

    @Test
    void getMissingEmployeeReturnsNotFound() {
        restTestClient.get()
                .uri("/api/employees/" + Long.MAX_VALUE)
                .headers(headers -> headers.setBasicAuth("viewer", viewerPassword))
                .exchange()
                .expectStatus().isNotFound();
    }

    @Test
    void createEmployeeWithInvalidInputReturnsBadRequest() {
        DepartmentRequest departmentRequest = new DepartmentRequest("Polytechnic" + System.nanoTime());
        restTestClient.post()
                .uri("/api/departments")
                .headers(headers -> headers.setBasicAuth("admin", adminPassword))
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .body(departmentRequest)
                .exchange()
                .expectStatus().isCreated()
                .expectBody(DepartmentResponse.class)
                .value(departmentResponse -> {
                    assertNotNull(departmentResponse);
                    assertNotNull(departmentResponse.id());

                    EmployeeRequest invalidEmployee =
                            new EmployeeRequest("", "Iyer", "not-an-email", departmentResponse.id());

                    restTestClient.post()
                            .uri("/api/employees")
                            .headers(headers -> headers.setBasicAuth("admin", adminPassword))
                            .contentType(MediaType.APPLICATION_JSON)
                            .body(invalidEmployee)
                            .exchange()
                            .expectStatus().isBadRequest();

                    restTestClient.delete()
                            .uri("/api/departments/" + departmentResponse.id())
                            .headers(headers -> headers.setBasicAuth("admin", adminPassword))
                            .exchange()
                            .expectStatus().isNoContent();
                });
    }

    @Test
    void createEmployeeWithValidInputReturnsCreated() {
        DepartmentRequest departmentRequest = new DepartmentRequest("MBA" + System.nanoTime());
        restTestClient.post()
                .uri("/api/departments")
                .headers(headers -> headers.setBasicAuth("admin", adminPassword))
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .body(departmentRequest)
                .exchange()
                .expectStatus().isCreated()
                .expectBody(DepartmentResponse.class)
                .value(departmentResponse -> {
                    assertNotNull(departmentResponse);
                    assertNotNull(departmentResponse.id());

                    EmployeeRequest request = new EmployeeRequest("Maya", "Iyer", "maya.iyer-" + System.nanoTime() + "@example.com", departmentResponse.id());
                    restTestClient.post()
                            .uri("/api/employees")
                            .headers(headers -> headers.setBasicAuth("admin", adminPassword))
                            .contentType(MediaType.APPLICATION_JSON)
                            .body(request)
                            .exchange()
                            .expectStatus().isCreated()
                            .expectBody(EmployeeResponse.class)
                            .value(created -> {
                                assertNotNull(created);
                                assertNotNull(created.id());
                                assertEquals(request.firstName(), created.firstName());
                                assertEquals(request.lastName(), created.lastName());
                                assertEquals(request.email(), created.email());
                                assertEquals(departmentResponse.id(), created.departmentId());
                                assertEquals(departmentResponse.name(), created.departmentName());

                                restTestClient.delete().uri("/api/employees/" + created.id())
                                        .headers(headers -> headers.setBasicAuth("admin", adminPassword))
                                        .exchange()
                                        .expectStatus().isNoContent();
                                restTestClient.delete().uri("/api/departments/" + departmentResponse.id())
                                        .headers(headers -> headers.setBasicAuth("admin", adminPassword))
                                        .exchange()
                                        .expectStatus().isNoContent();
                            });
                });
    }

    @Test
    void employeeCanBeUpdatedAndDeleted() {
        DepartmentRequest departmentRequest = new DepartmentRequest("Masters" + System.nanoTime());
        restTestClient.post()
                .uri("/api/departments")
                .headers(headers -> headers.setBasicAuth("admin", adminPassword))
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .body(departmentRequest)
                .exchange()
                .expectStatus().isCreated()
                .expectBody(DepartmentResponse.class)
                .value(departmentResponse -> {
                    assertNotNull(departmentResponse);
                    assertNotNull(departmentResponse.id());

                    EmployeeRequest request = new EmployeeRequest(
                            "Maya", "Iyer", "maya.lifecycle" + System.nanoTime() + "@example.com", departmentResponse.id());

                    restTestClient.post()
                            .uri("/api/employees")
                            .headers(headers -> headers.setBasicAuth("admin", adminPassword))
                            .contentType(MediaType.APPLICATION_JSON)
                            .body(request)
                            .exchange()
                            .expectStatus().isCreated()
                            .expectBody(EmployeeResponse.class)
                            .value(created -> {
                                assertNotNull(created);
                                assertNotNull(created.id());

                                EmployeeRequest update = new EmployeeRequest(
                                        "Maya", "Iyer", "maya.updated" + System.nanoTime() + "@example.com", departmentResponse.id());

                                restTestClient.put()
                                        .uri("/api/employees/" + created.id())
                                        .headers(headers -> headers.setBasicAuth("admin", adminPassword))
                                        .contentType(MediaType.APPLICATION_JSON)
                                        .body(update)
                                        .exchange()
                                        .expectStatus().isOk()
                                        .expectBody(EmployeeResponse.class)
                                        .value(updated ->
                                                assertEquals(update.email(), updated.email()));

                                restTestClient.delete()
                                        .uri("/api/employees/" + created.id())
                                        .headers(headers -> headers.setBasicAuth("admin", adminPassword))
                                        .exchange()
                                        .expectStatus().isNoContent();

                                restTestClient.get()
                                        .uri("/api/employees/" + created.id())
                                        .headers(headers -> headers.setBasicAuth("viewer", viewerPassword))
                                        .exchange()
                                        .expectStatus().isNotFound();

                                restTestClient.delete()
                                        .uri("/api/departments/" + departmentResponse.id())
                                        .headers(headers -> headers.setBasicAuth("admin", adminPassword))
                                        .exchange()
                                        .expectStatus().isNoContent();
                            });
                });
    }

    @Test
    void searchEmployeesPagedReturnsMatchingEmployee() {
        DepartmentRequest departmentRequest = new DepartmentRequest("Intermediate" + System.nanoTime());
        restTestClient.post()
                .uri("/api/departments")
                .headers(headers -> headers.setBasicAuth("admin", adminPassword))
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .body(departmentRequest)
                .exchange()
                .expectStatus().isCreated()
                .expectBody(DepartmentResponse.class)
                .value(departmentResponse -> {
                    assertNotNull(departmentResponse);
                    assertNotNull(departmentResponse.id());

                    String uniqueLastName = "PagingTest" + System.nanoTime();
                    EmployeeRequest request =
                            new EmployeeRequest("Search", uniqueLastName, "paging-" + System.nanoTime() + "@example.com", departmentResponse.id());

                    restTestClient.post()
                            .uri("/api/employees")
                            .headers(headers -> headers.setBasicAuth("admin", adminPassword))
                            .contentType(MediaType.APPLICATION_JSON)
                            .body(request)
                            .exchange()
                            .expectStatus().isCreated()
                            .expectBody(EmployeeResponse.class)
                            .value(created -> {
                                restTestClient.get()
                                        .uri(uriBuilder -> uriBuilder
                                                .path("/api/employees/search/paged")
                                                .queryParam("lastName", uniqueLastName)
                                                .queryParam("page", 0)
                                                .queryParam("size", 2)
                                                .queryParam("sort", "lastName,asc")
                                                .build())
                                        .headers(headers -> headers.setBasicAuth("viewer", viewerPassword))
                                        .exchange()
                                        .expectStatus().isOk()
                                        .expectBody()
                                        .jsonPath("$.content[0].id").isEqualTo(created.id().intValue())
                                        .jsonPath("$.content[0].lastName").isEqualTo(uniqueLastName)
                                        .jsonPath("$.totalElements").isEqualTo(1)
                                        .jsonPath("$.totalPages").isEqualTo(1);

                                restTestClient.delete()
                                        .uri("/api/employees/" + created.id())
                                        .headers(headers -> headers.setBasicAuth("admin", adminPassword))
                                        .exchange()
                                        .expectStatus().isNoContent();

                                restTestClient.delete()
                                        .uri("/api/departments/" + departmentResponse.id())
                                        .headers(headers -> headers.setBasicAuth("admin", adminPassword))
                                        .exchange()
                                        .expectStatus().isNoContent();
                            });
                });
    }

    @Test
    void creatingEmployeeWithDuplicateEmailReturnsConflict() {
        DepartmentRequest departmentRequest = new DepartmentRequest("Magic Knights" + System.nanoTime());
        restTestClient.post()
                .uri("/api/departments")
                .headers(headers -> headers.setBasicAuth("admin", adminPassword))
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .body(departmentRequest)
                .exchange()
                .expectStatus().isCreated()
                .expectBody(DepartmentResponse.class)
                .value(departmentResponse -> {
                    assertNotNull(departmentResponse);
                    assertNotNull(departmentResponse.id());

                    String email = "duplicate-" + System.nanoTime() + "@example.com";
                    EmployeeRequest request = new EmployeeRequest("Test", "Duplicate", email, departmentResponse.id());

                    restTestClient.post()
                            .uri("/api/employees")
                            .headers(headers -> headers.setBasicAuth("admin", adminPassword))
                            .contentType(MediaType.APPLICATION_JSON)
                            .body(request)
                            .exchange()
                            .expectStatus().isCreated()
                            .expectBody(EmployeeResponse.class)
                            .value(created -> {
                                restTestClient.post()
                                        .uri("/api/employees")
                                        .headers(headers -> headers.setBasicAuth("admin", adminPassword))
                                        .contentType(MediaType.APPLICATION_JSON)
                                        .body(request)
                                        .exchange()
                                        .expectStatus().isEqualTo(HttpStatus.CONFLICT);

                                restTestClient.delete()
                                        .uri("/api/employees/" + created.id())
                                        .headers(headers -> headers.setBasicAuth("admin", adminPassword))
                                        .exchange()
                                        .expectStatus().isNoContent();

                                restTestClient.delete()
                                        .uri("/api/departments/" + departmentResponse.id())
                                        .headers(headers -> headers.setBasicAuth("admin", adminPassword))
                                        .exchange()
                                        .expectStatus().isNoContent();
                            });
                });
    }

    @Test
    void deletingDepartmentWithEmployeesReturnsConflict() {
        DepartmentRequest departmentRequest =
                new DepartmentRequest("Occupied Department" + System.nanoTime());
        restTestClient.post()
                .uri("/api/departments")
                .headers(headers -> headers.setBasicAuth("admin", adminPassword))
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .body(departmentRequest)
                .exchange()
                .expectStatus().isCreated()
                .expectBody(DepartmentResponse.class)
                .value(department -> {
                    assertNotNull(department);
                    assertNotNull(department.id());

                    EmployeeRequest employeeRequest = new EmployeeRequest(
                            "Test",
                            "DepartmentConstraint",
                            "department-constraint-" + System.nanoTime() + "@example.com",
                            department.id());
                    restTestClient.post()
                            .uri("/api/employees")
                            .headers(headers -> headers.setBasicAuth("admin", adminPassword))
                            .contentType(MediaType.APPLICATION_JSON)
                            .body(employeeRequest)
                            .exchange()
                            .expectStatus().isCreated()
                            .expectBody(EmployeeResponse.class)
                            .value(employee -> {
                                assertNotNull(employee);
                                assertNotNull(employee.id());

                                restTestClient.delete()
                                        .uri("/api/departments/" + department.id())
                                        .headers(headers -> headers.setBasicAuth("admin", adminPassword))
                                        .exchange()
                                        .expectStatus().isEqualTo(HttpStatus.CONFLICT)
                                        .expectBody()
                                        .jsonPath("$.detail")
                                        .isEqualTo("Cannot delete a department that still has employees");

                                restTestClient.delete()
                                        .uri("/api/employees/" + employee.id())
                                        .headers(headers -> headers.setBasicAuth("admin", adminPassword))
                                        .exchange()
                                        .expectStatus().isNoContent();
                                restTestClient.delete()
                                        .uri("/api/departments/" + department.id())
                                        .headers(headers -> headers.setBasicAuth("admin", adminPassword))
                                        .exchange()
                                        .expectStatus().isNoContent();
                            });
                });
    }

    @Test
    void employeesByDepartmentReturnsCorrectResponse() {
        DepartmentRequest departmentRequest = new DepartmentRequest(
                "CrazyGuys" + System.nanoTime());

        restTestClient.post()
                .uri("/api/departments")
                .headers(headers -> headers.setBasicAuth("admin", adminPassword))
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .body(departmentRequest)
                .exchange()
                .expectStatus().isCreated()
                .expectBody(DepartmentResponse.class)
                .value(departmentResponse -> {
                    assertNotNull(departmentResponse);
                    assertNotNull(departmentResponse.id());

                    EmployeeRequest employeeRequest = new EmployeeRequest(
                            "Varun", "Kumar", "padala.kumar" + System.nanoTime() + "@gmail.com", departmentResponse.id());
                    restTestClient.post()
                            .uri("/api/employees")
                            .headers(headers -> headers.setBasicAuth("admin", adminPassword))
                            .contentType(MediaType.APPLICATION_JSON)
                            .body(employeeRequest)
                            .exchange()
                            .expectStatus().isCreated()
                            .expectBody(EmployeeResponse.class)
                            .value(employeeResponse -> {
                                assertNotNull(employeeResponse);
                                assertNotNull(employeeResponse.id());

                                restTestClient.get()
                                        .uri("/api/departments/" + departmentResponse.id() + "/employees")
                                        .headers(headers -> headers.setBasicAuth("viewer", viewerPassword))
                                        .exchange()
                                        .expectStatus().isOk()
                                        .expectBody()
                                        .jsonPath("$.length()").isEqualTo(1)
                                        .jsonPath("$[0].id").isEqualTo(employeeResponse.id().intValue())
                                        .jsonPath("$[0].departmentId").isEqualTo(departmentResponse.id().intValue())
                                        .jsonPath("$[0].departmentName").isEqualTo(departmentResponse.name());
                                restTestClient.delete()
                                        .uri("/api/employees/" + employeeResponse.id())
                                        .headers(headers -> headers.setBasicAuth("admin", adminPassword))
                                        .exchange()
                                        .expectStatus().isNoContent();

                                restTestClient.delete()
                                        .uri("/api/departments/" + departmentResponse.id())
                                        .headers(headers -> headers.setBasicAuth("admin", adminPassword))
                                        .exchange()
                                        .expectStatus().isNoContent();

                            });
                });
    }

    @Test
    void getEmployeesWithoutBasicAuthReturnsUnauthorized() {
        DepartmentRequest departmentRequest = new DepartmentRequest("Testing Department-" + System.nanoTime());

        restTestClient.post()
                .uri("/api/departments")
                .headers(headers -> headers.setBasicAuth("admin", adminPassword))
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .body(departmentRequest)
                .exchange()
                .expectStatus().isCreated()
                .expectBody(DepartmentResponse.class)
                .value(departmentResponse -> {
                    assertNotNull(departmentResponse);
                    assertNotNull(departmentResponse.id());

                    EmployeeRequest employeeRequest = new EmployeeRequest(
                            "Test Auth", "Testing without BA",
                            "email.test_" + System.nanoTime() + "@gmail.com", departmentResponse.id());
                    restTestClient.post()
                            .uri("/api/employees")
                            .headers(headers -> headers.setBasicAuth("admin", adminPassword))
                            .contentType(MediaType.APPLICATION_JSON)
                            .accept(MediaType.APPLICATION_JSON)
                            .body(employeeRequest)
                            .exchange()
                            .expectStatus().isCreated()
                            .expectBody(EmployeeResponse.class)
                            .value(employeeResponse -> {
                                assertNotNull(employeeResponse);
                                assertNotNull(employeeResponse.id());

                                restTestClient.get()
                                        .uri("/api/employees/" + employeeResponse.id())
                                        .exchange()
                                        .expectStatus().isUnauthorized();

                                restTestClient.delete()
                                        .uri("/api/employees/" + employeeResponse.id())
                                        .headers(headers -> headers.setBasicAuth("admin", adminPassword))
                                        .exchange()
                                        .expectStatus().isNoContent();

                                restTestClient.delete()
                                        .uri("/api/departments/" + departmentResponse.id())
                                        .headers(headers -> headers.setBasicAuth("admin", adminPassword))
                                        .exchange()
                                        .expectStatus().isNoContent();


                            });
                });
    }

    @Test
    void createEmployeeAsViewerReturnsForbidden() {
        DepartmentRequest departmentRequest = new DepartmentRequest("Testing Department-" + System.nanoTime());

        restTestClient.post()
                .uri("/api/departments")
                .headers(headers -> headers.setBasicAuth("admin", adminPassword))
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .body(departmentRequest)
                .exchange()
                .expectStatus().isCreated()
                .expectBody(DepartmentResponse.class)
                .value(departmentResponse -> {
                    assertNotNull(departmentResponse);
                    assertNotNull(departmentResponse.id());

                    EmployeeRequest employeeRequest = new EmployeeRequest(
                            "Test Auth", "Testing without BA",
                            "email.test_" + System.nanoTime() + "@gmail.com", departmentResponse.id());
                    restTestClient.post()
                            .uri("/api/employees")
                            .headers(headers -> headers.setBasicAuth("viewer", viewerPassword))
                            .contentType(MediaType.APPLICATION_JSON)
                            .accept(MediaType.APPLICATION_JSON)
                            .body(employeeRequest)
                            .exchange()
                            .expectStatus().isForbidden();

                    restTestClient.delete()
                            .uri("/api/departments/" + departmentResponse.id())
                            .headers(headers -> headers.setBasicAuth("admin", adminPassword))
                            .exchange()
                            .expectStatus().isNoContent();
                });
    }
}
