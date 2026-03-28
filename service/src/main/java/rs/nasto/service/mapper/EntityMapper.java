package rs.nasto.service.mapper;

import org.mapstruct.Mapper;
import rs.nasto.domain.model.ProfileStatus;

import java.time.LocalDateTime;

@Mapper(componentModel = "spring", imports = {ProfileStatus.class, LocalDateTime.class})
public interface EntityMapper {

}