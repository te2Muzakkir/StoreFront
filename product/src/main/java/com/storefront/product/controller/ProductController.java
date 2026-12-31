package com.storefront.product.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.storefront.product.config.ProductConstants;
import com.storefront.product.dto.ProductRequestDto;
import com.storefront.product.dto.ProductResponseDto;
import com.storefront.product.dto.ResponseDto;
import com.storefront.product.service.ProductService;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;

@RestController
@Validated
@AllArgsConstructor
@RequestMapping("/api/products")
public class ProductController {
	
	private ProductService productService;
	
	@PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<ResponseDto> create(@Valid @RequestBody ProductRequestDto productRequestDto) {
		productService.create(productRequestDto);
		return ResponseEntity
				.status(HttpStatus.OK)
				.body(new ResponseDto(ProductConstants.STATUS_201, ProductConstants.MESSAGE_201_PRODUCT));
	}

	@GetMapping
	public ResponseEntity<List<ProductResponseDto>> getProducts(@RequestParam(required = false) String search,
			@RequestParam(required = false) Long categoryId) {
		return ResponseEntity
                .status(HttpStatus.OK)
                .body(productService.getProducts(search, categoryId));
	}
	
	@GetMapping("/{id}")
	public ResponseEntity<ProductResponseDto> getProduct(@PathVariable String id) {
		return ResponseEntity
                .status(HttpStatus.OK)
                .body(productService.getProduct(id));
	}
	
	@PutMapping
	public ResponseEntity<ResponseDto> update(@Valid @RequestBody ProductRequestDto productRequestDto) {
		boolean isUpdated = productService.update(productRequestDto);
        if(isUpdated) {
            return ResponseEntity
                    .status(HttpStatus.OK)
                    .body(new ResponseDto(ProductConstants.STATUS_200, ProductConstants.MESSAGE_200));
        } else {
            return ResponseEntity
                    .status(HttpStatus.EXPECTATION_FAILED)
                    .body(new ResponseDto(ProductConstants.STATUS_417, ProductConstants.MESSAGE_417_UPDATE));
        }
	}
	
	@PatchMapping
	public ResponseEntity<ResponseDto> updateStatus(@RequestParam Long id, @RequestParam boolean state) {
		boolean isdeactivated = productService.updateStatus(id, state);
		 if(isdeactivated) {
	            return ResponseEntity
	                    .status(HttpStatus.OK)
	                    .body(new ResponseDto(ProductConstants.STATUS_200, ProductConstants.MESSAGE_200));
	        } else {
	            return ResponseEntity
	                    .status(HttpStatus.EXPECTATION_FAILED)
	                    .body(new ResponseDto(ProductConstants.STATUS_417, ProductConstants.MESSAGE_417_DELETE));
	        }
	}

}