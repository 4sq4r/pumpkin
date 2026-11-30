package com.pumpkin.core.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "categories")
public class CategoryEntity extends BaseEntity {

	@Column(nullable = false)
	private String name;

	private String description;

	@Column(name = "photo_key")
	private String photoKey;

}
