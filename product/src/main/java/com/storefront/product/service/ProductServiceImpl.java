package com.storefront.product.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.storefront.product.config.ProductConstants;
import com.storefront.product.dto.InventoryMovementDto;
import com.storefront.product.dto.ProductRequestDto;
import com.storefront.product.dto.ProductResponseDto;
import com.storefront.product.entity.Product;
import com.storefront.product.exception.EntityAlreadyExistsException;
import com.storefront.product.exception.ResourceNotFoundException;
import com.storefront.product.mapper.ProductMapper;
import com.storefront.product.metrics.ProductMetricsService;
import com.storefront.product.repository.ProductRepository;
import com.storefront.product.service.client.InventoryFeignClient;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class ProductServiceImpl implements ProductService {
	
	private ProductRepository productRepository;
	
	private InventoryFeignClient inventoryFeignClient;
	
	private ProductMetricsService productMetricsService;

	@Caching(evict = {
		    @CacheEvict(cacheNames = ProductConstants.PRODUCT_BY_ID, allEntries = true),
		    @CacheEvict(cacheNames = ProductConstants.PRODUCT_LOAD, allEntries = true)
		})
	@Transactional
	@Override
	public void create(ProductRequestDto productDto) {
		Optional<Product> optProduct = productRepository.findByName(productDto.getName());
		if(optProduct.isPresent())
			throw new EntityAlreadyExistsException("Product with name: "+productDto.getName()+" already exists.");
		Product product = ProductMapper.mapToProduct(productDto, new Product());
		product.setCreatedAt(LocalDateTime.now());
		productRepository.save(product);
		InventoryMovementDto inventoryMovementDto = new InventoryMovementDto();
		inventoryMovementDto.setCreatedAt(LocalDateTime.now());
		inventoryMovementDto.setMovementType("IN");
		inventoryMovementDto.setProductId(product.getId());
		inventoryMovementDto.setQuantityChange(productDto.getQuantity());
		inventoryMovementDto.setReference("Product - "+product.getId());
		inventoryMovementDto.setSellerId(productDto.getSellerId());
		inventoryFeignClient.addInventory(inventoryMovementDto);
		productMetricsService.incrementCreated();
	}

	@Cacheable(
			cacheNames = ProductConstants.PRODUCT_LOAD,
			key = "'ALL_PRODUCTS'",
			sync = true
	)
	@Transactional
	@Override
	public List<ProductResponseDto> getProducts(String search, Long categoryId) {
		List<Product> productList = new ArrayList<>();
		if(search != null && !search.isBlank() && categoryId != null) {
			productList = productRepository
					.findByNameContainingIgnoreCaseOrDescriptionContainingIgnoreCaseAndCategoryIdAndActiveTrue(search, search, categoryId);
		} else if(search != null && !search.isBlank()) {
			productList = productRepository.findByNameContainingIgnoreCaseOrDescriptionContainingIgnoreCaseAndActiveTrue(search, search);
		} else if(categoryId != null) {
			productList = productRepository.findByCategoryIdAndActiveTrue(categoryId);
		} else {
			productList = productRepository.findByActiveTrue();
		}
		return productList.stream()
				.map(product -> ProductMapper.mapToProductDto(product, new ProductResponseDto()))
				.collect(Collectors.toCollection(ArrayList::new));	
	}

	@Cacheable(
	        cacheNames = ProductConstants.PRODUCT_BY_ID,
	        key = "#id",
	        sync = true
	)
	@Transactional
	@Override
	public ProductResponseDto getProduct(String id) {
		Optional<Product> optProduct = productRepository.findById(Long.valueOf(id));
		if(optProduct.isEmpty())
			throw new ResourceNotFoundException("Product", "id", id);
		return ProductMapper.mapToProductDto(optProduct.get(), new ProductResponseDto());
	}

	@Caching(evict = {
		    @CacheEvict(cacheNames = ProductConstants.PRODUCT_BY_ID, allEntries = true),
		    @CacheEvict(cacheNames = ProductConstants.PRODUCT_LOAD, allEntries = true)
		})
	@Transactional
	@Override
	public boolean update(ProductRequestDto productDto) {
		boolean isUpdated = false;
		Product product = productRepository.findById(productDto.getProductId()).orElseThrow(
				() -> new ResourceNotFoundException("Product", "name", productDto.getName()));
		product = ProductMapper.mapToProduct(productDto, product);
		product.setCreatedAt(LocalDateTime.now());
		productRepository.save(product);
		InventoryMovementDto inventoryMovementDto = new InventoryMovementDto();
		inventoryMovementDto.setCreatedAt(LocalDateTime.now());
		inventoryMovementDto.setProductId(product.getId());
		inventoryMovementDto.setQuantityChange(Math.abs(productDto.getQuantity()));
		inventoryMovementDto.setReference("Product - "+product.getId());
		inventoryMovementDto.setSellerId(productDto.getSellerId());
		if(productDto.getQuantity() < 0) {
			inventoryMovementDto.setMovementType("OUT");
			inventoryFeignClient.removeInventory(inventoryMovementDto);
		} else {
			inventoryMovementDto.setMovementType("IN");
			inventoryFeignClient.addInventory(inventoryMovementDto);
		}
		isUpdated = true;
		productMetricsService.incrementUpdated();
		return isUpdated;
	}

	@Caching(evict = {
		    @CacheEvict(cacheNames = ProductConstants.PRODUCT_BY_ID, allEntries = true),
		    @CacheEvict(cacheNames = ProductConstants.PRODUCT_LOAD, allEntries = true)
		})
	@Transactional
	@Override
	public boolean updateStatus(Long id, boolean state){
		boolean isUpdated = false;
		Product product = productRepository.findById(id).orElseThrow(
				() -> new ResourceNotFoundException("Product", "Id", String.valueOf(id)));
		product.setActive(state);
		productRepository.save(product);
		isUpdated = true;
		if(state)
			productMetricsService.incrementActivated();
		else
			productMetricsService.incrementDeactivated();
		return isUpdated;
	}

}