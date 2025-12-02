package com.ecommerce.product;


import com.ecommerce.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;

import static org.apache.http.HttpHeaders.CONTENT_TYPE;
import static org.springframework.http.HttpMethod.POST;
import static org.springframework.util.MimeTypeUtils.APPLICATION_JSON_VALUE;

@Service
@RequiredArgsConstructor
public class ProductClient  {

    @org.springframework.beans.factory.annotation.Value("${application.config.product-url}") // <-- Ensure this is the Spring annotation
    private String productUrl;
    private final RestTemplate restTemplate;

    public List<PurchaseResponse> purchaseProducts(List<PurchaseRequest> requestBody){
        org.springframework.http.HttpHeaders headers =  new HttpHeaders();
        headers.set(CONTENT_TYPE, APPLICATION_JSON_VALUE);
        HttpEntity<List<PurchaseRequest>> requestEntity =  new HttpEntity<>(requestBody, headers);
        ParameterizedTypeReference<List<PurchaseResponse>> responseType =
                new ParameterizedTypeReference<List<PurchaseResponse>>() {};


        ResponseEntity<List<PurchaseResponse>> responseEntity =
                restTemplate.exchange(
                       productUrl+ "/purchase" ,
                        POST,
                        requestEntity,
                        responseType

                );
        if(responseEntity.getStatusCode().isError()){
            throw new BusinessException("Error while proccessing purchase request" + responseEntity.getStatusCode());        }
        return responseEntity.getBody();
    }

}
