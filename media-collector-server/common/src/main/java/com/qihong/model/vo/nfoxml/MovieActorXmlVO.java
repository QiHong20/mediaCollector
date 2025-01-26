package com.qihong.model.vo.nfoxml;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@EqualsAndHashCode(callSuper = false)
@NoArgsConstructor
public class MovieActorXmlVO {
    private String name;
    private String role;
    private String thumb;
    private String type;
}
