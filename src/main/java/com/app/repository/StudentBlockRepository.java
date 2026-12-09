
package com.app.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.app.config.WriteableRepository;
import com.app.entity.StudentBlock;

public interface StudentBlockRepository
        extends WriteableRepository<StudentBlock, UUID> {

    Optional<StudentBlock> findByBlockerIdAndBlockedId(
            UUID blockerId,
            UUID blockedId);

    List<StudentBlock> findByBlockerId(UUID blockerId);

    boolean existsByBlockerIdAndBlockedId(
            UUID blockerId,
            UUID blockedId);
}
