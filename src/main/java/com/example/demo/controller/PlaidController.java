package com.example.demo.controller;

import com.example.demo.service.PlaidService;
import com.plaid.client.model.AccountBase;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/plaid")
public class PlaidController {

    @Autowired
    private PlaidService plaidService;

    // Hardcode user ID for prototype
    private final Long DEFAULT_USER_ID = 1L;

    @PostMapping("/link-token")
    public Map<String, String> createLinkToken() throws IOException {
        String linkToken = plaidService.createLinkToken(DEFAULT_USER_ID);
        return java.util.Collections.singletonMap("link_token", linkToken);
    }

    @PostMapping("/exchange-token")
    public Map<String, String> exchangeToken(@RequestBody Map<String, String> body) throws IOException {
        String publicToken = body.get("public_token");
        plaidService.exchangePublicToken(DEFAULT_USER_ID, publicToken);
        return java.util.Collections.singletonMap("status", "success");
    }

    @GetMapping("/accounts")
    public List<AccountBase> getAccounts() {
        return plaidService.getAccounts(DEFAULT_USER_ID);
    }
}
