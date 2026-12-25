-- Spends a refresh token and activates its successor (AUTH-01). Atomic: of two concurrent calls with
-- the same token, the first marks it rotated and the second sees "rotated", so exactly one wins.
-- KEYS[1] old token key, KEYS[2] new token key
-- ARGV: now (epoch ms), idle TTL (ms), reuse grace (ms), key prefix
-- Returns { outcome, family, user [, email] }
local fields = redis.call('HGETALL', KEYS[1])
if #fields == 0 then
  return { 'UNKNOWN' }
end
local t = {}
for i = 1, #fields, 2 do
  t[fields[i]] = fields[i + 1]
end
local now = tonumber(ARGV[1])
local abs = tonumber(t.abs)
local family = ARGV[4] .. 'family:' .. t.family

if now >= abs then
  return { 'EXPIRED', t.family, t.user }
end
if redis.call('EXISTS', family) == 0 then
  return { 'REVOKED', t.family, t.user }
end
if t.state == 'rotated' then
  if now - tonumber(t.rotated) <= tonumber(ARGV[3]) then
    return { 'RACE', t.family, t.user }
  end
  -- Sent again after its successor was issued: someone holds a copy. End the whole session.
  redis.call('DEL', family)
  redis.call('SREM', ARGV[4] .. 'user:' .. t.user, t.family)
  return { 'REUSE', t.family, t.user }
end

-- The old token stays, marked rotated, until the session's absolute end: that is how reuse is seen.
redis.call('HSET', KEYS[1], 'state', 'rotated', 'rotated', ARGV[1])
redis.call('PEXPIRE', KEYS[1], abs - now)
redis.call('HSET', KEYS[2], 'family', t.family, 'user', t.user, 'email', t.email, 'abs', t.abs, 'state', 'active')
redis.call('PEXPIRE', KEYS[2], math.min(tonumber(ARGV[2]), abs - now))
return { 'ROTATED', t.family, t.user, t.email }
