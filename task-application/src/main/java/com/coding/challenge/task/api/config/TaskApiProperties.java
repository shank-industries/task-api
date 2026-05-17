package com.coding.challenge.task.api.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.constraints.Min;

@Validated
@ConfigurationProperties(prefix = "task.api")
public record TaskApiProperties(
        @DefaultValue("0")
        @Min(0) int defaultPage,

        @DefaultValue("20")
        @Min(1) int defaultSize,

        @DefaultValue("100")
        @Min(1) int maxSize
) {

    public TaskApiProperties {
        if (defaultSize > maxSize) {
            throw new IllegalArgumentException("task.api.default-size must not exceed task.api.max-size");
        }
    }
}
