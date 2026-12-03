package com.lovable.distrubuted_lovable.workspace_service.repository;

import com.lovable.distrubuted_lovable.workspace_service.entity.ProcessedEvents;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProcessedEventRepository extends JpaRepository<ProcessedEvents,String> {
}
