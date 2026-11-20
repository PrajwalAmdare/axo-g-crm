package com.axog.crm.dto.request;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LazyUpdateRequest {

    @NotNull(message = "isLazy must not be null")
    @JsonProperty("isLazy")
    @JsonAlias({"is_lazy", "lazy"})
    private Boolean isLazy;
}
