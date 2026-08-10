import { AppRole } from './admin-access.model';

export interface CurrentUser {
  id: number;
  username: string;
  email: string;
  role: AppRole;
  createdAt: string;
}
