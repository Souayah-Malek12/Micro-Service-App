package org.codetime.ecommerce.customer;

import jakarta.validation.Valid;
import org.jspecify.annotations.Nullable;

import lombok.RequiredArgsConstructor;
import org.codetime.ecommerce.exceptions.CustomerNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

import static java.lang.String.format;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository repository;
    private final CustomerMapper mapper;
    public String createCustomer(@Valid CustomerRequest request) {
        var customer = repository.save(mapper.toCustomer(request));
        return customer.getId();
    }

    public void updateCustomer(@Valid CustomerRequest request) {

        var customer = repository.findById(request.id())
                .orElseThrow(()-> new CustomerNotFoundException(
                        format(" Customer npt found", request.id())
                ));

        mergeCustomer(customer, request);
        repository.save(customer);

    }


    public @Nullable List<CustomerResponse> findAllCustomers() {
        return repository.findAll()
                .stream()
                .map(mapper::fromCostumer)
                .collect(Collectors.toList())
                ;



    }



    private void mergeCustomer(Customer customer, CustomerRequest request){

        String firstName = request.firstname();
        if (firstName != null && !firstName.isBlank()) { // Java 11+ for isBlank()
            customer.setFirstname(firstName);
        }

        String lastName = request.lastname();
        if (lastName != null && !lastName.isBlank()) {
            customer.setLastname(lastName);
        }

        String email = request.email();
        if (email != null && !email.isBlank()) {
            customer.setEmail(email);
        }

        if (request.address() != null) {
            customer.setAddress(request.address());
        }
    }


    public Boolean existsById(String customerId) {
        return  repository.findById(customerId)
                .isPresent()
                ;
    }

    public  CustomerResponse findById(String customerId) {
        return repository.findById(customerId)
                .map(mapper::fromCostumer)
                .orElseThrow(()-> new CustomerNotFoundException(format("No Customer found with Id : %s", customerId)));
    }

    public  void  deleteById(String customerId) {
        var customer = repository.findById(customerId)
                .orElseThrow(()-> new CustomerNotFoundException(
                        format(" Customer npt found", customerId)
                ));
        repository.deleteById(customerId);
    }
}
