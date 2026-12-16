
package com.lovable.lovable_ai.dto.deploy;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(
        name = "DeployResponse",
        description = "Response containing the URL of the deployed project preview environment."
)
public record DeployResponse(

        @Schema(
                description = "Public URL used to access the deployed project preview",
                example = "https://preview.example.com",
                format = "uri"
        )
        String previewUrl

) {
}
