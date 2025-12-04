package com.ecommerce.order;


import com.ecommerce.customer.CustomerClient;
import com.ecommerce.exception.BusinessException;
import com.ecommerce.kafka.OrderConfirmation;
import com.ecommerce.kafka.OrderProducer;
import com.ecommerce.orderLine.OrderLineRequest;
import com.ecommerce.orderLine.OrderLineService;
import com.ecommerce.payment.PaymentClient;
import com.ecommerce.payment.PaymentRequest;
import com.ecommerce.product.ProductClient;
import com.ecommerce.product.PurchaseRequest;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository repository;
    private final CustomerClient customerClient;
    private final ProductClient productClient;
    private final  OrderMapper mapper;
    private final OrderLineService orderLineService;
    private final OrderProducer orderProducer;
    private final PaymentClient paymentClient;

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
        var paymentRequest =  new PaymentRequest(
                request.amount(),
                request.paymentMethod(),
                order.getId(),
                order.getReference(),
                costumer
        );
        paymentClient.requestOrderPayment(paymentRequest);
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

    public List<OrderResponse> findAll() {
        return  repository.findAll()
                .stream()
                .map(mapper::fromOrder)
                .collect(Collectors.toList());

    }

    public  OrderResponse findById(Integer orderId) {

        return repository.findById(orderId)
                .map(mapper::fromOrder)
                .orElseThrow(()-> new EntityNotFoundException("Can't find order with id "+orderId));
    }
}
