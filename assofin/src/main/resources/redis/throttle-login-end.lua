-- Ends a login attempt that was not a failure (SEC-06).
-- KEYS[1] failures of the email, KEYS[2] failures from the address.
-- ARGV[1] 'success': the email's failures are cleared; 'cancel': only this attempt's count is taken back.
-- The address keeps its other failures in both cases: a valid login of one's own account must not
-- reset the count of an address that is guessing other accounts.
local function takeBack(key)
  if tonumber(redis.call('GET', key) or '0') > 0 then
    redis.call('DECR', key)
  end
end
if ARGV[1] == 'success' then
  redis.call('DEL', KEYS[1])
else
  takeBack(KEYS[1])
end
takeBack(KEYS[2])
return 1
