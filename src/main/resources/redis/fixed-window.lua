local count = redis.call('INCR', KEYS[1])
if count == 1 then
    redis.call('EXPIRE', KEYS[1], ARGV[2])
end
if count > tonumber(ARGV[1]) then
    local remaining = redis.call('PTTL', KEYS[1])
    if remaining < 0 then
        redis.call('EXPIRE', KEYS[1], ARGV[2])
        remaining = tonumber(ARGV[2]) * 1000
    end
    return math.max(1, math.ceil(remaining / 1000))
end
return 0
