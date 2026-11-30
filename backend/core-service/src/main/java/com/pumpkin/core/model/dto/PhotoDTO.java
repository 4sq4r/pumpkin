package com.pumpkin.core.model.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class PhotoDTO extends BaseDTO {

	private String url;

}
