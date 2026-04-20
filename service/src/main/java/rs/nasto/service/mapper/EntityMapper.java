package rs.nasto.service.mapper;

import org.mapstruct.*;
import rs.nasto.domain.entity.*;
import rs.nasto.domain.model.ProfileStatus;
import rs.nasto.location_service.grpc.AddressGrpcRequest;
import rs.nasto.location_service.grpc.AddressGrpcResponse;
import rs.nasto.profile_service.model.*;

import java.net.URI;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import static rs.nasto.domain.model.ProfileStatus.NEW;
import static rs.nasto.domain.model.ProfileStatus.PENDING;

@Mapper(componentModel = "spring", imports = {ProfileStatus.class, LocalDateTime.class})
public interface EntityMapper {

    @Mapping(target = "profileId", ignore = true)      // set in service
    @Mapping(target = "registeredAddressId", ignore = true)
    @Mapping(target = "actualAddressId", ignore = true)
    @Mapping(target = "residentialAddressId", ignore = true)
    @Mapping(target = "isNew", ignore = true)
    ProfileDetailsEntity dto2Entity(ProfileDetails details);

    @Mapping(target = "profileId", ignore = true)
    @Mapping(target = "registeredAddressId", ignore = true)
    @Mapping(target = "actualAddressId", ignore = true)
    @Mapping(target = "residentialAddressId", ignore = true)
    @Mapping(target = "new", constant = "false")
    ProfileDetailsEntity updateDetails(@MappingTarget ProfileDetailsEntity entity, ProfileDetails dto);

    @Mapping(target = "new", constant = "false")
    @Mapping(target = "images", ignore = true)
    @Mapping(target = "profileId", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "state", expression = "java(chooseStatus(entity))")
    @Mapping(target = "updatedAt", expression = "java(java.time.LocalDateTime.now())")
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    ProfileEntity updateProfile(@MappingTarget ProfileEntity entity, ProfileSubmissionDto dto);

    @Mapping(target = "nickname", source = "nickname")
    @Mapping(target = "aboutMe", source = "aboutMe")
    @Mapping(target = "statusMessage", source = "statusMessage")
    @Mapping(target = "fullName", source = "fullName")
    @Mapping(target = "shortName", source = "shortName")
    @Mapping(target = "taxId", source = "taxId")
    @Mapping(target = "registrationNumber", source = "registrationNumber")
    @Mapping(target = "activityCode", source = "activityCode")
    @Mapping(target = "email", source = "email")
    @Mapping(target = "phone", source = "phone")
    @Mapping(target = "legalForm", source = "legalForm")
    @Mapping(target = "directorName", source = "directorName")
    @Mapping(target = "ownerName", source = "ownerName")
    @Mapping(target = "personalId", source = "personalId")
    ProfileDetails entity2Dto(ProfileDetailsEntity entity);

    @Mapping(target = "profileId", source = "profile.profileId")
    @Mapping(target = "createdAt", source = "profile.createdAt")
    @Mapping(target = "updatedAt", source = "profile.updatedAt")
    @Mapping(target = "accountType", source = "profile.accountType")
    @Mapping(target = "email", source = "profile.email")
    @Mapping(target = "phoneNumber", source = "profile.phoneNumber")
    @Mapping(target = "details", source = "details")
    @Mapping(target = "status", source = "profile.state")
    @Mapping(target = "accountId", ignore = true)
    @Mapping(target = "imageUrls", source = "profile.images")
    FullProfileDto entity2Dto(ProfileEntity profile, ProfileDetailsEntity details);

    @Mapping(target = "status", source = "profile.state")
    @Mapping(target = "details", source = "profile.details")
    @Mapping(target = "imageUrls", source = "profile.images") // Мапим список сущностей в список строк
    @Mapping(target = "accountId", ignore = true)
    FullProfileDto toFullProfileDto(ProfileEntity profile);

    @Mapping(target = "status", source = "state")
    @Mapping(target = "imageUrls", source = "images")
    @Mapping(target = "accountId", ignore = true)
    ProfileBaseDto entity2Dto(ProfileEntity profile);

    @Mapping(target = "state", source = "status")
    @Mapping(target = "details", ignore = true)
    @Mapping(target = "images", ignore = true)
    @Mapping(target = "isNew", ignore = true)
    ProfileEntity dto2Entity(ProfileBaseDto profile);

    Address entity2Dto(AddressEntity address);

    @Mapping(target = "id", ignore = true)
    AddressEntity dto2Entity(Address address);

    BankingDetails entity2Dto(BankingDetailsEntity bankingDetails);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "profileId", ignore = true)
    @Mapping(target = "bankAddressId", ignore = true)
    BankingDetailsEntity dto2Entity(BankingDetails bankingDetails);

    AddressEntity proto2Entity (AddressGrpcResponse proto);
    @BeanMapping(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS)
    AddressGrpcRequest entity2Proto (AddressEntity address);

    @BeanMapping(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS)
    @Mapping(target = "ownerId", source = "ownerId")
    @Mapping(target = "ownerType", source = "ownerType")
    @Mapping(target = "addressType", source = "addressType")
    AddressGrpcRequest entity2Proto (AddressEntity address, String ownerId, String ownerType, String addressType);
    @BeanMapping(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS)
    @Mapping(target = "ownerId", source = "ownerId")
    @Mapping(target = "ownerType", source = "ownerType")
    @Mapping(target = "addressType", source = "addressType")
    AddressGrpcRequest dto2Proto (Address address, String ownerId, String ownerType, String addressType);

    default OffsetDateTime mapTime(LocalDateTime dateTime) {
        return dateTime == null ? null : dateTime.atOffset(ZoneOffset.UTC);
    }

    default LocalDateTime toLocal(OffsetDateTime offsetDateTime) {
        return offsetDateTime == null ? null : offsetDateTime.withOffsetSameInstant(ZoneOffset.UTC).toLocalDateTime();
    }

    default java.util.List<String> mapImages(java.util.List<ImageEntity> images) {
        if (images == null) return null;
        return images.stream()
                .map(ImageEntity::getImageUrl)
                .collect(Collectors.toList());
    }

    default List<URI> mapImagesToUris(List<ImageEntity> images) {
        if (images == null) return Collections.emptyList();
        return images.stream()
                .map(img -> {
                    try {
                        return URI.create(img.getImageUrl());
                    } catch (Exception e) {
                        return null;
                    }
                })
                .filter(java.util.Objects::nonNull)
                .collect(Collectors.toList());
    }

    default ProfileDetailsEntity dto2Entity(ProfileSubmissionDto dto) {
        if (dto == null || dto.getDetails() == null) return null;
        return dto2Entity(dto.getDetails());
    }

    @Named("chooseStatus")
    default String chooseStatus(ProfileEntity profile) {
        String profileStatus = profile.getState();

        if (profileStatus.equals(NEW.getProfileStatus())) {
            return PENDING.getProfileStatus();
        }

        return profileStatus;
    }
}