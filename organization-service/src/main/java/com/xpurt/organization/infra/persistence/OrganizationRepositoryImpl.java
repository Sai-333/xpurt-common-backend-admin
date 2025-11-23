package com.xpurt.organization.infra.persistence;

import com.xpurt.organization.domain.model.Organization;
import com.xpurt.organization.domain.repository.OrganizationRepository;
import com.xpurt.organization.infra.persistence.entity.OrganizationEntity;
import com.xpurt.organization.infra.persistence.repository.OrganizationJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class OrganizationRepositoryImpl implements OrganizationRepository {
    private final OrganizationJpaRepository jpaRepository;

    @Override
    public Optional<Organization> findById(UUID id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Organization save(Organization organization) {
        OrganizationEntity entity = toEntity(organization);
        OrganizationEntity saved = jpaRepository.save(entity);
        return toDomain(saved);
    }

    private Organization toDomain(OrganizationEntity entity) {
        return Organization.builder()
                .id(entity.getId())
                .name(entity.getName())
                .domain(entity.getDomain())
                .website(entity.getWebsite())
                .industry(entity.getIndustry())
                .size(entity.getSize() != null ? Organization.OrganizationSize.valueOf(entity.getSize()) : null)
                .address(entity.getAddress())
                .city(entity.getCity())
                .state(entity.getState())
                .country(entity.getCountry())
                .postalCode(entity.getPostalCode())
                .logoUrl(entity.getLogoUrl())
                .active(entity.isActive())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

    private OrganizationEntity toEntity(Organization organization) {
        return OrganizationEntity.builder()
                .id(organization.getId())
                .name(organization.getName())
                .domain(organization.getDomain())
                .website(organization.getWebsite())
                .industry(organization.getIndustry())
                .size(organization.getSize() != null ? organization.getSize().name() : null)
                .address(organization.getAddress())
                .city(organization.getCity())
                .state(organization.getState())
                .country(organization.getCountry())
                .postalCode(organization.getPostalCode())
                .logoUrl(organization.getLogoUrl())
                .active(organization.isActive())
                .createdAt(organization.getCreatedAt())
                .updatedAt(organization.getUpdatedAt())
                .build();
    }
}

