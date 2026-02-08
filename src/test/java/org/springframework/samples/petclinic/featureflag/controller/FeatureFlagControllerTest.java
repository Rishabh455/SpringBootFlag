package org.springframework.samples.petclinic.featureflag.controller;

import org.springframework.samples.petclinic.featureflag.TestConfig;
import org.springframework.samples.petclinic.featureflag.domain.FeatureFlag;
import org.springframework.samples.petclinic.featureflag.dto.FeatureFlagRequestDTO;
import org.springframework.samples.petclinic.featureflag.service.FeatureFlagService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ContextConfiguration(classes = TestConfig.class)
// @WebMvcTest(FeatureFlagController.class)
class FeatureFlagControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private FeatureFlagService service;

	@Autowired
	private ObjectMapper objectMapper;

	@Test
	void createFlag_ShouldReturnCreated() throws Exception {
		FeatureFlagRequestDTO dto = new FeatureFlagRequestDTO();
		dto.setName("test-flag");
		dto.setRolloutPercentage(50);

		FeatureFlag flag = new FeatureFlag();
		flag.setId(1L);
		flag.setName("test-flag");
		flag.setRolloutPercentage(50);
		flag.setEnabled(true);

		when(service.createFlag(any(FeatureFlagRequestDTO.class))).thenReturn(flag);

		mockMvc
			.perform(post("/api/feature-flags").contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(dto)))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.id").value(1))
			.andExpect(jsonPath("$.name").value("test-flag"));
	}

	@Test
	void getFlagByName_ShouldReturnOk() throws Exception {
		FeatureFlag flag = new FeatureFlag();
		flag.setId(1L);
		flag.setName("existing-flag");

		when(service.getFlagByName("existing-flag")).thenReturn(flag);

		mockMvc.perform(get("/api/feature-flags/name/existing-flag"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.name").value("existing-flag"));
	}

}
