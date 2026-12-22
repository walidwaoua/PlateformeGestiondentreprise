package org.example.plateformegestiondentreprise.catalogue.services;

import java.time.Duration;
import java.util.List;

import org.example.plateformegestiondentreprise.catalogue.dtos.CatalogueProductResponse;
import org.example.plateformegestiondentreprise.catalogue.repositories.CatalogueQueryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import tools.jackson.databind.json.JsonMapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class CatalogueCacheTests {

    private static final String KEY = "smart-enterprise:catalogue:products:v1";
    private static final List<CatalogueProductResponse> PRODUCTS = List.of(
            new CatalogueProductResponse(1L, "SKU-001", "Clavier", "Informatique", "ACTIVE"));

    private final JsonMapper mapper = JsonMapper.builder().build();
    private final StringRedisTemplate redis = mock(StringRedisTemplate.class);
    private final CatalogueQueryRepository repository = mock(CatalogueQueryRepository.class);
    @SuppressWarnings("unchecked")
    private final ValueOperations<String, String> values = mock(ValueOperations.class);

    private final CatalogueService service = new CatalogueService(repository, new CatalogueCache(redis, mapper, true, 15));

    @BeforeEach
    void setUp() {
        when(redis.opsForValue()).thenReturn(values);
        when(repository.findProducts()).thenReturn(PRODUCTS);
    }

    @Test
    void returnsCachedProductsWithoutQueryingPostgreSQL() {
        when(values.get(KEY)).thenReturn(mapper.writeValueAsString(PRODUCTS));

        assertEquals(PRODUCTS, service.findProducts());
        verify(repository, never()).findProducts();
    }

    @Test
    void cachesProductsWithExpirationOnCacheMiss() {
        assertEquals(PRODUCTS, service.findProducts());

        verify(repository).findProducts();
        verify(values).set(KEY, mapper.writeValueAsString(PRODUCTS), Duration.ofSeconds(15));
    }

    @Test
    void readsPostgreSQLWhenRedisIsUnavailable() {
        when(values.get(KEY)).thenThrow(new RedisConnectionFailureException("Redis unavailable"));
        doThrow(new RedisConnectionFailureException("Redis unavailable"))
                .when(values).set(KEY, mapper.writeValueAsString(PRODUCTS), Duration.ofSeconds(15));

        assertEquals(PRODUCTS, service.findProducts());
        verify(repository).findProducts();
    }
}
