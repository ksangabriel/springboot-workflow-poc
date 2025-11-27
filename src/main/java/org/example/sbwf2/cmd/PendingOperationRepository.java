package org.example.sbwf2.cmd;

import org.springframework.data.jpa.repository.JpaRepository;


public interface PendingOperationRepository extends JpaRepository<PendingOperation, Long> {
}