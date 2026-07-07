import { IClinic } from 'app/shared/model/clinic.model';
import { ILedgerAccount } from 'app/shared/model/ledger-account.model';
import { ILedgerTransaction } from 'app/shared/model/ledger-transaction.model';

export interface ILedgerEntry {
  id?: number;
  amount?: number;
  memo?: string | null;
  clinic?: IClinic;
  transaction?: ILedgerTransaction;
  account?: ILedgerAccount;
}

export const defaultValue: Readonly<ILedgerEntry> = {};
