import { IClinic } from 'app/shared/model/clinic.model';
import { IPatientAccount } from 'app/shared/model/patient-account.model';

export interface IPatientProfile {
  id?: number;
  fullName?: string;
  birthYear?: number | null;
  gender?: string | null;
  clientId?: string | null;
  fileNumber?: string | null;
  clinic?: IClinic;
  account?: IPatientAccount;
}

export const defaultValue: Readonly<IPatientProfile> = {};
