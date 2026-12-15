package com.lovable.lovable_ai.service;

import com.lovable.lovable_ai.dto.deploy.DeployResponse;

import java.util.UUID;

public interface DeployService {

    DeployResponse deploy(UUID projectId);
}
