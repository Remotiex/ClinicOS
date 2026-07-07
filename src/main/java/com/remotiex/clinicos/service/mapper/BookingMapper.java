package com.remotiex.clinicos.service.mapper;

import com.remotiex.clinicos.domain.Booking;
import com.remotiex.clinicos.domain.Clinic;
import com.remotiex.clinicos.domain.ClinicPolicy;
import com.remotiex.clinicos.domain.PatientAccount;
import com.remotiex.clinicos.domain.PatientProfile;
import com.remotiex.clinicos.domain.ServiceItem;
import com.remotiex.clinicos.domain.ShiftInstance;
import com.remotiex.clinicos.service.dto.BookingDTO;
import com.remotiex.clinicos.service.dto.ClinicDTO;
import com.remotiex.clinicos.service.dto.ClinicPolicyDTO;
import com.remotiex.clinicos.service.dto.PatientAccountDTO;
import com.remotiex.clinicos.service.dto.PatientProfileDTO;
import com.remotiex.clinicos.service.dto.ServiceItemDTO;
import com.remotiex.clinicos.service.dto.ShiftInstanceDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Booking} and its DTO {@link BookingDTO}.
 */
@Mapper(componentModel = "spring")
public interface BookingMapper extends EntityMapper<BookingDTO, Booking> {
    @Mapping(target = "clinic", source = "clinic", qualifiedByName = "clinicName")
    @Mapping(target = "shiftInstance", source = "shiftInstance", qualifiedByName = "shiftInstanceId")
    @Mapping(target = "profile", source = "profile", qualifiedByName = "patientProfileFullName")
    @Mapping(target = "account", source = "account", qualifiedByName = "patientAccountId")
    @Mapping(target = "visitTypeService", source = "visitTypeService", qualifiedByName = "serviceItemId")
    @Mapping(target = "parentBooking", source = "parentBooking", qualifiedByName = "bookingId")
    @Mapping(target = "policyVersion", source = "policyVersion", qualifiedByName = "clinicPolicyId")
    BookingDTO toDto(Booking s);

    @Named("clinicName")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    ClinicDTO toDtoClinicName(Clinic clinic);

    @Named("shiftInstanceId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    ShiftInstanceDTO toDtoShiftInstanceId(ShiftInstance shiftInstance);

    @Named("patientProfileFullName")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "fullName", source = "fullName")
    PatientProfileDTO toDtoPatientProfileFullName(PatientProfile patientProfile);

    @Named("patientAccountId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    PatientAccountDTO toDtoPatientAccountId(PatientAccount patientAccount);

    @Named("serviceItemId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    ServiceItemDTO toDtoServiceItemId(ServiceItem serviceItem);

    @Named("bookingId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    BookingDTO toDtoBookingId(Booking booking);

    @Named("clinicPolicyId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    ClinicPolicyDTO toDtoClinicPolicyId(ClinicPolicy clinicPolicy);
}
