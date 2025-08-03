package com.mgps.models;

import java.util.List;

import lombok.Data;

@Data
public class MaterialPassRequestDto {
    private String requestorName;
    private String contact;
    private List<MaterialRequestDto> materials;

   
}

