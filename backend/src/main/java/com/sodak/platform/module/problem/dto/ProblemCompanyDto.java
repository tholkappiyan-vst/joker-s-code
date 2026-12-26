package com.sodak.platform.module.problem.dto;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProblemCompanyDto {

    private Long companyId;
    private Integer askedYear;
    private String notes;
}