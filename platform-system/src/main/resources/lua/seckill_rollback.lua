-- Seckill stock rollback Lua script
-- KEYS[1]: stock key
-- KEYS[2]: user buy count key
-- ARGV[1]: quantity to rollback
--
-- Returns:
--   1  : success

local stockKey = KEYS[1]
local userKey  = KEYS[2]
local quantity = tonumber(ARGV[1])

-- Restore stock
redis.call('INCRBY', stockKey, quantity)

-- Restore user purchase count
local bought = tonumber(redis.call('GET', userKey) or '0')
if bought ~= nil and bought >= quantity then
    redis.call('DECRBY', userKey, quantity)
end

return 1
