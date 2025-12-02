package com.ecommerce.order;


import com.ecommerce.customer.CustomerClient;
import com.ecommerce.exception.BusinessException;
import com.ecommerce.kafka.OrderConfirmation;
import com.ecommerce.kafka.OrderProducer;
import com.ecommerce.orderLine.OrderLineRequest;
import com.ecommerce.orderLine.OrderLineService;
import com.ecommerce.product.ProductClient;
import com.ecommerce.product.PurchaseRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository repository;
    private final CustomerClient customerClient;
    private final ProductClient productClient;
    private final  OrderMapper mapper;
    private final OrderLineService orderLineService;
    private final OrderProducer orderProducer;

    public  Integer createOrder(@Valid OrderRequest request) {
        //check client via openfeign
        var costumer = customerClient.findCustomerById(request.customerId())
                .orElseThrow(()-> new BusinessException("Can't create order ,No Customer Found "+request.customerId()));

        //purchase product -> product-ms
        var purchasedProducts= this.productClient.purchaseProducts(request.products());

        // persist the Order
        var order = repository.save(mapper.toOrder(request));

        //persist orderLine

        for(PurchaseRequest purchasRequest : request.products()){
            orderLineService.saveOrderLine(
                    new OrderLineRequest(
                            null,
                            order.getId(),
                            purchasRequest.productId(),
                            purchasRequest.quantity()
                    )
            );
        }

        //start payment

        //send order Confirmation --> notifiction -ms(kafka)

        orderProducer.sendOrderConfirmation(
                new OrderConfirmation( request.reference(),
                request.amount(),
                request.paymentMethod(),
                costumer,
                purchasedProducts
                ));


        return order.getId();
    }
}
