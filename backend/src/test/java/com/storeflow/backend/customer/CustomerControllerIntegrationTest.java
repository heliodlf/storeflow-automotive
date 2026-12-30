
package com.storeflow.backend.customer;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;

import com.jayway.jsonpath.JsonPath;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class CustomerControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldCreateCustomerThroughApi() throws Exception {

        String requestBody = """
                {
                    "personType": "PF",
                    "name": "Cliente de integração",
                    "email": "integracao@storeflow.com",
                    "phone": "13999999999"
                }
                """;

        mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.personType").value("PF"))
                .andExpect(jsonPath("$.name").value("Cliente de integração"))
                .andExpect(jsonPath("$.email").value("integracao@storeflow.com"))
                .andExpect(jsonPath("$.active").value(true));
    }

    @Test
    void shouldRetrieveCustomerAfterCreation() throws Exception {

        String requestBody = """
                {
                    "personType": "PF",
                    "name": "Cliente para consulta",
                    "email": "consulta@storeflow.com",
                    "phone": "13988888888"
                }
                """;

        MvcResult result = mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andReturn();

        String response = result.getResponse().getContentAsString();

        Integer customerId = JsonPath.read(response, "$.id");

        mockMvc.perform(get("/api/customers/{id}", customerId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(customerId))
                .andExpect(jsonPath("$.name").value("Cliente para consulta"))
                .andExpect(jsonPath("$.email").value("consulta@storeflow.com"));
    }

    @Test
    void shouldRejectCustomerWithDuplicateDocument() throws Exception {

        String originalRequest = """
            {
                "personType": "PF",
                "name": "Cliente original",
                "document": "529.982.247-25"
            }
            """;

        String duplicateRequest = """
            {
                "personType": "PF",
                "name": "Cliente duplicado",
                "document": "529.982.247-25"
            }
            """;

        mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(originalRequest))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(duplicateRequest))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message")
                        .value("Já existe um cliente cadastrado com este documento"));
    }

    @Test
    void shouldRejectCustomerWithInvalidData() throws Exception {

        String requestBody = """
            {
                "personType": "PF",
                "email": "email-invalido"
            }
            """;

        mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.details").exists());
    }

    @Test
    void shouldReturnNotFoundWhenCustomerDoesNotExist() throws Exception {

        mockMvc.perform(get("/api/customers/{id}", 999999))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Cliente não encontrado"));
    }


    @Test
    void shouldUpdateCustomerThroughApi() throws Exception {
        String createRequest = """
            {
                "personType": "PF",
                "name": "Cliente Original",
                "document": "529.982.247-25",
                "email": "original@email.com",
                "phone": "13999999999",
                "zipCode": "11000000",
                "street": "Rua Original",
                "number": "100",
                "neighborhood": "Centro",
                "city": "Santos",
                "state": "SP"
            }
            """;

        MvcResult createResult = mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createRequest))
                .andExpect(status().isCreated())
                .andReturn();

        String response = createResult.getResponse().getContentAsString();
        Integer customerId = JsonPath.read(response, "$.id");

        String updateRequest = """
            {
                "personType": "PF",
                "name": "Cliente Atualizado",
                "document": "529.982.247-25",
                "email": "atualizado@email.com",
                "phone": "13988888888",
                "zipCode": "11000000",
                "street": "Rua Atualizada",
                "number": "200",
                "neighborhood": "Gonzaga",
                "city": "Santos",
                "state": "SP"
            }
            """;

        mockMvc.perform(put("/api/customers/{id}", customerId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateRequest))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(customerId))
                .andExpect(jsonPath("$.name").value("Cliente Atualizado"))
                .andExpect(jsonPath("$.email").value("atualizado@email.com"))
                .andExpect(jsonPath("$.phone").value("13988888888"))
                .andExpect(jsonPath("$.street").value("Rua Atualizada"))
                .andExpect(jsonPath("$.number").value("200"));
    }


    @Test
    void shouldDeactivateCustomerThroughApi() throws Exception {
        String createRequest = """
            {
                "personType": "PF",
                "name": "Cliente para Desativacao",
                "document": "529.982.247-25",
                "email": "desativacao@email.com",
                "phone": "13999999999",
                "zipCode": "11000000",
                "street": "Rua Original",
                "number": "100",
                "neighborhood": "Centro",
                "city": "Santos",
                "state": "SP"
            }
            """;

        MvcResult createResult = mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createRequest))
                .andExpect(status().isCreated())
                .andReturn();

        String response = createResult.getResponse().getContentAsString();
        Integer customerId = JsonPath.read(response, "$.id");

        mockMvc.perform(patch("/api/customers/{id}/deactivate", customerId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(customerId))
                .andExpect(jsonPath("$.active").value(false));
    }


    @Test
    void shouldActivateCustomerThroughApi() throws Exception {
        String createRequest = """
            {
                "personType": "PF",
                "name": "Cliente para Ativacao",
                "document": "529.982.247-25",
                "email": "ativacao@email.com",
                "phone": "13999999999",
                "zipCode": "11000000",
                "street": "Rua Original",
                "number": "100",
                "neighborhood": "Centro",
                "city": "Santos",
                "state": "SP"
            }
            """;

        MvcResult createResult = mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createRequest))
                .andExpect(status().isCreated())
                .andReturn();

        String response = createResult.getResponse().getContentAsString();
        Integer customerId = JsonPath.read(response, "$.id");

        mockMvc.perform(patch("/api/customers/{id}/deactivate", customerId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.active").value(false));

        mockMvc.perform(patch("/api/customers/{id}/activate", customerId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(customerId))
                .andExpect(jsonPath("$.active").value(true));
    }

    @Test
    void shouldListActiveCustomersThroughApi() throws Exception {
        String requestBody = """
            {
                "personType": "PF",
                "name": "Cliente Ativo Teste",
                "document": "529.982.247-25",
                "email": "ativo@teste.com"
            }
            """;

        mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/customers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.name == 'Cliente Ativo Teste')]").exists());
    }


    @Test
    void shouldListInactiveCustomersThroughApi() throws Exception {
        String requestBody = """
            {
                "personType": "PF",
                "name": "Cliente Inativo Teste",
                "document": "529.982.247-25",
                "email": "inativo@teste.com"
            }
            """;

        MvcResult createResult = mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andReturn();

        String response = createResult.getResponse().getContentAsString();
        Integer customerId = JsonPath.read(response, "$.id");

        mockMvc.perform(patch("/api/customers/{id}/deactivate", customerId))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/customers/inactive"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.name == 'Cliente Inativo Teste')]").exists());
    }

}
