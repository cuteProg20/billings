package com.samwel.srlis.metadata.repository;

import com.samwel.srlis.metadata.entity.NumberSequence;
import com.samwel.srlis.metadata.entity.NumberSequence.SequenceType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface NumberSequenceRepository extends JpaRepository<NumberSequence, Long>, JpaSpecificationExecutor<NumberSequence> {
    Optional<NumberSequence> findBySequenceType(SequenceType sequenceType);

    Optional<NumberSequence> findByCategory(NumberSequence.Category sequenceType);

    Optional<NumberSequence> findBySequenceTypeAndCategory(SequenceType sequenceType, NumberSequence.Category category);
}