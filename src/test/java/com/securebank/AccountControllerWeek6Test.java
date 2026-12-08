package com.securebank;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class AccountControllerWeek6Test {

    @Autowired
    private WebApplicationContext context;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void fullCrudAndTransferConservationInvariant() throws Exception {
        MockMvc mockMvc = MockMvcBuilders.webAppContextSetup(context).build();

        // Create two accounts
        MvcResult resA = mockMvc.perform(post("/api/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerName\":\"Alice\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.customerName").value("Alice"))
                .andReturn();
        int idA = objectMapper.readTree(resA.getResponse().getContentAsString()).get("id").asInt();

        MvcResult resB = mockMvc.perform(post("/api/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerName\":\"Bob\"}"))
                .andExpect(status().isCreated())
                .andReturn();
        int idB = objectMapper.readTree(resB.getResponse().getContentAsString()).get("id").asInt();

        // Deposit 5000 into A
        mockMvc.perform(post("/api/accounts/" + idA + "/deposit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\":5000}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(5000.0));

        // Transfer 1500 from A to B
        mockMvc.perform(post("/api/accounts/transfer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fromAccountId\":" + idA + ",\"toAccountId\":" + idB + ",\"amount\":1500}"))
                .andExpect(status().isOk());

        // Verify conservation invariant
        JsonNode nodeA = objectMapper.readTree(mockMvc.perform(get("/api/accounts/" + idA))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString());
        JsonNode nodeB = objectMapper.readTree(mockMvc.perform(get("/api/accounts/" + idB))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString());
        assertEquals(3500.0, nodeA.get("balance").asDouble(), 0.001);
        assertEquals(1500.0, nodeB.get("balance").asDouble(), 0.001);
        assertEquals(5000.0, nodeA.get("balance").asDouble() + nodeB.get("balance").asDouble(), 0.001);

        // Update customer name (PUT)
        mockMvc.perform(put("/api/accounts/" + idA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerName\":\"Alice Updated\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customerName").value("Alice Updated"));

        // Reverse last transaction on A (restores 5000.0)
        mockMvc.perform(post("/api/accounts/" + idA + "/reverse"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.type").value("TRANSFER_OUT"));

        // Delete accounts (DELETE)
        mockMvc.perform(delete("/api/accounts/" + idA)).andExpect(status().isNoContent());
        mockMvc.perform(delete("/api/accounts/" + idB)).andExpect(status().isNoContent());
    }

    @Test
    void negativeAmountReturns400() throws Exception {
        MockMvc mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
        mockMvc.perform(post("/api/accounts/transfer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fromAccountId\":1,\"toAccountId\":2,\"amount\":-100}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }
}
