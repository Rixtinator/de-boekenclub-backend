package com.boekenclub.boekenclub.repositories;

import com.boekenclub.boekenclub.models.Ownership;
import com.boekenclub.boekenclub.models.User;
import org.springframework.data.repository.CrudRepository;

import java.util.List;
import java.util.Optional;

public interface OwnershipRepository extends CrudRepository<Ownership, Integer> {
    List<Ownership> findOwnershipsByBook_Id(Integer id);

    List<Ownership> findOwnershipsByUser_Id(Integer id);
}
