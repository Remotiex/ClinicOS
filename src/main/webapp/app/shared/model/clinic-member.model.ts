import { IClinic } from 'app/shared/model/clinic.model';
import { MemberRole } from 'app/shared/model/enumerations/member-role.model';
import { MemberStatus } from 'app/shared/model/enumerations/member-status.model';
import { IUserProfile } from 'app/shared/model/user-profile.model';

export interface IClinicMember {
  id?: number;
  role?: keyof typeof MemberRole;
  status?: keyof typeof MemberStatus;
  clinic?: IClinic;
  userProfile?: IUserProfile;
}

export const defaultValue: Readonly<IClinicMember> = {};
