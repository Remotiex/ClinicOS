import { IClinicMember } from 'app/shared/model/clinic-member.model';
import { IClinic } from 'app/shared/model/clinic.model';
import { LedgerAccountType } from 'app/shared/model/enumerations/ledger-account-type.model';
import { IPatientAccount } from 'app/shared/model/patient-account.model';

export interface ILedgerAccount {
  id?: number;
  type?: keyof typeof LedgerAccountType;
  clinic?: IClinic;
  doctorMember?: IClinicMember | null;
  patientAccount?: IPatientAccount | null;
}

export const defaultValue: Readonly<ILedgerAccount> = {};
