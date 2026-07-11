import { createAsyncThunk, createSlice, isPending, isRejected } from '@reduxjs/toolkit';
import axios from 'axios';

import { serializeAxiosError } from 'app/shared/reducers/reducer.utils';
import { IAdminClinicRowEx } from 'app/ex/model/admin-clinic.model.ex';

const apiUrl = 'api/admin/ex/clinics';

export interface ClinicsAdminExState {
  loading: boolean;
  errorMessage: string | null;
  clinics: readonly IAdminClinicRowEx[];
}

const initialState: ClinicsAdminExState = {
  loading: false,
  errorMessage: null,
  clinics: [],
};

export const getAdminClinics = createAsyncThunk(
  'clinicsAdminEx/fetch_list',
  async (query: string | undefined) => {
    const params = query ? `?query=${encodeURIComponent(query)}` : '';
    return axios.get<IAdminClinicRowEx[]>(`${apiUrl}${params}`);
  },
  { serializeError: serializeAxiosError },
);

export const ClinicsAdminExSlice = createSlice({
  name: 'clinicsAdminEx',
  initialState,
  reducers: {
    reset() {
      return initialState;
    },
  },
  extraReducers(builder) {
    builder
      .addCase(getAdminClinics.fulfilled, (state, action) => {
        state.loading = false;
        state.clinics = action.payload.data;
      })
      .addMatcher(isPending(getAdminClinics), state => {
        state.errorMessage = null;
        state.loading = true;
      })
      .addMatcher(isRejected(getAdminClinics), (state, action) => {
        state.loading = false;
        state.errorMessage = action.error.message ?? 'Error loading clinics';
      });
  },
});

export const { reset } = ClinicsAdminExSlice.actions;

export default ClinicsAdminExSlice.reducer;
