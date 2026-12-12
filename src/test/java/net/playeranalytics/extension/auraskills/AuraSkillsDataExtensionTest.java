package net.playeranalytics.extension.auraskills;

import com.djrapitops.plan.extension.extractor.ExtensionExtractor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class AuraSkillsDataExtensionTest {

    private ExtensionExtractor extractor;

    @BeforeEach
    void prepareExtractor() {
        extractor = new ExtensionExtractor(new AuraSkillsDataExtension(null));
    }

    @Test
    @DisplayName("API is implemented correctly")
    void noImplementationErrors() {
        extractor.validateAnnotations();
    }
}
