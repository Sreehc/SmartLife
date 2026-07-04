local stockKey = KEYS[1]
local buyersKey = KEYS[2]
local taskKey = KEYS[3]
local userTaskKey = KEYS[4]
local metaKey = KEYS[5]

local userId = ARGV[1]
local taskNo = ARGV[2]
local requestNo = ARGV[3]
local startAt = tonumber(ARGV[4])
local endAt = tonumber(ARGV[5])
local ttl = tonumber(ARGV[6])

local now = tonumber(redis.call('TIME')[1])
if now < startAt then
  return '40913_NOT_STARTED'
end

if now > endAt then
  return '40913_ENDED'
end

if redis.call('EXISTS', metaKey) == 0 then
  return '50001'
end

if redis.call('SISMEMBER', buyersKey, userId) == 1 then
  return '40911'
end

local stock = tonumber(redis.call('GET', stockKey) or '-1')
if stock <= 0 then
  return '40912'
end

redis.call('DECR', stockKey)
redis.call('SADD', buyersKey, userId)
redis.call('SETEX', taskKey, ttl, cjson.encode({ status = 'PROCESSING', message = '抢购成功，订单处理中', orderNo = '' }))
redis.call('SETEX', userTaskKey, ttl, cjson.encode({ taskNo = taskNo, requestNo = requestNo }))
return '0'
