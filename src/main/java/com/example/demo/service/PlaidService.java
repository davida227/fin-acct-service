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
            .products(Arrays.asList(Products.AUTH, Products.TRANSACTIONS))
            .countryCodes(Arrays.asList(CountryCode.US))
            .language("en");

        Response<LinkTokenCreateResponse> response = plaidClient.linkTokenCreate(request).execute();
        if (response.isSuccessful() && response.body() != null) {
            return response.body().getLinkToken();
        }
        throw new RuntimeException("Failed to create link token");
    }

    public void exchangePublicToken(Long userId, String publicToken) throws IOException {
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
            plaidItem.setUserProfile(user);
            
            plaidItemRepository.save(plaidItem);
        } else {
            throw new RuntimeException("Failed to exchange public token");
        }
    }

    public List<AccountBase> getAccounts(Long userId) {
        List<PlaidItem> items = plaidItemRepository.findByUserProfileId(userId);
        return items.stream().flatMap(item -> {
            try {
                AccountsGetRequest request = new AccountsGetRequest().accessToken(item.getAccessToken());
                Response<AccountsGetResponse> response = plaidClient.accountsGet(request).execute();
                if (response.isSuccessful() && response.body() != null) {
                    return response.body().getAccounts().stream();
                }
                return java.util.stream.Stream.empty();
            } catch (IOException e) {
                throw new RuntimeException("Failed to get accounts for item " + item.getItemId(), e);
            }
        }).collect(Collectors.toList());
    }
}
