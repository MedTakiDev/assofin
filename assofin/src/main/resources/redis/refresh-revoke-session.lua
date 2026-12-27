-- Ends one refresh session (AUTH-02): logout, or its user can no longer sign in.
-- KEYS[1] session record
-- ARGV: absolute end (epoch s) of the verified token, session id, key prefix
-- The index key is built from the stored owner: fine on one Redis server, not on Redis Cluster.
-- Returns 1 when revoked, 0 when there was no session, -1 when the end doesn't match (left alone).
local s = redis.call('HMGET', KEYS[1], 'userId', 'absoluteExpiresAt')
if not s[1] then
  return 0
end
if s[2] ~= ARGV[1] then
  return -1
end
redis.call('DEL', KEYS[1])
local index = ARGV[3] .. 'user:' .. s[1]
redis.call('ZREM', index, ARGV[2])
if redis.call('ZCARD', index) == 0 then
  redis.call('DEL', index)
end
return 1
