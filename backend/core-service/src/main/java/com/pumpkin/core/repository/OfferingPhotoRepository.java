package com.pumpkin.core.repository;

import com.pumpkin.core.model.entity.OfferingPhotoEntity;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OfferingPhotoRepository extends JpaRepository<OfferingPhotoEntity, UUID> {

	long countByOfferingId(UUID offeringId);

	Optional<OfferingPhotoEntity> findByIdAndOfferingId(UUID id, UUID offeringId);

}
