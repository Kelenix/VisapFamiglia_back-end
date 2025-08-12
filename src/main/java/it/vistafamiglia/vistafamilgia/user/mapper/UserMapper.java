package it.vistafamiglia.vistafamilgia.user.mapper;

import it.vistafamiglia.vistafamilgia.user.dto.UserDto;
import it.vistafamiglia.vistafamilgia.user.entity.User;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {
    UserDto toDto(User user);
}
