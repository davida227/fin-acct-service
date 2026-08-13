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
        String institutionName = body.get("institution_name");
        plaidService.exchangePublicToken(DEFAULT_USER_ID, publicToken, institutionName);
        return java.util.Collections.singletonMap("status", "success");
    }

    @GetMapping("/accounts")
    public List<Map<String, Object>> getAccounts() {
        return plaidService.getAccounts(DEFAULT_USER_ID);
    }

    @DeleteMapping("/items/{itemId}")
    public Map<String, String> deleteItem(@PathVariable String itemId) throws IOException {
        plaidService.deleteItem(DEFAULT_USER_ID, itemId);
        return java.util.Collections.singletonMap("status", "success");
    }
}
