import { IClinic } from 'app/shared/model/clinic.model';

export interface IPatientAccount {
  id?: number;
  phone?: string;
  isBlocked?: boolean;
  blockReason?: string | null;
  clinic?: IClinic;
}

export const defaultValue: Readonly<IPatientAccount> = {
  isBlocked: false,
};
