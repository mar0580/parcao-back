package com.parcao.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import jakarta.validation.constraints.NotBlank;
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class FilialDTO {

    private Long id;

    @NotBlank
    private String nomeLocal;

    @NotBlank
    private String descricaoLocal;
}
