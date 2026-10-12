package com.example.ecommerce.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;
import java.util.Map;

@RestController
@RequestMapping("/api/cache")
public class CacheController {

    @Autowired
    private CacheManager cacheManager;

    @GetMapping("/names")
    @PreAuthorize("hasRole('SUPERVISOR')")
    public ResponseEntity<Collection<String>> getCacheNames() {
        return ResponseEntity.ok(cacheManager.getCacheNames());
    }

    @PostMapping("/clear")
    @PreAuthorize("hasRole('SUPERVISOR')")
    public ResponseEntity<Map<String, String>> clearAllCaches() {
        for (String cacheName : cacheManager.getCacheNames()) {
            Cache cache = cacheManager.getCache(cacheName);
            if (cache != null) {
                cache.clear();
            }
        }
        return ResponseEntity.ok(Map.of("message", "All caches cleared successfully"));
    }

    @PostMapping("/clear/{cacheName}")
    @PreAuthorize("hasRole('SUPERVISOR')")
    public ResponseEntity<Map<String, String>> clearCache(@PathVariable String cacheName) {
        Cache cache = cacheManager.getCache(cacheName);
        if (cache != null) {
            cache.clear();
            return ResponseEntity.ok(Map.of("message", "Cache '" + cacheName + "' cleared successfully"));
        } else {
            return ResponseEntity.badRequest().body(Map.of("error", "Cache not found with name: " + cacheName));
        }
    }
}
