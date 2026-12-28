package com.devhandoff.repo;
import com.devhandoff.model.ChecklistItem;
import org.springframework.data.jpa.repository.JpaRepository;
public interface ChecklistRepository extends JpaRepository<ChecklistItem,Long> {}
