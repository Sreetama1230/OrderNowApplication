package com.app.ai.tool;

import com.app.ai.client.OrderClient;
import com.app.ai.client.ProductClient;
import com.app.ai.dto.client.OrderDTO;
import com.app.ai.dto.client.ProductDTO;
import com.app.ai.dto.client.ProductSummary;
import feign.FeignException;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public class ProductTool {

    private final String authorization;

    private final ProductClient productClient;

    public ProductTool(String authorization,  ProductClient productClient) {
        this.authorization = authorization;
        this.productClient = productClient;
    }

    @Tool
    public String getProductById(@ToolParam( description = "The order number")
                                 long productId){
        try{
            ProductDTO p   = productClient.getProductById (productId);
            return p.getName() + " (" + p.getBrandName() + "), Rs " + p.getPriceAfterDiscount()
                    + " (MRP " + p.getMPR() + "), " + p.getQuantity() + " in stock";

        }catch (FeignException e){
            if(e.status() == 404 || e.status() == 400){
                return "No product "+productId+" was found.";
            }
            if(e.status() == 403) {
                return "This user is not allowed to view that product.";
            }
            return "The product service is not available right now.";
        }
    }

    @Tool
    public String searchProducts(@ToolParam(description = "Search keyword") String keyword){
        try{
            List<ProductSummary> all =   productClient.getAvailableProduct();
            if(all == null){
                return "No available products!";
            }
            String k = keyword.toLowerCase(Locale.ROOT).trim();
            List<ProductSummary> found = all.stream().filter(p ->
                    contains(p.getName() , k) || contains(p.getBrandName() , k) ||
                            contains(p.getDescription() , k)).limit(5).toList();
            if(found.isEmpty()){
                return "No matching products!";
            }
            return found.stream()
                    .map(p -> p.getName() + " (" + p.getBrandName() + "), Rs " + p.getPriceAfterDiscount()
                            + " (MRP " + p.getMPR() + "), " + p.getQuantity() + " in stock")
                    .collect(Collectors.joining("\n"));
        }catch (FeignException e){
            return "The product service is not available right now.";
        }
    }

    private boolean contains(String text, String keyword) {
        return text != null && text.toLowerCase(Locale.ROOT).contains(keyword);
    }

}
