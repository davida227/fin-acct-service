package com.example.demo.service;

import com.example.demo.entity.PlaidItem;
import com.example.demo.entity.UserProfile;
import com.example.demo.repository.PlaidItemRepository;
import com.example.demo.repository.UserProfileRepository;
import com.plaid.client.request.PlaidApi;
import com.plaid.client.model.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import retrofit2.Response;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.stream.Collectors;

@Service
public class PlaidService {

    @Autowired
    private PlaidApi plaidClient;

    @Autowired
    private PlaidItemRepository plaidItemRepository;

    @Autowired
    private UserProfileRepository userProfileRepository;

    public String createLinkToken(Long userId) throws IOException {
        LinkTokenCreateRequestUser user = new LinkTokenCreateRequestUser().clientUserId(userId.toString());
        LinkTokenCreateRequest request = new LinkTokenCreateRequest()
            .user(user)
            .clientName("Net Worth Tracker")
            .products(Arrays.asList(Products.ASSETS))
            .optionalProducts(Arrays.asList(Products.AUTH, Products.TRANSACTIONS, Products.INVESTMENTS))
            .countryCodes(Arrays.asList(CountryCode.US))
            .language("en");

        Response<LinkTokenCreateResponse> response = plaidClient.linkTokenCreate(request).execute();
        if (response.isSuccessful() && response.body() != null) {
            return response.body().getLinkToken();
        }
        String errorDetail = "";
        if (response.errorBody() != null) {
            errorDetail = ": " + response.errorBody().string();
        }
        throw new RuntimeException("Failed to create link token" + errorDetail);
    }

    public void exchangePublicToken(Long userId, String publicToken, String institutionName) throws IOException {
        ItemPublicTokenExchangeRequest request = new ItemPublicTokenExchangeRequest().publicToken(publicToken);
        Response<ItemPublicTokenExchangeResponse> response = plaidClient.itemPublicTokenExchange(request).execute();
        
        if (response.isSuccessful() && response.body() != null) {
            String accessToken = response.body().getAccessToken();
            String itemId = response.body().getItemId();
            
            UserProfile user = userProfileRepository.findById(userId)
                .orElseGet(() -> {
                    UserProfile newUser = new UserProfile();
                    newUser.setId(userId); 
                    newUser.setUsername("User" + userId);
                    return userProfileRepository.save(newUser);
                });

            PlaidItem plaidItem = new PlaidItem();
            plaidItem.setAccessToken(accessToken);
            plaidItem.setItemId(itemId);
            plaidItem.setInstitutionName(institutionName);
            plaidItem.setUserProfile(user);
            
            plaidItemRepository.save(plaidItem);
        } else {
            String errorDetail = "";
            if (response.errorBody() != null) {
                errorDetail = ": " + response.errorBody().string();
            }
            throw new RuntimeException("Failed to exchange public token" + errorDetail);
        }
    }

    public List<Map<String, Object>> getAccounts(Long userId) {
        List<PlaidItem> items = plaidItemRepository.findByUserProfileId(userId);
        return items.stream().map(item -> {
            Map<String, Object> map = new HashMap<>();
            map.put("itemId", item.getItemId());
            map.put("institutionName", item.getInstitutionName() != null ? item.getInstitutionName() : "Unknown Bank");
            try {
                AccountsGetRequest request = new AccountsGetRequest().accessToken(item.getAccessToken());
                Response<AccountsGetResponse> response = plaidClient.accountsGet(request).execute();
                if (response.isSuccessful() && response.body() != null) {
                    map.put("accounts", response.body().getAccounts());
                } else {
                    map.put("accounts", java.util.Collections.emptyList());
                }

                try {
                    InvestmentsHoldingsGetRequest invRequest = new InvestmentsHoldingsGetRequest().accessToken(item.getAccessToken());
                    Response<InvestmentsHoldingsGetResponse> invResponse = plaidClient.investmentsHoldingsGet(invRequest).execute();
                    if (invResponse.isSuccessful() && invResponse.body() != null) {
                        Map<String, Object> investments = new HashMap<>();
                        investments.put("holdings", invResponse.body().getHoldings());
                        investments.put("securities", invResponse.body().getSecurities());
                        map.put("investments", investments);
                    }
                } catch (Exception ex) {
                    System.err.println("Item does not support investments: " + ex.getMessage());
                }
            } catch (IOException e) {
                map.put("accounts", java.util.Collections.emptyList());
            }
            return map;
        }).collect(Collectors.toList());
    }

    public void deleteItem(Long userId, String itemId) throws IOException {
        List<PlaidItem> items = plaidItemRepository.findByUserProfileId(userId);
        for (PlaidItem item : items) {
            if (item.getItemId().equals(itemId)) {
                try {
                    ItemRemoveRequest request = new ItemRemoveRequest().accessToken(item.getAccessToken());
                    plaidClient.itemRemove(request).execute();
                } catch (Exception e) {
                    System.err.println("Failed to remove item from Plaid: " + e.getMessage());
                }
                plaidItemRepository.delete(item);
                break;
            }
        }
    }
}
