package com.pumpkin.core.mapper;

import com.pumpkin.core.service.S3Service;
import lombok.RequiredArgsConstructor;
import org.mapstruct.Named;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PhotoUrlMapper {

	public static final String TO_PHOTO_URL = "toPhotoUrl";

	private final S3Service s3Service;

	@Named(TO_PHOTO_URL)
	public String toPhotoUrl(String key) {
		return key == null ? null : s3Service.getPublicUrl(key);
	}

}
