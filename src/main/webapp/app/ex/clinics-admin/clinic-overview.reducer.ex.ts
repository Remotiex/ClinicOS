import { createAsyncThunk, createSlice, isPending, isRejected } from '@reduxjs/toolkit';
import axios from 'axios';

import { serializeAxiosError } from 'app/shared/reducers/reducer.utils';
import { IAdminClinicOverviewEx } from 'app/ex/model/admin-clinic-overview.model.ex';

const apiUrl = 'api/admin/ex/clinics';

export interface ClinicOverviewExState {
  loading: boolean;
  errorMessage: string | null;
  overview: IAdminClinicOverviewEx | null;
}

const initialState: ClinicOverviewExState = {
  loading: false,
  errorMessage: null,
  overview: null,
};

export const getClinicOverview = createAsyncThunk(
  'clinicOverviewEx/fetch',
  async (clinicId: number) => axios.get<IAdminClinicOverviewEx>(`${apiUrl}/${clinicId}/overview`),
  { serializeError: serializeAxiosError },
);

export const ClinicOverviewExSlice = createSlice({
  name: 'clinicOverviewEx',
  initialState,
  reducers: {
    reset() {
      return initialState;
    },
  },
  extraReducers(builder) {
    builder
      .addCase(getClinicOverview.fulfilled, (state, action) => {
        state.loading = false;
        state.overview = action.payload.data;
      })
      .addMatcher(isPending(getClinicOverview), state => {
        state.errorMessage = null;
        state.loading = true;
      })
      .addMatcher(isRejected(getClinicOverview), (state, action) => {
        state.loading = false;
        state.errorMessage = action.error.message ?? 'Error loading clinic overview';
      });
  },
});

export const { reset } = ClinicOverviewExSlice.actions;

export default ClinicOverviewExSlice.reducer;
