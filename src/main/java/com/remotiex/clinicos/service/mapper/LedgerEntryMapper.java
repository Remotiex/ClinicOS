package com.remotiex.clinicos.service.mapper;

import com.remotiex.clinicos.domain.Clinic;
import com.remotiex.clinicos.domain.LedgerAccount;
import com.remotiex.clinicos.domain.LedgerEntry;
import com.remotiex.clinicos.domain.LedgerTransaction;
import com.remotiex.clinicos.service.dto.ClinicDTO;
import com.remotiex.clinicos.service.dto.LedgerAccountDTO;
import com.remotiex.clinicos.service.dto.LedgerEntryDTO;
import com.remotiex.clinicos.service.dto.LedgerTransactionDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link LedgerEntry} and its DTO {@link LedgerEntryDTO}.
 */
@Mapper(componentModel = "spring")
public interface LedgerEntryMapper extends EntityMapper<LedgerEntryDTO, LedgerEntry> {
    @Mapping(target = "clinic", source = "clinic", qualifiedByName = "clinicId")
    @Mapping(target = "transaction", source = "transaction", qualifiedByName = "ledgerTransactionId")
    @Mapping(target = "account", source = "account", qualifiedByName = "ledgerAccountId")
    LedgerEntryDTO toDto(LedgerEntry s);

    @Named("clinicId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    ClinicDTO toDtoClinicId(Clinic clinic);

    @Named("ledgerTransactionId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    LedgerTransactionDTO toDtoLedgerTransactionId(LedgerTransaction ledgerTransaction);

    @Named("ledgerAccountId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    LedgerAccountDTO toDtoLedgerAccountId(LedgerAccount ledgerAccount);
}
