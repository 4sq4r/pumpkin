package com.pumpkin.core.repository;

import com.pumpkin.core.model.entity.OfferingEntity;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OfferingRepository extends JpaRepository<OfferingEntity, UUID> {

	@EntityGraph(attributePaths = "photos")
	Optional<OfferingEntity> findWithPhotosById(UUID id);

	@EntityGraph(attributePaths = "photos")
	List<OfferingEntity> findAllByOrderByNameAsc();

	@EntityGraph(attributePaths = "photos")
	List<OfferingEntity> findAllByCategoryIdOrderByNameAsc(UUID categoryId);

	boolean existsByCategoryId(UUID categoryId);

}
