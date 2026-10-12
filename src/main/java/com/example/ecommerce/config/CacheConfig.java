package com.example.ecommerce.config;

import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
@EnableCaching
public class CacheConfig {

    public static final String CACHE_PRODUCTS = "products";
    public static final String CACHE_PRODUCT = "product";
    public static final String CACHE_PRODUCT_IMAGES = "product_images";
    public static final String CACHE_PRODUCTS_PAGE = "products_page";
    public static final String CACHE_CATEGORIES = "categories";
    public static final String CACHE_REVIEW_BY_PRODUCT = "Review_by_Product";
    public static final String CACHE_ALL_REVIEWS = "all_reviews";
    public static final String CACHE_ORDERS = "orders";
    public static final String CACHE_ORDERS_BY_STATUS = "orders_by_status";
    public static final String CACHE_USER_ORDERS = "user_orders";
    public static final String CACHE_USER_CART = "user_cart";
    public static final String CACHE_DASHBOARD = "dashboard";
    public static final String CACHE_EMPLOYEES = "employees";
    public static final String CACHE_EXPENSES = "expenses";
    public static final String CACHE_ACCOUNT_DASHBOARD = "account_dashboard";

    @Bean
    public CacheManager cacheManager() {
        ConcurrentMapCacheManager cacheManager = new ConcurrentMapCacheManager();
        cacheManager.setCacheNames(List.of(
                CACHE_PRODUCTS,
                CACHE_PRODUCT,
                CACHE_PRODUCT_IMAGES,
                CACHE_PRODUCTS_PAGE,
                CACHE_CATEGORIES,
                CACHE_REVIEW_BY_PRODUCT,
                CACHE_ALL_REVIEWS,
                CACHE_ORDERS,
                CACHE_ORDERS_BY_STATUS,
                CACHE_USER_ORDERS,
                CACHE_USER_CART,
                CACHE_DASHBOARD,
                CACHE_EMPLOYEES,
                CACHE_EXPENSES,
                CACHE_ACCOUNT_DASHBOARD
        ));
        return cacheManager;
    }
}
