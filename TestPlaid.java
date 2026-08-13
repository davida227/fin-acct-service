import com.plaid.client.model.LinkTokenCreateRequest;
import com.plaid.client.model.Products;
import java.util.Arrays;
import java.util.Collections;

public class TestPlaid {
    public static void main(String[] args) {
        try {
            LinkTokenCreateRequest req = new LinkTokenCreateRequest();
            req.products(Collections.emptyList());
            req.optionalProducts(Arrays.asList(Products.AUTH, Products.TRANSACTIONS, Products.INVESTMENTS));
            System.out.println("Success! Products: " + req.getProducts());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
