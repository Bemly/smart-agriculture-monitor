package moe.bemly.agriculture.manager;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Component
public class RedisManager {

    private static final DefaultRedisScript<List> RATE_LIMIT_SCRIPT = new DefaultRedisScript<>(
            // 清理、判断、写入必须在同一原子操作中完成，避免并发绕过阈值。
            "redis.call('ZREMRANGEBYSCORE', KEYS[1], '-inf', ARGV[1] - ARGV[4]);"
                    + "local m=redis.call('ZCOUNT',KEYS[1],ARGV[1]-ARGV[2],ARGV[1]);"
                    + "local h=redis.call('ZCOUNT',KEYS[1],ARGV[1]-ARGV[3],ARGV[1]);"
                    + "local d=redis.call('ZCARD',KEYS[1]);"
                    + "if m>=tonumber(ARGV[5]) then return {-1,1} end;"
                    + "if h>=tonumber(ARGV[6]) then return {-1,2} end;"
                    + "if d>=tonumber(ARGV[7]) then return {-1,3} end;"
                    + "redis.call('ZADD',KEYS[1],ARGV[1],ARGV[8]);"
                    + "redis.call('EXPIRE',KEYS[1],ARGV[4]);return {1,0}",
            List.class);

    private static final DefaultRedisScript<Long> TRIM_AND_PUSH_SCRIPT = new DefaultRedisScript<>(
            // 列表裁剪与追加原子执行，防止并发下超出容量。
            "local n=redis.call('LLEN',KEYS[1]);"
                    + "if n>=tonumber(ARGV[1]) then redis.call('RPOP',KEYS[1],n-tonumber(ARGV[1])+1) end;"
                    + "redis.call('LPUSH',KEYS[1],ARGV[2]);return 1", Long.class);

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    public void addString(String key, String val, Long expire, TimeUnit timeUnit) {
        redisTemplate.opsForValue().set(key, val, expire, timeUnit);
    }

    public boolean setIfAbsent(String key, String val, long timeout, TimeUnit timeUnit) {
        return Boolean.TRUE.equals(redisTemplate.opsForValue().setIfAbsent(key, val, timeout, timeUnit));
    }

    public void delete(String key) {
        redisTemplate.delete(key);
    }

    public String getString(String key) {
        return (String) redisTemplate.opsForValue().get(key);
    }

    public boolean hasKey(String key) {
        return Boolean.TRUE.equals(redisTemplate.hasKey(key));
    }

    public List<Long> recordRateLimit(String key, long minuteMs, long hourMs, long dayMs,
                                      int minuteLimit, int hourLimit, int dayLimit, String member) {
        // Redis Lua 数字可能反序列化为不同 Number 类型，统一转换避免调用方强转失败。
        List<?> rawResult = redisTemplate.execute(RATE_LIMIT_SCRIPT, Collections.singletonList(key),
                String.valueOf(System.currentTimeMillis()), String.valueOf(minuteMs), String.valueOf(hourMs),
                String.valueOf(dayMs), String.valueOf(minuteLimit), String.valueOf(hourLimit),
                String.valueOf(dayLimit), member);
        if (rawResult == null) {
            return Collections.emptyList();
        }
        List<Long> result = new java.util.ArrayList<>(rawResult.size());
        for (Object value : rawResult) {
            result.add(((Number) value).longValue());
        }
        return result;
    }

    public void trimListAndPush(String key, int maxSize, String val) {
        redisTemplate.execute(TRIM_AND_PUSH_SCRIPT, Collections.singletonList(key),
                String.valueOf(maxSize), val);
    }

    public void addHash(String name, String key, Object val) {
        redisTemplate.opsForHash().put(name, key, val);
    }

    public Long countList(String hashKey) {
        return redisTemplate.opsForList().size(hashKey);
    }

    public List<String> listRange(String listKey, long startIndex, long endIndex) {
        List<Object> values = redisTemplate.opsForList().range(listKey, startIndex, endIndex);
        return values == null ? java.util.Collections.emptyList()
                : values.stream().map(String::valueOf).collect(java.util.stream.Collectors.toList());
    }
}
