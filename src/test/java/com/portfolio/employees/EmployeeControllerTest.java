package com.portfolio.employees;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:test-employees;DB_CLOSE_DELAY=-1",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "app.demo-data=false"
})
@AutoConfigureMockMvc
class EmployeeControllerTest {
    @Autowired MockMvc mvc;
    @Autowired EmployeeRepository repository;
    @Autowired ObjectMapper json;

    @BeforeEach void clear() { repository.deleteAll(); }

    EmployeeRequest example(String email) {
        return new EmployeeRequest("Test Employee", email, "Engineering", "Engineer", LocalDate.of(2023, 1, 1), EmployeeStatus.ACTIVE);
    }

    @Test void createReadUpdateDelete() throws Exception {
        String response = mvc.perform(post("/api/employees")
                    .contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(example("DEMO@example.test"))))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.email").value("demo@example.test"))
                .andReturn().getResponse().getContentAsString();
        long id = json.readTree(response).get("id").asLong();
        mvc.perform(get("/api/employees/" + id)).andExpect(status().isOk()).andExpect(jsonPath("$.name").value("Test Employee"));
        var edit = new EmployeeRequest("Updated Employee", "demo@example.test", "People", "Analyst", LocalDate.of(2023, 1, 1), EmployeeStatus.ON_LEAVE);
        mvc.perform(put("/api/employees/" + id).contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(edit)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.department").value("People")).andExpect(jsonPath("$.status").value("ON_LEAVE"));
        mvc.perform(delete("/api/employees/" + id)).andExpect(status().isNoContent());
        mvc.perform(get("/api/employees/" + id)).andExpect(status().isNotFound());
    }

    @Test void rejectsDuplicateEmailCaseInsensitively() throws Exception {
        repository.saveAndFlush(new Employee(example("duplicate@example.test")));
        mvc.perform(post("/api/employees").contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(example("DUPLICATE@example.test"))))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.fields.email").exists());
    }

    @Test void rejectsUpdateToAnotherEmployeesEmail() throws Exception {
        var a = repository.saveAndFlush(new Employee(example("first@example.test")));
        repository.saveAndFlush(new Employee(example("second@example.test")));
        mvc.perform(put("/api/employees/" + a.getId()).contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(example("second@example.test"))))
                .andExpect(status().isConflict());
    }

    @Test void validatesInputAndInvalidStatus() throws Exception {
        mvc.perform(post("/api/employees").contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"\",\"email\":\"invalid\",\"department\":\"Engineering\",\"jobTitle\":\"Engineer\",\"joiningDate\":\"2099-01-01\",\"status\":\"ACTIVE\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields.email").exists()).andExpect(jsonPath("$.fields.name").exists()).andExpect(jsonPath("$.fields.joiningDate").exists());
        mvc.perform(get("/api/employees").param("status", "UNKNOWN")).andExpect(status().isBadRequest());
    }

    @Test void searchesAndFilters() throws Exception {
        repository.saveAndFlush(new Employee(example("first@example.test")));
        repository.saveAndFlush(new Employee(new EmployeeRequest("Other Employee","second@example.test","Finance","Analyst",LocalDate.of(2024,1,1),EmployeeStatus.INACTIVE)));
        mvc.perform(get("/api/employees").param("search", "finance")).andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1)).andExpect(jsonPath("$[0].department").value("Finance"));
        mvc.perform(get("/api/employees").param("status", "ACTIVE")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1));
        mvc.perform(get("/api/employees").param("search", "%")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(0));
    }

    @Test void servesDashboard() throws Exception {
        mvc.perform(get("/")).andExpect(status().isOk());
        mvc.perform(get("/app.js")).andExpect(status().isOk());
    }
}
