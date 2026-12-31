package com.storefront.product.dto;

import lombok.Data;

@Data
public class ProductImageDto {
	
	private Long imageId;
    private String contentType;
    private Integer displayOrder;
    private String url;

}