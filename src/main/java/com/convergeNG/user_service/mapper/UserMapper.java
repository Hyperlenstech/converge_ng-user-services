package com.convergeNG.user_service.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;
import com.convergeNG.user_service.DTO.RegisterUserDTO;
import com.convergeNG.user_service.models.User;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)

public interface UserMapper {

    // UserMapper INSTANCE = Mappers.getMapper(UserMapper.class);

    // Map registration DTO -> Entity
    // @Mapping(target = "country", source = "countryId", qualifiedByName = "mapCountryById")
    // @Mapping(target = "state", source = "stateId", qualifiedByName = "mapStateById")
    // @Mapping(target = "local_govt", source = "localGovtId", qualifiedByName = "mapLocalGovtById")
    User dtoToEntity(RegisterUserDTO dto);

    // @Named("mapCountryById")
    // default Country mapCountryById(Long id) {
    //     if (id == null)
    //         return null;
    //     Country country = new Country();
    //     country.setId(id);
    //     return country;
    // }

    // @Named("mapStateById")
    // default State mapStateById(Long id) {
    //     if (id == null)
    //         return null;
    //     State state = new State();
    //     state.setId(id);
    //     return state;
    // }

    // @Named("mapLocalGovtById")
    // default LocalGovt mapLocalGovtById(Long id) {
    //     if (id == null)
    //         return null;
    //     LocalGovt localGovt = new LocalGovt();
    //     localGovt.setId(id);
    //     return localGovt;
    // }
}
