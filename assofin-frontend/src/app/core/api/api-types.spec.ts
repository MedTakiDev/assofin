import { AppPermission, AuthUserProfileDto } from '@auth/dto/auth-user-profile.dto';
import { AuthResponseDto } from '@auth/dto/auth-response.dto';
import { LoginRequestDto } from '@auth/dto/login-request.dto';

/**
 * FE-05: the guarantees the app relies on, checked on the generated types. When the contract
 * changes them, this fails at compile time (tsc runs before the tests) and here.
 */
describe('API types generated from the contract (FE-05)', () => {
  it('login needs both fields', () => {
    expectTypeOf<LoginRequestDto>().toEqualTypeOf<{ email: string; password: string }>();
  });

  it('the login answer is only a message: no token, no user', () => {
    expectTypeOf<AuthResponseDto>().toEqualTypeOf<{ message: string }>();
  });

  it('the profile: id a number, names possibly null, permissions typed', () => {
    expectTypeOf<AuthUserProfileDto['id']>().toEqualTypeOf<number>();
    expectTypeOf<AuthUserProfileDto['email']>().toEqualTypeOf<string>();
    expectTypeOf<AuthUserProfileDto['firstname']>().toEqualTypeOf<string | null | undefined>();
    expectTypeOf<AuthUserProfileDto['role']['permissions']>().toEqualTypeOf<AppPermission[]>();
  });

  it('permissions are exactly the back end ones', () => {
    expectTypeOf<'role:read'>().toExtend<AppPermission>();
    expectTypeOf<'user:read'>().toExtend<AppPermission>();
    expectTypeOf<'invoice:read'>().not.toExtend<AppPermission>();
  });
});
