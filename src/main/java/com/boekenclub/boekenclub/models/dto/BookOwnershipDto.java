package com.boekenclub.boekenclub.models.dto;

import com.boekenclub.boekenclub.models.User;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class BookOwnershipDto {
    private List<User> otherOwners;
    private boolean ownedByUser;
}
