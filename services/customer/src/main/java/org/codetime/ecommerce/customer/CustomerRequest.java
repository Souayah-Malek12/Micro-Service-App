package org.codetime.ecommerce.customer;

import jakarta.validation.constraints.NotNull;

public record CustomerRequest(
         String id,
         @NotNull(message= "Custome firstName required")
         String firstname,
         @NotNull(message= "Custome lastName required")

         String lastname,
         @NotNull(message= "Custome email required")
         @NotNull(message= "Custome email is notValid")
         String email,

         Address address
) {

}
