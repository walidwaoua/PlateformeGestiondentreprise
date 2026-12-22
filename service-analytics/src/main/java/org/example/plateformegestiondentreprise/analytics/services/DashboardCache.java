package org.example.plateformegestiondentreprise.analytics.services;

import java.time.Duration;
import java.util.List;
import java.util.Optional;

import org.example.plateformegestiondentreprise.analytics.dtos.DashboardResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

@Service
public class DashboardCache {

    private static final Logger LOGGER = LoggerFactory.getLogger(DashboardCache.class);
    private static final String KEY = "smart-enterprise:analytics:dashboard:v1";
    // An older request must not replace the snapshot written by a newer refresh.
    private static final DefaultRedisScript<Long> STORE_IF_NEWER = new DefaultRedisScript<>("""
            local previous = redis.call('HGET', KEYS[1], 'startedAt')
            if previous and tonumber(previous) > tonumber(ARGV[1]) then return 0 end
            redis.call('HSET', KEYS[1], 'startedAt', ARGV[1], 'payload', ARGV[2])
            redis.call('PEXPIRE', KEYS[1], ARGV[3])
            return 1
            """, Long.class);

    private final StringRedisTemplate redis;
    private final ObjectMapper mapper;
    private final boolean enabled;
    private final Duration ttl;

    public DashboardCache(StringRedisTemplate redis, ObjectMapper mapper,
                          @Value("${app.cache.dashboard.enabled}") boolean enabled,
                          @Value("${app.cache.dashboard.ttl-seconds}") long ttlSeconds) {
        this.redis = redis;
        this.mapper = mapper;
        this.enabled = enabled && ttlSeconds > 0;
        this.ttl = Duration.ofSeconds(ttlSeconds);
    }

    public Optional<DashboardResponse> readDashboard() {
        if (!enabled) return Optional.empty();

        try {
            String json = redis.<String, String>opsForHash().get(KEY, "payload");
            return json == null ? Optional.empty() : Optional.ofNullable(mapper.readValue(json, DashboardResponse.class));
        } catch (DataAccessException | JacksonException error) {
            LOGGER.debug("Dashboard cache read failed; loading the business services instead.", error);
            return Optional.empty();
        }
    }

    public void storeDashboard(DashboardResponse dashboard, long startedAt) {
        if (!enabled) return;
        long remainingMillis = ttl.toMillis() - (System.currentTimeMillis() - startedAt);
        if (remainingMillis <= 0) return;

        try {
            redis.execute(STORE_IF_NEWER, List.of(KEY), Long.toString(startedAt),
                    mapper.writeValueAsString(dashboard), Long.toString(remainingMillis));
        } catch (DataAccessException | JacksonException error) {
            LOGGER.debug("Dashboard cache write failed.", error);
        }
    }
}
