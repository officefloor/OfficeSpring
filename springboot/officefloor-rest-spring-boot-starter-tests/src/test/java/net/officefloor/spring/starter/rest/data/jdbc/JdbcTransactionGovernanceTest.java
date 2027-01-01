/*-
 * #%L
 * OfficeFloor REST Spring Boot Starter
 * %%
 * Copyright (C) 2005 - 2026 Daniel Sagenschneider
 * %%
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 * 
 *      http://www.apache.org/licenses/LICENSE-2.0
 * 
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 * #L%
 */

package net.officefloor.spring.starter.rest.data.jdbc;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Ensures transaction governance applies to functions not using a Spring Data Repository. */
@SpringBootTest
@AutoConfigureMockMvc
public class JdbcTransactionGovernanceTest {

    private @Autowired MockMvc mvc;

    private @Autowired JdbcTemplate jdbcTemplate;

    @BeforeEach
    public void createTable() {
        this.jdbcTemplate.execute("CREATE TABLE GOVERN_JDBC ( NAME VARCHAR(50) )");
    }

    @AfterEach
    public void dropTable() {
        this.jdbcTemplate.execute("DROP TABLE GOVERN_JDBC");
    }

    @Test
    public void noTransaction() throws Exception {
        this.assertTransaction("noTransaction", "None");
    }

    @Test
    public void transaction() throws Exception {
        this.assertTransaction("transaction", "ReadWrite");
    }

    @Test
    public void readOnlyTransaction() throws Exception {
        this.assertTransaction("readOnlyTransaction", "ReadOnly");
    }

    @Test
    public void commit() throws Exception {
        this.mvc.perform(post("/officefloor/data/jdbc/commit").with(csrf()))
                .andExpect(status().isOk());
        assertEquals(1, this.countRows(), "Should commit");
    }

    @Test
    public void rollback() throws Exception {
        this.mvc.perform(post("/officefloor/data/jdbc/rollback").with(csrf()))
                .andExpect(status().isInternalServerError());
        assertEquals(0, this.countRows(), "Should roll back insert of previous function");
    }

    private void assertTransaction(String path, String expectedState) throws Exception {
        this.mvc.perform(get("/officefloor/data/jdbc/" + path))
                .andExpect(status().isOk())
                .andExpect(content().string(expectedState));
    }

    private int countRows() {
        return this.jdbcTemplate.queryForObject("SELECT COUNT(*) FROM GOVERN_JDBC", Integer.class);
    }
}
