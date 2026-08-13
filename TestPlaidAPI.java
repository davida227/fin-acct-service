import com.plaid.client.ApiClient;
import com.plaid.client.request.PlaidApi;
import com.plaid.client.model.*;
import java.util.Arrays;
import java.util.HashMap;
import retrofit2.Response;

public class TestPlaidAPI {
    public static void main(String[] args) {
        try {
            HashMap<String, String> apiKeys = new HashMap<String, String>();
            apiKeys.put("clientId", System.getenv("PLAID_CLIENT_ID"));
            apiKeys.put("secret", System.getenv("PLAID_SECRET"));
            ApiClient apiClient = new ApiClient(apiKeys);
            apiClient.setPlaidAdapter(ApiClient.Sandbox);
            PlaidApi plaidClient = apiClient.createService(PlaidApi.class);

            LinkTokenCreateRequestUser user = new LinkTokenCreateRequestUser().clientUserId("123");
            LinkTokenCreateRequest request = new LinkTokenCreateRequest()
                .user(user)
                .clientName("Test")
                .products(Arrays.asList(Products.ASSETS))
                .optionalProducts(Arrays.asList(Products.TRANSACTIONS, Products.INVESTMENTS))
                .countryCodes(Arrays.asList(CountryCode.US))
                .language("en");
            
            Response<LinkTokenCreateResponse> response = plaidClient.linkTokenCreate(request).execute();
            if (response.isSuccessful()) {
                System.out.println("Success! Token: " + response.body().getLinkToken());
            } else {
                System.out.println("Error: " + response.errorBody().string());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
