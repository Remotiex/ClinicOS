import dayjs from 'dayjs';

import { IClinic } from 'app/shared/model/clinic.model';
import { IUserProfile } from 'app/shared/model/user-profile.model';

export interface IAuditLog {
  id?: number;
  entityName?: string;
  entityId?: string;
  action?: string;
  beforeJson?: string | null;
  afterJson?: string | null;
  at?: dayjs.Dayjs;
  clinic?: IClinic | null;
  actorUser?: IUserProfile | null;
}

export const defaultValue: Readonly<IAuditLog> = {};
