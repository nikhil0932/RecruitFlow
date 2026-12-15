package com.recruit.config;

import org.hibernate.boot.model.FunctionContributions;
import org.hibernate.boot.model.FunctionContributor;

public class CandidateSearchFunctions implements FunctionContributor {
    @Override
    public void contributeFunctions(FunctionContributions contributions) {
        contributions.getFunctionRegistry().registerPattern(
                "candidate_full_text",
                "match (?1, ?2) against (?3 in natural language mode)",
                contributions.getTypeConfiguration().getBasicTypeForJavaType(Double.class));
    }
}
