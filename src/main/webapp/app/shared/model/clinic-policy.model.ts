import { IClinic } from 'app/shared/model/clinic.model';

export interface IClinicPolicy {
  id?: number;
  version?: number;
  contentJson?: string;
  active?: boolean;
  clinic?: IClinic;
}

export const defaultValue: Readonly<IClinicPolicy> = {
  active: false,
};
