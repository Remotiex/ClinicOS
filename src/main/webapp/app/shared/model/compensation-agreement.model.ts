import dayjs from 'dayjs';

import { IClinicMember } from 'app/shared/model/clinic-member.model';
import { IClinic } from 'app/shared/model/clinic.model';
import { CollectionBy } from 'app/shared/model/enumerations/collection-by.model';
import { CompModel } from 'app/shared/model/enumerations/comp-model.model';

export interface ICompensationAgreement {
  id?: number;
  model?: keyof typeof CompModel;
  paramsJson?: string;
  collectionBy?: keyof typeof CollectionBy | null;
  effectiveFrom?: dayjs.Dayjs;
  effectiveTo?: dayjs.Dayjs | null;
  clinic?: IClinic;
  doctorMember?: IClinicMember;
}

export const defaultValue: Readonly<ICompensationAgreement> = {};
