package com.laberit.archetype.driven.repositories.mappers;

import com.laberit.archetype.domain.model.User;
import com.laberit.archetype.driven.repositories.models.UserEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserEntityMapper {

    User toDomain(UserEntity entity);

    UserEntity toEntity(User domain);
}
