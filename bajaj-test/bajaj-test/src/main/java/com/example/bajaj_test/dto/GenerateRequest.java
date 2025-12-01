package com.example.bajaj_test.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GenerateRequest {
    private String name;
    private String regNo;
    private String email;
}
