package com.personal.scaffold.modules.controller;

import tools.jackson.databind.json.JsonMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class UserControllerTests {
    @Autowired
    private MockMvc mvc;

    @Autowired
    private JsonMapper json;

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void readsKeepPublicFieldsAndOmitCredentials() throws Exception {
        long id = create("reader");
        for (String path : new String[]{"/user/{id}", "/user/get/{id}"}) {
            mvc.perform(get(path, id))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(20000))
                    .andExpect(jsonPath("$.data.username").value("reader"))
                    .andExpect(jsonPath("$.data.isDeleted").value(0))
                    .andExpect(jsonPath("$.data.password").doesNotHaveJsonPath())
                    .andExpect(jsonPath("$.data.passwordHashed").doesNotHaveJsonPath());
        }
        mvc.perform(get("/user/list"))
                .andExpect(jsonPath("$.data[0].id").value(id))
                .andExpect(jsonPath("$.data[0].password").doesNotHaveJsonPath())
                .andExpect(jsonPath("$.data[0].passwordHashed").doesNotHaveJsonPath());
        mvc.perform(get("/user/page"))
                .andExpect(jsonPath("$.data.current").value(1))
                .andExpect(jsonPath("$.data.size").value(10))
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.pages").value(1))
                .andExpect(jsonPath("$.data.records[0].id").value(id))
                .andExpect(jsonPath("$.data.records[0].password").doesNotHaveJsonPath())
                .andExpect(jsonPath("$.data.records[0].passwordHashed").doesNotHaveJsonPath());
    }

    @Test
    void pageRejectsEmptyAndOutOfRangeParameters() throws Exception {
        for (Map.Entry<String, String> param : Map.of("pageNum", "0", "pageSize", "101").entrySet()) {
            for (String invalidValue : new String[]{"", param.getValue()}) {
                mvc.perform(get("/user/page").param(param.getKey(), invalidValue))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$.code").value(40000));
            }
        }
    }

    @Test
    void pagesWithSameCreationTimeAreOrderedByDescendingId() throws Exception {
        long first = create("sort-first");
        long second = create("sort-second");
        jdbc.update("UPDATE sys_user SET create_time = TIMESTAMP '2026-01-01 10:00:00' WHERE id IN (?, ?)", first, second);
        mvc.perform(get("/user/page").param("pageSize", "1").param("username", "sort-"))
                .andExpect(jsonPath("$.data.records[0].id").value(second));
        mvc.perform(get("/user/page").param("pageSize", "1").param("pageNum", "2").param("username", "sort-"))
                .andExpect(jsonPath("$.data.records[0].id").value(first));
    }

    @Test
    void rejectsCaseAndAccentDuplicates() throws Exception {
        create("Résumé");
        mvc.perform(post("/user").contentType(MediaType.APPLICATION_JSON).content(userBody("RESUME")))
                .andExpect(jsonPath("$.code").value(60002));
    }

    @Test
    void searchesNormalizedUsernameAndReturnsOriginal() throws Exception {
        create("Résumé");
        mvc.perform(get("/user/page").param("username", "SUME"))
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.records[0].username").value("Résumé"));
    }

    @Test
    void rejectsRenameToAnotherUsersName() throws Exception {
        create("taken");
        long other = create("other");
        mvc.perform(put("/user/update/{id}", other).contentType(MediaType.APPLICATION_JSON).content(userBody("taken")))
                .andExpect(jsonPath("$.code").value(60002));
    }

    @Test
    void deletedUserStillReservesUsername() throws Exception {
        long taken = create("taken");
        mvc.perform(delete("/user/delete/{id}", taken))
                .andExpect(jsonPath("$.code").value(20000));
        mvc.perform(post("/user").contentType(MediaType.APPLICATION_JSON).content(userBody("taken")))
                .andExpect(jsonPath("$.code").value(60002));
    }

    @Test
    void updateOfDeletedUserReturnsMissing() throws Exception {
        long taken = create("taken");
        mvc.perform(delete("/user/{id}", taken))
                .andExpect(jsonPath("$.code").value(20000));
        mvc.perform(put("/user/{id}", taken).contentType(MediaType.APPLICATION_JSON).content(userBody("new-name")))
                .andExpect(jsonPath("$.code").value(60001));
    }

    private long create(String name) throws Exception {
        byte[] body = mvc.perform(post("/user/add").contentType(MediaType.APPLICATION_JSON).content(userBody(name)))
                .andExpect(jsonPath("$.code").value(20000))
                .andReturn().getResponse().getContentAsByteArray();
        return json.readTree(body).path("data").asLong();
    }

    private String userBody(String name) throws Exception {
        return json.writeValueAsString(Map.of("username", name, "password", "test-password"));
    }
}
