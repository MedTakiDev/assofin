-- Ends every refresh session of a user (AUTH-02): password changed, user disabled.
-- KEYS[1] the user's session index; ARGV[1] key prefix
-- Sessions already gone (idle-expired) are simply skipped.
local ids = redis.call('ZRANGE', KEYS[1], 0, -1)
for _, id in ipairs(ids) do
  redis.call('DEL', ARGV[1] .. 'session:' .. id)
end
redis.call('DEL', KEYS[1])
return #ids
