package org.example.plateformegestiondentreprise.analytics;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import org.example.plateformegestiondentreprise.analytics.dtos.DashboardResponse;
import org.example.plateformegestiondentreprise.analytics.dtos.MovementDay;
import org.example.plateformegestiondentreprise.analytics.services.DashboardCache;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.StringRedisTemplate;
import tools.jackson.databind.json.JsonMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.Mockito.*;

class DashboardCacheTests {

    private static final String KEY = "smart-enterprise:analytics:dashboard:v1";
    private final JsonMapper mapper = JsonMapper.builder().build();
    private final StringRedisTemplate redis = mock(StringRedisTemplate.class);
    @SuppressWarnings("unchecked")
    private final HashOperations<String, String, String> hashes = mock(HashOperations.class);
    private final DashboardCache cache = new DashboardCache(redis, mapper, true, 15);

    @BeforeEach
    void setUp() {
        when(redis.<String, String>opsForHash()).thenReturn(hashes);
    }

    @Test
    void readsJsonWithDashboardDates() {
        var expected = new DashboardResponse(List.of(),
                List.of(new MovementDay(LocalDate.of(2026, 12, 22), 5, 2)), List.of(), Instant.now());
        when(hashes.get(KEY, "payload")).thenReturn(mapper.writeValueAsString(expected));

        assertThat(cache.readDashboard()).contains(expected);
    }

    @Test
    void treatsRedisFailureAsCacheMiss() {
        when(hashes.get(KEY, "payload")).thenThrow(new RedisConnectionFailureException("Redis unavailable"));

        assertThat(cache.readDashboard()).isEmpty();
    }

    @Test
    void doesNotCacheAnAlreadyExpiredSnapshot() {
        var response = new DashboardResponse(List.of(), List.of(), List.of(), Instant.EPOCH);

        assertDoesNotThrow(() -> cache.storeDashboard(response, System.currentTimeMillis() - 20_000));
        verifyNoInteractions(redis);
    }
}
