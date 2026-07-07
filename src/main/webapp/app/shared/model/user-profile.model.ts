import { IUser } from 'app/shared/model/user.model';

export interface IUserProfile {
  id?: number;
  phone?: string;
  fullName?: string;
  internalUser?: IUser | null;
}

export const defaultValue: Readonly<IUserProfile> = {};
