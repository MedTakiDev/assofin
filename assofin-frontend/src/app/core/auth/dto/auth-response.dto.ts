import { AuthUserProfileDto } from './auth-user-profile.dto';

export interface AuthResponseDto {
  user: AuthUserProfileDto | null;
  message: string;
}
