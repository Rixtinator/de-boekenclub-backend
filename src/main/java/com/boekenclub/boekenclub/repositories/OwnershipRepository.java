package com.boekenclub.boekenclub.repositories;

import com.boekenclub.boekenclub.models.Ownership;
import org.springframework.data.repository.CrudRepository;

import java.util.List;

public interface OwnershipRepository extends CrudRepository<Ownership, Integer> {
    List<Ownership> findOwnershipsByBook_Id(Integer id);

    List<Ownership> findOwnershipsByUser_Id(Integer id);

    Ownership findOwnershipByBook_IdAndUser_Id(Integer bookId, Integer userId);
}
