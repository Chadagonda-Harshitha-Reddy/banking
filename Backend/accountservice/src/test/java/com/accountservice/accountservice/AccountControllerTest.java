package com.accountservice.accountservice;

import com.accountservice.accountservice.entity.Account;
import com.accountservice.accountservice.services.AccountService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
        import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
        import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
class AccountControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private AccountService accountService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void getAllAccounts_success() throws Exception {
        when(accountService.getAllAccounts()).thenReturn(List.of(new Account()));

        mvc.perform(get("/accounts"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));
    }

    @Test
    void getOneAccount_success() throws Exception {
        when(accountService.getOneAccount(1L)).thenReturn(new Account());

        mvc.perform(get("/accounts/1"))
                .andExpect(status().isOk());
    }

    @Test
    void getAccountsByCustomer_success() throws Exception {
        when(accountService.getAccountsByCustomer(10L))
                .thenReturn(List.of(new Account()));

        mvc.perform(get("/accounts/customer/10"))
                .andExpect(status().isOk());
    }

    @Test
    void openAccount_success() throws Exception {
        Account acc = new Account();
        when(accountService.openAccount(any(Account.class))).thenReturn(acc);

        mvc.perform(post("/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(acc)))
                .andExpect(status().isOk());
    }

    @Test
    void updateAccount_success() throws Exception {
        Account acc = new Account();
        when(accountService.updateAccount(any(Account.class))).thenReturn(acc);

        mvc.perform(put("/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(acc)))
                .andExpect(status().isOk());
    }

    @Test
    void partialUpdate_success() throws Exception {
        Account acc = new Account();
        when(accountService.partialUpdate(eq(1L), any(Account.class))).thenReturn(acc);

        mvc.perform(patch("/accounts/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(acc)))
                .andExpect(status().isOk());
    }

    @Test
    void activateAccount_success() throws Exception {
        when(accountService.activateAccount(1L)).thenReturn(new Account());

        mvc.perform(put("/accounts/1/activate"))
                .andExpect(status().isOk());
    }

    @Test
    void deactivateAccount_success() throws Exception {
        when(accountService.deactivateAccount(1L)).thenReturn(new Account());

        mvc.perform(put("/accounts/1/deactivate"))
                .andExpect(status().isOk());
    }

    @Test
    void deleteAccount_success() throws Exception {
        doNothing().when(accountService).deleteAccount(1L);

        mvc.perform(delete("/accounts/1"))
                .andExpect(status().isOk());
    }
}