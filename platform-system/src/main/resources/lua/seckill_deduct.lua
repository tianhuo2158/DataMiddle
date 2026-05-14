-- Seckill stock atomic deduct Lua script
-- KEYS[1]: stock key  e.g. seckill:stock:{activityId}:{productId}
-- KEYS[2]: user buy count key  e.g. seckill:user:{activityId}:{productId}:{userId}
-- ARGV[1]: quantity to deduct
-- ARGV[2]: limit per user (0 = unlimited)
-- ARGV[3]: user buy count TTL in seconds
--
-- Returns:
--   1  : success
--  -1  : stock key not found (Redis not initialized)
--  -2  : stock insufficient
--  -3  : user limit exceeded

local stockKey   = KEYS[1]
local userKey    = KEYS[2]
local quantity   = tonumber(ARGV[1])
local limitPerUser = tonumber(ARGV[2])
local userTTL    = tonumber(ARGV[3])

-- Check stock key exists
local stock = tonumber(redis.call('GET', stockKey))
if stock == nil then
    return -1
end

-- Check stock sufficient
if stock < quantity then
    return -2
end

-- Check user purchase limit
if limitPerUser > 0 then
    local bought = tonumber(redis.call('GET', userKey) or '0')
    if bought == nil then bought = 0 end
    if bought + quantity > limitPerUser then
        return -3
    end
end

-- Atomic deduct stock
redis.call('DECRBY', stockKey, quantity)

-- Record user purchase count
local newBought = redis.call('INCRBY', userKey, quantity)
if tonumber(newBought) == quantity then
    -- First purchase, set TTL
    redis.call('EXPIRE', userKey, userTTL)
end

return 1
