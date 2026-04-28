package com.cafe.adminsystem.service;

import com.cafe.adminsystem.dto.request.ExtraRequest;
import com.cafe.adminsystem.entity.Extra;

import java.util.List;

public interface ExtraService {
	List<Extra> list();
	Extra create(ExtraRequest request);
	Extra update(Long id, ExtraRequest request);
	void delete(Long id);
}

