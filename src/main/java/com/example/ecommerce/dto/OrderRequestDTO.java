package com.example.ecommerce.dto;

import com.example.ecommerce.model.CartItem;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Data
@Getter
@Setter
public class OrderRequestDTO {

    @JsonProperty("shippingAddress") // Maps "shippingAddress" from JSON
    private ShippingAddressDTO shippingAddressDTO;

    @JsonProperty("ProductDTO")      // Maps "ProductDTO" from JSON
    private List<ProductDTO> productDTO;
}