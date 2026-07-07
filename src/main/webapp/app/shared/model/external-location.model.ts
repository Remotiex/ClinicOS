import { IUserProfile } from 'app/shared/model/user-profile.model';

export interface IExternalLocation {
  id?: number;
  name?: string;
  area?: string | null;
  ownerProfile?: IUserProfile;
}

export const defaultValue: Readonly<IExternalLocation> = {};
