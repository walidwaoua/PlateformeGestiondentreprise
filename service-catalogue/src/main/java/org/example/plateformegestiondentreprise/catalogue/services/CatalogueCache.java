package org.example.plateformegestiondentreprise.catalogue.services;

import java.time.Duration;
import java.util.List;
import java.util.Optional;

import org.example.plateformegestiondentreprise.catalogue.dtos.CatalogueProductResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

@Service
public class CatalogueCache {

    private static final Logger LOGGER = LoggerFactory.getLogger(CatalogueCache.class);
    private static final String PRODUCTS_KEY = "smart-enterprise:catalogue:products:v1";
    private static final TypeReference<List<CatalogueProductResponse>> PRODUCT_LIST = new TypeReference<>() {};

    private final StringRedisTemplate redis;
    private final ObjectMapper mapper;
    private final boolean enabled;
    private final Duration ttl;

    public CatalogueCache(StringRedisTemplate redis, ObjectMapper mapper,
                          @Value("${app.cache.catalogue.enabled}") boolean enabled,
                          @Value("${app.cache.catalogue.ttl-seconds}") long ttlSeconds) {
        this.redis = redis;
        this.mapper = mapper;
        this.enabled = enabled && ttlSeconds > 0;
        this.ttl = Duration.ofSeconds(ttlSeconds);
    }

    public Optional<List<CatalogueProductResponse>> readProducts() {
        if (!enabled) return Optional.empty();

        try {
            String json = redis.opsForValue().get(PRODUCTS_KEY);
            return json == null ? Optional.empty() : Optional.ofNullable(mapper.readValue(json, PRODUCT_LIST));
        } catch (DataAccessException | JacksonException error) {
            LOGGER.debug("Catalogue cache read failed; reading PostgreSQL instead.", error);
            return Optional.empty();
        }
    }

    public void storeProducts(List<CatalogueProductResponse> products) {
        if (!enabled) return;

        try {
            redis.opsForValue().set(PRODUCTS_KEY, mapper.writeValueAsString(products), ttl);
        } catch (DataAccessException | JacksonException error) {
            LOGGER.debug("Catalogue cache write failed.", error);
        }
    }
}
